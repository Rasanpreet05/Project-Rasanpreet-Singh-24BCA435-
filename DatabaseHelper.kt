package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "UserDB.db"
        private const val DATABASE_VERSION = 2
        const val TABLE_USERS = "users"
        const val COL_ID = "id"
        const val COL_USERNAME = "username"
        const val COL_PASSWORD = "password"

        const val TABLE_CONTACTS = "contacts"
        const val COL_CONTACT_NAME = "name"
        const val COL_CONTACT_EMAIL = "email"
        const val COL_CONTACT_NUMBER = "number"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createUsersTable = ("CREATE TABLE " + TABLE_USERS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT, "
                + COL_PASSWORD + " TEXT)")
        db?.execSQL(createUsersTable)

        val createContactsTable = ("CREATE TABLE " + TABLE_CONTACTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CONTACT_NAME + " TEXT, "
                + COL_CONTACT_EMAIL + " TEXT, "
                + COL_CONTACT_NUMBER + " TEXT)")
        db?.execSQL(createContactsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS)
        db?.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS)
        onCreate(db)
    }

    fun registerUser(username: String, password: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_USERNAME, username)
        values.put(COL_PASSWORD, password)
        val result = db.insert(TABLE_USERS, null, values)
        return result != -1L
    }

    fun checkUser(username: String, password: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE $COL_USERNAME=? AND $COL_PASSWORD=?", arrayOf(username, password))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun userExists(username: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE $COL_USERNAME=?", arrayOf(username))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun insertContact(name: String, email: String, number: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_CONTACT_NAME, name.trim())
        values.put(COL_CONTACT_EMAIL, email)
        values.put(COL_CONTACT_NUMBER, number)
        val result = db.insert(TABLE_CONTACTS, null, values)
        return result != -1L
    }

    fun getAllContacts(): String {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_CONTACTS", null)
        val sb = StringBuilder()
        while (cursor.moveToNext()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_NAME))
            val email = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_EMAIL))
            val number = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_NUMBER))
            sb.append("Name: $name\nEmail: $email\nNumber: $number\n\n")
        }
        cursor.close()
        return sb.toString()
    }

    fun updateContact(name: String, email: String, number: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        val trimmedName = name.trim()
        if (email.isNotEmpty()) values.put(COL_CONTACT_EMAIL, email)
        if (number.isNotEmpty()) values.put(COL_CONTACT_NUMBER, number)
        Log.d("DatabaseHelper", "Updating contact with name: '$trimmedName'")
        val result = db.update(TABLE_CONTACTS, values, "$COL_CONTACT_NAME=?", arrayOf(trimmedName))
        Log.d("DatabaseHelper", "Update result: $result")
        return result > 0
    }

    fun deleteContact(name: String): Boolean {
        val db = this.writableDatabase
        val trimmedName = name.trim()
        Log.d("DatabaseHelper", "Deleting contact with name: '$trimmedName'")
        val result = db.delete(TABLE_CONTACTS, "$COL_CONTACT_NAME=?", arrayOf(trimmedName))
        Log.d("DatabaseHelper", "Delete result: $result")
        return result > 0
    }
}
