package org.kaishiro.auctor.cmdline

import com.github.ajalt.clikt.completion.completionOption
import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.ProgramResult
import com.github.ajalt.clikt.core.UsageError
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.multiple
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.multiple
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.int
import org.kaishiro.auctor.auth.isValidEnvironmentVariableName
import org.kaishiro.auctor.backend.Default
import org.kaishiro.auctor.backend.displayGuiPrompt
import org.kaishiro.auctor.backend.displayTuiPrompt

internal fun validateCommandInputs(
	gui: Boolean,
	tui: Boolean,
	command: List<String>,
	retries: Int?,
	preservedEnvironmentVariables: List<String> = emptyList()
): String? = when {
	gui && tui -> "--gui and --tui cannot be used together."
	command.isEmpty() -> "A command is required."
	retries != null && retries <= 0 -> "--retries must be a positive integer."
	preservedEnvironmentVariables.any { !isValidEnvironmentVariableName(it) } ->
		"--preserve-env requires valid environment variable names."
	else -> null
}

internal fun selectBackend(
	gui: Boolean,
	tui: Boolean,
	sessionType: String?
): CommandEngine.Backend
{
	if(gui)
		return CommandEngine.Backend.Gui
	if(tui)
		return CommandEngine.Backend.Tui
	return when(sessionType?.trim()?.lowercase())
	{
		"wayland", "x11" -> CommandEngine.Backend.Gui
		else -> CommandEngine.Backend.Tui
	}
}

class CommandEngine: CliktCommand(
	name = "auctor"
)
{
	init {
		completionOption()
	}
	
	val tui by option(
		"--tui",
		help = "Explicitly uses the TUI backend."
	)
		.flag()
	val gui by option(
		"--gui",
		help = "Explicitly uses the GUI backend."
	)
		.flag()
	
	val title by option(
		"--title", "-t",
		help = "Modifies the title of the prompt."
	)
	val description by option(
		"--description", "-d",
		help = "Adds an optional prompt description."
	)
	val retries by option(
		"--retries", "-r",
		help = "Modifies the number of retries allowed before the prompt is closed."
	)
		.int()
	val preservedEnvironmentVariables by option(
		"--preserve-env",
		help = "Preserves a named environment variable through sudo (repeatable)."
	)
		.multiple()

	val command by argument(
		help = "The command to authenticate, with its arguments."
	)
		.multiple()
	
	override fun run()
	{
		validateCommandInputs(gui, tui, command, retries, preservedEnvironmentVariables)?.let {
			throw UsageError(it)
		}
		val result = displayByBackend(
			backend = selectBackend(gui, tui, System.getenv("XDG_SESSION_TYPE")),
			title = title ?: Default.TITLE,
			process = command,
			description = description,
			retries = retries ?: Default.RETRIES,
			preservedEnvironmentVariables = preservedEnvironmentVariables
		)
		throw ProgramResult(result)
	}
	
	fun displayByBackend(
		backend: Backend,
		title: String = Default.TITLE,
		process: List<String>,
		description: String? = null,
		retries: Int = Default.RETRIES,
		preservedEnvironmentVariables: List<String> = emptyList()
	): Int
	{
		if(backend == Backend.Gui)
			return displayGuiPrompt(
				title = title,
				process = process,
				description = description,
				retries = retries,
				preservedEnvironmentVariables = preservedEnvironmentVariables
			)
		return displayTuiPrompt(
			title = title,
			process = process,
			description = description,
			retries = retries,
			preservedEnvironmentVariables = preservedEnvironmentVariables
		)
	}
	
	enum class Backend
	{
		Auto,
		Tui,
		Gui
	}
}
