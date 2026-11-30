package org.pixpc.s100

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var desktop: FrameLayout
    private lateinit var pointer: TextView
    private var px=140f; private var py=100f; private var lastX=0f; private var lastY=0f; private var moved=false
    private val apps=listOf("Files","Browser","Recycle Bin","Settings","Calculator","Notepad","Photos","Games","Minesweeper","Solitaire","Snake","PixPlatform","About PixPC")
    private val icons=listOf("📁","🌐","🗑","⚙️","🧮","📝","🖼️","🎮","💣","🃏","🐍","🕹️","💻")
    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); desktop=FrameLayout(this); desktop.setBackgroundColor(0xFF2878C8.toInt()); setContentView(desktop); buildDesktop() }
    private fun buildDesktop(){
        apps.forEachIndexed { i,name ->
            val tile=TextView(this).apply { text="${icons[i]}\n$name"; gravity=Gravity.CENTER; textSize=14f; setTextColor(Color.WHITE); setPadding(8,8,8,8); setOnClickListener{openApp(name)} }
            desktop.addView(tile,FrameLayout.LayoutParams(100,82).apply{leftMargin=12;topMargin=12+i*84})
        }
        val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;setBackgroundColor(0xDDEAF5FF.toInt())}
        bar.addView(Button(this).apply{text="◈";setOnClickListener{showStart()}})
        listOf("📁","🌐","⚙","🧮","📝").forEach { glyph -> bar.addView(Button(this).apply{text=glyph;setOnClickListener{openApp(when(glyph){"📁"->"Files";"🌐"->"Browser";"⚙"->"Settings";"🧮"->"Calculator";else->"Notepad"})}}) }
        desktop.addView(bar,FrameLayout.LayoutParams(-1,60,Gravity.BOTTOM))
        pointer=TextView(this).apply{text="➤";textSize=28f;setTextColor(Color.WHITE)}
        desktop.addView(pointer,FrameLayout.LayoutParams(40,44)); updatePointer()
        desktop.setOnTouchListener{_,e->when(e.action){
            MotionEvent.ACTION_DOWN->{lastX=e.x;lastY=e.y;moved=false;true}
            MotionEvent.ACTION_MOVE->{val dx=e.x-lastX;val dy=e.y-lastY;if(kotlin.math.abs(dx)+kotlin.math.abs(dy)>2)moved=true;px=(px+dx).coerceIn(0f,(desktop.width-36).toFloat());py=(py+dy).coerceIn(0f,(desktop.height-48).toFloat());lastX=e.x;lastY=e.y;updatePointer();true}
            MotionEvent.ACTION_UP->{if(!moved)clickAt();true};else->true}}
    }
    private fun updatePointer(){pointer.x=px;pointer.y=py}
    private fun clickAt(){if(py>desktop.height-70)return;val i=((py-12)/84).toInt();if(i in apps.indices)openApp(apps[i])}
    private fun showStart(){
        val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(18,18,18,18);setBackgroundColor(0xFFF0F5FA.toInt())}
        panel.addView(TextView(this).apply{text="PixPC S100";textSize=22f;setPadding(0,0,0,12)})
        val search=EditText(this).apply{hint="Search apps"}
        panel.addView(search)
        apps.forEachIndexed { i,name -> panel.addView(Button(this).apply{text="${icons[i]}  $name";setOnClickListener{openApp(name)}}) }
        val pop=PopupWindow(panel,Math.min(600,desktop.width-32),Math.min(900,desktop.height-100),true);pop.showAtLocation(desktop,Gravity.CENTER,0,0)
    }
    private fun openApp(name:String){
        val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(18,16,18,18);setBackgroundColor(0xFFF4F7FB.toInt())}
        panel.addView(TextView(this).apply{text=name;textSize=22f;setTextColor(0xFF18344F.toInt());setPadding(0,0,0,12)})
        when(name){
            "Files"->{panel.addView(TextView(this).apply{text="Home   >   This PC";textSize=16f});listOf("📂 Documents","📂 Pictures","📂 Downloads","💾 Internal storage").forEach{panel.addView(Button(this@MainActivity).apply{text=it})}}
            "Browser"->{panel.addView(EditText(this).apply{hint="Search or enter address"});panel.addView(TextView(this).apply{text="Pix Browser\n\nBrowser engine is not connected yet.";textSize=17f;setPadding(8,24,8,24)})}
            "Settings"->{listOf("Display","Personalization","Sound","Mouse & touch","System information").forEach{panel.addView(Button(this@MainActivity).apply{text=it;setOnClickListener{Toast.makeText(this@MainActivity,"$it settings",Toast.LENGTH_SHORT).show()}})}}
            "Calculator"->{val display=TextView(this).apply{text="0";textSize=30f;gravity=Gravity.RIGHT;setPadding(10,18,10,18)};panel.addView(display);var expr="";val grid=GridLayout(this).apply{columnCount=4};listOf("7","8","9","÷","4","5","6","×","1","2","3","−","C","0","=","+").forEach{key->grid.addView(Button(this@MainActivity).apply{text=key;setOnClickListener{if(key=="C"){expr="";display.text="0"}else if(key=="="){display.text="Demo calculator";expr=""}else{expr+=key;display.text=expr}}})};panel.addView(grid)}
            "Notepad"->{panel.addView(EditText(this).apply{hint="Write something…";minLines=8;gravity=Gravity.TOP;setTextSize(17f)})}
            "Photos"->{panel.addView(TextView(this).apply{text="🖼️\n\nPhoto viewer prototype";gravity=Gravity.CENTER;textSize=20f;setPadding(10,40,10,40)})}
            "Recycle Bin"->{panel.addView(TextView(this).apply{text="Recycle Bin is empty.";textSize=17f;setPadding(10,24,10,24)})}
            else->{panel.addView(TextView(this).apply{text="PixPC S100\nNative Android prototype\nVersion 0.1";textSize=18f;setPadding(10,24,10,24)})}
        }
        val popup=PopupWindow(panel,Math.min(760,desktop.width-24),Math.min(1000,desktop.height-80),true)
        panel.addView(Button(this).apply{text="Close";setOnClickListener{popup.dismiss()}})
        popup.showAtLocation(desktop,Gravity.CENTER,0,0)
    }
}