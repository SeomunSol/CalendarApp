package com.example.f25_frontend.model

import android.graphics.Color
import com.google.gson.annotations.SerializedName
import java.time.LocalDate
/*
    서버(JSON)와 주고받는 형식. 화면에서 쓰는 CategoryDto, TaskDto와 서로 변환한다.
    Gson은 null 필드를 보내지 않으므로, 수정 요청에서 생략한 값은 서버에 그대로 남는다.
*/
data class CategoryRequest(
    @SerializedName("id") val id: String = "",
    @SerializedName("name") val name: String,
    @SerializedName("color") val color: String
)

data class CategoryResponse(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("color") val color: String
)

data class TodoRequest(
    @SerializedName("id") val id: String = "",
    @SerializedName("name") val name: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("duedate") val dueDate: String,
    @SerializedName("repeat") val repeat: String? = null,
    @SerializedName("checked") val checked: String? = null
)

data class TodoResponse(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("duedate") val dueDate: String,
    @SerializedName("repeat") val repeat: String?,
    @SerializedName("checked") val checked: String?
)

// 서버는 색상을 "#RRGGBB" 문자열로, 화면은 Int로 다룬다.
fun colorToHex(color: Int): String = String.format("#%06X", 0xFFFFFF and color)

private fun hexToColor(hex: String): Int =
    try {
        Color.parseColor(hex)
    } catch (e: IllegalArgumentException) {
        Color.GRAY
    }

// 카테고리 목록과 해당 날짜의 할 일 목록을 화면 모델 하나로 합친다.
fun toCategoryDtos(
    categories: List<CategoryResponse>,
    todos: List<TodoResponse>,
    date: LocalDate
): List<CategoryDto> = categories.map { response ->
    val category = CategoryDto(
        id = response.id, userId = "", name = response.name, color = hexToColor(response.color)
    )
    category.tasksByDate[date] = todos.filter { it.categoryId == response.id }.map {
        TaskDto(
            title = it.name,
            date = date,
            isDone = it.checked == "true",
            categoryDto = category,
            id = it.id,
            dueDate = it.dueDate,
            repeat = it.repeat ?: "none"
        )
    }.toMutableList()
    category
}
