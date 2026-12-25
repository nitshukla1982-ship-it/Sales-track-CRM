package com.salestrack.crm

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Customer(val id: Long, val name: String, val phone: String, val product: String, val status: String, val followUp: String, val notes: String)

class DB(context: Context) : SQLiteOpenHelper(context, "salestrack.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE customers(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT,product TEXT,status TEXT,followup TEXT,notes TEXT,created TEXT DEFAULT CURRENT_TIMESTAMP)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    fun add(name:String, phone:String, product:String, status:String, follow:String, notes:String) {
        val v=ContentValues().apply { put("name",name); put("phone",phone); put("product",product); put("status",status); put("followup",follow); put("notes",notes) }
        writableDatabase.insert("customers",null,v)
    }
    fun all(): List<Customer> {
        val out= mutableListOf<Customer>()
        readableDatabase.rawQuery("SELECT id,name,phone,product,status,followup,notes FROM customers ORDER BY id DESC",null).use { c ->
            while(c.moveToNext()) out.add(Customer(c.getLong(0),c.getString(1)?: "",c.getString(2)?: "",c.getString(3)?: "",c.getString(4)?: "",c.getString(5)?: "",c.getString(6)?: ""))
        }
        return out
    }
    fun updateStatus(id:Long,status:String) { writableDatabase.execSQL("UPDATE customers SET status=? WHERE id=?", arrayOf(status,id)) }
    fun delete(id:Long) { writableDatabase.delete("customers","id=?", arrayOf(id.toString())) }
}