package org.kaishiro.auctor.auth

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SudoManagerTest
{
	@Test
	fun authenticateReturnsSuccessWhenProcessCompletes()
	{
		val sudo = createSudoScript(
			"read -r password\n[ \"\$password\" = \"correct horse\" ]\n"
		)
		val password = "correct horse".toByteArray()

		try
		{
			assertTrue(SudoManager(sudo.toString()).authenticate(password))
			assertContentEquals(ByteArray(password.size), password)
		}
		finally
		{
			Files.deleteIfExists(sudo)
		}
	}

	@Test
	fun authenticateTerminatesTimedOutProcessAndClearsPassword()
	{
		val sudo = createSudoScript("exec sleep 30\n")
		val password = "secret".toByteArray()

		try
		{
			assertFalse(
				SudoManager(sudo.toString(), authenticationTimeoutSeconds = 1)
					.authenticate(password)
			)
			assertContentEquals(ByteArray(password.size), password)
		}
		finally
		{
			Files.deleteIfExists(sudo)
		}
	}

	@Test
	fun executePreservesCommandArgumentsAndReturnsExitCode()
	{
		val sudo = createSudoScript(
			"read -r password\n" +
			"printf 'PASSWORD<%s>\\n' \"\$password\"\n" +
			"printf 'ARG<%s>\\n' \"\$@\"\n" +
			"exit 23\n"
		)
		val marker = Files.createTempDirectory("auctor-argument-test-").resolve("executed")
		val injectionArgument = "\$(touch ${marker.toAbsolutePath()})"
		val password = "secret".toByteArray()

		try
		{
			val result = SudoManager(sudo.toString()).execute(
				password,
				listOf("/bin/printf", "argument with spaces", "quoted 'value'", injectionArgument),
				listOf("AUCTOR_TEST_VALUE", "OTHER_VALUE")
			)

			assertEquals(23, result.exitCode)
			assertContains(result.output, "ARG<--preserve-env=AUCTOR_TEST_VALUE,OTHER_VALUE>")
			assertContains(result.output, "ARG<argument with spaces>")
			assertContains(result.output, "ARG<quoted 'value'>")
			assertContains(result.output, "ARG<$injectionArgument>")
			assertFalse(Files.exists(marker))
			assertContentEquals(ByteArray(password.size), password)
		}
		finally
		{
			Files.deleteIfExists(marker)
			Files.deleteIfExists(marker.parent)
			Files.deleteIfExists(sudo)
		}
	}

	@Test
	fun executeRejectsInvalidEnvironmentVariableNames()
	{
		val password = "secret".toByteArray()

		try
		{
			kotlin.test.assertFailsWith<IllegalArgumentException> {
				SudoManager().execute(password, listOf("/bin/true"), listOf("INVALID=NAME"))
			}
			assertContentEquals(ByteArray(password.size), password)
		}
		finally
		{
			password.fill(0)
		}
	}

	private fun createSudoScript(body: String) = Files.createTempFile("auctor-sudo-test-", ".sh")
		.also { path ->
			Files.writeString(path, "#!/bin/sh\n$body")
			check(path.toFile().setExecutable(true))
		}
}