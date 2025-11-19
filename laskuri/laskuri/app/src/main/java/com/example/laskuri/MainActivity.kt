package com.example.laskuri

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val editHeight = findViewById<EditText>(R.id.editTextText)     // height input
        val editWeight = findViewById<EditText>(R.id.editTextText2)    // weight input
        val checkAdult = findViewById<CheckBox>(R.id.checkBox)         // "Olen aikuinen"
        val btnCalculate = findViewById<Button>(R.id.button)           // "Laske"
        val textResult = findViewById<TextView>(R.id.textView2)        // result text

        // Handle button click
        btnCalculate.setOnClickListener {
            val heightStr = editHeight.text.toString()
            val weightStr = editWeight.text.toString()

            if (heightStr.isNotEmpty() && weightStr.isNotEmpty() && checkAdult.isChecked) {
                val height = heightStr.toDouble() / 100   // cm → m
                val weight = weightStr.toDouble()
                val bmi = weight / (height * height)

                textResult.text = getString(R.string.bmi_result, bmi)  // ✅ from strings.xml
            } else {
                textResult.text = getString(R.string.error_message)    // ✅ from strings.xml
            }
        }

    }
}