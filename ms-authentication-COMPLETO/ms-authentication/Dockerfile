FROM eclipse-temurin:21-jdk

# Cria um usuário e grupo 'spring' de forma compatível com Debian
RUN groupadd -r spring && useradd -r -g spring spring

USER spring:spring

ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar

ENTRYPOINT ["java","-jar","/app.jar"]
