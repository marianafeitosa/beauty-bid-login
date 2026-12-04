# ==============================
# BUILD NATIVO COM GRAALVM
# ==============================

FROM ghcr.io/graalvm/native-image-community:17 AS build

RUN microdnf install -y findutils \
    && microdnf clean all

WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./

RUN chmod +x mvnw

# Baixa as dependências antes de copiar o código
# para aproveitar melhor o cache do Docker
RUN ./mvnw -B dependency:go-offline

COPY src src

# Reduz o paralelismo do GraalVM para consumir menos RAM
ENV NATIVE_IMAGE_OPTIONS="--parallelism=2"

# Compilação nativa
RUN ./mvnw -B -Pnative native:compile -DskipTests


# ==============================
# IMAGEM FINAL
# SEM JVM
# ==============================

FROM debian:bookworm-slim

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
       ca-certificates \
       libzstd1 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY --from=build /app/target/login-service /app/login-service

EXPOSE 8081

ENTRYPOINT ["/app/login-service"]