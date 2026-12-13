#!/usr/bin/env sh
# Compiles every source file and runs the acceptance tests.
# Usage (from the lab05-stacks-and-queues folder):  chmod +x run-tests.sh && ./run-tests.sh
set -e
mkdir -p out
javac -Xlint:all -d out src/*.java test/*.java
java -ea -cp out LabTestRunner
