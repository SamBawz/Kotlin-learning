package com.example.firebase

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.example.firebase.databinding.ActivityMainBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    //This variable is used to find views within the main activity. To enable view binding insert viewBinding = true into the module build.gradle script
    //private lateinit var binding : ActivityMainBinding

    //Database connection
    private lateinit var database : DatabaseReference

    @SuppressLint("CommitPrefEdits")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        //binding = ActivityMainBinding.inflate(layoutInflater)

        val text: TextView = findViewById(R.id.txtRegister)
        val loginButton : Button = findViewById(R.id.btnLogin)

        //Events
        text.setOnClickListener() {
            val intent = Intent(this@MainActivity, RegisterActivity::class.java)
            startActivity(intent)
        }

        loginButton.setOnClickListener() {
            val username = findViewById<TextView?>(R.id.editTxtName).text.toString()
            val password = findViewById<TextView?>(R.id.editTxtPassword).text.toString()
            if (username.isNotEmpty()) {
                if(password.isNotEmpty()) {
                    authenticateUser(username, password)
                }
                else {
                    Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show()
                }
            }
            else {
                Toast.makeText(this, "Please enter username", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun authenticateUser(userName : String, userPassword : String) {
        //SharedPreferences is an interface for storing data locally. I use this to store login data
        //The mode allows for other applications to access your preferences file. We select private so this doesn't happen
        //https://developer.android.com/training/data-storage/shared-preferences OR https://www.youtube.com/watch?v=p0nhM5irW7Y&ab_channel=AndroidGeek
        val sharedPreference: SharedPreferences =  getSharedPreferences("login_data", Context.MODE_PRIVATE)
        val editor: SharedPreferences.Editor = sharedPreference.edit()

        database = FirebaseDatabase.getInstance().getReference("Users")
        database.child(userName).get().addOnSuccessListener {
            //The datasnapshot is called 'it'!
            if (it.exists()) {
                //User exists
                if (it.child("password").value.toString() == userPassword) {
                    //Store the username as login data in the shared preferences
                    editor.putString("username", userName)
                    editor.apply()
                    //Switch to the user activity
                    val intent = Intent(this@MainActivity, UserActivity::class.java)
                    startActivity(intent)
                }
                else {
                    Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show()
                }
            }
            else {
                Toast.makeText(this, "Cannot find the user", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to reach the database", Toast.LENGTH_SHORT).show()
        }
    }
}