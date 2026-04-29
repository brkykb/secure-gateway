FROM eclipse-temurin:17-jdk

RUN apt-get update && apt-get install -y yara

COPY src/main/resources/yara /yara-rules

COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]

