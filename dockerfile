# Etapa 1: compila o código (precisa do JDK, que tem o javac)
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY src/ src/
RUN javac -encoding UTF-8 -d out src/*.java

# Etapa 2: só roda (o JRE é menor, não precisa do compilador)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/out/ .

# Programa de terminal: rodar com "docker run -it" para poder digitar
ENTRYPOINT ["java", "Main"]