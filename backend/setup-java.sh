#!/bin/bash

# Hospital Management System - Java Setup Script
# This script configures JAVA_HOME for Java 21

set -e

echo "=========================================="
echo "Java 21 Setup for HMS"
echo "=========================================="
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check current Java version
echo "Current Java version:"
java -version 2>&1 | head -1
echo ""

# Set JAVA_HOME path
JAVA_HOME_PATH="/usr/lib/jvm/java-21-openjdk-amd64"

# Check if Java 21 exists
if [ ! -d "$JAVA_HOME_PATH" ]; then
    echo -e "${RED}❌ Java 21 not found at $JAVA_HOME_PATH${NC}"
    echo ""
    echo "Available Java installations:"
    sudo update-alternatives --config java
    echo ""
    echo "Please install Java 21:"
    echo "  sudo apt update"
    echo "  sudo apt install openjdk-21-jdk"
    exit 1
fi

echo -e "${GREEN}✓${NC} Java 21 found at: $JAVA_HOME_PATH"
echo ""

# Check if JAVA_HOME is already set in ~/.bashrc
if grep -q "JAVA_HOME.*java-21" ~/.bashrc; then
    echo -e "${YELLOW}⚠${NC} JAVA_HOME already configured in ~/.bashrc"
    echo ""
    echo "Current JAVA_HOME: $JAVA_HOME"
else
    echo "Adding JAVA_HOME to ~/.bashrc..."
    
    # Backup .bashrc
    cp ~/.bashrc ~/.bashrc.backup.$(date +%Y%m%d_%H%M%S)
    
    # Add JAVA_HOME configuration
    cat >> ~/.bashrc << 'EOF'

# Java 21 Configuration for HMS
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH
EOF
    
    echo -e "${GREEN}✓${NC} JAVA_HOME added to ~/.bashrc"
fi

echo ""
echo "=========================================="
echo "Setup Complete!"
echo "=========================================="
echo ""
echo "JAVA_HOME Configuration:"
echo "  JAVA_HOME=$JAVA_HOME_PATH"
echo "  PATH=\$JAVA_HOME/bin:\$PATH"
echo ""
echo "Next Steps:"
echo "  1. Reload your shell configuration:"
echo "     source ~/.bashrc"
echo ""
echo "  2. Verify JAVA_HOME:"
echo "     echo \$JAVA_HOME"
echo "     java -version"
echo ""
echo "  3. Test Maven build:"
echo "     cd backend"
echo "     ./mvnw clean compile"
echo ""
