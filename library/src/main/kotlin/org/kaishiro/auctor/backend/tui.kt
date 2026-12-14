package org.kaishiro.auctor.backend

import com.github.ajalt.mordant.rendering.TextColors
import com.github.ajalt.mordant.rendering.TextStyles
import com.github.ajalt.mordant.terminal.Terminal
import com.github.ajalt.mordant.terminal.prompt
import org.kaishiro.auctor.auth.PasswordVerifier
import org.kaishiro.auctor.auth.SudoManager
import org.kaishiro.auctor.auth.currentUsername

internal fun displayTuiPrompt(
	title: String = Default.TITLE,
	process: List<String>,
	description: String? = null,
	retries: Int = Default.RETRIES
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
		val password = terminal.prompt(TextStyles.bold(TextColors.blue("Enter password for [ ${currentUsername()} ]: ${TextColors.green
			("")}")))?.toByteArray()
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
				val result = sudoManager.execute(password, process)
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
