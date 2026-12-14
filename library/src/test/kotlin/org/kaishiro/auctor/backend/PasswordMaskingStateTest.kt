package org.kaishiro.auctor.backend

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.jline.terminal.impl.DumbTerminal

class PasswordMaskingStateTest
{
	@Test
	fun masksPasswordByDefaultAndExcludesItFromHistory()
	{
		val masking = PasswordMaskingState()

		assertTrue(masking.enabled)
		assertEquals("******", masking.display("secret"))
		assertEquals("", masking.history("secret"))
	}

	@Test
	fun togglingSwitchesBetweenMaskedAndVisibleInput()
	{
		val masking = PasswordMaskingState()

		masking.toggle()
		assertFalse(masking.enabled)
		assertEquals("secret", masking.display("secret"))

		masking.toggle()
		assertTrue(masking.enabled)
		assertEquals("******", masking.display("secret"))
	}

	@Test
	fun tabKeyTogglesMaskingStatusInTerminalPrompt()
	{
		val output = ByteArrayOutputStream()
		val terminal = DumbTerminal(ByteArrayInputStream("secret\tvisible\tmasked\n".toByteArray()), output)

		try
		{
			assertEquals("secretvisiblemasked", readPassword(terminal, "test-user"))
			assertContains(output.toString(), "Press Tab to toggle password masking (currently enabled).")
			assertContains(output.toString(), "Password masking is now disabled.")
			assertContains(output.toString(), "Password masking is now enabled.")
		}
		finally
		{
			terminal.close()
		}
	}
}