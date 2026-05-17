FROM python:3.9-slim

WORKDIR /app

ENV PYTHONDONTWRITEBYTECODE=1
ENV PYTHONUNBUFFERED=1
ENV CUDA_VISIBLE_DEVICES=""

COPY requirements.txt .

RUN pip install --no-cache-dir --upgrade pip
# Install PyTorch CPU version to prevent massive CUDA package downloads
RUN pip install --no-cache-dir torch --index-url https://download.pytorch.org/whl/cpu
RUN pip install --no-cache-dir -r requirements.txt

COPY . .

# Generate synthetic data and train the classifier during build
RUN python train_classifier.py

CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8002"]
