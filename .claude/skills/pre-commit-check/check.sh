#!/usr/bin/env bash
# Clean build with all tests. Non-zero exit on a compile error or a test failure.
cd "$(dirname "$0")/../../.." || exit 1

jdk25="$HOME/.jdks/openjdk-25.0.2"
[ -d "$jdk25" ] && export JAVA_HOME="$jdk25"

if output=$(mvn -B -f java/pom.xml clean verify 2>&1); then
    grep -E 'Tests run:|BUILD' <<<"$output" | tail -n 2
else
    tail -n 30 <<<"$output"
    exit 1
fi
