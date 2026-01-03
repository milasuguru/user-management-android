package com.example.usermanagementapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val tvGoToRegister = findViewById<TextView>(R.id.tvGoToRegister)

        tvGoToRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE

            val loginRequest = LoginRequest(email, password)
            val apiService = RetrofitClient.instance.create(ApiService::class.java)

            apiService.login(loginRequest).enqueue(object : Callback<LoginResponse> {
                override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null) {
                            if (!body.user.isActive) {
                                Toast.makeText(this@MainActivity, "Ваш аккаунт заблокирован", Toast.LENGTH_LONG).show()
                                return
                            }

                            val intent = Intent(this@MainActivity, ProfileActivity::class.java)
                            intent.putExtra("TOKEN", body.token)
                            intent.putExtra("USER_ID", body.user.id)
                            intent.putExtra("USER_ROLE", body.user.role)
                            intent.putExtra("USER_NAME", body.user.fullName)

                            startActivity(intent)
                            finish()
                        }
                    } else {
                        val errorMsg = if (response.code() == 403) "Аккаунт заблокирован" else "Неверный email или пароль"
                        Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this@MainActivity, "Ошибка сети: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
        }
    }
}