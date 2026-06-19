package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DashboardActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        dbHelper = DatabaseHelper(this)

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etNumber = findViewById<EditText>(R.id.etNumber)
        val tvDisplay = findViewById<TextView>(R.id.tvDisplay)

        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val btnView = findViewById<Button>(R.id.btnView)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        btnSubmit.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val number = etNumber.text.toString().trim()

            if (name.isNotEmpty() && email.isNotEmpty() && number.isNotEmpty()) {
                val success = dbHelper.insertContact(name, email, number)
                if (success) {
                    Toast.makeText(this, getString(R.string.data_inserted), Toast.LENGTH_SHORT).show()
                    clearFields(etName, etEmail, etNumber)
                } else {
                    Toast.makeText(this, getString(R.string.insertion_failed), Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, getString(R.string.enter_all_fields), Toast.LENGTH_SHORT).show()
            }
        }

        btnView.setOnClickListener {
            val data = dbHelper.getAllContacts()
            if (data.isNotEmpty()) {
                tvDisplay.text = data
            } else {
                tvDisplay.text = getString(R.string.no_records_found)
            }
        }

        btnUpdate.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val number = etNumber.text.toString().trim()

            if (name.isNotEmpty() && (email.isNotEmpty() || number.isNotEmpty())) {
                val success = dbHelper.updateContact(name, email, number)
                if (success) {
                    Toast.makeText(this, getString(R.string.data_updated), Toast.LENGTH_SHORT).show()
                    clearFields(etName, etEmail, etNumber)
                } else {
                    Toast.makeText(this, getString(R.string.update_failed), Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, getString(R.string.enter_name_and_fields), Toast.LENGTH_SHORT).show()
            }
        }

        btnDelete.setOnClickListener {
            val name = etName.text.toString().trim()
            if (name.isNotEmpty()) {
                val success = dbHelper.deleteContact(name)
                if (success) {
                    Toast.makeText(this, getString(R.string.data_deleted), Toast.LENGTH_SHORT).show()
                    clearFields(etName, etEmail, etNumber)
                } else {
                    Toast.makeText(this, getString(R.string.delete_failed), Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, getString(R.string.enter_name_to_delete), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearFields(vararg editTexts: EditText) {
        for (et in editTexts) {
            et.text.clear()
        }
    }
}
