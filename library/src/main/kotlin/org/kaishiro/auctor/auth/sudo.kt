package org.kaishiro.auctor.auth

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.concurrent.TimeUnit

private val ENVIRONMENT_VARIABLE_NAME = Regex("[A-Za-z_][A-Za-z0-9_]*")

internal fun isValidEnvironmentVariableName(name: String): Boolean =
	ENVIRONMENT_VARIABLE_NAME.matches(name)

data class CommandResult(
	val exitCode: Int,
	val output: String
)

class SudoManager(
	private val sudoExecutable: String = "sudo",
	private val authenticationTimeoutSeconds: Long = 30
)
{
	init
	{
		require(authenticationTimeoutSeconds > 0)
	}

	fun authenticate(
		password: ByteArray
	): Boolean
	{
		var process: Process? = null
		return try
		{
			validatePassword(password)
			process = ProcessBuilder(
				sudoExecutable, "-S", "-p", "", "-v"
			)
				.redirectOutput(ProcessBuilder.Redirect.DISCARD)
				.redirectError(ProcessBuilder.Redirect.DISCARD)
				.start()
			process.outputStream.use {
				it.write(password)
				it.write('\n'.code)
			}
			if(!process.waitFor(authenticationTimeoutSeconds, TimeUnit.SECONDS))
				return false
			process.exitValue() == 0
		}
		finally
		{
			password.fill(0)
			process?.terminateIfAlive()
		}
	}

	fun isAvailable(): Boolean
	{
		val process = ProcessBuilder(
			sudoExecutable, "-n", "-v"
		)
			.redirectOutput(ProcessBuilder.Redirect.DISCARD)
			.redirectError(ProcessBuilder.Redirect.DISCARD)
			.start()

		return try
		{
			process.waitFor(10, TimeUnit.SECONDS) && process.exitValue() == 0
		}
		finally
		{
			process.terminateIfAlive()
		}
	}

	fun execute(
		password: ByteArray,
		command: List<String>,
		preservedEnvironmentVariables: List<String> = emptyList()
	): CommandResult
	{
		var process: Process? = null
		return try
		{
			validatePassword(password)
			require(command.isNotEmpty())
			require(command.none { '\u0000' in it })
			require(preservedEnvironmentVariables.all(::isValidEnvironmentVariableName)) {
				"Environment variable names must contain only letters, digits, or underscores and cannot start with a digit."
			}
			val sudoArguments = buildList {
				add(sudoExecutable)
				addAll(listOf("-S", "-p", ""))
				if(preservedEnvironmentVariables.isNotEmpty())
					add("--preserve-env=${preservedEnvironmentVariables.distinct().joinToString(",")}")
				add("--")
				addAll(command)
			}
			process = ProcessBuilder(sudoArguments)
				.redirectErrorStream(true)
				.start()
			process.outputStream.use {
				it.write(password)
				it.write('\n'.code)
			}
			val output = process.inputStream.readLimitedOutput(MAX_OUTPUT_BYTES)
			CommandResult(
				exitCode = process.waitFor(),
				output = output
			)
		}
		finally
		{
			password.fill(0)
			process?.terminateIfAlive()
		}
	}

	private fun validatePassword(password: ByteArray)
	{
		require(password.none {
			it == 0.toByte() || it == '\n'.code.toByte()
		})
	}

	private fun Process.terminateIfAlive()
	{
		if(!isAlive)
			return
		destroyForcibly()
		try
		{
			waitFor()
		}
		catch(e: InterruptedException)
		{
			Thread.currentThread().interrupt()
		}
	}

	private companion object
	{
		const val MAX_OUTPUT_BYTES = 64 * 1024
	}
}

private fun InputStream.readLimitedOutput(maximumBytes: Int): String
{
	val output = ByteArrayOutputStream()
	val buffer = ByteArray(8192)
	var truncated = false
	use { input ->
		while(true)
		{
			val count = input.read(buffer)
			if(count < 0)
				break
			val remaining = maximumBytes - output.size()
			if(remaining > 0)
				output.write(buffer, 0, minOf(count, remaining))
			if(count > remaining)
				truncated = true
		}
	}
	val result = output.toString(Charsets.UTF_8)
	return if(truncated)
		"$result\n[Command output truncated after $maximumBytes bytes.]"
	else
		result
}
