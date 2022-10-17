package com.example.firebase

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.firebase.databinding.ActivityUserBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream


//This variable is used to find views within the main activity. To enable view binding insert viewBinding = true into the module build.gradle script
//https://medium.com/androiddevelopers/use-view-binding-to-replace-findviewbyid-c83942471fc
@SuppressLint("StaticFieldLeak")
private lateinit var binding : ActivityUserBinding
private lateinit var database : DatabaseReference

private const val pickImageRequestCode = 1
private const val cameraRequestCode = 2
private var imageUri: Uri? = null

class UserActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //binding settings
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Setting all text values to account information
        updateUserInformation()

        binding.btnLogout.setOnClickListener() {
            Toast.makeText(this, "You're logging out!", Toast.LENGTH_SHORT).show()
            logout()
        }

        binding.btnCamera.setOnClickListener() {
            val pictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

            //Check if there is a camera present on device
            if(pictureIntent.resolveActivity(this.packageManager) != null) {
                startActivityForResult(pictureIntent, cameraRequestCode)
            }
            else {
                Toast.makeText(this, "Unable to open camera", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnUploadAvatar.setOnClickListener {
            val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI)
            startActivityForResult(galleryIntent, pickImageRequestCode)
        }

        binding.btnChangePassword.setOnClickListener {
            val intent = Intent(this@UserActivity, ChangePasswordActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        val sharedPreference: SharedPreferences =  getSharedPreferences("login_data", Context.MODE_PRIVATE)
        val username = sharedPreference.getString("username", null)

        if (resultCode == RESULT_OK && requestCode == pickImageRequestCode) {
            imageUri = data?.data
            val bitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, imageUri)
            updateAvatar(username.toString(), encodeImage(bitmap).toString())
            binding.imgViewAvatar.setImageURI(imageUri)
        }

        if (resultCode == RESULT_OK && requestCode == cameraRequestCode) {
            val picture = data?.extras?.get("data") as Bitmap
            updateAvatar(username.toString(), encodeImage(picture).toString())
            binding.imgViewAvatar.setImageBitmap(picture)
        }
    }

    private fun updateUserInformation() {
        //Get logged in user data from local storage
        val sharedPreference: SharedPreferences =  getSharedPreferences("login_data", Context.MODE_PRIVATE)
        val username = sharedPreference.getString("username", null)
        val password = sharedPreference.getString("password", null)

        //If there is no user logged in, switch to login screen
        if (username == null) {
            logout()
        }

        //Get the image from local storage in base64 format. Then remove the data header and decode it into a ByteArray and ultimately to a Bitmap format
        val avatar = sharedPreference.getString("avatar", null)
        val cleanImage: String = avatar.toString().replace("data:image/png;base64,", "").replace("data:image/jpeg;base64,", "")
        val decodedString: ByteArray = Base64.decode(cleanImage, Base64.DEFAULT)
        val decodedImage = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)

        binding.imgViewAvatar.setImageBitmap(decodedImage)
        binding.txtWelcomeUser.text = username
        binding.txtNameField.text = username
        binding.txtPasswordField.text = password
    }

    private fun logout() {
        val sharedPreference: SharedPreferences =  getSharedPreferences("login_data", Context.MODE_PRIVATE)
        val editor: SharedPreferences.Editor = sharedPreference.edit()

        //Empty local storage
        editor.clear()
        editor.apply()

        //Switch to login screen, kill current activity and clear the stack
        val intent = Intent(this@UserActivity, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }

    private fun updateAvatar(username : String, avatar: String) {
        database = FirebaseDatabase.getInstance().getReference("Users")
        val user = mapOf<String, String>(
            "avatar" to avatar
        )
        database.child(username).updateChildren(user)

        //Change value in local storage
        val sharedPreference: SharedPreferences =  getSharedPreferences("login_data", Context.MODE_PRIVATE)
        val editor: SharedPreferences.Editor = sharedPreference.edit()
        editor.putString("avatar", avatar)
        editor.apply()
    }

    //Function for encoding a bitmap to base64
    private fun encodeImage(bm: Bitmap): String? {
        val baos = ByteArrayOutputStream()
        bm.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val b: ByteArray = baos.toByteArray()
        return Base64.encodeToString(b, Base64.DEFAULT)
    }
}