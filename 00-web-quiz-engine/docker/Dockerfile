FROM eclipse-temurin:17-jre
ARG JAR_FILE=target/autotests-0.0.1.jar
COPY ${JAR_FILE} application.jar
ENTRYPOINT ["java", "-jar", "application.jar"]
