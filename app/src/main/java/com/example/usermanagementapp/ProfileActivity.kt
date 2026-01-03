package com.example.usermanagementapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val tvName = findViewById<TextView>(R.id.tvName)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val tvRole = findViewById<TextView>(R.id.tvRole)
        val tvBirthDate = findViewById<TextView>(R.id.tvBirthDate)
        val btnExit = findViewById<Button>(R.id.btnExit)
        val btnAdminPanel = findViewById<Button>(R.id.btnAdminPanel)

        val token = intent.getStringExtra("TOKEN") ?: ""
        val userId = intent.getIntExtra("USER_ID", -1)

        if (userId == -1 || token.isEmpty()) {
            Toast.makeText(this, "Сессия истекла", Toast.LENGTH_LONG).show()
            goToLogin()
            return
        }

        val apiService = RetrofitClient.instance.create(ApiService::class.java)
        val authToken = "Bearer $token"

        apiService.getUserProfile(authToken, userId).enqueue(object : Callback<UserResponse> {
            override fun onResponse(call: Call<UserResponse>, response: Response<UserResponse>) {
                if (response.isSuccessful) {
                    val user = response.body()

                    if (user?.isActive == false) {
                        Toast.makeText(this@ProfileActivity, "Ваш аккаунт заблокирован", Toast.LENGTH_LONG).show()
                        goToLogin()
                        return
                    }

                    tvName.text = "ФИО: ${user?.fullName}"
                    tvEmail.text = "Email: ${user?.email}"
                    tvRole.text = "Роль: ${user?.role}"
                    tvBirthDate.text = "Дата рождения: ${user?.birthDate}"

                    if (user?.role?.uppercase() == "ADMIN") {
                        btnAdminPanel.visibility = View.VISIBLE
                        btnAdminPanel.setOnClickListener {
                            val intent = Intent(this@ProfileActivity, UsersListActivity::class.java)
                            intent.putExtra("TOKEN", token)
                            startActivity(intent)
                        }
                    } else {
                        btnAdminPanel.visibility = View.GONE
                    }
                } else {
                    Toast.makeText(this@ProfileActivity, "Ошибка доступа: ${response.code()}", Toast.LENGTH_LONG).show()
                    if (response.code() == 401 || response.code() == 403) goToLogin()
                }
            }

            override fun onFailure(call: Call<UserResponse>, t: Throwable) {
                Toast.makeText(this@ProfileActivity, "Ошибка сети: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })

        btnExit.setOnClickListener { goToLogin() }
    }

    private fun goToLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}