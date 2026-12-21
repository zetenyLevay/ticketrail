package dev.zeteny.ticketrail.data.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StatusTest {
    @Test
    fun emptyCheckboxWithoutQueueIsInbox() {
        assertEquals(Status.INBOX, Status.statusFromCheckbox(' ', null))
    }

    @Test
    fun emptyCheckboxWithQueueIsReady() {
        assertEquals(Status.READY, Status.statusFromCheckbox(' ', "home"))
    }

    @Test
    fun otherCheckboxCharsMapToTheirStatus() {
        assertEquals(Status.IN_PROGRESS, Status.statusFromCheckbox('/', "home"))
        assertEquals(Status.BLOCKED, Status.statusFromCheckbox('b', "home"))
        assertEquals(Status.DONE, Status.statusFromCheckbox('x', "home"))
        assertEquals(Status.DROPPED, Status.statusFromCheckbox('-', "home"))
    }

    @Test
    fun uppercaseXIsDone() {
        assertEquals(Status.DONE, Status.statusFromCheckbox('X', "home"))
    }

    @Test
    fun queueOnlyMattersForEmptyCheckbox() {
        assertEquals(Status.IN_PROGRESS, Status.statusFromCheckbox('/', null))
        assertEquals(Status.BLOCKED, Status.statusFromCheckbox('b', null))
        assertEquals(Status.DONE, Status.statusFromCheckbox('x', null))
        assertEquals(Status.DROPPED, Status.statusFromCheckbox('-', null))
    }

    @Test
    fun unknownCheckboxCharIsNotATicket() {
        assertNull(Status.statusFromCheckbox('?', "home"))
        assertNull(Status.statusFromCheckbox('B', "home"))
        assertNull(Status.statusFromCheckbox('>', null))
    }

    @Test
    fun everyStatusWordIsRecognised() {
        assertEquals(Status.INBOX, Status.fromWord("inbox"))
        assertEquals(Status.READY, Status.fromWord("ready"))
        assertEquals(Status.IN_PROGRESS, Status.fromWord("in_progress"))
        assertEquals(Status.BLOCKED, Status.fromWord("blocked"))
        assertEquals(Status.DONE, Status.fromWord("done"))
        assertEquals(Status.DROPPED, Status.fromWord("dropped"))
    }

    @Test
    fun missingOrUnknownWordIsNull() {
        assertNull(Status.fromWord(null))
        assertNull(Status.fromWord(""))
        assertNull(Status.fromWord("foo"))
        assertNull(Status.fromWord("Ready"))
        assertNull(Status.fromWord("IN_PROGRESS"))
    }

    @Test
    fun readyNoteWithQueueIsReady() {
        assertEquals(Status.READY, Status.statusFromNotes("ready", "home"))
    }

    @Test
    fun readyNoteWithoutQueueIsInbox() {
        assertEquals(Status.INBOX, Status.statusFromNotes("ready", null))
    }

    @Test
    fun unknownNoteStatusWithQueueIsReady() {
        assertEquals(Status.READY, Status.statusFromNotes(null, "home"))
        assertEquals(Status.READY, Status.statusFromNotes("", "home"))
        assertEquals(Status.READY, Status.statusFromNotes("foo", "home"))
        assertEquals(Status.READY, Status.statusFromNotes("Ready", "home"))
    }

    @Test
    fun unknownNoteStatusWithoutQueueIsInbox() {
        assertEquals(Status.INBOX, Status.statusFromNotes(null, null))
        assertEquals(Status.INBOX, Status.statusFromNotes("", null))
        assertEquals(Status.INBOX, Status.statusFromNotes("foo", null))
        assertEquals(Status.INBOX, Status.statusFromNotes("Ready", null))
    }

    @Test
    fun onlyReadyNotesBecomeInbox() {
        assertEquals(Status.IN_PROGRESS, Status.statusFromNotes("in_progress", null))
        assertEquals(Status.BLOCKED, Status.statusFromNotes("blocked", null))
        assertEquals(Status.DONE, Status.statusFromNotes("done", null))
        assertEquals(Status.DROPPED, Status.statusFromNotes("dropped", null))
    }

    @Test
    fun inboxNoteWithQueueStaysInbox() {
        assertEquals(Status.INBOX, Status.statusFromNotes("inbox", "home"))
    }
}
