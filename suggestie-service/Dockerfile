FROM python:3.12-slim

WORKDIR /app

# eerst enkel de requirements: deze laag blijft in de cache zolang requirements.txt niet wijzigt
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# daarna de code
COPY . .

# niet als root draaien
RUN useradd --create-home appuser
USER appuser

EXPOSE 5000
CMD ["python", "app.py"]
