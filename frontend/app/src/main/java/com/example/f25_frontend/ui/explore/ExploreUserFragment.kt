package com.example.f25_frontend.ui.explore

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.f25_frontend.MyApplication
import com.example.f25_frontend.R
import com.example.f25_frontend.databinding.FragmentExploreUserBinding
import com.example.f25_frontend.model.CategoryDto
import com.example.f25_frontend.model.UserDto
import com.example.f25_frontend.model.toCategoryDtos
import com.example.f25_frontend.adapter.WeekAdapter
import com.example.f25_frontend.adapter.ExploreUserCategoryAdapter
import com.example.f25_frontend.utils.ApiClient
import com.example.f25_frontend.utils.RetrofitUtil
import com.example.f25_frontend.viewmodel.ExploreUserViewModel
import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.DayOfWeek
import java.time.LocalDate

/*
    @Author 조수연
    유저 상세 탐색 기능 - 화면
*/
@Suppress("DEPRECATION")
class ExploreUserFragment : Fragment() {
    private lateinit var weekRecyclerView: RecyclerView
    private lateinit var tvMonthYear: TextView
    private lateinit var btnPrevWeek: ImageButton
    private lateinit var btnNextWeek: ImageButton
    private lateinit var categoryRecyclerView: RecyclerView
    private lateinit var categoryProgressContainer: LinearLayout
    private lateinit var tvSelectedDateProgress: TextView

    private lateinit var weekAdapter: WeekAdapter
    private lateinit var categoryAdapter: ExploreUserCategoryAdapter

    private lateinit var userId: String
    private var selectedDate: LocalDate = LocalDate.now()
    private var currentWeekStart: LocalDate = LocalDate.now().with(DayOfWeek.MONDAY)

    private var _binding: FragmentExploreUserBinding? = null
    private val binding get() = _binding!!
    private val exploreUserViewModel: ExploreUserViewModel by activityViewModels()

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreUserBinding.inflate(inflater, container, false)
        return binding.root
    }
//    유저 정보 데이터 바인딩 함수
    fun initUserInfoLayout(user: UserDto){
        /*백엔드 이미지 업로드 미구현으로 주석 처리
        binding.imgProfile.setImageURI(Uri.parse(user.profileImage))*/
        binding.tvUserName.text=user.userName
        binding.tvUserId.text=user.id
        binding.tvFollowing.text="팔로잉 "+user.following?.size

        renderFollowState(user)
    }
//    팔로워 수와 버튼을 현재 팔로워 목록 기준으로 한 번에 그린다.
    @SuppressLint("SetTextI18n")
    private fun renderFollowState(user: UserDto){
        arguments?.putSerializable("exploreUser", user)
        val followers = user.followers.orEmpty()
        val isFollowing = MyApplication.prefs.getString("id") in followers
        binding.tvFollower.text = "팔로워 " + followers.size
        binding.btnFollow.text = if (isFollowing) "팔로잉 중" else "팔로우 하기"
        binding.btnFollow.setOnClickListener{
            if (isFollowing) actionUnFollow(user) else actionFollow(user)
        }
    }
    private fun actionFollow(user: UserDto) {
        val service: RetrofitUtil = ApiClient.getAuthApiClient().create(RetrofitUtil::class.java)
        service.follow(user.id)
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(
                    call: Call<JsonElement>,
                    response: Response<JsonElement>
                ) {
                    if (_binding == null) return
                    if (response.code() == 200) {
                        renderFollowState(user.copy(followers = user.followers.orEmpty() + MyApplication.prefs.getString("id")))
                    } else if (response.code() == 400) {
                        /* 백엔드로부터 statusCode 및 message 반환 요청하였으나 엔드포인트 수정이 되지 않음*/
                        Toast.makeText(requireContext(), response.message().toString(), Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "서버와의 통신에 실패하였습니다.", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    Toast.makeText(requireContext(), "서버와의 통신에 실패하였습니다.", Toast.LENGTH_SHORT).show()
                }
            })
    }
    private fun actionUnFollow(user:UserDto){
        val service: RetrofitUtil = ApiClient.getAuthApiClient().create(RetrofitUtil::class.java)
        service.unFollow(user.id)
            .enqueue(object : Callback<JsonElement> {
                override fun onResponse(
                    call: Call<JsonElement>,
                    response: Response<JsonElement>
                ) {
                    if (_binding == null) return
                    if(response.code()==200){
                        renderFollowState(user.copy(followers = user.followers.orEmpty() - MyApplication.prefs.getString("id")))
                    }
                    else if(response.code()==400){
                        /* 백엔드로부터 statusCode 및 message 반환 요청하였으나 엔드포인트 수정이 되지 않음*/
                        Toast.makeText(requireContext(), response.message().toString(), Toast.LENGTH_SHORT).show()
                    }
                    else{
                        Toast.makeText(requireContext(), "서버와의 통신에 실패하였습니다.", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    Toast.makeText(requireContext(), "서버와의 통신에 실패하였습니다.", Toast.LENGTH_SHORT).show()
                }
            })
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val user: UserDto = arguments?.getSerializable("exploreUser") as UserDto
        userId = user.id
        weekRecyclerView = view.findViewById(R.id.weekRecyclerView)
        tvMonthYear = view.findViewById(R.id.tvMonthYear)
        btnPrevWeek = view.findViewById(R.id.btnPrevWeek)
        btnNextWeek = view.findViewById(R.id.btnNextWeek)
        categoryRecyclerView = view.findViewById(R.id.categoryRecyclerView)
        categoryProgressContainer = view.findViewById(R.id.categoryProgressContainer)
        tvSelectedDateProgress = view.findViewById(R.id.tvSelectedDateProgress)

        setupWeekView()
        setupCategoryList()

        exploreUserViewModel.updateUser(user)
        initUserInfoLayout(user)

        selectDate(selectedDate)

        btnPrevWeek.setOnClickListener { shiftWeek(-1) }
        btnNextWeek.setOnClickListener { shiftWeek(1) }
    }

    @SuppressLint("SetTextI18n")
    private fun setupWeekView() {
        val weekList = (0 until 7).map { currentWeekStart.plusDays(it.toLong()) }
        tvMonthYear.text = "${currentWeekStart.year}년 ${currentWeekStart.monthValue}월"
        val screenWidth = resources.displayMetrics.widthPixels

        weekAdapter = WeekAdapter(weekList, screenWidth) { date -> selectDate(date) }

        weekRecyclerView.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        weekRecyclerView.adapter = weekAdapter
    }

    private fun setupCategoryList() {
        categoryAdapter = ExploreUserCategoryAdapter(
            categories = emptyList(),
            selectedDate = selectedDate,
            onAddTaskClick = { },
            onTaskChecked = { },
            onTaskDeleted = { }
        )

        categoryRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        categoryRecyclerView.adapter = categoryAdapter
    }

    private fun shiftWeek(weeks: Long) {
        currentWeekStart = currentWeekStart.plusWeeks(weeks)
        setupWeekView()
        selectDate(currentWeekStart)
    }

//    내 화면의 선택 날짜와 섞이지 않도록 이 화면은 날짜를 따로 관리한다.
    private fun selectDate(date: LocalDate) {
        selectedDate = date
        weekAdapter.updateSelectedDate(date)
        categoryAdapter.updateSelectedDate(date)
        showSchedule(emptyList())
        loadSchedule(date)
    }

//    해당 사용자의 카테고리와 할 일을 서버에서 조회
    private fun loadSchedule(date: LocalDate) {
        val service: RetrofitUtil = ApiClient.getAuthApiClient().create(RetrofitUtil::class.java)
        service.getCategory(userId).handle { categories ->
            service.getTasks(userId, date.toString()).handle { todos ->
                if (date == selectedDate) showSchedule(toCategoryDtos(categories, todos, date))
            }
        }
    }

    private fun <T> Call<T>.handle(onSuccess: (T) -> Unit) {
        enqueue(object : Callback<T> {
            override fun onResponse(call: Call<T>, response: Response<T>) {
                if (_binding == null) return
                val body = response.body()
                if (response.isSuccessful && body != null) onSuccess(body)
                else Toast.makeText(requireContext(), "일정을 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
            }
            override fun onFailure(call: Call<T>, t: Throwable) {
                if (_binding == null) return
                Toast.makeText(requireContext(), "서버와의 통신에 실패하였습니다.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showSchedule(categories: List<CategoryDto>) {
        categoryAdapter.updateCategories(categories)
        updateCategoryProgress(categories)
    }

    @SuppressLint("SetTextI18n")
    private fun updateCategoryProgress(categories: List<CategoryDto>) {
        categoryProgressContainer.removeAllViews()

        // 전체 목표 달성률 계산
        val totalTasks = categories.sumOf { it.tasksByDate[selectedDate]?.size ?: 0 }
        val doneTasks = categories.sumOf { it.tasksByDate[selectedDate]?.count { it -> it.isDone } ?: 0 }

        if (totalTasks > 0) {
            val percent = (doneTasks * 100) / totalTasks
            tvSelectedDateProgress.text = "${selectedDate.dayOfMonth}일의 목표 달성률 ${percent}%"
            tvSelectedDateProgress.setTextColor(Color.BLACK)
        } else {
            tvSelectedDateProgress.text = "${selectedDate.dayOfMonth}일은 등록된 일정이 없습니다"
            tvSelectedDateProgress.setTextColor(Color.GRAY)
        }

        for (category in categories) {
            val tasks = category.tasksByDate[selectedDate] ?: emptyList()
            if (tasks.isEmpty()) continue

            val done = tasks.count { it.isDone }
            val percent = (done * 100) / tasks.size

            val progressLayout = LayoutInflater.from(context)
                .inflate(R.layout.item_category_progress, categoryProgressContainer, false)

            val tvName = progressLayout.findViewById<TextView>(R.id.tvCategoryName)
            val progressBar = progressLayout.findViewById<ProgressBar>(R.id.progressBar)
            val tvPercent = progressLayout.findViewById<TextView>(R.id.tvProgressPercent)

            tvName.text = category.name
            tvName.setTextColor(category.color)

            progressBar.progress = percent
            progressBar.progressTintList = ColorStateList.valueOf(category.color) // ✅ 색상 적용
            tvPercent.text = "$percent%"
            tvPercent.setTextColor(category.color)

            categoryProgressContainer.addView(progressLayout)
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
