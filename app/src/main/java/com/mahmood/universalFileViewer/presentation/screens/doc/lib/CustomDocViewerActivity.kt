package com.mahmood.universalFileViewer.presentation.screens.doc.lib

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.cherry.lib.doc.DocViewerActivity
import com.cherry.lib.doc.util.Constant
import com.mahmood.universalFileViewer.R
import java.net.URLDecoder

class CustomDocViewerActivity : DocViewerActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TypedValue()
        theme.resolveAttribute(android.R.attr.actionBarSize, tv, true)
        val actionBarHeight = TypedValue.complexToDimensionPixelSize(tv.data, resources.displayMetrics)

        // Create Toolbar
        val toolbar = Toolbar(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                actionBarHeight
            )
            setBackgroundColor(getColor(R.color.white))
        }

        // Custom TextView for the title
        val titleTextView = TextView(this).apply {
            maxWidth = resources.displayMetrics.density.toInt() * 300 // Convert 190dp to pixels
            ellipsize = TextUtils.TruncateAt.END
            maxLines = 1
            textSize = 22f // Adjust the text size as needed
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.START
            setTextColor(Color.BLACK)
            layoutParams = Toolbar.LayoutParams(
                Toolbar.LayoutParams.WRAP_CONTENT,
                Toolbar.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = 16 // Optional: Add margin
            }
        }

        toolbar.addView(titleTextView)

        // Get the root view
        val rootView = window.decorView.findViewById<ViewGroup>(android.R.id.content)
        val contentView = rootView.getChildAt(0)

        // Create a new container
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Remove content view from root and add to our container
        rootView.removeView(contentView)
        container.addView(toolbar)
        container.addView(contentView)
        rootView.addView(container)

        // Setup toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_back) // Custom back icon
            title = "" // Remove default title
        }

        // Get the filename from the URL and decode it
        val encodedFileName = intent.getStringExtra(Constant.INTENT_DATA_KEY)?.substringAfterLast('/')
        val decodedFileName = encodedFileName?.let { URLDecoder.decode(it, "UTF-8") }

        // Set title text
        titleTextView.text = decodedFileName ?: "Document Viewer"
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        fun launchCustomDocViewer(
            activity: AppCompatActivity,
            docSourceType: Int,
            path: String?,
            fileType: Int? = null,
            engine: Int? = null
        ) {
            val intent = Intent(activity, CustomDocViewerActivity::class.java).apply {
                putExtra(Constant.INTENT_SOURCE_KEY, docSourceType)
                putExtra(Constant.INTENT_DATA_KEY, path)
                putExtra(Constant.INTENT_TYPE_KEY, fileType)
                putExtra(Constant.INTENT_ENGINE_KEY, engine)
            }
            activity.startActivity(intent)
        }
    }
}