package org.kaishiro.auctor.cmdline

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CommandEngineTest
{
	@Test
	fun validationRejectsInvalidCommandOptions()
	{
		assertNotNull(validateCommandInputs(gui = true, tui = true, command = listOf("true"), retries = 1))
		assertNotNull(validateCommandInputs(gui = false, tui = false, command = emptyList(), retries = 1))
		assertNotNull(validateCommandInputs(gui = false, tui = false, command = listOf("true"), retries = 0))
	}

	@Test
	fun validationAcceptsACommandWithPositiveRetries()
	{
		assertNull(validateCommandInputs(gui = false, tui = false, command = listOf("true"), retries = 2))
		assertNull(
			validateCommandInputs(
				gui = false,
				tui = false,
				command = listOf("true"),
				retries = 2,
				preservedEnvironmentVariables = listOf("HOME", "MY_VALUE2")
			)
		)
	}

	@Test
	fun validationRejectsInvalidPreservedEnvironmentVariableNames()
	{
		assertNotNull(
			validateCommandInputs(
				gui = false,
				tui = false,
				command = listOf("true"),
				retries = 1,
				preservedEnvironmentVariables = listOf("BAD=NAME")
			)
		)
	}

	@Test
	fun backendSelectionHandlesExplicitChoicesAndUnsetSessionType()
	{
		assertEquals(CommandEngine.Backend.Gui, selectBackend(gui = true, tui = false, sessionType = null))
		assertEquals(CommandEngine.Backend.Tui, selectBackend(gui = false, tui = true, sessionType = "x11"))
		assertEquals(CommandEngine.Backend.Tui, selectBackend(gui = false, tui = false, sessionType = null))
		assertEquals(CommandEngine.Backend.Gui, selectBackend(gui = false, tui = false, sessionType = " Wayland "))
	}
}