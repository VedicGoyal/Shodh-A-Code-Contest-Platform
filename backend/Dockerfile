FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle.kts ./
COPY settings.gradle.kts ./
COPY src ./src
COPY gradle-wrapper-src ./gradle-wrapper-src

RUN ./gradlew clean build -x test

EXPOSE 8080

ENTRYPOINT ["./gradlew", "bootRun"]
