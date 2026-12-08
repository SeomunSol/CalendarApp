package com.example.f25_frontend.ui.mypage

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.f25_frontend.MainActivity
import com.example.f25_frontend.MyApplication
import com.example.f25_frontend.databinding.FragmentMypageBinding
import com.example.f25_frontend.viewmodel.CategoryViewModel
import com.google.firebase.messaging.FirebaseMessaging
/*
    @Author 조수연
    @TODO 마이페이지 내 회원정보 수정, 회원탈퇴 기능 구현 예정
*/
class MypageFragment : Fragment() {

    private var _binding: FragmentMypageBinding? = null
    private val binding get() = _binding!!
    private val categoryViewModel: CategoryViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMypageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rowLogout.setOnClickListener { logout() }
    }

    private fun logout() {
        // 이 기기의 FCM 토큰을 폐기해 로그아웃한 계정의 알림이 오지 않게 한다.
        FirebaseMessaging.getInstance().deleteToken()
        for (key in listOf("access_token", "token_type", "id", "uId", "userName")) {
            MyApplication.prefs.setString(key, "")
        }
        // 다음 계정에 이전 계정의 일정이 보이지 않게 비운다.
        categoryViewModel.clear()
        (requireActivity() as MainActivity).showLogin()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
