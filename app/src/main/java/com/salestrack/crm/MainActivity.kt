package com.salestrack.crm

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private lateinit var db: DB
    private lateinit var root: LinearLayout
    private val blue = 0xFF173B67.toInt()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db=DB(this)
        root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(18,18,18,12); setBackgroundColor(0xFFF4F6FA.toInt()) }
        setContentView(root)
        home()
    }
    private fun text(s:String,size:Float=16f,bold:Boolean=false)=TextView(this).apply { text=s; textSize=size; setTextColor(0xFF172033.toInt()); if(bold) setTypeface(null,Typeface.BOLD); setPadding(4,8,4,8) }
    private fun button(s:String, action:()->Unit)=Button(this).apply { text=s; setOnClickListener { action() } }
    private fun field(hint:String)=EditText(this).apply { this.hint=hint; textSize=15f; setSingleLine(true); setPadding(12,10,12,10); backgroundTintList=android.content.res.ColorStateList.valueOf(blue) }
    private fun base(title:String) {
        root.removeAllViews()
        root.addView(text("SALESTRACK CRM",13f,true))
        root.addView(text(title,25f,true))
    }
    private fun home() {
        base("Dashboard")
        val rows=db.all()
        val today=SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Date())
        root.addView(text("Total customers: ${rows.size}",18f,true))
        root.addView(text("Follow-ups due today: ${rows.count { it.followUp==today }}"))
        root.addView(text("Closed deals: ${rows.count { it.status.equals("Won",true) }}"))
        root.addView(button("＋  Add Customer") { addScreen() })
        root.addView(button("Customers & Live Status") { listScreen() })
        root.addView(button("Follow-up Reminders") { followScreen() })
        root.addView(button("Monthly Performance Report") { reportScreen() })
        root.addView(button("Export CSV (opens in Excel)") { exportCsv() })
        root.addView(text("Your data is stored on this phone.",12f))
    }
    private fun addScreen() {
        base("New Customer")
        val name=field("Customer name *"); val phone=field("Phone number"); val product=field("Interested product / vehicle")
        val status=Spinner(this).apply { adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,listOf("New Lead","Contacted","Follow-up","Negotiation","Won","Lost")) }
        val date=field("Follow-up date (YYYY-MM-DD)")
        val notes=EditText(this).apply { hint="Notes"; minLines=2; gravity=Gravity.TOP; textSize=15f }
        listOf(name,phone,product,status,date,notes).forEach { root.addView(it,ViewGroup.LayoutParams(-1,ViewGroup.LayoutParams.WRAP_CONTENT)) }
        root.addView(button("Save Customer") {
            if(name.text.isBlank()) { name.error="Enter customer name"; return@button }
            db.add(name.text.toString(),phone.text.toString(),product.text.toString(),status.selectedItem.toString(),date.text.toString(),notes.text.toString())
            Toast.makeText(this,"Customer saved",Toast.LENGTH_SHORT).show(); home()
        })
        root.addView(button("Back") { home() })
    }
    private fun listScreen(filter:Boolean=false) {
        base(if(filter) "Follow-ups" else "Customers")
        val list=db.all().filter { !filter || it.followUp.isNotBlank() }.sortedBy { it.followUp }
        val scroll=ScrollView(this); val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        list.forEach { c ->
            val card=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(10,8,10,8); setBackgroundColor(-1) }
            card.addView(text(c.name,18f,true)); card.addView(text("${c.phone}  •  ${c.product}"))
            card.addView(text("Status: ${c.status}   |   Follow-up: ${c.followUp}"))
            if(c.notes.isNotBlank()) card.addView(text(c.notes,13f))
            val sp=Spinner(this).apply { adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,listOf("New Lead","Contacted","Follow-up","Negotiation","Won","Lost")); setSelection((0 until adapter.count).firstOrNull { adapter.getItem(it)==c.status }?:0) }
            sp.onItemSelectedListener=object:AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent:AdapterView<*>?) {}
                override fun onItemSelected(parent:AdapterView<*>?,view:android.view.View?,position:Int,id:Long) { db.updateStatus(c.id,sp.selectedItem.toString()) }
            }
            card.addView(sp); card.addView(button("Delete") { db.delete(c.id); listScreen(filter) })
            box.addView(card); box.addView(Space(this).apply { minimumHeight=10 })
        }
        scroll.addView(box); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        root.addView(button("Back to Dashboard") { home() })
    }
    private fun followScreen() { listScreen(true) }
    private fun reportScreen() {
        base("Monthly Report")
        val rows=db.all(); val month=SimpleDateFormat("yyyy-MM",Locale.US).format(Date())
        val current=rows.filter { it.followUp.startsWith(month) }
        root.addView(text("Report month: $month",18f,true))
        root.addView(text("Total customers: ${rows.size}"))
        root.addView(text("Follow-ups this month: ${current.size}"))
        root.addView(text("Won: ${rows.count { it.status=="Won" }}"))
        root.addView(text("Lost: ${rows.count { it.status=="Lost" }}"))
        root.addView(text("Active pipeline: ${rows.count { it.status !in listOf("Won","Lost") }}"))
        root.addView(button("Back") { home() })
    }
    private fun exportCsv() {
        val rows=db.all()
        val csv=buildString {
            append("Name,Phone,Product,Status,Follow-up,Notes\n")
            rows.forEach { c -> append(listOf(c.name,c.phone,c.product,c.status,c.followUp,c.notes).joinToString(",") { "\"${it.replace("\"","\"\"")}\"" }); append("\n") }
        }
        val file=java.io.File(cacheDir,"SalesTrack_Customers.csv"); file.writeText(csv)
        val uri=androidx.core.content.FileProvider.getUriForFile(this,"$packageName.provider",file)
        val intent=Intent(Intent.ACTION_SEND).apply { type="text/csv"; putExtra(Intent.EXTRA_STREAM,uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        startActivity(Intent.createChooser(intent,"Export customer report"))
    }
}