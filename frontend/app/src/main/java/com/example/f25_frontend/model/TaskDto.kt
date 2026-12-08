package com.example.f25_frontend.model

import java.time.LocalDate
/*
    @Author 김소연, 조수연
*/
data class TaskDto(
    val title: String,
    val date: LocalDate,      // 날짜별 일정 관리
    var isDone: Boolean = false,
    var categoryDto: CategoryDto,
    val id: String = "",          // 서버 문서 ID
    val dueDate: String = "",     // 서버에 저장된 마감일 (반복 일정은 date와 다를 수 있음)
    val repeat: String = "none"
)
