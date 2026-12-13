#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

rm -rf out
mkdir -p out

echo "Compiling src and test..."
javac -Xlint:all -d out src/*.java test/*.java

echo "Running acceptance tests with assertions enabled..."
java -ea -cp out LabTestRunner
