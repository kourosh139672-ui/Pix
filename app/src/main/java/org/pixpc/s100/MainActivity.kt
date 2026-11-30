package org.pixpc.s100

import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var desktop: FrameLayout
    private lateinit var pointer: TextView
    private var px = 160f
    private var py = 120f
    private var lastX = 0f
    private var lastY = 0f
    private var moved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        desktop = FrameLayout(this).apply {
            setBackgroundColor(0xFF2878C8.toInt())
        }
        setContentView(desktop)
        buildDesktop()
        desktop.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { lastX=e.x; lastY=e.y; moved=false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx=e.x-lastX; val dy=e.y-lastY
                    if (kotlin.math.abs(dx)+kotlin.math.abs(dy)>2) moved=true
                    px=(px+dx).coerceIn(0f,(desktop.width-30).toFloat())
                    py=(py+dy).coerceIn(0f,(desktop.height-40).toFloat())
                    lastX=e.x; lastY=e.y; updatePointer(); true
                }
                MotionEvent.ACTION_UP -> { if (!moved) clickAt(px,py); true }
                else -> true
            }
        }
    }

    private fun buildDesktop() {
        val apps=listOf("📁\nFiles","🌐\nBrowser","🗑\nRecycle Bin","⚙\nSettings")
        apps.forEachIndexed { i,label ->
            val tv=TextView(this).apply {
                text=label; textSize=16f; gravity=Gravity.CENTER; setTextColor(-1)
            }
            val lp=FrameLayout.LayoutParams(100,90).apply { leftMargin=16; topMargin=20+i*96 }
            desktop.addView(tv,lp)
        }
        val bar=LinearLayout(this).apply {
            orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER
            setBackgroundColor(0xDDEAF5FF.toInt())
        }
        val start=Button(this).apply { text="Pix Start"; setOnClickListener { showStart() } }
        bar.addView(start)
        listOf("📁","🌐","⚙","🧮").forEach { icon ->
            bar.addView(Button(this).apply { text=icon; setOnClickListener { openApp(icon) } })
        }
        val lp=FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,64,Gravity.BOTTOM)
        desktop.addView(bar,lp)
        pointer=TextView(this).apply { text="➤"; textSize=26f; setTextColor(-1) }
        desktop.addView(pointer,FrameLayout.LayoutParams(36,40))
        updatePointer()
    }

    private fun updatePointer() {
        pointer.x=px; pointer.y=py
    }

    private fun clickAt(x:Float,y:Float) {
        if (y>desktop.height-80) return
        val index=((y-20)/96).toInt()
        when(index) {
            0 -> openApp("Files")
            1 -> openApp("Browser")
            2 -> openApp("Recycle Bin")
            3 -> openApp("Settings")
        }
    }

    private fun showStart() {
        val panel=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; setPadding(24,24,24,24)
            setBackgroundColor(0xFFF0F5FA.toInt())
        }
        listOf("Files","Browser","Settings","Calculator","About PixPC").forEach { name ->
            panel.addView(Button(this).apply { text=name; setOnClickListener { openApp(name) } })
        }
        val popup=PopupWindow(panel,600,700,true)
        popup.showAtLocation(desktop,Gravity.CENTER,0,0)
    }

    private fun openApp(name:String) {
        val box=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; setPadding(20,18,20,20)
            setBackgroundColor(0xFFF4F7FB.toInt())
        }
        box.addView(TextView(this).apply { text=name; textSize=22f })
        val content=when(name) {
            "Files","📁" -> "File Explorer\nDocuments   Pictures   Downloads"
            "Browser","🌐" -> "Pix Browser\nBrowser engine not yet implemented."
            "Settings","⚙" -> "Settings\nDisplay   Personalization   Sound"
            "Calculator","🧮" -> "Calculator (basic prototype)"
            "Recycle Bin" -> "Recycle Bin is empty."
            else -> "PixPC S100 Android prototype"
        }
        box.addView(TextView(this).apply { text=content; textSize=18f; setPadding(0,20,0,20) })
        box.addView(Button(this).apply { text="Close"; setOnClickListener { (box.parent as? PopupWindow)?.dismiss() } })
        val popup=PopupWindow(box,700,850,true)
        box.getChildAt(box.childCount-1).setOnClickListener { popup.dismiss() }
        popup.showAtLocation(desktop,Gravity.CENTER,0,0)
    }
}
