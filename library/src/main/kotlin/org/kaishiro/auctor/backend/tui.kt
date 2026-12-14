package org.kaishiro.auctor.backend

import com.github.ajalt.mordant.rendering.TextColors
import com.github.ajalt.mordant.rendering.TextStyles
import com.github.ajalt.mordant.terminal.Terminal
import org.jline.reader.EndOfFileException
import org.jline.reader.LineReader
import org.jline.reader.LineReaderBuilder
import org.jline.reader.MaskingCallback
import org.jline.reader.Reference
import org.jline.reader.UserInterruptException
import org.jline.reader.Widget
import org.jline.terminal.TerminalBuilder
import org.kaishiro.auctor.auth.PasswordVerifier
import org.kaishiro.auctor.auth.SudoManager
import org.kaishiro.auctor.auth.currentUsername

internal class PasswordMaskingState : MaskingCallback
{
	var enabled = true
		private set

	fun toggle()
	{
		enabled = !enabled
	}

	override fun display(line: String): String =
		if(enabled) "*".repeat(line.codePointCount(0, line.length)) else line

	override fun history(line: String): String = ""
}

private fun readPassword(): String?
{
	val lineTerminal = TerminalBuilder.builder().system(true).build()
	try
	{
		return readPassword(lineTerminal, currentUsername())
	}
	catch(_: EndOfFileException)
	{
		return null
	}
	catch(_: UserInterruptException)
	{
		return null
	}
	finally
	{
		lineTerminal.close()
	}
}

internal fun readPassword(lineTerminal: org.jline.terminal.Terminal, username: String): String?
{
	val masking = PasswordMaskingState()
	val reader = LineReaderBuilder.builder().terminal(lineTerminal).build()
	reader.getWidgets()["toggle-password-masking"] = Widget {
		masking.toggle()
		reader.printAbove("Password masking is now ${if(masking.enabled) "enabled" else "disabled"}.")
		true
	}
	reader.getKeyMaps().getValue(LineReader.MAIN).bind(Reference("toggle-password-masking"), "\t")
	reader.printAbove("Press Tab to toggle password masking (currently enabled).")
	return reader.readLine(
		"Enter password for [ $username ]: ",
		null,
		masking,
		null
	)
}

internal fun displayTuiPrompt(
	title: String = Default.TITLE,
	process: List<String>,
	description: String? = null,
	retries: Int = Default.RETRIES,
	preservedEnvironmentVariables: List<String> = emptyList()
): Int
{
	require(retries > 0)
	val passwordVerifier = PasswordVerifier()
	val sudoManager = SudoManager()
	for(count in 1..retries)
	{
		val terminal = Terminal()
		terminal.println(TextStyles.bold(TextStyles.underline(TextColors.blue(title))))
		terminal.println("The process needs authentication to proceed with root access.")
		terminal.println(TextStyles.bold(TextStyles.italic("Process: ${TextColors.gray(process.joinToString(" "))}")))
		description?.let {
			terminal.println(
				TextStyles.italic(it))
		}
		val password = readPassword()?.toByteArray()
		if(password == null)
			return 1
		try
		{
			val verificationPassword = password.copyOf()
			val verified = try
			{
				passwordVerifier.verifyCurrentUser(verificationPassword)
			}
			finally
			{
				verificationPassword.fill(0)
			}
			if(verified)
			{
				val result = sudoManager.execute(password, process, preservedEnvironmentVariables)
				if(result.output.isNotEmpty())
					print(result.output)
				if(result.exitCode != 0)
					System.err.println("Command exited with status ${result.exitCode}.")
				return result.exitCode
			}
		}
		finally
		{
			password.fill(0)
		}
		terminal.println(TextStyles.bold(TextStyles.italic(TextColors.red("The entered password is invalid!"))))
	}
	return 1
}
