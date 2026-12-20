#!/bin/sh
set -eu

make_example() {
    mkdir -p "$1/src/a" "$1/src/b"
    cat > "$1/src/a/Sample.java" <<'JAVA'
package a;
import java.util.List;

// discard
class Sample {
    String value = "ёж//";
}
JAVA
    cat > "$1/src/b/Sample.java" <<'JAVA'
package b;
/* remove */
class Sample {


    String value = "ёж//";
}
JAVA
    printf '%s\n' 'class Tiny {}' > "$1/src/Tiny.java"
    printf '%s\n' '@interface Test {}' '@Test class TestSkip {}' > "$1/src/TestSkip.java"
}

check_output() {
    variant=$1
    name=$2
    cat > "$test_root/expected"
    (cd "$project" && "$java" -cp "$classes" "$package.SourceScanner$variant") > "$test_root/actual"
    diff -u "$test_root/expected" "$test_root/actual"
    printf 'OK  %s\n' "$name"
}

case "$1" in
    example)
        make_example "$2"
        ;;
    test)
        java=$2
        classes=$(cd "$3" && pwd -P)
        package=by.it.group551001.romanovich.lesson15
        test_root=$(mktemp -d "${TMPDIR:-/tmp}/lesson15.XXXXXXXX")
        trap 'rm -rf "$test_root"' EXIT
        trap 'exit 1' HUP INT TERM
        project="$test_root/project"
        make_example "$project"
        printf '\377\n' > "$project/src/BadEncoding.java"

        check_output A 'A · размеры UTF-8, порядок и пропуск тестов' <<'EXPECTED'
13 Tiny.java
56 a/Sample.java
60 b/Sample.java
EXPECTED

        check_output B 'B · комментарии, пустые строки и сортировка при равенстве' <<'EXPECTED'
13 Tiny.java
45 a/Sample.java
45 b/Sample.java
EXPECTED

        check_output C 'C · совпадение после нормализации' <<'EXPECTED'
a/Sample.java
b/Sample.java
b/Sample.java
a/Sample.java
EXPECTED

        project="$test_root/threshold"
        mkdir -p "$project/src"
        printf '%s\n' 'class Boundary { String marker = "AAAAABBBBB"; }' > "$project/src/base.java"
        printf '%s\n' 'class Boundary { String marker = "CCCCCCCCCB"; }' > "$project/src/nine.java"
        printf '%s\n' 'class Boundary { String marker = "BBBBBAAAAA"; }' > "$project/src/ten.java"

        check_output C 'C · 9 правок проходят, 10 отсекаются' <<'EXPECTED'
base.java
nine.java
nine.java
base.java
EXPECTED
        ;;
    *)
        printf '%s\n' 'Ожидалась команда example или test' >&2
        exit 2
        ;;
esac
