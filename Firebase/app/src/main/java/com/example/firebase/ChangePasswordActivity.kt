package com.example.firebase

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.firebase.databinding.ActivityChangePasswordBinding
import com.example.firebase.databinding.ActivityUserBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

@SuppressLint("StaticFieldLeak")
private lateinit var binding : ActivityChangePasswordBinding
private lateinit var database : DatabaseReference

class ChangePasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //binding settings
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Get logged in user data from local storage
        val sharedPreference: SharedPreferences =  getSharedPreferences("login_data", Context.MODE_PRIVATE)

        val username = sharedPreference.getString("username", null)

        //If there is no user logged in, switch to login screen
        if (username == null) {
            logout()
        }

        binding.btnApplyNewPassword.setOnClickListener() {
            if(binding.editTextChangePassword.text.toString() == binding.editTextChangePassword2.text.toString()) {
                val newPassword = binding.editTextChangePassword.text.toString()
                updatePassword(username.toString(), newPassword)

                goBack()
            }
            else {
                Toast.makeText(this, "Passwords are not the same", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnReturnToUser.setOnClickListener {
            goBack()
        }
    }

    private fun goBack() {
        /*
        val intent = Intent(this@ChangePasswordActivity, UserActivity::class.java)
        finish()
        startActivity(intent)
         */
        onBackPressed()
    }

    //You could change the username with this function but this is commented because it needs a different data structure
    // Changing key values like the username is dangerous since you use this value to find right user in the database. You would have to have a display name AND a username
    private fun updatePassword(username : String, password : String) {
        database = FirebaseDatabase.getInstance().getReference("Users")
        val user = mapOf<String, String>(
            //"userName" to username,
            "password" to password,
        )

        database.child(username).updateChildren(user).addOnSuccessListener {
            binding.editTextChangePassword.text.clear()
            binding.editTextChangePassword2.text.clear()
            Toast.makeText(this, "Password updated!", Toast.LENGTH_SHORT).show()

            //Change value in local storage
            val sharedPreference: SharedPreferences =  getSharedPreferences("login_data", Context.MODE_PRIVATE)
            val editor: SharedPreferences.Editor = sharedPreference.edit()
            editor.putString("password", password)
            editor.apply()
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to update the password", Toast.LENGTH_SHORT).show()
        }
    }

    private fun logout() {
        val sharedPreference: SharedPreferences =  getSharedPreferences("login_data", Context.MODE_PRIVATE)
        val editor: SharedPreferences.Editor = sharedPreference.edit()

        //Empty local storage
        editor.clear()
        editor.apply()

        //Switch to login screen, kill current activity and clear the stack
        val intent = Intent(this@ChangePasswordActivity, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }
}