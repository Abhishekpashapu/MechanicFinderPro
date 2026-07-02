#!/bin/bash
# =============================================================================
# MechanicFinderPro - Run Script
# =============================================================================
# Usage:
#   ./scripts/run.sh              # Run with dev profile
#   ./scripts/run.sh prod         # Run with prod profile
#   ./scripts/run.sh docker       # Run with Docker Compose
#   ./scripts/run.sh test         # Run tests
# =============================================================================

set -e

PROFILE="${1:-dev}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_banner() {
    echo -e "${BLUE}"
    echo "╔══════════════════════════════════════════╗"
    echo "║       MechanicFinderPro ${GREEN}v1.0.0${BLUE}          ║"
    echo "║       ${YELLOW}Find trusted mechanics${BLUE}            ║"
    echo "╚══════════════════════════════════════════╝"
    echo -e "${NC}"
}

check_prerequisites() {
    echo -e "${YELLOW}[CHECK] Checking prerequisites...${NC}"

    if ! command -v java &> /dev/null; then
        echo -e "${RED}[ERROR] Java is not installed. Install Java 21+.${NC}"
        exit 1
    fi

    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -lt 21 ]; then
        echo -e "${RED}[ERROR] Java 21+ required. Current version: $(java -version 2>&1 | head -n 1)${NC}"
        exit 1
    fi
    echo -e "${GREEN}[OK] Java version: $(java -version 2>&1 | head -n 1)${NC}"

    if ! command -v mvn &> /dev/null; then
        echo -e "${RED}[ERROR] Maven is not installed.${NC}"
        exit 1
    fi
    echo -e "${GREEN}[OK] Maven version: $(mvn --version 2>&1 | head -n 1)${NC}"

    echo -e "${GREEN}[OK] All prerequisites satisfied.${NC}"
}

build_project() {
    echo -e "${YELLOW}[BUILD] Building project...${NC}"
    cd "$PROJECT_DIR"
    mvn clean install -DskipTests -B
    echo -e "${GREEN}[OK] Build successful.${NC}"
}

run_dev() {
    print_banner
    check_prerequisites
    build_project

    echo -e "${YELLOW}[RUN] Starting application with DEV profile...${NC}"
    echo -e "${YELLOW}[INFO] App: http://localhost:8080${NC}"
    echo -e "${YELLOW}[INFO] Swagger: http://localhost:8080/swagger-ui.html${NC}"

    cd "$PROJECT_DIR"
    mvn spring-boot:run -Dspring-boot.run.profiles=dev
}

run_prod() {
    print_banner
    check_prerequisites
    build_project

    echo -e "${YELLOW}[RUN] Starting application with PROD profile...${NC}"
    cd "$PROJECT_DIR"
    java -jar target/MechanicFinderPro-1.0.0.jar --spring.profiles.active=prod
}

run_docker() {
    print_banner

    if ! command -v docker &> /dev/null; then
        echo -e "${RED}[ERROR] Docker is not installed.${NC}"
        exit 1
    fi
    echo -e "${GREEN}[OK] Docker version: $(docker --version)${NC}"

    if ! command -v docker-compose &> /dev/null; then
        echo -e "${RED}[ERROR] Docker Compose is not installed.${NC}"
        exit 1
    fi
    echo -e "${GREEN}[OK] Docker Compose version: $(docker-compose --version)${NC}"

    echo -e "${YELLOW}[RUN] Starting with Docker Compose...${NC}"
    cd "$PROJECT_DIR"
    docker-compose up --build -d

    echo -e "${GREEN}[OK] Application starting on http://localhost:8080${NC}"
    echo -e "${YELLOW}[INFO] Run 'docker-compose logs -f' to see logs${NC}"
    echo -e "${YELLOW}[INFO] Run 'docker-compose down' to stop${NC}"
}

run_tests() {
    print_banner
    check_prerequisites

    echo -e "${YELLOW}[TEST] Running tests...${NC}"
    cd "$PROJECT_DIR"
    mvn clean test
    echo -e "${GREEN}[OK] Tests completed.${NC}"
}

# Main execution
case "$PROFILE" in
    dev)
        run_dev
        ;;
    prod)
        run_prod
        ;;
    docker)
        run_docker
        ;;
    test)
        run_tests
        ;;
    *)
        echo -e "${RED}[ERROR] Unknown profile: $PROFILE${NC}"
        echo "Usage: ./scripts/run.sh [dev|prod|docker|test]"
        exit 1
        ;;
esac
