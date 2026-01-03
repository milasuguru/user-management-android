package com.example.usermanagementapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UsersListActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var adapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_users_list)

        rvUsers = findViewById(R.id.rvUsers)
        rvUsers.layoutManager = LinearLayoutManager(this)

        val token = intent.getStringExtra("TOKEN") ?: ""

        if (token.isEmpty()) {
            Toast.makeText(this, "Ошибка авторизации", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val authToken = "Bearer $token"
        loadUsers(authToken)
    }

    private fun loadUsers(authToken: String) {
        val apiService = RetrofitClient.instance.create(ApiService::class.java)

        apiService.getAllUsers(authToken).enqueue(object : Callback<List<UserResponse>> {
            override fun onResponse(call: Call<List<UserResponse>>, response: Response<List<UserResponse>>) {
                if (response.isSuccessful) {
                    val users = response.body() ?: emptyList()

                    adapter = UserAdapter(users) { user ->
                        blockUser(authToken, user.id)
                    }
                    rvUsers.adapter = adapter
                } else {
                    val msg = when(response.code()) {
                        403 -> "Доступ запрещен (нужны права админа)"
                        else -> "Ошибка сервера: ${response.code()}"
                    }
                    Toast.makeText(this@UsersListActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<UserResponse>>, t: Throwable) {
                Toast.makeText(this@UsersListActivity, "Ошибка сети: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun blockUser(token: String, userId: Int) {
        val apiService = RetrofitClient.instance.create(ApiService::class.java)
        apiService.blockUser(token, userId).enqueue(object : Callback<BlockResponse> {
            override fun onResponse(call: Call<BlockResponse>, response: Response<BlockResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@UsersListActivity, "Пользователь заблокирован", Toast.LENGTH_SHORT).show()
                    recreate()
                } else {
                    Toast.makeText(this@UsersListActivity, "Не удалось заблокировать", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<BlockResponse>, t: Throwable) {
                Toast.makeText(this@UsersListActivity, "Ошибка соединения", Toast.LENGTH_SHORT).show()
            }
        })
    }
}