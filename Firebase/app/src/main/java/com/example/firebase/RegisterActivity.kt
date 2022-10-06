package com.example.firebase

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.firebase.databinding.ActivityMainBinding
import com.example.firebase.databinding.ActivityRegisterBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

//This variable is used to find views within the main activity. To enable view binding insert viewBinding = true into the module build.gradle script
@SuppressLint("StaticFieldLeak")
private lateinit var database : DatabaseReference

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        //binding = ActivityRegisterBinding.inflate(layoutInflater)

        val register : Button = findViewById(R.id.btnRegister)
        register.setOnClickListener() {

            /*
            val name = binding.editTxtRegisterName.text.toString()
            val password1 = binding.editTxtRegisterPassword.text.toString()
            val password2 = binding.editTxtRegisterPassword2.text.toString()
             */

            val name : EditText = findViewById(R.id.editTxtRegisterName)
            val nameString = name.text.toString();

            val password1 : EditText = findViewById(R.id.editTxtRegisterPassword)
            val password1String = password1.text.toString()

            val password2 : EditText = findViewById(R.id.editTxtRegisterPassword2)
            val password2String = password2.text.toString()

            Log.d("Register", "button pressed")

            if (nameString.isNotEmpty() && password1String.isNotEmpty() && password2String.isNotEmpty()) {

                Log.d("Register", "nothing empty")

                if (password1String == password2String) {
                    Log.d("Register", "trying to add to database")

                    database = FirebaseDatabase.getInstance().getReference("Users")
                    val User = User(nameString, password1String)
                    //Append a child element in the database with the name of the users name
                    database.child(nameString).setValue(User).addOnSuccessListener {
                        name.text.clear()
                        password1.text.clear()
                        password2.text.clear()

                        Toast.makeText(this, "Succesfully added", Toast.LENGTH_SHORT).show()
                    }.addOnFailureListener {
                        Toast.makeText(this, "Failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}