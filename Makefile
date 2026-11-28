SRC_DIR := src
BUILD_DIR := build
MAIN_CLASS := Main
JAVAC := javac
JAVA := java

# Recursive, since the GUI lives in src/gui/ (still the default Java
# package throughout — this is just source-file organization, not a
# package hierarchy, so plain directory nesting is all that's needed).
SOURCES := $(shell find $(SRC_DIR) -name '*.java')

.PHONY: build run run-gui clean install uninstall

build: $(BUILD_DIR)/.compiled

$(BUILD_DIR)/.compiled: $(SOURCES)
	mkdir -p $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)
	touch $(BUILD_DIR)/.compiled

## Usage: make run ARGS='add "Buy milk" -p high'
run: build
	$(JAVA) -cp $(BUILD_DIR) $(MAIN_CLASS) $(ARGS)

## Opens the desktop (Swing) GUI. Needs a display (X11/Wayland).
run-gui: build
	$(JAVA) -cp $(BUILD_DIR) $(MAIN_CLASS) gui

clean:
	rm -rf $(BUILD_DIR)

## Installs a `todo` launcher script to ~/.local/bin (make sure it's on your PATH)
install: build
	mkdir -p $(HOME)/.local/bin
	cp bin/todo $(HOME)/.local/bin/todo
	sed -i "s#__APP_DIR__#$(CURDIR)#" $(HOME)/.local/bin/todo
	chmod +x $(HOME)/.local/bin/todo
	@echo "Installed. Make sure $(HOME)/.local/bin is on your PATH, then run: todo help"

uninstall:
	rm -f $(HOME)/.local/bin/todo
