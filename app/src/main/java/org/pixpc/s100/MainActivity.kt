package org.pixpc.s100

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.Manifest
import android.os.Build
import android.provider.OpenableColumns
import android.provider.DocumentsContract
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.media.AudioManager
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.Canvas
import android.graphics.Paint
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.*
import android.os.Handler
import android.os.Looper
import android.text.InputType
import java.security.MessageDigest
import android.net.Uri
import kotlin.math.min
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.app.DownloadManager
import android.os.Environment
import java.io.File

class MainActivity : Activity() {
    private lateinit var desktop: FrameLayout
    private val openWindows=mutableMapOf<String,PopupWindow>()
    private val minimizedApps=linkedSetOf<String>()
    private var taskbarButtons:LinearLayout?=null
    private var pendingRestoreName:String?=null
    private var pendingCopyUri:Uri?=null
    private var pendingMove=false
    private val apps=listOf("Files","Internet Explorer","Recycle Bin","Settings","Calculator","Notepad","Photos","Paint","Camera","Music","Video","PDF Viewer","Downloads","EXE Installer","Antivirus","Permissions","Games","Minesweeper","Solitaire","Snake","PixPlatform","PC Systems","About PixPC")
    private val icons=listOf("📁","🌐","🗑","⚙️","🧮","📝","🖼️","🎨","📷","🎵","🎬","📄","⬇️","🧩","🛡️","🔐","🎮","💣","🃏","🐍","🕹️","🖥️","💻")
    private val prefs by lazy { getSharedPreferences("pixpc", MODE_PRIVATE) }
    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE; window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN); window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY; window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE); desktop=FrameLayout(this);desktop.setBackgroundColor(0xFF2878C8.toInt());setContentView(desktop); if(prefs.getBoolean("setup_done",false)) buildDesktop() else showSetup(0) }
    private fun inputField():EditText { val field=EditText(this); field.isCursorVisible=true; field.setOnClickListener{field.requestFocus(); val imm=getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager; imm.showSoftInput(field,InputMethodManager.SHOW_IMPLICIT)}; return field }
    private fun showSetup(step:Int){
        desktop.removeAllViews()
        desktop.setBackgroundColor(0xFF123B70.toInt())
        val outer=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(24,28,24,28)}
        val card=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(22,22,22,22);setBackgroundColor(0xFFF6F8FC.toInt())}
        card.addView(TextView(this).apply{text="PIXPC S100";textSize=13f;setTextColor(0xFF54708D.toInt())})
        card.addView(TextView(this).apply{text="Setup • ${step+1} / 7";textSize=15f;setTextColor(0xFF54708D.toInt());setPadding(0,8,0,14)})
        val title=TextView(this).apply{textSize=25f;setTextColor(0xFF173B5C.toInt());setPadding(0,0,0,12)}
        card.addView(title)
        val body=TextView(this).apply{textSize=16f;setTextColor(0xFF294861.toInt());setPadding(0,4,0,16)}
        card.addView(body)
        val scroll=ScrollView(this);scroll.addView(card);outer.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        desktop.addView(outer,FrameLayout.LayoutParams(-1,-1))
        when(step){
            0->{title.text="سلام!";body.text="به PixPC S100 خوش آمدید.\n\nبرای شروع، سیستم را راه‌اندازی می‌کنیم.";card.addView(Button(this).apply{text="شروع";setOnClickListener{showSetup(1)}})}
            1->{title.text="دانلود و نصب سیستم";body.text="PixPC در حال آماده‌سازی و نصب است…";val progress=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=30;progress=0};card.addView(progress);val counter=TextView(this).apply{text="30 ثانیه";textSize=18f;gravity=Gravity.CENTER};card.addView(counter);val handler=Handler(Looper.getMainLooper());var elapsed=0;val tick=object:Runnable{override fun run(){elapsed++;progress.progress=elapsed;counter.text="${30-elapsed} ثانیه";if(elapsed<30)handler.postDelayed(this,1000)else card.addView(Button(this@MainActivity).apply{text="ادامه";setOnClickListener{showSetup(2)}})}};handler.postDelayed(tick,1000)}
            2->{title.text="شرایط و قوانین";body.text="• PixPC یک نمونه اولیه است و ممکن است همه قابلیت‌ها کار نکنند.\n\n• نصب این برنامه به معنی نصب یا به‌روزرسانی واقعی سیستم‌عامل دستگاه نیست.\n\n• فایل‌ها و برنامه‌هایی که باز می‌کنید باید از منابع قابل اعتماد باشند.\n\n• استفاده از این نمونه به مسئولیت شماست.\n\nبا انتخاب تأیید، موافقت خود را با این شرایط اعلام می‌کنید.";card.addView(Button(this).apply{text="موافقم و ادامه می‌دهم";setOnClickListener{prefs.edit().putBoolean("terms_ok",true).apply();showSetup(3)}});card.addView(Button(this).apply{text="قبول ندارم";setOnClickListener{showSetup(0)}})}
            3->{title.text="زبان خود را انتخاب کنید";body.text="زبان محیط PixPC را انتخاب کنید.";val lang=RadioGroup(this);val fa=RadioButton(this).apply{text="فارسی";id=1};val en=RadioButton(this).apply{text="English";id=2};lang.addView(fa);lang.addView(en);lang.check(1);card.addView(lang);card.addView(Button(this).apply{text="ادامه";setOnClickListener{prefs.edit().putString("language",if(lang.checkedRadioButtonId==2)"en" else "fa").apply();showSetup(4)}})}
            4->{title.text="ساخت حساب";body.text="نام خود را وارد کنید.";val name=inputField().apply{hint="نام";setSingleLine(true)};card.addView(name);card.addView(Button(this).apply{text="ادامه";setOnClickListener{if(name.text.toString().trim().isEmpty()){name.error="نام را وارد کنید"}else{prefs.edit().putString("user_name",name.text.toString().trim()).apply();showSetup(5)}}})}
            5->{title.text="رمز عبور (اختیاری)";body.text="می‌توانید برای حساب خود رمز تعیین کنید یا این مرحله را رد کنید.";val password=EditText(this).apply{hint="رمز عبور اختیاری";inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD};card.addView(password);card.addView(Button(this).apply{text="ذخیره رمز و ادامه";setOnClickListener{savePasswordHash(password.text.toString());finishSetup()}});card.addView(Button(this).apply{text="بدون رمز ادامه بده";setOnClickListener{finishSetup()}})}
            6->{title.text="انجام شد!";body.text="PixPC آماده است.";card.addView(Button(this).apply{text="ورود به دسکتاپ";setOnClickListener{prefs.edit().putBoolean("setup_done",true).apply();buildDesktop()}})}
        }
    }
    private fun savePasswordHash(password:String){if(password.isBlank())return;val digest=MessageDigest.getInstance("SHA-256").digest(password.toByteArray());prefs.edit().putString("password_hash",digest.joinToString(""){"%02x".format(it)}).apply()}
    private fun finishSetup(){showSetup(6)}
    private fun buildDesktop(){
        desktop.removeAllViews()
        desktop.setBackgroundColor(0xFF315E91.toInt())
        prefs.getString("wallpaper_uri",null)?.let{saved->try{val bmp=contentResolver.openInputStream(Uri.parse(saved))?.use{BitmapFactory.decodeStream(it)};if(bmp!=null)desktop.background=BitmapDrawable(resources,bmp)}catch(_:Exception){}}
        val grid=GridLayout(this).apply{columnCount=4;setPadding(8,10,8,90)}
        val order=prefs.getString("app_order","")!!.split("|").filter{it in apps}.let{it+apps.filterNot{a->a in it}}
        order.forEach { name ->
            val idx=apps.indexOf(name)
            val tile=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(4,8,4,8)}
            tile.addView(TextView(this).apply{text=icons[idx];textSize=30f;gravity=Gravity.CENTER})
            tile.addView(TextView(this).apply{text=name;gravity=Gravity.CENTER;textSize=12f;setTextColor(Color.WHITE)})
            tile.setOnClickListener{openApp(name)}
            tile.setOnLongClickListener{val clip=android.content.ClipData.newPlainText("app",name);if(android.os.Build.VERSION.SDK_INT>=24)tile.startDragAndDrop(clip,View.DragShadowBuilder(tile),name,0)else tile.startDrag(clip,View.DragShadowBuilder(tile),name,0);true}
            tile.setOnDragListener{v,e->
                if(e.action==View.DragEvent.ACTION_DROP){val from=e.localState as? String;val to=name;if(from!=null&&from!=to){val children=(0 until grid.childCount).map{grid.getChildAt(it)};val fi=children.indexOfFirst{it.tag==from};val ti=children.indexOfFirst{it.tag==to};if(fi>=0&&ti>=0){val mutable=children.map{it.tag as String}.toMutableList();val temp=mutable[fi];mutable[fi]=mutable[ti];mutable[ti]=temp;prefs.edit().putString("app_order",mutable.joinToString("|")).apply();buildDesktop()}}};true}
            tile.tag=name
            grid.addView(tile,GridLayout.LayoutParams().apply{width=0;height=100;columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f)})
        }
        val scroll=ScrollView(this);scroll.addView(grid);desktop.addView(scroll,FrameLayout.LayoutParams(-1,-1))
        val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;setBackgroundColor(0xE8F0F6FF.toInt());setPadding(5,4,5,4)}
        bar.addView(Button(this).apply{text="⊞";textSize=22f;setOnClickListener{showStart()}})
        listOf("📁","🌐","⚙️","🧮","🎨").forEach { glyph -> bar.addView(TextView(this).apply{text=glyph;textSize=19f;gravity=Gravity.CENTER;setPadding(9,8,9,8);setOnClickListener{openApp(when(glyph){"📁"->"Files";"🌐"->"Internet Explorer";"⚙️"->"Settings";"🧮"->"Calculator";else->"Paint"})}}) }
        val running=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
        taskbarButtons=running
        bar.addView(running)
        refreshTaskbar()
        val spacer=View(this);bar.addView(spacer,LinearLayout.LayoutParams(0,1,1f))
        val tray=TextView(this).apply{text="🔊";textSize=16f;gravity=Gravity.CENTER;setPadding(6,5,6,5);setOnClickListener{showVolumePanel()}}
        bar.addView(tray)
        val clock=TextView(this).apply{gravity=Gravity.CENTER;textSize=12f;setTextColor(0xFF23394D.toInt());setPadding(8,4,8,4)}
        bar.addView(clock)
        val updateClock=object:Runnable{override fun run(){clock.text=java.text.SimpleDateFormat("HH:mm\\n yyyy/MM/dd",java.util.Locale.getDefault()).format(java.util.Date());clock.postDelayed(this,1000)}}
        clock.post(updateClock)
        desktop.addView(bar,FrameLayout.LayoutParams(-1,64,Gravity.BOTTOM))
    }
    private fun showVolumePanel(){
        val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(20,18,20,18);setBackgroundColor(0xFFF0F5FA.toInt())}
        panel.addView(TextView(this).apply{text="Quick settings • Sound";textSize=18f})
        panel.addView(TextView(this).apply{text="Volume (device)";setPadding(0,12,0,4)})
        val audio=getSystemService(AUDIO_SERVICE) as AudioManager
        val maxVolume=audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val slider=SeekBar(this).apply{max=maxVolume;progress=audio.getStreamVolume(AudioManager.STREAM_MUSIC);setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,v:Int,user:Boolean){if(user)audio.setStreamVolume(AudioManager.STREAM_MUSIC,v,0)};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){} })}
        panel.addView(slider)
        panel.addView(TextView(this).apply{text="Adjust media volume";textSize=12f})
        val pop=PopupWindow(panel, min(360,desktop.width-30),220,true);pop.showAtLocation(desktop,Gravity.BOTTOM or Gravity.RIGHT,16,76)
    }
    private fun showStart(){
        val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(18,18,18,18);setBackgroundColor(0xFFF0F5FA.toInt())}
        panel.addView(TextView(this).apply{text="PixPC S100";textSize=22f;setTextColor(0xFF18344F.toInt())})
        val search=EditText(this).apply{hint="Search apps"}
        panel.addView(search)
        val list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
        apps.forEachIndexed { i,n -> list.addView(Button(this).apply{text="${icons[i]}  ${n}";setOnClickListener{openApp(n)}}) }
        val sc=ScrollView(this);sc.addView(list);panel.addView(sc,LinearLayout.LayoutParams(-1,0,1f))
        search.addTextChangedListener(object:android.text.TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){list.removeAllViews();apps.filter{it.contains(s.toString(),true)}.forEach{n->val i=apps.indexOf(n);list.addView(Button(this@MainActivity).apply{text="${icons[i]}  ${n}";setOnClickListener{openApp(n)}})}};override fun afterTextChanged(s:android.text.Editable?){}})
        val pop=PopupWindow(panel,min(580,desktop.width-30),min(850,desktop.height-90),true);pop.showAtLocation(desktop,Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,0,70)
    }
    private fun refreshTaskbar(){
        val host=taskbarButtons ?: return
        host.removeAllViews()
        (openWindows.keys+minimizedApps).distinct().forEach{appName->
            host.addView(TextView(this).apply{
                text=appName
                textSize=11f
                gravity=Gravity.CENTER
                setTextColor(0xFF18344F.toInt())
                setPadding(9,8,9,8)
                setBackgroundColor(if(appName in minimizedApps)0xFFD5E0EC.toInt() else 0xFFEAF1F8.toInt())
                setOnClickListener{
                    val current=openWindows[appName]
                    if(current!=null && current.isShowing){
                        current.dismiss()
                        openWindows.remove(appName)
                        minimizedApps.add(appName)
                        refreshTaskbar()
                    }else openApp(appName)
                }
            })
        }
    }
    private fun openApp(name:String){
        val existing=openWindows[name]
        if(existing!=null && existing.isShowing)return
        minimizedApps.remove(name)
        val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(12,12,12,12);setBackgroundColor(0xFFF4F7FB.toInt())}
        lateinit var popup:PopupWindow
        val titlebar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setBackgroundColor(0xFFDCE8F5.toInt())}
        val titleText=TextView(this).apply{text=name;textSize=18f;setTextColor(0xFF18344F.toInt());setPadding(12,10,8,10)}
        titlebar.addView(titleText,LinearLayout.LayoutParams(0,-2,1f))
        titlebar.addView(Button(this).apply{text="−";contentDescription="Minimize";setOnClickListener{
            popup.dismiss();openWindows.remove(name);minimizedApps.add(name);refreshTaskbar()
        }})
        var maximized=false
        titlebar.addView(Button(this).apply{text="□";contentDescription="Maximize";setOnClickListener{
            maximized=!maximized
            if(maximized)popup.update(0,0,desktop.width,desktop.height-64)
            else popup.update(min(760,desktop.width-20),min(1100,desktop.height-80))
            text=if(maximized)"❐" else "□"
        }})
        titlebar.addView(Button(this).apply{text="×";contentDescription="Close";setOnClickListener{
            popup.dismiss();openWindows.remove(name);minimizedApps.remove(name);refreshTaskbar()
        }})
        panel.addView(titlebar)
        popup=PopupWindow(panel,min(760,desktop.width-20),min(1100,desktop.height-80),true)
        when(name){
            "Files"->{
                val status=TextView(this).apply{text="Select a folder to browse its files.";setPadding(8,8,8,8)}
                val listing=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
                val scroll=ScrollView(this);scroll.addView(listing)
                var activeTree:Uri?=null
                var activeFolder:Uri?=null
                fun showFolder(treeUri:Uri,folderUri:Uri){
                    activeTree=treeUri
                    activeFolder=folderUri
                    listing.removeAllViews()
                    status.text="Folder selected"
                    try{
                        val folderId=DocumentsContract.getDocumentId(folderUri)
                        val children=DocumentsContract.buildChildDocumentsUriUsingTree(treeUri,folderId)
                        contentResolver.query(children,arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE),null,null,DocumentsContract.Document.COLUMN_DISPLAY_NAME)?.use{cur->
                            while(cur.moveToNext()){
                                val id=cur.getString(0);val label=cur.getString(1)?: "Unnamed";val mime=cur.getString(2)?: "*/*"
                                val itemUri=DocumentsContract.buildDocumentUriUsingTree(treeUri,id)
                                listing.addView(Button(this).apply{
                                    text=(if(mime=="vnd.android.document/directory")"📁 " else "📄 ")+label
                                    setOnClickListener{
                                        if(mime=="vnd.android.document/directory")showFolder(treeUri,itemUri)
                                        else try{startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(itemUri,mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))}catch(_:Exception){Toast.makeText(this@MainActivity,"No app can open this file",Toast.LENGTH_SHORT).show()}
                                    }
                                    setOnLongClickListener{
                                        val rename=EditText(this@MainActivity).apply{setText(label)}
                                        android.app.AlertDialog.Builder(this@MainActivity).setTitle("Rename file or folder").setView(rename).setPositiveButton("Rename"){_,_->try{if(Build.VERSION.SDK_INT>=24){DocumentsContract.renameDocument(contentResolver,itemUri,rename.text.toString().trim());showFolder(treeUri,folderUri)}else Toast.makeText(this@MainActivity,"Rename requires Android 7 or newer",Toast.LENGTH_SHORT).show()}catch(ex:Exception){Toast.makeText(this@MainActivity,"Rename failed: "+ex.message,Toast.LENGTH_LONG).show()}}.setNegativeButton("Cancel",null).show()
                                        true
                                    }
                                })
                            }
                        }
                    }catch(ex:Exception){status.text="Could not read folder: "+ex.message}
                }
                panel.addView(status)
                panel.addView(Button(this).apply{text="Choose folder";setOnClickListener{try{startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),813)}catch(_:Exception){status.text="Folder picker unavailable"}}})
                panel.addView(Button(this).apply{text="Create folder";setOnClickListener{try{val tree=activeTree;val folder=activeFolder;if(tree!=null&&folder!=null){val id=DocumentsContract.getDocumentId(folder);val parent=DocumentsContract.buildDocumentUriUsingTree(tree,id);DocumentsContract.createDocument(contentResolver,parent,DocumentsContract.Document.MIME_TYPE_DIR,"New Folder");showFolder(tree,folder)}else status.text="Choose a folder first"}catch(ex:Exception){status.text="Folder creation failed: "+ex.message}}})
                panel.addView(Button(this).apply{text="Create text file";setOnClickListener{try{startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/plain").putExtra(Intent.EXTRA_TITLE,"New note.txt"),814)}catch(_:Exception){status.text="Cannot create file"}}})
                panel.addView(Button(this).apply{text="Open one file";setOnClickListener{launchPicker("*/*")}})
                panel.addView(Button(this).apply{text="Copy file";setOnClickListener{pendingMove=false;launchPicker("*/*",821)}})
                panel.addView(Button(this).apply{text="Move file";setOnClickListener{pendingMove=true;launchPicker("*/*",821)}})
                val saved=prefs.getString("picked_tree","")
                if(!saved.isNullOrEmpty())try{val tree=Uri.parse(saved);val root=DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));showFolder(tree,root)}catch(_:Exception){}
                panel.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
                panel.addView(TextView(this).apply{text="Only shared folders are visible. Android keeps private app folders protected.";textSize=12f})
            }
            "Browser","Internet Explorer"->{
                val address=EditText(this).apply{hint="Website or search";setSingleLine(true);inputType=android.text.InputType.TYPE_TEXT_VARIATION_URI}
                val controls=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
                val desktopMode=CheckBox(this).apply{text="Request desktop site";textSize=13f}
                controls.addView(desktopMode,LinearLayout.LayoutParams(0,-2,1f))
                val go=Button(this).apply{text="Go"}
                controls.addView(go)
                val nav=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER}
                val back=Button(this).apply{text="‹"}
                val reload=Button(this).apply{text="↻"}
                val bookmark=Button(this).apply{text="☆"}
                val history=Button(this).apply{text="History"}
                val newTab=Button(this).apply{text="+"}
                val tabsButton=Button(this).apply{text="Tabs"}
                nav.addView(back);nav.addView(reload);nav.addView(bookmark);nav.addView(history);nav.addView(newTab);nav.addView(tabsButton)
                val progress=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=100;visibility=View.GONE}
                panel.addView(address)
                panel.addView(controls)
                panel.addView(nav)
                panel.addView(progress)
                val browser=WebView(this).apply{
                    settings.javaScriptEnabled=true
                    settings.domStorageEnabled=true
                    settings.loadWithOverviewMode=true
                    settings.useWideViewPort=true
                    webViewClient=object:WebViewClient(){
                        override fun onPageFinished(view:WebView?,url:String?){
                            if(!url.isNullOrEmpty()){
                                address.setText(url)
                                val historySet=prefs.getStringSet("browser_history",emptySet())!!.toMutableSet()
                                historySet.add(url)
                                prefs.edit().putStringSet("browser_history",historySet).apply()
                            }
                        }
                    }
                    webChromeClient=object:WebChromeClient(){
                        override fun onProgressChanged(view:WebView?,newProgress:Int){
                            progress.progress=newProgress
                            progress.visibility=if(newProgress>=100)View.GONE else View.VISIBLE
                        }
                    }
                    setDownloadListener{url,userAgent,contentDisposition,mimeType,contentLength->
                        try{
                            val request=DownloadManager.Request(Uri.parse(url))
                            request.setMimeType(mimeType)
                            request.addRequestHeader("User-Agent",userAgent)
                            CookieManager.getInstance().getCookie(url)?.let{request.addRequestHeader("Cookie",it)}
                            request.setTitle(URLUtil.guessFileName(url,contentDisposition,mimeType))
                            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            request.setDestinationInExternalFilesDir(this@MainActivity,Environment.DIRECTORY_DOWNLOADS,URLUtil.guessFileName(url,contentDisposition,mimeType))
                            (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                            Toast.makeText(this@MainActivity,"Download started",Toast.LENGTH_SHORT).show()
                        }catch(e:Exception){Toast.makeText(this@MainActivity,"Download failed: ${e.message}",Toast.LENGTH_LONG).show()}
                    }
                }
                val browserHost=FrameLayout(this)
                browserHost.addView(browser,FrameLayout.LayoutParams(-1,-1))
                panel.addView(browserHost,LinearLayout.LayoutParams(-1,0,1f))
                val browserTabs=mutableListOf(browser)
                var activeBrowser=browser
                fun loadAddress(){
                    var u=address.text.toString().trim()
                    if(u.isEmpty())u="https://www.google.com"
                    if(!u.contains(".")||u.contains(" "))u="https://www.google.com/search?q="+Uri.encode(u)
                    else if(!u.startsWith("http://")&&!u.startsWith("https://"))u="https://"+u
                    activeBrowser.loadUrl(u)
                }
                val mobileUserAgent=browser.settings.userAgentString
                fun applyDesktopMode(enabled:Boolean){
                    activeBrowser.settings.userAgentString=if(enabled)
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                    else mobileUserAgent
                    activeBrowser.settings.useWideViewPort=true
                    activeBrowser.settings.loadWithOverviewMode=enabled
                    activeBrowser.reload()
                }
                newTab.setOnClickListener{
                    val tab=WebView(this@MainActivity).apply{
                        settings.javaScriptEnabled=true
                        settings.domStorageEnabled=true
                        settings.useWideViewPort=true
                        settings.loadWithOverviewMode=true
                        webViewClient=object:WebViewClient(){override fun onPageFinished(view:WebView?,url:String?){if(!url.isNullOrEmpty()){address.setText(url);val h=prefs.getStringSet("browser_history",emptySet())!!.toMutableSet();h.add(url);prefs.edit().putStringSet("browser_history",h).apply()}}}
                        webChromeClient=object:WebChromeClient(){override fun onProgressChanged(view:WebView?,value:Int){progress.progress=value;progress.visibility=if(value>=100)View.GONE else View.VISIBLE}}
                    }
                    browserTabs.add(tab);activeBrowser=tab;browserHost.removeAllViews();browserHost.addView(tab,FrameLayout.LayoutParams(-1,-1));tab.loadUrl("https://www.google.com")
                }
                tabsButton.setOnClickListener{
                    val names=browserTabs.mapIndexed{i,w->"Tab "+(i+1)+": "+(w.url?: "New tab")}
                    android.app.AlertDialog.Builder(this@MainActivity).setTitle("Open tabs").setItems(names.toTypedArray()){_,which->activeBrowser=browserTabs[which];browserHost.removeAllViews();browserHost.addView(activeBrowser,FrameLayout.LayoutParams(-1,-1));address.setText(activeBrowser.url?: "")}.show()
                }
                desktopMode.setOnCheckedChangeListener{_,checked->applyDesktopMode(checked)}
                go.setOnClickListener{loadAddress()}
                back.setOnClickListener{if(activeBrowser.canGoBack())activeBrowser.goBack()}
                reload.setOnClickListener{activeBrowser.reload()}
                bookmark.setOnClickListener{
                    val url=activeBrowser.url
                    if(!url.isNullOrEmpty()){
                        val saved=prefs.getStringSet("browser_bookmarks",emptySet())!!.toMutableSet()
                        saved.add(url);prefs.edit().putStringSet("browser_bookmarks",saved).apply()
                        Toast.makeText(this@MainActivity,"Bookmark saved",Toast.LENGTH_SHORT).show()
                    }
                }
                history.setOnClickListener{
                    val items=(prefs.getStringSet("browser_bookmarks",emptySet())!!.toList()+prefs.getStringSet("browser_history",emptySet())!!.toList()).distinct()
                    if(items.isEmpty())Toast.makeText(this@MainActivity,"No history or bookmarks yet",Toast.LENGTH_SHORT).show()
                    else android.app.AlertDialog.Builder(this@MainActivity).setTitle("History and bookmarks").setItems(items.toTypedArray()){_,which->activeBrowser.loadUrl(items[which])}.show()
                }
                address.setOnEditorActionListener{_,_,_->loadAddress();true}
                browser.loadUrl("https://www.google.com")
            }
            "Settings"->{
                panel.addView(TextView(this).apply{text="Display, sound and interaction";setPadding(0,8,0,8)})
                panel.addView(Button(this).apply{text="Choose wallpaper image";setOnClickListener{launchPicker("image/*",818)}})
                panel.addView(Button(this).apply{text="Bright blue wallpaper";setOnClickListener{desktop.setBackgroundColor(0xFF2878C8.toInt())}})
                panel.addView(Button(this).apply{text="Dark wallpaper";setOnClickListener{desktop.setBackgroundColor(0xFF20242B.toInt())}})
                panel.addView(Button(this).apply{text="Light wallpaper";setOnClickListener{desktop.setBackgroundColor(0xFFB7D7F2.toInt())}})
                panel.addView(Button(this).apply{text="Reset wallpaper";setOnClickListener{desktop.setBackgroundColor(0xFF315E91.toInt())}})
                panel.addView(TextView(this).apply{text="Interface scale";setPadding(4,12,4,4)})
                val scale=SeekBar(this).apply{max=20;progress=10;setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,v:Int,user:Boolean){val factor=0.9f+v/100f;desktop.scaleX=factor;desktop.scaleY=factor};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})}
                panel.addView(scale)
                panel.addView(TextView(this).apply{text="PixPC S100 • Android desktop prototype";setPadding(8,16,8,8)})
            }
            "Calculator"->{val display=EditText(this).apply{hint="0";textSize=26f;gravity=Gravity.END};panel.addView(display);val g=GridLayout(this).apply{columnCount=4};listOf("7","8","9","÷","4","5","6","×","1","2","3","-","C","0",".","+","=").forEach{key->g.addView(Button(this@MainActivity).apply{text=key;setOnClickListener{if(key=="C")display.setText("")else if(key=="="){try{display.setText(calculate(display.text.toString()))}catch(_:Exception){display.setText("Error")}}else display.append(key)}})};panel.addView(g)}
            "Notepad"->{val edit=EditText(this).apply{hint="Your notes";gravity=Gravity.TOP;minLines=10;setTextSize(17f);setText(prefs.getString("note",""))};panel.addView(edit,LinearLayout.LayoutParams(-1,0,1f));panel.addView(Button(this).apply{text="Save";setOnClickListener{prefs.edit().putString("note",edit.text.toString()).apply();Toast.makeText(this@MainActivity,"Saved",Toast.LENGTH_SHORT).show()}})}
            "EXE Installer"->{panel.addView(TextView(this).apply{text="Choose a Windows .EXE or .MSI installer. PixPC sends the file to Winlator; installation and execution happen there. Winlator must be installed, and not every Windows program is compatible.";setPadding(8,12,8,12)});panel.addView(Button(this).apply{text="Choose Windows installer";setOnClickListener{WindowsRuntimeManager(this@MainActivity).chooseWindowsApp()}})}
            "Music"->{panel.addView(TextView(this).apply{text="Select an audio file. Playback is handed to an installed audio player.";setPadding(8,12,8,12)});panel.addView(Button(this).apply{text="Choose audio";setOnClickListener{launchPicker("audio/*",815)}})}
            "Video"->{panel.addView(TextView(this).apply{text="Select a video to open it in an installed video player.";setPadding(8,12,8,12)});panel.addView(Button(this).apply{text="Choose video";setOnClickListener{launchPicker("video/*",816)}})}
            "PDF Viewer"->{panel.addView(TextView(this).apply{text="Choose a PDF. Android will open it with an installed PDF reader.";setPadding(8,12,8,12)});panel.addView(Button(this).apply{text="Open PDF";setOnClickListener{launchPicker("application/pdf",817)}})}
            "Downloads"->{panel.addView(TextView(this).apply{text="Downloads are managed by Android Download Manager.";setPadding(8,12,8,12)});panel.addView(Button(this).apply{text="Open downloads";setOnClickListener{try{startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))}catch(_:Exception){Toast.makeText(this@MainActivity,"Downloads app unavailable",Toast.LENGTH_SHORT).show()}}})}
            "Camera"->{panel.addView(Button(this).apply{text="Open camera";setOnClickListener{try{startActivity(Intent("android.media.action.IMAGE_CAPTURE"))}catch(e:Exception){Toast.makeText(this@MainActivity,"Camera unavailable",Toast.LENGTH_SHORT).show()}}});panel.addView(TextView(this).apply{text="Uses the device camera app.";setPadding(8,12,8,12)})}
            "Permissions"->{showPermissionManager(panel)}
            "Antivirus"->{panel.addView(TextView(this).apply{text="PixPC Security • basic file checks";textSize=18f;setPadding(8,8,8,12)});panel.addView(Button(this).apply{text="Scan a file";setOnClickListener{launchPicker("*/*",812)}});panel.addView(TextView(this).apply{text="This prototype can review selected file names and types, but is not a malware scanner and cannot certify files safe.";setPadding(8,12,8,12)})}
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
            "Recycle Bin"->{
                val items=prefs.getStringSet("trash_items",emptySet())!!.toMutableSet()
                panel.addView(TextView(this).apply{text="PixPC Recycle Bin";setPadding(8,8,8,8)})
                panel.addView(Button(this).apply{text="Move a file to Recycle Bin";setOnClickListener{launchPicker("*/*",819)}})
                if(items.isEmpty())panel.addView(TextView(this).apply{text="Recycle Bin is empty.";setPadding(8,20,8,20)})
                items.forEach{entry->
                    val parts=entry.split("|",limit=2);val stored=parts[0];val display=if(parts.size>1)parts[1] else stored
                    val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
                    row.addView(TextView(this).apply{text=display;setPadding(6,8,6,8)},LinearLayout.LayoutParams(0,-2,1f))
                    row.addView(Button(this).apply{text="Restore";setOnClickListener{pendingRestoreName=stored;try{startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).setType("*/*").putExtra(Intent.EXTRA_TITLE,display),820)}catch(_:Exception){Toast.makeText(this@MainActivity,"Cannot restore file",Toast.LENGTH_SHORT).show()}}})
                    row.addView(Button(this).apply{text="Delete";setOnClickListener{File(filesDir,"pixpc_trash/$stored").delete();items.remove(entry);prefs.edit().putStringSet("trash_items",items).apply();openWindows["Recycle Bin"]?.dismiss();openWindows.remove("Recycle Bin");openApp("Recycle Bin")}})
                    panel.addView(row)
                }
                panel.addView(TextView(this).apply{text="Files are copied into PixPC's private storage before the original is removed. If Android refuses deletion, the original may remain.";textSize=12f;setPadding(8,12,8,8)})
            }
            "About PixPC"->{panel.addView(TextView(this).apply{text="PixPC S100\nNative Android prototype\nVersion 0.2";textSize=18f;setPadding(10,24,10,24)})}
            else->{panel.addView(TextView(this).apply{text="Prototype";setPadding(10,24,10,24)})}
        }
        var startX=0f;var startY=0f
        titlebar.setOnTouchListener{v,e->when(e.action){
            MotionEvent.ACTION_DOWN->{startX=e.rawX-panel.translationX;startY=e.rawY-panel.translationY;true}
            MotionEvent.ACTION_MOVE->{panel.translationX=e.rawX-startX;panel.translationY=e.rawY-startY;true}
            else->false}}
        popup.setOnDismissListener{
            if(openWindows[name]===popup){openWindows.remove(name);refreshTaskbar()}
        }
        popup.showAtLocation(desktop,Gravity.CENTER,0,0)
        openWindows[name]=popup
        refreshTaskbar()
    }
    private fun showPermissionManager(panel:LinearLayout){
        panel.addView(TextView(this).apply{text="PixPC permissions • Android permission prompts";setPadding(8,8,8,8);textSize=16f})
        val perms=mutableListOf<String>()
        if(Build.VERSION.SDK_INT>=33){perms.add(Manifest.permission.READ_MEDIA_IMAGES);perms.add(Manifest.permission.READ_MEDIA_VIDEO);perms.add(Manifest.permission.READ_MEDIA_AUDIO)}else perms.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        perms.add(Manifest.permission.CAMERA);perms.add(Manifest.permission.ACCESS_COARSE_LOCATION);perms.add(Manifest.permission.ACCESS_FINE_LOCATION);if(Build.VERSION.SDK_INT>=31)perms.add(Manifest.permission.BLUETOOTH_CONNECT)
        panel.addView(Button(this).apply{text="Request photos, videos, music, camera and location";setOnClickListener{val needed=perms.filter{Build.VERSION.SDK_INT>=23&&checkSelfPermission(it)!=PackageManager.PERMISSION_GRANTED};if(needed.isEmpty())Toast.makeText(this@MainActivity,"Permissions already granted",Toast.LENGTH_SHORT).show() else requestPermissions(needed.toTypedArray(),810)}})
        panel.addView(Button(this).apply{text="Wi-Fi quick control";setOnClickListener{try{startActivity(Intent(android.provider.Settings.Panel.ACTION_WIFI))}catch(e:Exception){startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS))}}})
        panel.addView(Button(this).apply{text="Bluetooth: request enable";setOnClickListener{try{startActivity(Intent(android.bluetooth.BluetoothAdapter.ACTION_REQUEST_ENABLE))}catch(e:Exception){startActivity(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS))}}})
        panel.addView(Button(this).apply{text="Internet / network settings";setOnClickListener{startActivity(Intent(android.provider.Settings.ACTION_WIRELESS_SETTINGS))}})
        panel.addView(TextView(this).apply{text="Android restricts direct Wi-Fi and Bluetooth toggles for ordinary apps. PixPC uses the Android Wi-Fi panel and Bluetooth enable prompt.";setPadding(8,12,8,12)})
    }
    private fun inspectFile(uri:Uri){
        var name="Selected file";var size=-1L
        try{contentResolver.query(uri,null,null,null,null)?.use{cur->if(cur.moveToFirst()){val ni=cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);val si=cur.getColumnIndex(OpenableColumns.SIZE);if(ni>=0)name=cur.getString(ni)?:name;if(si>=0&&!cur.isNull(si))size=cur.getLong(si)}}}catch(_:Exception){}
        val lower=name.lowercase();val risk=lower.endsWith(".apk")||lower.endsWith(".exe")||lower.endsWith(".msi")||lower.endsWith(".bat")||lower.endsWith(".js")
        val message="File: $name\nSize: "+if(size>=0)"$size bytes" else "unknown"+"\n\n"+if(risk)"Potentially executable file type. This basic check is not malware detection." else "No simple filename warning. This does not mean the file is safe."
        android.app.AlertDialog.Builder(this).setTitle("PixPC Security scan").setMessage(message).setPositiveButton("OK",null).show()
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
        if(requestCode==812 && resultCode==RESULT_OK){val uri=data?.data ?: return; inspectFile(uri); return}
        if(resultCode==RESULT_OK && data?.data!=null){
            val uri=data.data!!
            when(requestCode){
                1->{try{val mime=contentResolver.getType(uri)?: "*/*";startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))}catch(_:Exception){Toast.makeText(this,"No app can open this file",Toast.LENGTH_SHORT).show()}}
                813->{try{contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)}catch(_:Exception){};prefs.edit().putString("picked_tree",uri.toString()).apply();openWindows["Files"]?.dismiss();openWindows.remove("Files");openApp("Files")}
                814->{try{contentResolver.openOutputStream(uri)?.use{it.write("Created by PixPC S100".toByteArray())};Toast.makeText(this,"File created",Toast.LENGTH_SHORT).show()}catch(ex:Exception){Toast.makeText(this,"Create failed: "+ex.message,Toast.LENGTH_LONG).show()}}
                815->{try{startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"audio/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))}catch(_:Exception){Toast.makeText(this,"No audio player available",Toast.LENGTH_SHORT).show()}}
                816->{try{startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"video/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))}catch(_:Exception){Toast.makeText(this,"No video player available",Toast.LENGTH_SHORT).show()}}
                817->{try{startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))}catch(_:Exception){Toast.makeText(this,"No PDF reader available",Toast.LENGTH_SHORT).show()}}
                824->{try{startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))}catch(ex:Exception){Toast.makeText(this,"Android package installer unavailable: "+ex.message,Toast.LENGTH_LONG).show()}}
                818->{try{contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);val bitmap=contentResolver.openInputStream(uri)?.use{BitmapFactory.decodeStream(it)};if(bitmap!=null){desktop.background=BitmapDrawable(resources,bitmap);prefs.edit().putString("wallpaper_uri",uri.toString()).apply()}}catch(ex:Exception){Toast.makeText(this,"Wallpaper failed: "+ex.message,Toast.LENGTH_LONG).show()}}
                819->{
                    try{
                        val displayName=contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use{if(it.moveToFirst())it.getString(0) else "file"}?:"file"
                        val dir=File(filesDir,"pixpc_trash");dir.mkdirs()
                        val stored=System.currentTimeMillis().toString()+"_"+displayName.replace(Regex("[^A-Za-z0-9._-]"),"_")
                        val target=File(dir,stored)
                        contentResolver.openInputStream(uri)?.use{input->target.outputStream().use{output->input.copyTo(output)}}
                        var originalRemoved=false
                        try{originalRemoved=DocumentsContract.deleteDocument(contentResolver,uri)}catch(_:Exception){}
                        val items=prefs.getStringSet("trash_items",emptySet())!!.toMutableSet();items.add("$stored|$displayName");prefs.edit().putStringSet("trash_items",items).apply()
                        Toast.makeText(this,if(originalRemoved)"Moved to Recycle Bin" else "Copy saved; original could not be removed",Toast.LENGTH_LONG).show()
                    }catch(ex:Exception){Toast.makeText(this,"Recycle Bin failed: "+ex.message,Toast.LENGTH_LONG).show()}
                }
                821->{
                    pendingCopyUri=uri
                    val display=contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use{if(it.moveToFirst())it.getString(0) else "Copied file"}?:"Copied file"
                    val code=if(pendingMove)823 else 822
                    try{startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).setType("*/*").putExtra(Intent.EXTRA_TITLE,display),code)}catch(ex:Exception){pendingCopyUri=null;Toast.makeText(this,"Cannot choose destination: "+ex.message,Toast.LENGTH_LONG).show()}
                }
                822,823->{
                    val source=pendingCopyUri
                    if(source!=null){
                        try{
                            val input=contentResolver.openInputStream(source) ?: throw IllegalStateException("Source is unavailable")
                            val output=contentResolver.openOutputStream(uri) ?: throw IllegalStateException("Destination is unavailable")
                            input.use{src->output.use{dst->src.copyTo(dst)}}
                            if(requestCode==823)try{DocumentsContract.deleteDocument(contentResolver,source)}catch(_:Exception){}
                            Toast.makeText(this,if(requestCode==823)"File moved" else "File copied",Toast.LENGTH_SHORT).show()
                        }catch(ex:Exception){Toast.makeText(this,"Copy or move failed: "+ex.message,Toast.LENGTH_LONG).show()}
                        pendingCopyUri=null
                    }
                }
                820->{
                    val stored=pendingRestoreName
                    if(stored!=null){
                        try{
                            val source=File(filesDir,"pixpc_trash/$stored")
                            val output=contentResolver.openOutputStream(uri) ?: throw IllegalStateException("Destination is unavailable")
                            output.use{out->source.inputStream().use{input->input.copyTo(out)}}
                            source.delete()
                            val items=prefs.getStringSet("trash_items",emptySet())!!.toMutableSet();items.removeAll{it.startsWith("$stored|")};prefs.edit().putStringSet("trash_items",items).apply()
                            Toast.makeText(this,"File restored",Toast.LENGTH_SHORT).show()
                        }catch(ex:Exception){Toast.makeText(this,"Restore failed: "+ex.message,Toast.LENGTH_LONG).show()}
                        pendingRestoreName=null
                    }
                }
            }
        }
        if(requestCode==WindowsRuntimeManager.REQUEST_WINDOWS_APP && resultCode==RESULT_OK){
            val uri=data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_:Exception) {}
            WindowsRuntimeManager(this).handoff(uri)
        }
    }
    private fun launchPicker(type:String,requestCode:Int=1){try{val intent=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);setType(type)};startActivityForResult(intent,requestCode)}catch(e:Exception){Toast.makeText(this,"Picker unavailable",Toast.LENGTH_SHORT).show()}}
    private fun calculate(s:String):String{val t=s.replace("×","*").replace("÷","/");val parts=t.split(Regex("(?<=[+*/-])|(?=[+*/-])")).filter{it.isNotBlank()};if(parts.isEmpty())return "0";var v=parts[0].toDouble();var i=1;while(i+1<parts.size){val op=parts[i];val n=parts[i+1].toDouble();v=when(op){"+"->v+n;"-"->v-n;"*"->v*n;"/"->v/n;else->v};i+=2};return if(v%1==0.0)v.toLong().toString()else v.toString()}
    private class DrawingView(ctx:android.content.Context):View(ctx){val paths=mutableListOf<Pair<FloatArray,Int>>();var color=Color.BLACK;var points=mutableListOf<Float>();private val p=Paint().apply{strokeWidth=8f;strokeCap=Paint.Cap.ROUND;style=Paint.Style.STROKE};override fun onDraw(c:Canvas){c.drawColor(Color.WHITE);paths.forEach{(arr,col)->p.color=col;for(i in 2 until arr.size step 2)c.drawLine(arr[i-2],arr[i-1],arr[i],arr[i+1],p)};p.color=color;for(i in 2 until points.size step 2)c.drawLine(points[i-2],points[i-1],points[i],points[i+1],p)};override fun onTouchEvent(e:MotionEvent):Boolean{when(e.action){MotionEvent.ACTION_DOWN->{points= mutableListOf(e.x,e.y);invalidate();return true};MotionEvent.ACTION_MOVE->{points.add(e.x);points.add(e.y);invalidate()};MotionEvent.ACTION_UP->{paths.add(points.toFloatArray() to color);points= mutableListOf();invalidate()}};return true};fun clear(){paths.clear();points.clear();invalidate()}}
}
