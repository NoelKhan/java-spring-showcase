#!/bin/bash
set -euo pipefail

# Task Management System - Verification Script
# This script verifies the project setup without requiring Maven or Docker

echo "🧪 Task Management System - Verification Test"
echo "=============================================="
echo ""

# Color codes
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Test counters
PASSED=0
FAILED=0
SKIPPED=0

# Test 1: Java Installation
echo "Test 1: Java Installation"
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1)
    echo -e "${GREEN}✓ PASSED${NC} - $JAVA_VERSION"
    ((PASSED++))
else
    echo -e "${RED}✗ FAILED${NC} - Java not installed"
    ((FAILED++))
fi
echo ""

# Test 2: Project Structure
echo "Test 2: Project Structure"
if [ -f "backend/pom.xml" ]; then
    echo -e "${GREEN}✓ PASSED${NC} - pom.xml exists"
    ((PASSED++))
else
    echo -e "${RED}✗ FAILED${NC} - pom.xml not found"
    ((FAILED++))
fi
echo ""

# Test 3: Application Config
echo "Test 3: Application Configuration"
if [ -f "backend/src/main/resources/application.yml" ]; then
    echo -e "${GREEN}✓ PASSED${NC} - application.yml exists"
    ((PASSED++))
else
    echo -e "${RED}✗ FAILED${NC} - application.yml not found"
    ((FAILED++))
fi
echo ""

# Test 4: Entity Classes
echo "Test 4: Entity Classes"
ENTITY_COUNT=$(find backend/src/main/java/com/taskmanager/entity -name "*.java" 2>/dev/null | wc -l)
if [ "$ENTITY_COUNT" -eq 5 ]; then
    echo -e "${GREEN}✓ PASSED${NC} - All 5 entity classes exist"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠ WARNING${NC} - Found $ENTITY_COUNT entity classes (expected 5)"
    ((FAILED++))
fi
echo ""

# Test 5: Main Application Class
echo "Test 5: Main Application Class"
if [ -f "backend/src/main/java/com/taskmanager/TaskManagementApplication.java" ]; then
    echo -e "${GREEN}✓ PASSED${NC} - Main application class exists"
    ((PASSED++))
else
    echo -e "${RED}✗ FAILED${NC} - Main application class not found"
    ((FAILED++))
fi
echo ""

# Test 6: Docker Configuration
echo "Test 6: Docker Configuration"
if [ -f "docker-compose.yml" ]; then
    echo -e "${GREEN}✓ PASSED${NC} - docker-compose.yml exists"
    ((PASSED++))
else
    echo -e "${RED}✗ FAILED${NC} - docker-compose.yml not found"
    ((FAILED++))
fi
echo ""

# Test 7: Dockerfile
echo "Test 7: Dockerfile"
if [ -f "backend/Dockerfile" ]; then
    echo -e "${GREEN}✓ PASSED${NC} - Dockerfile exists"
    ((PASSED++))
else
    echo -e "${RED}✗ FAILED${NC} - Dockerfile not found"
    ((FAILED++))
fi
echo ""

# Test 8: Environment Template
echo "Test 8: Environment Template"
if [ -f ".env.example" ]; then
    echo -e "${GREEN}✓ PASSED${NC} - .env.example exists"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠ WARNING${NC} - .env.example not found"
    ((SKIPPED++))
fi
echo ""

# Test 9: Maven Check
echo "Test 9: Maven Installation"
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn -version 2>&1 | head -n 1)
    echo -e "${GREEN}✓ PASSED${NC} - $MVN_VERSION"
    ((PASSED++))
else
    echo -e "${YELLOW}⏸ SKIPPED${NC} - Maven not installed (install with: brew install maven)"
    ((SKIPPED++))
fi
echo ""

# Test 10: Docker Check
echo "Test 10: Docker Installation"
if command -v docker &> /dev/null; then
    DOCKER_VERSION=$(docker --version 2>&1)
    echo -e "${GREEN}✓ PASSED${NC} - $DOCKER_VERSION"
    ((PASSED++))
    
    # Check if Docker daemon is running
    if docker ps &> /dev/null; then
        echo -e "${GREEN}✓ BONUS${NC} - Docker daemon is running"
    else
        echo -e "${YELLOW}⚠ WARNING${NC} - Docker installed but daemon not running (Start Docker Desktop)"
    fi
else
    echo -e "${YELLOW}⏸ SKIPPED${NC} - Docker not installed"
    ((SKIPPED++))
fi
echo ""

# Summary
echo "=============================================="
echo "📊 Test Summary"
echo "=============================================="
echo -e "${GREEN}✓ Passed: $PASSED${NC}"
echo -e "${RED}✗ Failed: $FAILED${NC}"
echo -e "${YELLOW}⏸ Skipped: $SKIPPED${NC}"
echo ""

TOTAL=$((PASSED + FAILED + SKIPPED))
echo "Total Tests: $TOTAL"
echo ""

# Recommendations
if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}🎉 All core tests passed!${NC}"
    echo ""
    echo "✅ Project foundation is solid and ready for development!"
    echo ""
    
    if [ $SKIPPED -gt 0 ]; then
        echo "📝 Optional improvements:"
        if ! command -v mvn &> /dev/null; then
            echo "   - Install Maven: brew install maven"
        fi
        if ! docker ps &> /dev/null; then
            echo "   - Start Docker Desktop to run containers"
        fi
    fi
else
    echo -e "${RED}❌ Some tests failed. Please review the output above.${NC}"
fi

echo ""
echo "📚 For more details, see TEST_REPORT.md"
echo ""
