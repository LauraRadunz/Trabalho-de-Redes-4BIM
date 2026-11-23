FROM python:3.12-slim

WORKDIR /app

# Instala as dependências (Streamlit)
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY app.py .

# O Streamlit usa a porta 8501 por padrão
EXPOSE 8501

# address 0.0.0.0 é necessário para o navegador acessar de fora do container
ENTRYPOINT ["streamlit", "run", "app.py", "--server.address=0.0.0.0", "--server.port=8501"]
