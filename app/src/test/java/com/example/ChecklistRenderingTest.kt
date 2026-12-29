package com.example

import android.graphics.Paint
import com.example.ui.components.CheckboxSpan
import com.example.ui.components.ChecklistMutedSpan
import com.example.ui.components.ChecklistStrikeSpan
import com.example.utils.RichTextConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ChecklistRenderingTest {

    @Test
    fun checkedMarkerIsSeparateFromCompletedTextAndRoundTrips() {
        val raw = "[x] A completed item that wraps\n[ ] An open item"
        val rendered = RichTextConverter.fromFormattedString(raw)
        val checkedMarkerEnd = RichTextConverter.CHECKBOX_CHECKED.length
        val checked = rendered.getSpans(0, rendered.length, CheckboxSpan::class.java)
        val strike = rendered.getSpans(0, rendered.length, ChecklistStrikeSpan::class.java).single()
        val muted = rendered.getSpans(0, rendered.length, ChecklistMutedSpan::class.java).single()

        assertEquals(2, checked.size)
        assertEquals(0, rendered.getSpanStart(checked.first { rendered.getSpanStart(it) == 0 }))
        assertEquals(checkedMarkerEnd, rendered.getSpanStart(strike))
        assertEquals(checkedMarkerEnd, rendered.getSpanStart(muted))
        assertEquals(raw, RichTextConverter.toFormattedString(rendered))
    }

    @Test
    fun inlineStylesAndFencesSurviveSavingOtherParagraphs() {
        val raw = "## Заголовок\n\n**текст** та *курсив*, ~~слово~~.\n" +
            "> Цитата\n`one`\n```kotlin\n    val i = 2 * 3\n\n```\n"
        val rendered = RichTextConverter.fromFormattedString(raw)
        assertEquals(raw, RichTextConverter.toFormattedString(rendered))
    }

    @Test
    fun checklistMarkerHasFixedReplacementWidth() {
        val rendered = RichTextConverter.fromFormattedString("[ ] First line\n    wrapped line")
        val checkbox = rendered.getSpans(0, rendered.length, CheckboxSpan::class.java).single()
        val start = rendered.getSpanStart(checkbox)
        val end = rendered.getSpanEnd(checkbox)
        assertTrue(checkbox.getSize(Paint(), rendered, start, end, null) >= 24)
    }
}
