package com.salestrack.crm

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private lateinit var db: DB
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private val navy = 0xFF142B4A.toInt()
    private val blue = 0xFF2864D8.toInt()
    private val teal = 0xFF13A89E.toInt()
    private val ink = 0xFF17243A.toInt()
    private val muted = 0xFF718096.toInt()
    private val canvas = 0xFFF3F6FB.toInt()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun shape(color: Int, radius: Int = 16, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
        if (stroke != null) setStroke(dp(1), stroke)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DB(this)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        home()
    }

    private fun label(value: String, size: Float = 14f, color: Int = ink, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(dp(2), dp(4), dp(2), dp(4))
        }

    private fun actionButton(value: String, primary: Boolean = false, action: () -> Unit) =
        TextView(this).apply {
            text = value; textSize = 14f; gravity = Gravity.CENTER
            setTextColor(if (primary) -1 else blue)
            if (primary) setTypeface(null, Typeface.BOLD)
            background = shape(if (primary) blue else 0xFFEAF0FC.toInt(), 13)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setOnClickListener { action() }
        }

    private fun field(hintText: String, multiline: Boolean = false) = EditText(this).apply {
        hint = hintText; textSize = 15f; setTextColor(ink); setHintTextColor(0xFF9AA6B8.toInt())
        if (!multiline) setSingleLine(true) else { minLines = 3; gravity = Gravity.TOP }
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = shape(-1, 13, 0xFFE0E7F0.toInt())
    }

    private fun shell(title: String, subtitle: String = "") {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(canvas) }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(16), dp(20), dp(18))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(navy, 0xFF244F82.toInt())).apply {
                cornerRadii = floatArrayOf(0f,0f,dp(24).toFloat(),dp(24).toFloat(),dp(24).toFloat(),dp(24).toFloat(),0f,0f)
            }
        }
        header.addView(label("SALESTRACK  /  CRM", 11f, 0xFFBFD5F2.toInt(), true))
        header.addView(label(title, 25f, -1, true))
        if (subtitle.isNotBlank()) header.addView(label(subtitle, 13f, 0xFFD6E2F2.toInt()))
        root.addView(header)
        val scroll = ScrollView(this).apply { clipToPadding = false; setPadding(dp(16), dp(14), dp(16), dp(18)) }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(15), dp(12), dp(15), dp(14))
        background = shape(-1, 17); elevation = dp(2).toFloat()
    }
    private fun gap(h: Int = 10) { content.addView(View(this), LinearLayout.LayoutParams(1, dp(h))) }

    private fun menuItem(title: String, detail: String, symbol: String, run: () -> Unit) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(11), dp(13), dp(11)); background = shape(-1, 16)
            elevation = dp(1).toFloat()
        }
        val icon = TextView(this).apply {
            text = symbol; textSize = 20f; gravity = Gravity.CENTER; setTextColor(blue)
            background = shape(0xFFEAF0FC.toInt(), 13)
        }
        item.addView(icon, LinearLayout.LayoutParams(dp(44), dp(44)))
        val words = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        words.addView(label(title, 15f, ink, true))
        words.addView(label(detail, 12f, muted))
        item.addView(words, LinearLayout.LayoutParams(0, -2, 1f))
        item.addView(label("›", 25f, blue, true))
        item.setOnClickListener { run() }
        content.addView(item)
    }

    private fun metric(title: String, value: String, accent: Int) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(11), dp(11), dp(8), dp(11))
        background = shape(-1, 15); elevation = dp(1).toFloat()
        addView(label(value, 24f, accent, true))
        addView(label(title, 10f, muted, true))
    }

    private fun home() {
        shell("Good day!", "Your sales at a glance")
        val rows = db.all()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val metrics = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val a = metric("CUSTOMERS", rows.size.toString(), blue)
        val b = metric("DUE TODAY", rows.count { it.followUp == today }.toString(), teal)
        val c = metric("DEALS WON", rows.count { it.status == "Won" }.toString(), 0xFF21966F.toInt())
        metrics.addView(a, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(6) })
        metrics.addView(b, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(6) })
        metrics.addView(c, LinearLayout.LayoutParams(0, -2, 1f))
        content.addView(metrics)
        gap(18)
        content.addView(label("YOUR WORKSPACE", 11f, muted, true))
        gap(6)
        menuItem("Add new customer", "Create a lead and schedule follow-up", "＋") { addScreen() }
        gap()
        val active = rows.count { it.status != "Won" && it.status != "Lost" }
        menuItem("Customer pipeline", active.toString() + " active opportunities • update status", "◎") { listScreen() }
        gap()
        menuItem("Follow-up reminders", "View customers with a scheduled date", "◷") { followScreen() }
        gap()
        menuItem("Monthly performance", "Review wins, losses and pipeline", "▥") { reportScreen() }
        gap()
        menuItem("Export customer data", "Share an Excel-compatible CSV report", "⇩") { exportCsv() }
        gap(15)
        content.addView(label("RECENT CUSTOMERS", 11f, muted, true))
        gap(6)
        val recent = rows.take(3)
        if (recent.isEmpty()) {
            val empty = card()
            empty.addView(label("Your pipeline starts here", 15f, ink, true))
            empty.addView(label("Add your first customer to track every opportunity.", 12f, muted))
            content.addView(empty)
        } else recent.forEach { customer ->
            val item = card()
            item.addView(label(customer.name, 15f, ink, true))
            item.addView(label(customer.product.ifBlank { "Product not specified" }, 12f, muted))
            item.addView(label(customer.status + "  •  " + customer.followUp.ifBlank { "No follow-up date" }, 11f, blue, true))
            content.addView(item)
            gap(8)
        }
        val foot = card()
        foot.addView(label("PRIVATE & LOCAL", 11f, teal, true))
        foot.addView(label("Your customer records are stored on this phone. Export a CSV backup regularly to keep a copy outside the app.", 13f, muted))
        content.addView(foot)
    }

    private fun addScreen() {
        shell("New customer", "Add lead details to your sales pipeline")
        val panel = card()
        val name = field("Customer name *")
        val phone = field("Phone number")
        val product = field("Interested product / vehicle")
        val status = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("New Lead", "Contacted", "Follow-up", "Negotiation", "Won", "Lost"))
        }
        val date = field("Select follow-up date")
        date.isFocusable = false
        date.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                date.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }
        val notes = field("Notes / discussion summary", true)
        listOf<View>(name, phone, product, status, date, notes).forEachIndexed { index, view ->
            if (index > 0) panel.addView(View(this), LinearLayout.LayoutParams(1, dp(9)))
            panel.addView(view, LinearLayout.LayoutParams(-1, -2))
        }
        content.addView(panel); gap()
        content.addView(actionButton("SAVE CUSTOMER", true) {
            if (name.text.isBlank()) { name.error = "Please enter customer name"; return@actionButton }
            db.add(name.text.toString().trim(), phone.text.toString().trim(), product.text.toString().trim(),
                status.selectedItem.toString(), date.text.toString().trim(), notes.text.toString().trim())
            Toast.makeText(this, "Customer saved successfully", Toast.LENGTH_SHORT).show()
            home()
        })
        gap(8)
        content.addView(actionButton("Back to dashboard") { home() })
    }

    private fun listScreen(filter: Boolean = false) {
        shell(if (filter) "Follow-up reminders" else "Customer pipeline",
            if (filter) "Customers with a scheduled follow-up" else "Manage customer details and sales status")
        val rows = db.all().filter { !filter || it.followUp.isNotBlank() }.sortedBy { it.followUp }
        if (rows.isEmpty()) {
            val empty = card()
            empty.addView(label(if (filter) "No follow-ups scheduled yet" else "No customers added yet", 16f, ink, true))
            empty.addView(label("Add a customer to get started.", 13f, muted))
            content.addView(empty)
        }
        rows.forEach { customer ->
            val panel = card()
            panel.addView(label(customer.name, 17f, ink, true))
            if (customer.phone.isNotBlank()) panel.addView(label("☎  " + customer.phone, 13f, muted))
            if (customer.product.isNotBlank()) panel.addView(label("Interested in: " + customer.product, 13f, muted))
            val statusLine = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val tag = TextView(this).apply {
                text = customer.status.uppercase(Locale.getDefault()); textSize = 10f
                setTextColor(blue); setTypeface(null, Typeface.BOLD); setPadding(dp(9), dp(6), dp(9), dp(6))
                background = shape(0xFFEAF0FC.toInt(), 20)
            }
            statusLine.addView(tag)
            statusLine.addView(label("  Follow-up: " + customer.followUp.ifBlank { "Not set" }, 12f, muted))
            panel.addView(statusLine)
            if (customer.notes.isNotBlank()) panel.addView(label(customer.notes, 12f, muted))
            panel.addView(label("UPDATE SALES STAGE", 10f, muted, true))
            val spinner = Spinner(this).apply {
                adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                    listOf("New Lead", "Contacted", "Follow-up", "Negotiation", "Won", "Lost"))
                setSelection((0 until adapter.count).firstOrNull { adapter.getItem(it) == customer.status } ?: 0)
            }
            var initial = true
            spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (initial) { initial = false; return }
                    db.updateStatus(customer.id, spinner.selectedItem.toString())
                    Toast.makeText(this@MainActivity, "Status updated", Toast.LENGTH_SHORT).show()
                }
            }
            panel.addView(spinner)
            panel.addView(actionButton("Delete customer") { db.delete(customer.id); listScreen(filter) })
            content.addView(panel); gap()
        }
        content.addView(actionButton("Back to dashboard") { home() })
    }

    private fun followScreen() = listScreen(true)

    private fun reportScreen() {
        val rows = db.all()
        val month = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
        val monthRows = rows.filter { it.followUp.startsWith(month) }
        shell("Monthly performance", "Sales activity summary • " + month)
        val values = listOf(
            "Total customers" to rows.size,
            "Follow-ups this month" to monthRows.size,
            "Deals won" to rows.count { it.status == "Won" },
            "Deals lost" to rows.count { it.status == "Lost" },
            "Active pipeline" to rows.count { it.status != "Won" && it.status != "Lost" }
        )
        values.forEach { pair ->
            val panel = card()
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            line.addView(label(pair.first, 14f, muted, true), LinearLayout.LayoutParams(0, -2, 1f))
            line.addView(label(pair.second.toString(), 22f, blue, true))
            panel.addView(line); content.addView(panel); gap(9)
        }
        content.addView(actionButton("Back to dashboard") { home() })
    }

    private fun exportCsv() {
        val rows = db.all()
        val csv = buildString {
            append("Name,Phone,Product,Status,Follow-up,Notes\n")
            rows.forEach { c ->
                append(listOf(c.name, c.phone, c.product, c.status, c.followUp, c.notes)
                    .joinToString(",") { "\"" + it.replace("\"", "\"\"") + "\"" })
                append("\n")
            }
        }
        val file = java.io.File(cacheDir, "SalesTrack_Customers.csv")
        file.writeText(csv)
        val uri = androidx.core.content.FileProvider.getUriForFile(this, packageName + ".provider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"; putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(send, "Export customer report"))
    }
}
