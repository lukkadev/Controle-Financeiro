# ============================================================
# Etapa 1 - Build da aplicação com Maven
# ============================================================
FROM maven:3.9-eclipse-temurin-21 AS construcao
WORKDIR /app

# Copia o pom primeiro para aproveitar o cache de dependências
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o código-fonte e empacota
COPY src ./src
RUN mvn clean package -DskipTests -B

# ============================================================
# Etapa 2 - Imagem final apenas com o JAR e o runtime Java
# ============================================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Usuário não-root por segurança
RUN addgroup -S financas && adduser -S financas -G financas
USER financas

COPY --from=construcao /app/target/*.jar aplicacao.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "aplicacao.jar"]
