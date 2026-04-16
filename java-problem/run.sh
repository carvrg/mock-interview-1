#!/bin/bash
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -d out src/main/java/com/practice/*.java src/test/java/com/practice/*.java
java -cp out com.practice.RateLimiterTest
