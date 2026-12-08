package com.example.f25_frontend.ui.login

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.f25_frontend.R
import com.example.f25_frontend.databinding.FragmentProfileBinding
import com.example.f25_frontend.model.UserDto
import com.example.f25_frontend.utils.ApiClient
import com.example.f25_frontend.utils.RetrofitUtil
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
/*
    @Author 조수연
    회원가입 후 프로필 이미지, 닉네임 설정 화면
*/
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        binding.btnProfileSave.setOnClickListener {
            val name = binding.editTextProfileName.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "이름을 입력해주세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            else{
                createUser(name)
            }
        }
        return binding.root
    }

    private fun createUser(userName: String) {
        val newUser = UserDto(
            id = arguments?.getString("id").orEmpty(),
            password = arguments?.getString("password").orEmpty(),
            userName = userName, profileImage = "", uId = "", access_token = "", token_type = "",
            followers = emptyList(), following = emptyList(), deviceToken = ""
        )
        val service: RetrofitUtil = ApiClient.getNoAuthApiClient().create(RetrofitUtil::class.java)
        service.join(newUser)
            .enqueue(object : Callback<UserDto> {
                override fun onResponse(call: Call<UserDto>, response: Response<UserDto>) {
                    if (!isAdded) return
                    if (response.isSuccessful) {
                        // 가입만으로는 토큰이 없으므로 로그인 화면으로 보낸다.
                        Toast.makeText(requireContext(), "가입이 완료되었습니다. 로그인해주세요.", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_profile_to_login)
                    } else {
                        Toast.makeText(requireContext(), "회원가입에 실패하였습니다", Toast.LENGTH_SHORT).show()
                        Log.w("resultFail", response.toString())
                    }
                }
                override fun onFailure(call: Call<UserDto>, t: Throwable) {
                    if (!isAdded) return
                    Toast.makeText(requireContext(), "서버와의 통신에 실패하였습니다. 네트워크 통신 상태를 확인해주세요.", Toast.LENGTH_SHORT).show()
                    Log.w("requestFail", t.toString())
                }
            })
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
