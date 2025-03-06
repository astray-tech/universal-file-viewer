package com.mahmood.documentopenerapp.presentation.screens.doc.lib

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.cherry.lib.doc.DocViewerActivity
import com.cherry.lib.doc.util.Constant
import com.mahmood.documentopenerapp.R

class CustomDocViewerActivity : DocViewerActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TypedValue()
        theme.resolveAttribute(android.R.attr.actionBarSize, tv, true)
        val actionBarHeight = TypedValue.complexToDimensionPixelSize(tv.data, resources.displayMetrics)
        // Add toolbar programmatically
        val toolbar = Toolbar(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                actionBarHeight
            )
            setBackgroundColor(getColor(R.color.white))
        }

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
            title = docUrl?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Document Viewer"
        }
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