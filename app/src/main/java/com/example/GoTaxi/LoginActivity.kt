package com.example.GoTaxi

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var textLogin: TextView
    private lateinit var tvBack: TextView
    private lateinit var btnLogin: MaterialButton

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var cbRemember: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_account)

        btnBack = findViewById(R.id.btnBack)
        tvBack = findViewById(R.id.tvBack)
        textLogin = findViewById(R.id.text_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        cbRemember = findViewById(R.id.cbRemember)
        btnLogin = findViewById(R.id.btnSignUp) // Réutiliser le bouton de login du XML

        btnBack.setOnClickListener {
            startActivity(Intent(this, MainActivity2::class.java))
            finish()
        }

        tvBack.setOnClickListener {
            startActivity(Intent(this, MainActivity2::class.java))
            finish()
        }

        textLogin.setOnClickListener {
            startActivity(Intent(this, CreateAccountActivity::class.java))
        }

        // Vérification login
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()
            val remember = cbRemember.isChecked

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            val savedEmail = prefs.getString("email", "")
            val savedPassword = prefs.getString("password", "")

            if (email == savedEmail && password == savedPassword) {
                // Sauvegarder l’état "remember me" si coché
                if (remember) {
                    prefs.edit().putBoolean("remember", true).apply()
                }
                Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
