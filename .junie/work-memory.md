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