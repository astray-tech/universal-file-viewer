package com.mahmood.documentopenerapp.presentation.screens.doc

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import org.apache.poi.xwpf.usermodel.XWPFParagraph
import org.apache.poi.xwpf.usermodel.XWPFTable

//fun convertParagraphToAnnotatedString(paragraph: XWPFParagraph): AnnotatedString {
//    return buildAnnotatedString {
//        paragraph.runs.forEach { run ->
//            val spanStyle = SpanStyle(
//                fontWeight = if (run.isBold) FontWeight.Bold else FontWeight.Normal,
//                fontStyle = if (run.isItalic) FontStyle.Italic else FontStyle.Normal,
//                textDecoration = if (run.isStrikeThrough) TextDecoration.LineThrough else null
//            )
//            withStyle(spanStyle) {
//                append(run.text())
//            }
//        }
//    }
//}
//
//fun convertTableToAnnotatedStrings(table: XWPFTable): List<List<AnnotatedString>> {
//    return table.rows.map { row ->
//        row.tableCells.map { cell ->
//            buildAnnotatedString {
//                cell.paragraphs.forEach { paragraph ->
//                    append(convertParagraphToAnnotatedString(paragraph))
//                    append("\n")
//                }
//            }
//        }
//    }
//}
//
//fun findSearchResults(
//    elements: List<DocumentElement>?,
//    query: String
//): List<Int> {
//    if (query.isEmpty() || elements == null) return emptyList()
//
//    return elements.mapIndexedNotNull { index, element ->
//        when (element) {
//            is DocumentElement.Paragraph -> {
//                if (element.content.text.contains(query, ignoreCase = true)) index else null
//            }
//            is DocumentElement.Table -> {
//                val hasMatch = element.rows.any { row ->
//                    row.any { cell ->
//                        cell.text.contains(query, ignoreCase = true)
//                    }
//                }
//                if (hasMatch) index else null
//            }
//            else -> null
//        }
//    }
//}