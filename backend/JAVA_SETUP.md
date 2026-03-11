# Java Setup Guide for HMS

## Quick Setup (Automated)

```bash
cd backend
./setup-java.sh
source ~/.bashrc
```

## Manual Setup

### Step 1: Check Java Version Required

Your project requires **Java 21** (check `pom.xml`):

```xml
<properties>
    <java.version>21</java.version>
</properties>
```

### Step 2: Find Java Installation

```bash
# List all Java installations
sudo update-alternatives --config java

# Output will show:
# /usr/lib/jvm/java-21-openjdk-amd64/bin/java
```

### Step 3: Set JAVA_HOME

```bash
# Set JAVA_HOME for current session
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH

# Make it permanent - add to ~/.bashrc
echo 'export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc

# Reload configuration
source ~/.bashrc
```

### Step 4: Verify Setup

```bash
# Check JAVA_HOME
echo $JAVA_HOME
# Should output: /usr/lib/jvm/java-21-openjdk-amd64

# Check Java version
java -version
# Should output: openjdk version "21.x.x"

# Check which Java is being used
which java
# Should output: /usr/lib/jvm/java-21-openjdk-amd64/bin/java
```

## Install Java 21 (if not installed)

### Ubuntu/Debian

```bash
# Update package list
sudo apt update

# Install Java 21
sudo apt install openjdk-21-jdk

# Verify installation
java -version
```

### Set as Default (if multiple Java versions)

```bash
# Configure default Java
sudo update-alternatives --config java

# Select Java 21 from the list
# Enter the selection number for Java 21
```

## Troubleshooting

### Issue: JAVA_HOME not set after reboot

**Solution:**
```bash
# Check if JAVA_HOME is in ~/.bashrc
grep JAVA_HOME ~/.bashrc

# If not found, add it:
echo 'export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc

# Reload
source ~/.bashrc
```

### Issue: Wrong Java version being used

**Solution:**
```bash
# Check current Java
java -version

# Check JAVA_HOME
echo $JAVA_HOME

# If they don't match, update JAVA_HOME
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH
```

### Issue: Maven uses different Java version

**Solution:**
```bash
# Maven uses JAVA_HOME, so ensure it's set correctly
echo $JAVA_HOME

# Test Maven with correct Java
./mvnw -version

# Should show Java version 21
```

### Issue: IntelliJ uses wrong Java version

**Solution:**

1. **File → Project Structure** (Ctrl+Alt+Shift+S)
2. **Project Settings → Project**
3. Set **SDK:** to Java 21
4. Set **Language level:** to 21
5. Click **OK**

6. **File → Settings** (Ctrl+Alt+S)
7. **Build, Execution, Deployment → Build Tools → Maven → Runner**
8. Set **JRE:** to Java 21
9. Click **OK**

## Environment Variables Explained

### JAVA_HOME
- Points to the Java installation directory
- Used by Maven, Gradle, and other Java tools
- Example: `/usr/lib/jvm/java-21-openjdk-amd64`

### PATH
- Tells the system where to find executables
- Adding `$JAVA_HOME/bin` ensures the correct Java is used
- Example: `$JAVA_HOME/bin:$PATH`

## Verify Complete Setup

Run this command to verify everything:

```bash
cat << 'EOF'
========================================
Java Environment Check
========================================
EOF

echo "JAVA_HOME: $JAVA_HOME"
echo ""

echo "Java version:"
java -version
echo ""

echo "Java location:"
which java
echo ""

echo "Maven version:"
./mvnw -version
echo ""

echo "========================================
All checks complete!
========================================
EOF
```

Expected output:
```
JAVA_HOME: /usr/lib/jvm/java-21-openjdk-amd64
Java version: openjdk version "21.x.x"
Java location: /usr/lib/jvm/java-21-openjdk-amd64/bin/java
Maven version: Apache Maven 3.x.x (with Java version: 21.x.x)
```

## Quick Commands Reference

```bash
# Check Java version
java -version

# Check JAVA_HOME
echo $JAVA_HOME

# List Java installations
sudo update-alternatives --config java

# Set JAVA_HOME (temporary)
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64

# Reload shell configuration
source ~/.bashrc

# Test Maven build
./mvnw clean compile

# Run application
./mvnw spring-boot:run
```

## For New Terminal Sessions

Every time you open a new terminal, the JAVA_HOME will be automatically set if you added it to `~/.bashrc`.

To verify:
```bash
echo $JAVA_HOME
```

If it's empty, run:
```bash
source ~/.bashrc
```

## Summary

✅ Java 21 is required for this project
✅ JAVA_HOME should point to `/usr/lib/jvm/java-21-openjdk-amd64`
✅ Add JAVA_HOME to `~/.bashrc` to make it permanent
✅ Reload shell with `source ~/.bashrc` after changes
✅ Verify with `echo $JAVA_HOME` and `java -version`
