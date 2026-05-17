import pika
import json
import os
import time
import threading
import psycopg2
from sentence_transformers import SentenceTransformer

RABBITMQ_URL = os.getenv("RABBITMQ_URL", "amqp://guest:guest@rabbitmq:5672/")
DB_URL = os.getenv("DATABASE_URL", "postgresql://postgres:Vamsi890@postgres:5432/promptmanager")

print("Loading sentence transformer model...")
model = SentenceTransformer('all-MiniLM-L6-v2')

db_initialized = False

def get_db_connection():
    global db_initialized
    try:
        conn = psycopg2.connect(DB_URL)
        if not db_initialized:
            try:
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

def backfill_embeddings():
    conn = get_db_connection()
    if conn:
        try:
            with conn.cursor() as cursor:
                cursor.execute("SELECT id, title, content FROM prompts WHERE embedding IS NULL")
                rows = cursor.fetchall()
                if not rows:
                    print("No embeddings to backfill.")
                    return
                print(f"Backfilling embeddings for {len(rows)} prompts...")
                for row in rows:
                    prompt_id = row[0]
                    text_content = str(row[2] or "") + " " + str(row[1] or "")
                    embedding = model.encode(text_content).tolist()
                    cursor.execute("UPDATE prompts SET embedding = %s::vector WHERE id = %s", (embedding, prompt_id))
            conn.commit()
            print(f"Successfully backfilled {len(rows)} embeddings.")
        except Exception as e:
            print(f"Backfill error: {e}")
            conn.rollback()
        finally:
            conn.close()

def process_message(ch, method, properties, body):
    try:
        data = json.loads(body)
        prompt_id = data.get("id")
        text_content = data.get("content", "") + " " + data.get("title", "")
        
        if not prompt_id or not text_content.strip():
            print("Invalid message format.")
            ch.basic_ack(delivery_tag=method.delivery_tag)
            return

        print(f"Generating embedding for prompt {prompt_id}...")
        embedding = model.encode(text_content).tolist()
        
        conn = get_db_connection()
        if conn:
            try:
                with conn.cursor() as cursor:
                    # pgvector syntax
                    cursor.execute(
                        "UPDATE prompts SET embedding = %s WHERE id = %s",
                        (embedding, prompt_id)
                    )
                conn.commit()
                print(f"Successfully saved embedding for prompt {prompt_id}")
            except Exception as e:
                print(f"Error updating DB: {e}")
                conn.rollback()
            finally:
                conn.close()
                
        ch.basic_ack(delivery_tag=method.delivery_tag)
    except Exception as e:
        print(f"Error processing message: {e}")
        # Reject and requeue on error
        ch.basic_nack(delivery_tag=method.delivery_tag, requeue=True)

def start_consumer():
    while True:
        try:
            params = pika.URLParameters(RABBITMQ_URL)
            connection = pika.BlockingConnection(params)
            channel = connection.channel()
            
            # Ensure queue exists
            channel.queue_declare(queue='prompt.saved', durable=True)
            channel.basic_qos(prefetch_count=1)
            channel.basic_consume(queue='prompt.saved', on_message_callback=process_message)
            
            print("Started consuming RabbitMQ messages on 'prompt.saved'...")
            # Try to backfill embeddings on startup
            backfill_embeddings()
            channel.start_consuming()
        except pika.exceptions.AMQPConnectionError:
            print("RabbitMQ connection failed. Retrying in 5 seconds...")
            time.sleep(5)
        except Exception as e:
            print(f"Consumer error: {e}. Retrying in 5 seconds...")
            time.sleep(5)

def run_consumer_thread():
    thread = threading.Thread(target=start_consumer)
    thread.daemon = True
    thread.start()
