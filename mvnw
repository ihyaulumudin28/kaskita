#!/bin/sh
# Wrapper sederhana: mengunduh Apache Maven sekali saja ke folder .mvn/maven lalu menjalankannya.
# Pemakaian:  ./mvnw spring-boot:run
VERSION="3.9.9"
DIR="$(cd "$(dirname "$0")" && pwd)/.mvn/maven"
MVN="$DIR/apache-maven-$VERSION/bin/mvn"
if [ ! -x "$MVN" ]; then
  echo "Mengunduh Apache Maven $VERSION (hanya sekali, butuh internet)..."
  mkdir -p "$DIR"
  URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$VERSION/apache-maven-$VERSION-bin.zip"
  if command -v curl >/dev/null 2>&1; then curl -fsSL "$URL" -o "$DIR/maven.zip"; else wget -q "$URL" -O "$DIR/maven.zip"; fi \
    && unzip -q -o "$DIR/maven.zip" -d "$DIR" && rm -f "$DIR/maven.zip" \
    || { echo "Gagal mengunduh Maven. Pasang Maven manual lalu jalankan: mvn spring-boot:run"; exit 1; }
fi
exec "$MVN" "$@"
