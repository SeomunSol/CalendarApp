package com.example.f25_frontend

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues.TAG
import android.content.pm.PackageManager
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.navigation.ui.NavigationUI
import com.example.f25_frontend.databinding.ActivityMainBinding
import com.example.f25_frontend.utils.ApiClient
import com.example.f25_frontend.utils.RetrofitUtil
import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
/*
    @Author 조수연
    앱 기본 설정, 권한 허가, Fragment 연동용 Navigation 설정, FCM PUSH module 생성
*/
class MainActivity : AppCompatActivity() {
    private lateinit var navController : NavController
    private val authScreens = setOf(R.id.loginFragment, R.id.signupFragment, R.id.profileFragment)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Notifications permission granted", Toast.LENGTH_SHORT)
                .show()
        } else {
            Toast.makeText(
                this,
                "FCM can't post notifications without POST_NOTIFICATIONS permission",
                Toast.LENGTH_LONG,
            ).show()
        }
    }
    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val host = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        navController = host.navController

        // 로그인 전 화면에서는 메뉴를 숨긴다.
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val signedOut = destination.id in authScreens
            binding.navBarTop.visibility = if (destination.id == R.id.loginFragment) View.GONE else View.VISIBLE
            binding.btnNotify.visibility = if (signedOut) View.GONE else View.VISIBLE
            binding.navBarBottom.visibility = if (signedOut) View.GONE else View.VISIBLE
        }
        NavigationUI.setupWithNavController(binding.navBarBottom, navController)
        // 탭의 첫 화면이 뒤에 쌓여 있으면 그 화면까지 돌아가고, 없으면 새로 이동한다.
        binding.navBarBottom.setOnItemSelectedListener { item ->
            navController.popBackStack(item.itemId, false) ||
                NavigationUI.onNavDestinationSelected(item, navController)
        }
        binding.btnPopBackStack.setOnClickListener{
            // 시작 화면까지 제거하면 빈 화면이 되므로 이전 화면이 있을 때만 뒤로 간다.
            if (navController.previousBackStackEntry != null) navController.popBackStack()
        }
        binding.btnNotify.setOnClickListener{
            navController.navigate(R.id.notifyFragment)
        }

        // 저장된 토큰이 있으면 할 일 화면에서 시작한다.
        val loggedIn = MyApplication.prefs.getString("access_token").isNotEmpty()
        setStartScreen(if (loggedIn) R.id.todoFragment else R.id.loginFragment)
        if (loggedIn) checkSession()

        askNotificationPermission()
        // FCM PUSH 메세지 전송을 위한 채널 생성
        val channelId = getString(R.string.default_notification_channel_id)
        val channelName = getString(R.string.default_notification_channel_name)
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager?.createNotificationChannel(
            NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )

//        FCM PUSH 메세지 내 데이터 포함 시 intent scope에 저장
        intent.extras?.let {
            for (key in it.keySet()) {
                val value = intent.extras?.getString(key)
                Log.d(TAG, "Key: $key Value: $value")
            }
        }
    }

    fun showHome() = setStartScreen(R.id.todoFragment)
    fun showLogin() = setStartScreen(R.id.loginFragment)

    // 로그인 상태에 맞는 시작 화면으로 내비게이션 그래프를 다시 설정한다.
    private fun setStartScreen(destinationId: Int) {
        val graph = navController.navInflater.inflate(R.navigation.nav_graph)
        graph.setStartDestination(destinationId)
        navController.graph = graph
    }

    // 저장된 토큰이 만료됐거나 무효하면(401) 지우고 로그인 화면으로 보낸다.
    private fun checkSession() {
        ApiClient.getAuthApiClient().create(RetrofitUtil::class.java).getMyProfile()
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                    if (response.code() == 401) {
                        MyApplication.prefs.setString("access_token", "")
                        MyApplication.prefs.setString("id", "")
                        Toast.makeText(this@MainActivity, "다시 로그인해주세요.", Toast.LENGTH_SHORT).show()
                        setStartScreen(R.id.loginFragment)
                    }
                }
                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    Log.w("checkSession", t.toString())
                }
            })
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val retValue = super.onCreateOptionsMenu(menu)
        return retValue
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return super.onOptionsItemSelected(item)
    }
}