package com.example.GoTaxi

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast

class CreateAccountActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var textLogin: TextView
    private lateinit var btnSignUp: MaterialButton

    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var cbRemember: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.create_account)

        btnBack = findViewById(R.id.btnBack)
        textLogin = findViewById(R.id.text_login)

        val tvBack: TextView = findViewById(R.id.tvBack)
        btnSignUp = findViewById(R.id.btnSignUp)

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        cbRemember = findViewById(R.id.cbRemember)

        btnBack.setOnClickListener {
            startActivity(Intent(this, MainActivity2::class.java))
            finish()
        }

        tvBack.setOnClickListener {
            startActivity(Intent(this, MainActivity2::class.java))
            finish()
        }

        textLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        btnSignUp.setOnClickListener {
            val name = etName.text.toString()
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()
            val remember = cbRemember.isChecked

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Sauvegarde dans SharedPreferences
            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            val editor = prefs.edit()
            editor.putString("name", name)
            editor.putString("email", email)
            editor.putString("password", password)
            editor.putBoolean("remember", remember)
            editor.apply()

            Toast.makeText(this, "Compte créé avec succès", Toast.LENGTH_SHORT).show()

            // Redirection directe vers compteur_taxi
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
