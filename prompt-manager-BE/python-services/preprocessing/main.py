from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
import spacy
import nltk
from nltk.corpus import stopwords
from thefuzz import fuzz
import psycopg2
import os

app = FastAPI(title="Preprocessing Service")

# Load NLP models
nlp = spacy.load("en_core_web_sm")
stop_words = set(stopwords.words('english'))

DB_URL = os.getenv("DATABASE_URL", "postgresql://postgres:Vamsi890@postgres:5432/promptmanager")

class PromptRequest(BaseModel):
    title: str
    content: str
    prompt_id: int = None

class CleanedResponse(BaseModel):
    cleaned_content: str
    is_duplicate: bool
    duplicate_warning: str = None

def get_db_connection():
    try:
        conn = psycopg2.connect(DB_URL)
        return conn
    except Exception as e:
        print(f"Database connection error: {e}")
        return None

def clean_text(text: str) -> str:
    # 1. Spacy for lemmatization and tokenization
    doc = nlp(text.lower())
    
    cleaned_tokens = []
    for token in doc:
        # 2. Remove stopwords, punctuations, and spaces
        if not token.is_stop and not token.is_punct and not token.is_space and token.text not in stop_words:
            # 3. Lemmatization
            cleaned_tokens.append(token.lemma_)
            
    return " ".join(cleaned_tokens)

@app.post("/clean-prompt", response_model=CleanedResponse)
async def clean_prompt(request: PromptRequest):
    cleaned_content = clean_text(request.content)
    
    is_duplicate = False
    duplicate_warning = None
    
    # Check for fuzzy duplicates in the database
    conn = get_db_connection()
    if conn:
        try:
            with conn.cursor() as cursor:
                cursor.execute("SELECT id, title, content FROM prompts")
                existing_prompts = cursor.fetchall()
                
                for pid, ptitle, pcontent in existing_prompts:
                    # Skip checking against itself if updating
                    if request.prompt_id and pid == request.prompt_id:
                        continue
                        
                    # Fuzzy match ratio (0-100)
                    similarity = fuzz.token_sort_ratio(request.content, pcontent)
                    if similarity > 85:  # threshold for near-identical
                        is_duplicate = True
                        duplicate_warning = f"Warning: This prompt is {similarity}% similar to existing prompt '{ptitle}' (ID: {pid})."
                        break
        except Exception as e:
            print(f"Error querying duplicates: {e}")
        finally:
            conn.close()

    return CleanedResponse(
        cleaned_content=cleaned_content,
        is_duplicate=is_duplicate,
        duplicate_warning=duplicate_warning
    )
