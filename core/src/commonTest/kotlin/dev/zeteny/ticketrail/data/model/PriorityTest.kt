package dev.zeteny.ticketrail.data.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PriorityTest {
    @Test
    fun writtenEmojisMapToTheirPriority() {
        assertEquals(Priority.HIGHEST, Priority.fromEmoji("⏫"))
        assertEquals(Priority.HIGH, Priority.fromEmoji("🔼"))
        assertEquals(Priority.LOW, Priority.fromEmoji("🔽"))
    }

    @Test
    fun readOnlyEmojisMapToTheirPriority() {
        assertEquals(Priority.HIGHEST, Priority.fromEmoji("🔺"))
        assertEquals(Priority.LOW, Priority.fromEmoji("⏬"))
    }

    @Test
    fun readOnlyEmojisAreRewrittenAsWrittenForm() {
        assertEquals("⏫", Priority.fromEmoji("🔺")?.defaultEmoji)
        assertEquals("🔽", Priority.fromEmoji("⏬")?.defaultEmoji)
    }

    @Test
    fun variationSelectorIsIgnored() {
        assertEquals(Priority.HIGHEST, Priority.fromEmoji("⏫️"))
        assertEquals(Priority.HIGH, Priority.fromEmoji("🔼️"))
        assertEquals(Priority.LOW, Priority.fromEmoji("⏬️"))
    }

    @Test
    fun unknownEmojiIsNull() {
        assertNull(Priority.fromEmoji("📅"))
        assertNull(Priority.fromEmoji(""))
        assertNull(Priority.fromEmoji("️"))
    }

    @Test
    fun mediumHasNoEmoji() {
        assertNull(Priority.MEDIUM.defaultEmoji)
        assertEquals(Priority.MEDIUM, Priority.DEFAULT)
    }

    @Test
    fun numbersOneToFourMapToTheirPriority() {
        assertEquals(Priority.HIGHEST, Priority.fromNumber(1))
        assertEquals(Priority.HIGH, Priority.fromNumber(2))
        assertEquals(Priority.MEDIUM, Priority.fromNumber(3))
        assertEquals(Priority.LOW, Priority.fromNumber(4))
    }

    @Test
    fun numbersOutsideOneToFourAreNull() {
        assertNull(Priority.fromNumber(0))
        assertNull(Priority.fromNumber(5))
        assertNull(Priority.fromNumber(-1))
    }
}
