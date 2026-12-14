# Auctor

Auctor is a Linux authentication wrapper that asks the current user to authenticate through PAM, then runs a command through `sudo`. It selects a graphical prompt for X11 or Wayland sessions and uses a terminal prompt otherwise.

## Requirements

- Linux with PAM configured for the current user and `sudo` installed.
- Java runtime 25 or later to run the JAR directly or use the Arch package. Any compatible Java vendor is supported.
- JDK 25 and Gradle 9.9 to build it. The project currently uses the system Gradle installation; it does not include a Gradle wrapper.
- A working X11 or Wayland desktop session for the graphical prompt. Use `--tui` for a terminal-only prompt.

## Build from source

From the project root, run:

```shell
gradle :application:shadowJar
```

The runnable JAR is `application/build/libs/auctor.jar`. For example:

```shell
java -jar application/build/libs/auctor.jar --tui -- /usr/bin/id --user
```

## Usage

```text
auctor [--gui | --tui] [--title TITLE] [--description TEXT] [--retries COUNT] -- COMMAND [ARGUMENT ...]
```

For an installed Arch Linux package, use `auctor` in place of the JAR invocation above; the launcher uses the system's default `java` from `PATH`. `--gui` and `--tui` are mutually exclusive. Without either option, Auctor selects the GUI for `XDG_SESSION_TYPE=x11` or `wayland` and falls back to the TUI if the session type is unset or unsupported. Retry counts must be positive.

The command and its arguments are passed directly to `sudo`; Auctor does not interpret them as shell text. The child command's output and exit status are returned to the selected interface and caller.

## Arch Linux package

Build and install the package from this checkout with `makepkg -si`. `PKGBUILD` builds the application JAR with Gradle; it does not bundle a Java runtime or require a vendor-specific JDK package. The package uses Arch's generic `java-runtime>=25` capability, so any installed vendor that provides a compatible runtime (such as GraalVM or OpenJDK) satisfies it, and `/usr/bin/auctor` invokes the system's default `java`. The installed launcher is `/usr/bin/auctor`, and its Zsh completion is installed as `/usr/share/zsh/site-functions/_auctor`. `PKGBUILD` pins the source archive to a specific upstream commit and verifies its SHA-256 checksum. When preparing a new release, update `projectVersion` in `gradle.properties`, `pkgver`, the pinned source commit, and its checksum together. Micronaut plugin and framework versions are separate dependency versions.

## Development

The project is Kotlin/JVM with Gradle; Clikt provides CLI parsing and Compose Desktop provides the GUI. Run tests with `gradle :library:test :application:test`.

Auctor is distributed under the Mozilla Public License 2.0. See [LICENSE](LICENSE) for details.