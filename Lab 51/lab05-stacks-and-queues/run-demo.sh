#!/usr/bin/env sh
# Compiles and runs the demo, saving the console log to out/console-log.txt.
# Usage (from the lab05-stacks-and-queues folder):  chmod +x run-demo.sh && ./run-demo.sh
set -e
mkdir -p out
javac -Xlint:all -d out src/*.java test/*.java
java -cp out Lab05Demo | tee out/console-log.txt
echo
echo "Console log saved to out/console-log.txt"
