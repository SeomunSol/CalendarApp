package com.example.f25_frontend.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.f25_frontend.model.CategoryDto
import com.example.f25_frontend.model.CategoryRequest
import com.example.f25_frontend.model.TaskDto
import com.example.f25_frontend.model.TodoRequest
import com.example.f25_frontend.model.colorToHex
import com.example.f25_frontend.model.toCategoryDtos
import com.example.f25_frontend.utils.ApiClient
import com.example.f25_frontend.utils.RetrofitUtil
import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
/*
    @Author 김소연
    데이터의 원본은 서버이며, 변경 요청 후에는 다시 조회해 화면을 갱신한다.
*/
class CategoryViewModel : ViewModel() {

    private val service: RetrofitUtil
        get() = ApiClient.getAuthApiClient().create(RetrofitUtil::class.java)

    private val _selectedDate = MutableLiveData<LocalDate>(LocalDate.now())
    val selectedDate: LiveData<LocalDate> get() = _selectedDate

    private val _categoriesForSelectedDate = MutableLiveData<List<CategoryDto>>(emptyList())
    val categoriesForSelectedDate: LiveData<List<CategoryDto>> get() = _categoriesForSelectedDate

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    // 로그아웃 시 이전 계정의 데이터를 비운다.
    fun clear() {
        _selectedDate.value = LocalDate.now()
        _categoriesForSelectedDate.value = emptyList()
        _errorMessage.value = null
    }

    fun errorShown() {
        _errorMessage.value = null
    }

    fun updateSelectedDate(date: LocalDate) {
        _selectedDate.value = date
        refresh()
    }

    // 선택한 날짜의 카테고리와 할 일을 서버에서 다시 읽는다.
    fun refresh() {
        val date = _selectedDate.value ?: return
        service.getMyCategories().handle { categories ->
            service.getMyTasks(date.toString()).handle { todos ->
                // 응답을 기다리는 동안 날짜가 바뀌었으면 버린다.
                if (date == _selectedDate.value) {
                    _categoriesForSelectedDate.value = toCategoryDtos(categories, todos, date)
                }
            }
        }
    }

    fun addCategory(name: String, color: Int) =
        service.addCategory(CategoryRequest(name = name, color = colorToHex(color))).thenRefresh()

    fun updateCategory(category: CategoryDto, name: String, color: Int) =
        service.updateCategory(category.id, CategoryRequest(name = name, color = colorToHex(color))).thenRefresh()

    fun deleteCategory(category: CategoryDto) =
        service.deleteCategory(category.id).thenRefresh()

    fun addTask(category: CategoryDto, title: String, repeat: String) {
        val date = _selectedDate.value ?: return
        service.addTasks(
            TodoRequest(name = title, categoryId = category.id, dueDate = date.toString(), repeat = repeat)
        ).thenRefresh()
    }

    // 제목만 바꾼다. 완료 여부와 반복 설정은 보내지 않아 서버 값이 유지된다.
    fun renameTask(task: TaskDto, title: String) =
        service.updateTodo(
            task.id, TodoRequest(name = title, categoryId = task.categoryDto.id, dueDate = task.dueDate)
        ).thenRefresh()

    fun toggleTask(task: TaskDto) =
        service.patchTodo(task.id).thenRefresh()

    fun removeTask(task: TaskDto) =
        service.deleteTodo(task.id).thenRefresh()

    // 실패해도 다시 조회해 화면(체크박스 등)을 서버 상태로 되돌린다.
    private fun Call<JsonElement>.thenRefresh() = handle(onError = { refresh() }) { refresh() }

    private fun <T> Call<T>.handle(onError: () -> Unit = {}, onSuccess: (T) -> Unit) {
        enqueue(object : Callback<T> {
            override fun onResponse(call: Call<T>, response: Response<T>) {
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    onSuccess(body)
                } else {
                    Log.w("CategoryViewModel", "HTTP ${response.code()}")
                    _errorMessage.value = "요청에 실패했습니다."
                    onError()
                }
            }

            override fun onFailure(call: Call<T>, t: Throwable) {
                Log.w("CategoryViewModel", t.toString())
                _errorMessage.value = "서버와의 통신에 실패하였습니다."
                onError()
            }
        })
    }
}
