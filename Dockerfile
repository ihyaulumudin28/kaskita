# ---------- Tahap 1: build (Maven + JDK 17) ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B package -DskipTests

# ---------- Tahap 2: jalan (hanya JRE, lebih ringan) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/kaskita.jar app.jar

# Pengaturan JVM hemat memori untuk hosting gratis (512 MB RAM, CPU kecil)
ENV JAVA_TOOL_OPTIONS="-Xmx256m -Xss512k -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:MaxMetaspaceSize=128m"

# Aplikasi membaca port dari variabel PORT (diisi otomatis oleh Render), default 8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]