#!/bin/sh
# Builds the game and the tests, then runs all JUnit tests (prints OK or the failures).
set -e
cd "$(dirname "$0")"
./build.sh > /dev/null
CP="out/main:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar"
rm -rf out/test
mkdir -p out/test
javac -encoding UTF-8 -cp "$CP" -d out/test $(find src/test/java -name '*.java')
rm -f jacoco.exec
java -javaagent:lib/jacocoagent.jar=destfile=jacoco.exec -cp "out/test:$CP" org.junit.runner.JUnitCore boomerang.AllTests
# Generate HTML report
rm -rf coverage
mkdir -p coverage
java -jar lib/jacococli.jar report jacoco.exec --classfiles out/main --sourcefiles src/main/java --html coverage
echo "Coverage report: coverage/index.html"
