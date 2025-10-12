package com.mahmood.universalFileViewer.presentation.viewer_screens.JsonViewerScreen

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

class JsonItem(
    val key: String? = null,
    val element: Any?,
    val closingTag: Boolean = false,
    var expanded: Boolean = true,
    val ancestry: List<JsonItem>,
    val styles: JsonViewerStyles
) {
    private val depth: Int = ancestry.size
    private val prefixSpace = " ".repeat((if (closingTag) max(0, depth - 1) else depth) * 8)
    val showButton = element is JSONObject || element is JSONArray
    private var leftMatchString: AnnotatedString? = null
    private var rightMatchString: AnnotatedString? = null

    private val textLeftRaw = AnnotatedString(
        when (closingTag) {
            true -> "$prefixSpace$element,"
            else -> "$prefixSpace${if (key?.isNotBlank() == true) "\"$key\": " else ""}"
        }
    )

    val textLeft: AnnotatedString
        get() = leftMatchString ?: textLeftRaw

    private fun isUrl(string: String): Boolean {
        return regexUrl.matcher(string).matches()
    }

    private val textRightExpanded: AnnotatedString = when (element) {
        is JSONObject -> AnnotatedString("{", styles.UNKNOWN)
        is JSONArray -> AnnotatedString("[", styles.UNKNOWN)
        is String -> AnnotatedString(
            "\"$element\"",
            if (isUrl(element)) styles.URL else styles.STRING
        )
        is Int -> AnnotatedString(element.toString(), styles.INT)
        is Float -> AnnotatedString(element.toString(), styles.FLOAT)
        is Boolean -> AnnotatedString(element.toString(), styles.BOOLEAN)
        null -> AnnotatedString("null", styles.NULL)
        else -> AnnotatedString(element.toString(), styles.UNKNOWN)
    }

    private val textRightCollapsed: AnnotatedString = when (element) {
        is JSONArray -> AnnotatedString.Builder().apply {
            append("[... ")
            append(AnnotatedString(element.length().toString(), styles.STRING))
            append(" ...]")
        }.toAnnotatedString()

        is JSONObject -> AnnotatedString.Builder().apply {
            append("{... ")
            val placeholder: String = try {
                when {
                    element.has("id") -> "id: ${element.getString("id")}"
                    element.has("name") -> "name: ${element.getString("name")}"
                    else -> (element.names()?.length() ?: 0).toString()
                }
            } catch (ex: Exception) {
                (element.names()?.length() ?: 0).toString()
            }
            append(AnnotatedString(placeholder, styles.STRING))
            append(" ...}")
        }.toAnnotatedString()

        else -> textRightExpanded
    }

    val textRight: AnnotatedString
        get() = when (closingTag) {
            true -> AnnotatedString("")
            else -> if (expanded) (rightMatchString ?: textRightExpanded) else textRightCollapsed
        }

    val visible: Boolean
        get() = ancestry.all { it.expanded }

    fun toggleExpanded() {
        expanded = !expanded
    }

    fun query(query: String) {
        if (query.isNotEmpty()) {
            leftMatchString = getMatchString(textLeftRaw, query)
            rightMatchString = getMatchString(textRightExpanded, query)
            if (leftMatchString != null || rightMatchString != null) {
                ancestry.forEach { it.expanded = true }
            }
        } else {
            leftMatchString = null
            rightMatchString = null
        }
    }

    private fun getMatchString(text: AnnotatedString, query: String): AnnotatedString? {
        if (text.contains(query)) {
            val highlights = mutableListOf<AnnotatedString.Range<SpanStyle>>()
            var startIndex = 0
            while (startIndex != -1) {
                startIndex = text.indexOf(query, startIndex)
                if (startIndex != -1) {
                    highlights.add(
                        AnnotatedString.Range(
                            styles.HIGHLIGHT,
                            startIndex,
                            startIndex + query.length
                        )
                    )
                    startIndex += query.length
                }
            }
            return AnnotatedString(
                text.text,
                spanStyles = text.spanStyles.plus(highlights)
            )
        }
        return null
    }
}
