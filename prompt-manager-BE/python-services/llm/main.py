from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import psycopg2
import os
import requests
import re
from sentence_transformers import SentenceTransformer

app = FastAPI(title="LLM Service")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


DB_URL = os.getenv("DATABASE_URL", "postgresql://postgres:Vamsi890@postgres:5432/promptmanager")
OLLAMA_URL = os.getenv("OLLAMA_URL", "http://host.docker.internal:11434")
OLLAMA_MODEL = "qwen2:0.5b"
# OLLAMA_MODEL = "phi3:3.8b"

print("Loading sentence transformer model for LLM service...")
model = SentenceTransformer('all-MiniLM-L6-v2')

db_initialized = False

def get_db_connection():
    global db_initialized
    try:
        conn = psycopg2.connect(DB_URL)
        if not db_initialized:
            try:
                # Use a separate cursor and commit to ensure no transaction block errors
                with conn.cursor() as cursor:
                    cursor.execute("CREATE EXTENSION IF NOT EXISTS vector;")
                    cursor.execute("""
                        ALTER TABLE prompts 
                        ADD COLUMN IF NOT EXISTS embedding vector(384);
                    """)
                conn.commit()
                db_initialized = True
                print("Database initialized for pgvector successfully.")
            except Exception as e:
                conn.rollback()
                print(f"Failed to initialize database for pgvector: {e}")
        return conn
    except Exception as e:
        print(f"Database connection error: {e}")
        return None

class SearchRequest(BaseModel):
    query: str
    limit: int = 5
    ai_tool: str = None
    favorites_only: bool = False

class ImproveRequest(BaseModel):
    prompt_id: int = None
    prompt_text: str

@app.post("/prompt-assistant/search")
async def semantic_search(request: SearchRequest):
    query_embedding = model.encode(request.query).tolist()
    
    conn = get_db_connection()
    if not conn:
        raise HTTPException(status_code=500, detail="Database connection failed")
        
    results = []
    try:
        with conn.cursor() as cursor:
            # Using cosine distance <=> (1 - cosine_similarity)
            query = """
                SELECT id, title, content, ai_tool, 1 - (embedding <=> %s::vector) AS similarity, is_favorite
                FROM prompts
                WHERE embedding IS NOT NULL
            """
            params = [query_embedding]
            
            if request.ai_tool and request.ai_tool != 'All':
                query += " AND ai_tool = %s"
                params.append(request.ai_tool)
                
            if request.favorites_only:
                query += " AND is_favorite = true"
                
            query += " ORDER BY embedding <=> %s::vector LIMIT %s"
            params.extend([query_embedding, request.limit])
            
            cursor.execute(query, tuple(params))
            
            rows = cursor.fetchall()
            for row in rows:
                results.append({
                    "id": row[0],
                    "title": row[1],
                    "content": row[2],
                    "aiTool": row[3],
                    "similarity": round(row[4], 4) if row[4] else 0,
                    "favorite": row[5]
                })
    except Exception as e:
        print(f"Search error: {e}")
        raise HTTPException(status_code=500, detail="Error performing semantic search")
    finally:
        conn.close()
        
    return {"results": results}

@app.post("/prompt-assistant/improve")
async def improve_prompt(request: ImproveRequest):
    # 1. Get similar high performing prompts as context
    query_embedding = model.encode(request.prompt_text).tolist()
    
    conn = get_db_connection()
    context_prompts = []
    if conn:
        try:
            with conn.cursor() as cursor:
                # Get top 3 most similar prompts that have some copies or are favorites
                cursor.execute("""
                    SELECT title, content
                    FROM prompts
                    WHERE embedding IS NOT NULL
                      AND (copies > 0 OR is_favorite = true)
                      AND id != %s
                    ORDER BY embedding <=> %s::vector
                    LIMIT 3
                """, (request.prompt_id or -1, query_embedding))
                
                rows = cursor.fetchall()
                for row in rows:
                    context_prompts.append(f"Title: {row[0]}\nContent: {row[1]}")
        except Exception as e:
            print(f"Error fetching context: {e}")
        finally:
            conn.close()

    context_str = "\n\n---\n\n".join(context_prompts)
    if not context_str:
        context_str = "No specific reference context available."
        
    system_prompt = f"""You are an expert AI prompt engineer. The user will provide a draft prompt. 
Your task is to improve it and make it more structured, detailed, and effective.

Here are some examples of high-performing similar prompts from our database for inspiration:
{context_str}

Please return the response in this exact format:
TITLE:
[A short, catchy title for the prompt]

CONTENT:
[The new improved prompt text here. IMPORTANT: This MUST be a single paragraph and at most 3-4 lines long. Do not write a long essay.]

EXPLANATION:
[A brief 1-2 sentence explanation of what you changed and why]
"""

    payload = {
        "model": OLLAMA_MODEL,
        "prompt": request.prompt_text,
        "system": system_prompt,
        "stream": False
    }

    try:
        response = requests.post(f"{OLLAMA_URL}/api/generate", json=payload, timeout=60)
        response.raise_for_status()
        result = response.json()
        
        raw_text = result.get("response", "")
        
        # Parse the output
        improved_title = "Improved Prompt"
        improved_content = raw_text
        explanation = "The AI structured and expanded your prompt for better clarity."
        
        try:
            # Use regex for case-insensitive and robust parsing
            title_match = re.search(r'(?i)TITLE:\s*(.*?)(?=\n(?i)CONTENT:|$)', raw_text, re.DOTALL)
            content_match = re.search(r'(?i)CONTENT:\s*(.*?)(?=\n(?i)EXPLANATION:|$)', raw_text, re.DOTALL)
            explanation_match = re.search(r'(?i)EXPLANATION:\s*(.*)', raw_text, re.DOTALL)
            
            if title_match and content_match:
                improved_title = title_match.group(1).strip()
                improved_content = content_match.group(1).strip()
                if explanation_match:
                    explanation = explanation_match.group(1).strip()
            else:
                # Fallback to simple split if exact format matches
                if "TITLE:" in raw_text and "CONTENT:" in raw_text and "EXPLANATION:" in raw_text:
                    parts_title = raw_text.split("TITLE:")[1].split("CONTENT:")
                    improved_title = parts_title[0].strip()
                    parts_content = parts_title[1].split("EXPLANATION:")
                    improved_content = parts_content[0].strip()
                    explanation = parts_content[1].strip()

            # Clean up any accidental repeated prefixes the LLM might have included
            improved_title = re.sub(r'^(?i)Title:\s*', '', improved_title).strip()
            improved_content = re.sub(r'^(?i)Content:\s*', '', improved_content).strip()
            improved_title = improved_title.replace('"', '').replace('**', '')

        except Exception as e:
            print(f"Parsing warning: {e}")
            
        return {
            "improved_title": improved_title,
            "improved_prompt": improved_content,
            "explanation": explanation
        }
    except Exception as e:
        print(f"Ollama error: {e}")
        raise HTTPException(status_code=500, detail="Failed to connect to local Ollama. Ensure Ollama is running and OLLAMA_HOST is 0.0.0.0")
