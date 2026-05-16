FROM amazoncorretto:17-alpine

# Alpine üzerinde YARA'yı yüklüyoruz
RUN apk add --no-cache yara

COPY src/main/resources/yara /yara-rules

COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
