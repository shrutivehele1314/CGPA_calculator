#!/usr/bin/env bash
# =============================================================
# build_and_zip.sh  —  Build & package CGPA Calculator
# Compatible with Linux / macOS
# Usage: chmod +x build_and_zip.sh && ./build_and_zip.sh
# =============================================================

set -e  # exit on first error

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$PROJECT_DIR/src"
BIN_DIR="$PROJECT_DIR/bin"
LIB_DIR="$PROJECT_DIR/lib"
DIST_DIR="$PROJECT_DIR/dist"
ZIP_NAME="CGPA_Calculator_Project.zip"
MAIN_CLASS="com.cgpa.Main"
JAR_NAME="cgpa-calculator.jar"

echo "=============================================="
echo "  CGPA Calculator — Build & Package Script"
echo "=============================================="

# Check for Java
if ! command -v javac &>/dev/null; then
    echo "ERROR: 'javac' not found. Please install JDK 11+."
    exit 1
fi
JAVA_VER=$(javac -version 2>&1 | awk '{print $2}' | cut -d. -f1)
echo "Using JDK version: $JAVA_VER"

# Locate MySQL Connector JAR
MYSQL_JAR=$(ls "$LIB_DIR"/mysql-connector*.jar 2>/dev/null | head -n1)
if [ -z "$MYSQL_JAR" ]; then
    echo ""
    echo "WARNING: MySQL Connector/J JAR not found in $LIB_DIR"
    echo "  Download it from: https://dev.mysql.com/downloads/connector/j/"
    echo "  and place the JAR in the lib/ folder, then re-run this script."
    echo ""
    CLASSPATH="$SRC_DIR"
else
    echo "Found MySQL JAR: $MYSQL_JAR"
    CLASSPATH="$MYSQL_JAR"
fi

# Prepare output directories
mkdir -p "$BIN_DIR" "$DIST_DIR"

# Compile
echo ""
echo "[1/3] Compiling Java sources..."
find "$SRC_DIR" -name "*.java" > /tmp/cgpa_sources.txt
javac -d "$BIN_DIR" -cp "$CLASSPATH" @/tmp/cgpa_sources.txt
echo "      Compilation successful."

# Create runnable JAR
echo ""
echo "[2/3] Building JAR: $JAR_NAME ..."
MANIFEST_TMP=$(mktemp)
echo "Main-Class: $MAIN_CLASS" > "$MANIFEST_TMP"
echo "Class-Path: ." >> "$MANIFEST_TMP"

# Unpack the MySQL driver into a temp dir so we can include it in the fat-jar
if [ -n "$MYSQL_JAR" ]; then
    TMP_UNPACK=$(mktemp -d)
    (cd "$TMP_UNPACK" && jar xf "$MYSQL_JAR")
    jar cfm "$DIST_DIR/$JAR_NAME" "$MANIFEST_TMP" -C "$BIN_DIR" . -C "$TMP_UNPACK" .
    rm -rf "$TMP_UNPACK"
else
    jar cfm "$DIST_DIR/$JAR_NAME" "$MANIFEST_TMP" -C "$BIN_DIR" .
fi
rm -f "$MANIFEST_TMP"
echo "      JAR created: $DIST_DIR/$JAR_NAME"

# Create ZIP
echo ""
echo "[3/3] Creating ZIP archive: $ZIP_NAME ..."
cd "$PROJECT_DIR"
rm -f "$ZIP_NAME"
zip -r "$ZIP_NAME" \
    src/ \
    sql/ \
    lib/ \
    dist/ \
    bin/ \
    pom.xml \
    build.xml \
    build_and_zip.sh \
    build_and_zip.bat \
    README.md 2>/dev/null || true

echo "      Done: $PROJECT_DIR/$ZIP_NAME"
echo ""
echo "=============================================="
echo "  Build complete!"
echo "  To run the application:"
echo "    java -jar dist/$JAR_NAME"
echo "  Or (without fat-jar):"
echo "    java -cp bin:lib/$( basename "${MYSQL_JAR:-mysql-connector.jar}") $MAIN_CLASS"
echo "=============================================="
