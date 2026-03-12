# Estágio de Build
FROM gradle:8.6-jdk21 AS build
COPY --chown=gradle:gradle . /home/gradle/src
WORKDIR /home/gradle/src
# O comando clean jar garante que o Fat JAR seja gerado
RUN ./gradlew clean jar --no-daemon

# Estágio de Runtime
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
# Copia apenas o JAR gerado (o nome padrão costuma ser Board-1.0-SNAPSHOT.jar)
COPY --from=build /home/gradle/src/build/libs/*.jar app.jar

# Define o ponto de entrada
ENTRYPOINT ["java", "-jar", "app.jar"]