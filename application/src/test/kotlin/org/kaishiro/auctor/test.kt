package org.kaishiro.auctor

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class ExecutorScriptTest
{
	@Test
	fun executorUsesSystemJavaAndForwardsEachArgument()
	{
		val projectRoot = generateSequence(Path.of(System.getProperty("user.dir")).toAbsolutePath()) { it.parent }
			.firstOrNull { Files.isRegularFile(it.resolve("scripts/executor")) }
			?: error("Could not locate scripts/executor from the test working directory")
		val packageRoot = Files.createTempDirectory("auctor-package-test-")
		val launcher = packageRoot.resolve("usr/bin/auctor")
		val fakeJavaDirectory = packageRoot.resolve("fake-bin")
		val fakeJava = fakeJavaDirectory.resolve("java")
		Files.createDirectories(launcher.parent)
		Files.createDirectories(fakeJavaDirectory)
		Files.copy(projectRoot.resolve("scripts/executor"), launcher)
		Files.writeString(fakeJava, "#!/bin/sh\nprintf '<%s>\\n' \"\$@\"\n")
		check(launcher.toFile().setExecutable(true))
		check(fakeJava.toFile().setExecutable(true))

		try
		{
			val process = ProcessBuilder(
				"bash",
				launcher.toString(),
				"first",
				"argument with spaces",
				"--literal"
			)
				.apply {
					redirectErrorStream(true)
					environment()["PATH"] = "$fakeJavaDirectory${System.getProperty("path.separator")}${environment()["PATH"].orEmpty()}"
				}
				.start()
			val output = process.inputStream.bufferedReader().use { it.readText() }

			assertEquals(0, process.waitFor())
			assertContains(output, "<--enable-native-access=ALL-UNNAMED>")
			assertContains(output, "<-jar>")
			assertContains(output, "</usr/share/auctor/auctor.jar>")
			assertContains(output, "<first>")
			assertContains(output, "<argument with spaces>")
			assertContains(output, "<--literal>")
		}
		finally
		{
			Files.walk(packageRoot).use { paths ->
				paths.sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
			}
		}
	}
}
