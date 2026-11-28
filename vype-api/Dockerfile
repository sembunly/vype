FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./

RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline -B

COPY src ./src

RUN ./mvnw clean package -DskipTests -B

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system vype && useradd --system --gid vype vype

COPY --from=builder /app/target/*.jar app.jar

USER vype

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]