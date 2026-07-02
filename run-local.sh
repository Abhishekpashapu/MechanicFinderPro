#!/bin/bash
# =============================================================================
# Run MechanicFinderPro LOCALLY with zero setup
# - Uses H2 file-based database (stored in ./data/)
# - NO MySQL, NO Docker required
# - Data persists across restarts
# - Delete ./data/ folder to reset everything
# =============================================================================

set -e

# Detect Java
if [ -n "$JAVA_HOME" ]; then
    JAVA="$JAVA_HOME/bin/java"
elif command -v java &>/dev/null; then
    JAVA="java"
else
    echo "ERROR: Java 21+ is required. Install it from https://adoptium.net/"
    echo "       Or use Docker: docker compose up"
    exit 1
fi

# Check Java version
JAVA_VER=$("$JAVA" -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VER" -lt 21 ] 2>/dev/null; then
    echo "ERROR: Java 21+ required. Found: $("$JAVA" -version 2>&1 | head -1)"
    echo "Download from: https://adoptium.net/"
    exit 1
fi

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"

# Create data directory if it doesn't exist
mkdir -p data

echo "============================================"
echo "  MechanicFinderPro — Local Mode"
echo "============================================"
echo "  Database: H2 file-based → ./data/"
echo "  Console:  http://localhost:8080/h2-console"
echo "  JDBC URL: jdbc:h2:file:./data/mechanicfinder"
echo ""
echo "  Default Credentials:"
echo "    Admin: admin@mechanicfinder.com / admin123"
echo "    User:  user@mechanicfinder.com  / user123"
echo "    OTP:   123456 (for phone login)"
echo ""
echo "  To reset data: rm -rf ./data/"
echo "============================================"
echo ""

# Build if needed
if [ ! -f "target/*.jar" ] || [ "$1" = "--rebuild" ]; then
    echo "[1/2] Building application..."
    ./mvnw clean package -DskipTests -q 2>&1 || mvn clean package -DskipTests -q
else
    echo "[1/2] Using existing build (run with --rebuild to force rebuild)"
fi

# Find the JAR
JAR_FILE=$(ls -t target/*.jar 2>/dev/null | head -1)
if [ -z "$JAR_FILE" ]; then
    echo "[1/2] Building application..."
    ./mvnw clean package -DskipTests -q 2>&1 || mvn clean package -DskipTests -q
    JAR_FILE=$(ls -t target/*.jar | head -1)
fi

echo "[2/2] Starting application..."
echo ""

"$JAVA" -jar "$JAR_FILE" \
    --spring.profiles.active=local
