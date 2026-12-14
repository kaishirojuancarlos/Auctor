# Project work memory

## Tasks

### AUCTOR-2026-12-14-IMPROVEMENTS
- Goal: Implement the prioritized command-safety, process handling, CLI validation, password-lifetime, testing, and release-documentation improvements identified in the project review.
- Status: `completed`
- Owner/session: Current Junie session.
- Last updated: 2026-12-14
- Relevant areas: `library/src/main/kotlin/org/kaishiro/auctor/`, `library/src/test/`, `application/src/test/`, Gradle configuration, `README.md`, and `PKGBUILD`.
- Completion evidence: `gradle :library:test :application:test :application:shadowJar` passed; the runnable JAR's `--help` worked; `git diff --check` and `bash -n PKGBUILD scripts/executor` passed. The pinned source archive checksum and extracted directory were verified.
- Follow-up: When publishing the next release, update `projectVersion`, `pkgver`, `_commit`, and the archive checksum together so the package includes the released source changes.

### AUCTOR-2026-12-14-ARCH-SELF-CONTAINED
- Goal: Package Auctor for Arch Linux with a bundled `jlink` runtime, its runnable JAR, a `/usr/bin` wrapper, and Zsh completions.
- Status: `completed`
- Owner/session: Current Junie session.
- Last updated: 2026-12-14
- Relevant areas: `PKGBUILD`, `scripts/executor`, `completions/_auctor`, and `README.md`.
- Completion evidence: A normal isolated `makepkg --noconfirm --cleanbuild --nodeps` build generated the pacman `.pkg.tar.zst` archive. `pacman -Qip` successfully read its metadata, the archive contained `.PKGINFO`, `.MTREE`, the application JAR, bundled runtime, launcher, and Zsh completion, and the bundled runtime launched the JAR's `--help`. The repository's existing `src/` directory was preserved.
- Follow-up: Update `pkgver`, `_commit`, and the archive checksum when publishing a source revision containing these packaging changes.

### AUCTOR-2026-12-14-PACMAN-ARCHIVE
- Goal: Verify the Arch recipe creates a pacman-installable archive with package metadata and document the correct workflow if needed.
- Status: `completed`
- Owner/session: Current Junie session.
- Last updated: 2026-12-14
- Relevant areas: `PKGBUILD`, `README.md`, and `.junie/work-memory.md`.
- Completion evidence: The real package archive was built and its metadata and payload were verified as above. README now clarifies that `gradle` and `jdk-openjdk` are build-only make dependencies; the installed package does not require Java.

### AUCTOR-2026-12-14-SYSTEM-JAVA
- Goal: Make the Arch package and launcher use the host's default Java instead of requiring a package-specific JDK or bundling a runtime.
- Status: `completed`
- Owner/session: Current Junie session.
- Last updated: 2026-12-14
- Relevant areas: `PKGBUILD`, `scripts/executor`, `application/src/test/kotlin/org/kaishiro/auctor/test.kt`, and `README.md`.
- Completion evidence: Launcher regression test passed using a fake `java` from `PATH`; an isolated `makepkg` build produced a readable 1.1.0-2 package whose metadata requires generic `java-runtime>=25` and whose payload has no bundled runtime. The packaged JAR ran with the installed GraalVM, and `pacman -T` confirmed that provider satisfies both `java-runtime>=25` and Gradle's `java-environment>=21`; generated package artifacts were removed from the repository root.
- Follow-up: The package uses Java 25+ bytecode, so compatible Java versions must be 25 or later; any vendor providing the generic Arch runtime capability is accepted.

### AUCTOR-2026-12-14-ENVIRONMENT-PASSTHROUGH
- Goal: Allow users to selectively preserve chosen caller environment variables through `sudo`, while keeping command execution shell-free and documenting that aliases are shell-local.
- Status: `completed`
- Owner/session: Current Junie session.
- Last updated: 2026-12-14
- Relevant areas: `library/src/main/kotlin/org/kaishiro/auctor/cmdline/CommandEngine.kt`, `library/src/main/kotlin/org/kaishiro/auctor/auth/sudo.kt`, GUI/TUI backends, tests, Zsh completion, and `README.md`.
- Completion evidence: `gradle :library:test :application:test --console=plain` passed; `gradle :application:shadowJar --console=plain` built the runnable JAR and its `--help` showed `--preserve-env`. `git diff --check` and `zsh -n completions/_auctor` passed.
- Notes: Environment forwarding is opt-in by variable name and remains subject to `sudoers`; exported shell variables can be preserved, but shell aliases cannot be inherited by a child process.

### AUCTOR-2026-12-14-TUI-PASSWORD-MASKING
- Goal: Default TUI password entry to `*` masking and allow toggling visibility with Tab while showing the current state.
- Status: `completed`
- Owner/session: Current Junie session.
- Last updated: 2026-12-14
- Relevant areas: `library/src/main/kotlin/org/kaishiro/auctor/backend/tui.kt`, `library/src/test/kotlin/org/kaishiro/auctor/backend/PasswordMaskingStateTest.kt`, and `README.md`.
- Completion evidence: JLine uses a default-on masking callback, Tab toggles visibility and prints the current state, and password history is suppressed. `gradle :library:test --console=plain` passed, including a DumbTerminal test for the actual Tab widget; `git diff --check` passed.
- Related clarification: `README.md` documents that a child process cannot execute inside its parent shell process; shell functions can provide convenience but cannot change that process relationship.

### AUCTOR-2026-12-14-PACKAGE-LOCAL-CHECKOUT
- Goal: Ensure `makepkg` invoked from the project checkout includes the current TUI Tab-masking implementation instead of packaging only the older pinned upstream snapshot.
- Status: `completed`
- Owner/session: Current Junie session.
- Last updated: 2026-12-14
- Relevant areas: `PKGBUILD`, `README.md`, and the current application source tree.
- Completion evidence: Local-checkout mode now builds the working tree and the package release is 1.1.0-3; standalone PKGBUILD copies retain the pinned-archive fallback. An isolated `makepkg --noconfirm --nodeps --cleanbuild` build produced a readable package whose JAR contained the TUI Tab prompt string and successfully ran `--help`; shell syntax, generated source metadata, and `git diff --check` passed.
- Follow-up: Rebuild/install with `makepkg -si` from this project checkout to replace any previously installed 1.1.0-2 package.