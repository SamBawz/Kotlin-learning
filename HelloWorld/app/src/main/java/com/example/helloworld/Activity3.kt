package com.example.helloworld

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class Activity3 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_3)

        val button: Button = findViewById(R.id.btnMainActivity)
        button.setOnClickListener {
            val i = Intent(this@Activity3, MainActivity::class.java)
            startActivity(i)
        }
    }
}