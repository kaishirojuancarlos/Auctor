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
auctor [--gui | --tui] [--title TITLE] [--description TEXT] [--retries COUNT] [--preserve-env NAME]... -- COMMAND [ARGUMENT ...]
```

For an installed Arch Linux package, use `auctor` in place of the JAR invocation above; the launcher uses the system's default `java` from `PATH`. `--gui` and `--tui` are mutually exclusive. Without either option, Auctor selects the GUI for `XDG_SESSION_TYPE=x11` or `wayland` and falls back to the TUI if the session type is unset or unsupported. Retry counts must be positive.

The command and its arguments are passed directly to `sudo`; Auctor does not interpret them as shell text. Auctor receives exported variables from the launching shell, but `sudo` filters variables by default. To pass selected variables to the privileged command, repeat `--preserve-env NAME`, for example `export PROJECT_ROOT=/workspace; auctor --preserve-env PROJECT_ROOT -- /usr/bin/printenv PROJECT_ROOT`. `sudo` policy may prohibit preserving a requested variable. Avoid forwarding sensitive or security-critical variables unless the command needs them.

Shell aliases are not inherited: aliases are expanded by the interactive shell before it starts Auctor and are not part of a process environment. Use the actual executable and arguments, or deliberately invoke a shell with an explicit command if shell evaluation is required. An external Auctor process cannot execute an elevated command inside the already-running caller shell; the command necessarily runs as a separate process. A shell function can provide a convenience interface, but it cannot change that process relationship. The child command's output and exit status are returned to the selected interface and caller.

In the TUI, password characters are masked with `*` by default. Press Tab to toggle masking off or on; the current state is shown above the prompt, and the password is not added to JLine history.

## Arch Linux package

Build and install the package from this checkout with `makepkg -si`. When run inside a full project checkout, `PKGBUILD` builds that working tree, so local changes such as TUI updates are included. A standalone copy of the `PKGBUILD` instead uses its pinned upstream source archive and checksum. The package does not bundle a Java runtime or require a vendor-specific JDK package: it uses Arch's generic `java-runtime>=25` capability, and `/usr/bin/auctor` invokes the system's default `java`. The installed launcher is `/usr/bin/auctor`, and its Zsh completion is installed as `/usr/share/zsh/site-functions/_auctor`. When preparing a new release, update `projectVersion` in `gradle.properties`, `pkgver`, the pinned source commit, and its checksum together. Micronaut plugin and framework versions are separate dependency versions.

## Development

The project is Kotlin/JVM with Gradle; Clikt provides CLI parsing and Compose Desktop provides the GUI. Run tests with `gradle :library:test :application:test`.

Auctor is distributed under the Mozilla Public License 2.0. See [LICENSE](LICENSE) for details.