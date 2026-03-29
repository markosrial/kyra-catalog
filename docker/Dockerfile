FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

ARG JAR_FILE=target/*.jar

COPY ${JAR_FILE} kyra-catalog.jar

ENTRYPOINT ["java","-jar","/kyra-catalog.jar"]
