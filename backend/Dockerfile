# --- Derleme aşaması ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
# Bağımlılık katmanı: pom değişmedikçe önbellekten gelir.
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q -DskipTests package && cp target/zeytinova-backend-*.jar app.jar

# --- Çalışma aşaması: yalnızca JRE, root olmayan kullanıcı ---
FROM eclipse-temurin:21-jre
RUN useradd --system --uid 10001 --no-create-home zeytinova
WORKDIR /app
COPY --from=build /workspace/app.jar app.jar
USER zeytinova
EXPOSE 8080
# Sırlar (JWT_SECRET, DB_PASSWORD vb.) imaja gömülmez; çalışma zamanında ortam değişkeniyle verilir.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
