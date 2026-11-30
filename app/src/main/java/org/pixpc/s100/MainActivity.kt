package org.pixpc.s100

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import android.net.Uri
import kotlin.math.min

class MainActivity : Activity() {
    private lateinit var desktop: FrameLayout
    private val apps=listOf("Files","Browser","Recycle Bin","Settings","Calculator","Notepad","Photos","Paint","Games","Minesweeper","Solitaire","Snake","PixPlatform","PC Systems","About PixPC")
    private val icons=listOf("📁","🌐","🗑","⚙️","🧮","📝","🖼️","🎨","🎮","💣","🃏","🐍","🕹️","🖥️","💻")
    private val prefs by lazy { getSharedPreferences("pixpc", MODE_PRIVATE) }
    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); desktop=FrameLayout(this);desktop.setBackgroundColor(0xFF2878C8.toInt());setContentView(desktop);buildDesktop() }
    private fun buildDesktop(){
        val grid=GridLayout(this).apply{columnCount=2}
        apps.forEachIndexed { i,name -> grid.addView(TextView(this).apply{text="${icons[i]}\n$name";gravity=Gravity.CENTER;textSize=14f;setTextColor(Color.WHITE);setPadding(8,12,8,12);setOnClickListener{openApp(name)}},GridLayout.LayoutParams().apply{width=0;height=94;columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f)}) }
        val scroll=ScrollView(this);scroll.addView(grid);desktop.addView(scroll,FrameLayout.LayoutParams(-1,-1))
        val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;setBackgroundColor(0xDDEAF5FF.toInt())}
        bar.addView(Button(this).apply{text="Start";setOnClickListener{showStart()}})
        listOf("📁","🌐","⚙","🧮","🎨").forEach { glyph -> bar.addView(Button(this).apply{text=glyph;setOnClickListener{openApp(when(glyph){"📁"->"Files";"🌐"->"Browser";"⚙"->"Settings";"🧮"->"Calculator";else->"Paint"})}}) }
        desktop.addView(bar,FrameLayout.LayoutParams(-1,60,Gravity.BOTTOM))
    }
    private fun showStart(){
        val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(12,12,12,12);setBackgroundColor(0xFFF0F5FA.toInt())}
        panel.addView(TextView(this).apply{text="PixPC S100";textSize=22f})
        val search=EditText(this).apply{hint="Filter apps"}
        panel.addView(search)
        val list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
        apps.forEachIndexed { i,n -> list.addView(Button(this).apply{text="${icons[i]}  $n";setOnClickListener{openApp(n)}}) }
        val sc=ScrollView(this);sc.addView(list);panel.addView(sc)
        val pop=PopupWindow(panel,min(580,desktop.width-30),min(850,desktop.height-90),true);pop.showAtLocation(desktop,Gravity.CENTER,0,0)
    }
    private fun openApp(name:String){
        val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(12,12,12,12);setBackgroundColor(0xFFF4F7FB.toInt())}
        panel.addView(TextView(this).apply{text=name;textSize=22f;setTextColor(0xFF18344F.toInt())})
        val popup=PopupWindow(panel,min(760,desktop.width-20),min(1100,desktop.height-80),true)
        when(name){
            "Files"->{panel.addView(TextView(this).apply{text="Choose a folder or file from your device:";setPadding(8,10,8,10)});panel.addView(Button(this).apply{text="Open file";setOnClickListener{launchPicker("file/*")}});panel.addView(Button(this).apply{text="Browse folders";setOnClickListener{launchPicker("*/*")}});panel.addView(TextView(this).apply{text="Android protects private folders. Use the system picker to grant access.";textSize=13f})}
            "Browser"->{val address=EditText(this).apply{hint="Website or search";setSingleLine(true)};panel.addView(address);val web=WebView(this);web.settings.javaScriptEnabled=true;web.settings.domStorageEnabled=true;web.webViewClient=WebViewClient();panel.addView(Button(this).apply{text="Go";setOnClickListener{var u=address.text.toString().trim();if(!u.contains(".")||u.contains(" "))u="https://www.google.com/search?q="+Uri.encode(u) else if(!u.startsWith("http"))u="https://"+u;web.loadUrl(u)}});panel.addView(web,LinearLayout.LayoutParams(-1,0,1f));web.loadUrl("https://www.google.com")}
            "Settings"->{panel.addView(TextView(this).apply{text="Display, sound and interaction";setPadding(0,8,0,8)});panel.addView(Button(this).apply{text="Change wallpaper color";setOnClickListener{desktop.setBackgroundColor(0xFF2860A8.toInt())}});panel.addView(Button(this).apply{text="Bright blue wallpaper";setOnClickListener{desktop.setBackgroundColor(0xFF2878C8.toInt())}});panel.addView(Button(this).apply{text="Dark wallpaper";setOnClickListener{desktop.setBackgroundColor(0xFF20242B.toInt())}});panel.addView(Button(this).apply{text="Reset wallpaper";setOnClickListener{desktop.setBackgroundColor(0xFF2878C8.toInt())}});panel.addView(TextView(this).apply{text="PixPC S100 • Android desktop prototype";setPadding(8,16,8,8)})}
            "Calculator"->{val display=EditText(this).apply{hint="0";textSize=26f;gravity=Gravity.END};panel.addView(display);val g=GridLayout(this).apply{columnCount=4};listOf("7","8","9","÷","4","5","6","×","1","2","3","-","C","0",".","+","=").forEach{key->g.addView(Button(this@MainActivity).apply{text=key;setOnClickListener{if(key=="C")display.setText("")else if(key=="="){try{display.setText(calculate(display.text.toString()))}catch(_:Exception){display.setText("Error")}}else display.append(key)}})};panel.addView(g)}
            "Notepad"->{val edit=EditText(this).apply{hint="Your notes";gravity=Gravity.TOP;minLines=10;setTextSize(17f);setText(prefs.getString("note",""))};panel.addView(edit,LinearLayout.LayoutParams(-1,0,1f));panel.addView(Button(this).apply{text="Save";setOnClickListener{prefs.edit().putString("note",edit.text.toString()).apply();Toast.makeText(this@MainActivity,"Saved",Toast.LENGTH_SHORT).show()}})}
            "Photos"->{panel.addView(Button(this).apply{text="Choose a photo";setOnClickListener{launchPicker("image/*")}});panel.addView(TextView(this).apply{text="Open pictures using Android's secure picker.";setPadding(8,20,8,20)})}
            "Paint"->{val paintView=DrawingView(this);panel.addView(paintView,LinearLayout.LayoutParams(-1,0,1f));val tools=LinearLayout(this);listOf(Color.BLACK,Color.RED,Color.BLUE,Color.GREEN,Color.YELLOW).forEach{color->tools.addView(Button(this@MainActivity).apply{text="●";setTextColor(color);setOnClickListener{paintView.color=color}})};panel.addView(tools);panel.addView(Button(this).apply{text="Clear canvas";setOnClickListener{paintView.clear()}})}
            "PC Systems"->{
                panel.addView(TextView(this).apply{text="Windows app compatibility";setPadding(8,10,8,10)})
                panel.addView(Button(this@MainActivity).apply{text="Open .EXE / .MSI";setOnClickListener{WindowsRuntimeManager(this@MainActivity).chooseWindowsApp()}})
                panel.addView(TextView(this).apply{text="PixPC uses Android's Linux kernel as its base. A Wine/Box64 graphics runtime must be supplied and built for this device before Windows apps can run.";setPadding(8,16,8,8);textSize=13f})
            }
            "Games"->{listOf("Minesweeper","Solitaire","Snake","PixPlatform").forEach{game->panel.addView(Button(this@MainActivity).apply{text="🎮 $game";setOnClickListener{openApp(game)}})}}
            "Minesweeper"->{val status=TextView(this).apply{text="Tap squares to reveal. Avoid hidden bombs!";setPadding(5,8,5,8)};panel.addView(status);val grid=GridLayout(this).apply{columnCount=5};val bombs=(1..25).shuffled().take(5).toSet();for(i in 1..25){grid.addView(Button(this@MainActivity).apply{text="□";setOnClickListener{if(i in bombs){text="💣";status.text="Bomb! Start a new board.";grid.isEnabled=false}else{text="•";status.text="Safe tile!"}}})};panel.addView(grid);panel.addView(Button(this).apply{text="New board";setOnClickListener{openApp(name)}})}
            "Solitaire"->{panel.addView(TextView(this).apply{text="Simple card-order challenge: tap cards in sequence.";setPadding(8,10,8,10)});val cards=(1..13).shuffled().take(5);var next=1;cards.forEach{n->panel.addView(Button(this@MainActivity).apply{text="Card $n";setOnClickListener{if(n==next){text="✓";next++}else Toast.makeText(this@MainActivity,"Try the next number",Toast.LENGTH_SHORT).show()}})};panel.addView(Button(this).apply{text="Restart";setOnClickListener{openApp(name)}})}
            "Snake"->{var score=0;panel.addView(TextView(this).apply{text="Snake mini challenge";setPadding(8,8,8,8)});val scoreText=TextView(this).apply{text="Score: 0"};panel.addView(scoreText);val dirs=LinearLayout(this);listOf("↑","←","↓","→").forEach{d->dirs.addView(Button(this@MainActivity).apply{text=d;setOnClickListener{score++;scoreText.text="Score: $score";if(score>=15)scoreText.text="Score: $score • restart!"}})};panel.addView(dirs);panel.addView(Button(this).apply{text="Reset";setOnClickListener{openApp(name)}})}
            "PixPlatform"->{var jumps=0;val status=TextView(this).apply{text="Reach 10 jumps!";setPadding(8,20,8,20)};panel.addView(status);panel.addView(Button(this).apply{text="Jump ⬆";setOnClickListener{jumps++;status.text="Jump $jumps / 10"+if(jumps>=10)" • level complete!"else""}});panel.addView(Button(this).apply{text="Restart";setOnClickListener{openApp(name)}})}
            "Recycle Bin"->{panel.addView(TextView(this).apply{text="Recycle Bin is empty. Files deleted through this prototype aren't collected here.";setPadding(8,24,8,24)})}
            "About PixPC"->{panel.addView(TextView(this).apply{text="PixPC S100\nNative Android prototype\nVersion 0.2";textSize=18f;setPadding(10,24,10,24)})}
            else->{panel.addView(TextView(this).apply{text="Prototype";setPadding(10,24,10,24)})}
        }
        panel.addView(Button(this).apply{text="Close";setOnClickListener{popup.dismiss()}})
        popup.showAtLocation(desktop,Gravity.CENTER,0,0)
    }
    private fun showSystemInfo(system:String){
        val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(20,20,20,20);setBackgroundColor(0xFFF0F5FA.toInt())}
        box.addView(TextView(this).apply{text=if(system=="Linux")"🐧 Linux environment" else "🪟 Windows environment";textSize=22f})
        box.addView(TextView(this).apply{text=if(system=="Linux")"Linux VM support will require a compatible virtual-machine engine and OS image." else "Windows VM support will require a compatible virtual-machine engine and OS image.";setPadding(8,16,8,16)})
        box.addView(TextView(this).apply{text="Status: planned • Not bootable in this build";setTextColor(0xFFB06000.toInt())})
        val w=PopupWindow(box,min(620,desktop.width-30),min(700,desktop.height-100),true);box.addView(Button(this).apply{text="Close";setOnClickListener{w.dismiss()}});w.showAtLocation(desktop,Gravity.CENTER,0,0)
    }
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode==WindowsRuntimeManager.REQUEST_WINDOWS_APP && resultCode==RESULT_OK){
            val uri=data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_:Exception) {}
            val share=Intent(Intent.ACTION_SEND).apply{
                type="application/octet-stream"
                putExtra(Intent.EXTRA_STREAM,uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try { startActivity(Intent.createChooser(share,"Open Windows app with a compatible runtime")) }
            catch(_:Exception){Toast.makeText(this,"No compatible runtime app found",Toast.LENGTH_LONG).show()}
        }
    }
    private fun launchPicker(type:String){try{val intent=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);setType(type)};startActivityForResult(intent,1)}catch(e:Exception){Toast.makeText(this,"Picker unavailable",Toast.LENGTH_SHORT).show()}}
    private fun calculate(s:String):String{val t=s.replace("×","*").replace("÷","/");val parts=t.split(Regex("(?<=[+*/-])|(?=[+*/-])")).filter{it.isNotBlank()};if(parts.isEmpty())return "0";var v=parts[0].toDouble();var i=1;while(i+1<parts.size){val op=parts[i];val n=parts[i+1].toDouble();v=when(op){"+"->v+n;"-"->v-n;"*"->v*n;"/"->v/n;else->v};i+=2};return if(v%1==0.0)v.toLong().toString()else v.toString()}
    private class DrawingView(ctx:android.content.Context):View(ctx){val paths=mutableListOf<Pair<FloatArray,Int>>();var color=Color.BLACK;var points=mutableListOf<Float>();private val p=Paint().apply{strokeWidth=8f;strokeCap=Paint.Cap.ROUND;style=Paint.Style.STROKE};override fun onDraw(c:Canvas){c.drawColor(Color.WHITE);paths.forEach{(arr,col)->p.color=col;for(i in 2 until arr.size step 2)c.drawLine(arr[i-2],arr[i-1],arr[i],arr[i+1],p)};p.color=color;for(i in 2 until points.size step 2)c.drawLine(points[i-2],points[i-1],points[i],points[i+1],p)};override fun onTouchEvent(e:MotionEvent):Boolean{when(e.action){MotionEvent.ACTION_DOWN->{points= mutableListOf(e.x,e.y);invalidate();return true};MotionEvent.ACTION_MOVE->{points.add(e.x);points.add(e.y);invalidate()};MotionEvent.ACTION_UP->{paths.add(points.toFloatArray() to color);points= mutableListOf();invalidate()}};return true};fun clear(){paths.clear();points.clear();invalidate()}}
}
