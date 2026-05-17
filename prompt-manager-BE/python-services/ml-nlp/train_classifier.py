import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.svm import LinearSVC
import joblib

def generate_synthetic_data():
    data = [
        ("write a python script to scrape data", "ChatGPT"),
        ("debug this react component", "ChatGPT"),
        ("explain quantum physics to a 5 year old", "ChatGPT"),
        ("write a formal email to my boss", "ChatGPT"),
        ("create a high-quality photorealistic image of a cyberpunk city", "Midjourney"),
        ("logo design for a tech startup, minimalist, vector", "Midjourney"),
        ("vibrant sunset over mountains, 8k resolution, trending on artstation", "Midjourney"),
        ("help me write a poem about the ocean", "Claude"),
        ("summarize this long research paper on AI", "Claude"),
        ("analyze this dataset and provide insights", "Claude"),
        ("write a creative story about a time traveler", "Claude"),
        ("how do I configure a kubernetes cluster", "ChatGPT"),
        ("generate an image of a cute cat playing with a ball of yarn", "Midjourney"),
        ("what are the latest news on space exploration", "Perplexity"),
        ("find the best articles on recent advancements in medicine", "Perplexity"),
        ("give me an overview of the current stock market trends", "Perplexity"),
        ("what is the weather forecast for next week in Tokyo", "Perplexity"),
        ("can you search the web for the best vacuum cleaners in 2023", "Perplexity"),
        ("write a fast C++ function for sorting", "ChatGPT"),
        ("A majestic lion in the savanna, cinematic lighting", "Midjourney"),
        ("Summarize the history of Rome", "Claude"),
        ("Search for the latest research on solid state batteries", "Perplexity")
    ]
    
    # Let's augment it to have more samples to avoid errors
    augmented_data = data * 5
    
    df = pd.DataFrame(augmented_data, columns=["text", "label"])
    return df

def train_and_save_model():
    print("Generating synthetic data...")
    df = generate_synthetic_data()
    
    print("Training TF-IDF Vectorizer...")
    vectorizer = TfidfVectorizer(stop_words='english')
    X = vectorizer.fit_transform(df['text'])
    y = df['label']
    
    print("Training LinearSVC Classifier...")
    clf = LinearSVC()
    clf.fit(X, y)
    
    print("Saving models...")
    joblib.dump(vectorizer, 'vectorizer.joblib')
    joblib.dump(clf, 'classifier.joblib')
    print("Done!")

if __name__ == "__main__":
    train_and_save_model()
