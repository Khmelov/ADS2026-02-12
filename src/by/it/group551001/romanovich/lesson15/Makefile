PACKAGE := by.it.group551001.romanovich.lesson15
CLASSES := build/classes
CLASS_DIR := $(CLASSES)/by/it/group551001/romanovich/lesson15
SCANNERS := A B C

ifeq ($(shell uname -s),Darwin)
ifndef JAVA_HOME
JAVA_HOME := $(shell /usr/libexec/java_home -F -v '17+' 2>/dev/null || { \
	brew_jdk=$$(brew --prefix openjdk 2>/dev/null) && \
	test -n "$$brew_jdk" && test -x "$$brew_jdk/bin/javac" && printf '%s' "$$brew_jdk"; })
endif
endif
JAVA ?= $(if $(JAVA_HOME),$(JAVA_HOME)/bin/java,java)
JAVAC ?= $(if $(JAVA_HOME),$(JAVA_HOME)/bin/javac,javac)

PROJECT_DIR ?= $(if $(wildcard src/.),.,build/example)
ifeq ($(PROJECT_DIR),build/example)
EXAMPLE_PREREQUISITE := build/example/.ready
endif

.PHONY: all a b c test

all: $(foreach variant,$(SCANNERS),$(CLASS_DIR)/SourceScanner$(variant).class)

$(CLASS_DIR)/%.class: %.java Makefile
	@mkdir -p "$(CLASSES)"
	"$(JAVAC)" --release 17 -encoding UTF-8 -d "$(CLASSES)" "$<"

build/example/.ready: tests/check.sh
	@sh tests/check.sh example build/example
	@touch "$@"

a: scanner = SourceScannerA
a: $(CLASS_DIR)/SourceScannerA.class
b: scanner = SourceScannerB
b: $(CLASS_DIR)/SourceScannerB.class
c: scanner = SourceScannerC
c: $(CLASS_DIR)/SourceScannerC.class

a b c: $(EXAMPLE_PREREQUISITE)
	@set -eu; \
	if [ ! -d "$(PROJECT_DIR)/src" ]; then \
		printf 'Не найден каталог %s/src\n' "$(PROJECT_DIR)" >&2; \
		exit 1; \
	fi; \
	classpath=$$(cd "$(CLASSES)" && pwd -P); \
	cd "$(PROJECT_DIR)"; \
	exec "$(JAVA)" -cp "$$classpath" "$(PACKAGE).$(scanner)"

test: all
	@sh tests/check.sh test "$(JAVA)" "$(CLASSES)"
