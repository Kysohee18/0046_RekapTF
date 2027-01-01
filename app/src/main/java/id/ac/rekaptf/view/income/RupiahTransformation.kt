package id.ac.rekaptf.view.income

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

internal object RupiahTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.length !in 4..19 || raw.any { it !in '0'..'9' }) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val display = raw.reversed().chunked(3).joinToString(".").reversed()
        return TransformedText(AnnotatedString(display), object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offset + (raw.length - 1) / 3 - ((raw.length - offset) / 3).coerceAtMost((raw.length - 1) / 3)

            override fun transformedToOriginal(offset: Int): Int =
                display.take(offset).count { it != '.' }
        })
    }
}
