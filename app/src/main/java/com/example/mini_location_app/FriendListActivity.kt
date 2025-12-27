package com.example.mini_location_app

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mini_location_app.Model.AppUsers
import com.example.mini_location_app.adapter.UserAdapter
import com.example.mini_location_app.databinding.ActivityFriendListBinding
import com.example.mini_location_app.repo.UserRepository
import com.example.mini_location_app.viewmodels.FriendListViewModel

class FriendListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFriendListBinding

    private val viewModel by viewModels<FriendListViewModel> {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FriendListViewModel(UserRepository()) as T
            }
        }
    }

    private val userList = ArrayList<AppUsers>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFriendListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // RecyclerView setup
        binding.userRecycler.layoutManager = LinearLayoutManager(this)

        // Fetch users
        viewModel.fetchUsers()

        // Observe user list
        viewModel.usersList.observe(this) { list ->
            userList.clear()
            userList.addAll(list)

            binding.userRecycler.adapter = UserAdapter(userList) { selectedUser ->
                val intent = Intent(this, MapsActivity::class.java)
                intent.putExtra("uid", selectedUser.userId)
                startActivity(intent)
            }
        }

        setupFabActions()
    }

    private fun setupFabActions() {

        // Profile FAB
        binding.fabProfile.setOnClickListener {
            val uid = UserRepository().getCurrentUserId() ?: return@setOnClickListener
            val email = UserRepository().getCurrentUserEmail() ?: ""

            val intent = Intent(this, MyProfileActivity::class.java)
            intent.putExtra("uid", uid)
            intent.putExtra("email", email)
            startActivity(intent)
        }

        // Show Map FAB
        binding.fabShowMap.setOnClickListener {
            val intent = Intent(this, MapsActivity::class.java)
            intent.putExtra("showAll", true)
            startActivity(intent)
        }

        // Logout FAB
        binding.fabLogout.setOnClickListener {
            viewModel.logout()
            val intent = Intent(this, AuthActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
