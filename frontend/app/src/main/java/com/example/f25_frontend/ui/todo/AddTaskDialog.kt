package com.example.f25_frontend.ui.todo

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.example.f25_frontend.R
/*
    @Author 김소연
*/
class AddTaskDialog(
    context: Context,
    private val categoryName: String,
    private val initialTitle: String? = null,   // 값이 있으면 제목 수정 창으로 동작
    private val onConfirm: (title: String, repeat: String) -> Unit
) : Dialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_add_task)

        // ✅ 다이얼로그 크기 및 배경 설정
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.9).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setBackgroundDrawableResource(android.R.color.transparent)

        // ✅ UI 요소 참조
        val tvCategoryTitle = findViewById<TextView>(R.id.tvCategoryTitle)
        val etTaskTitle = findViewById<EditText>(R.id.etTaskTitle)
        val cbRepeatDaily = findViewById<CheckBox>(R.id.cbRepeatDaily)
        val cbRepeatWeekly = findViewById<CheckBox>(R.id.cbRepeatFriday)  // 이름이 Weekly여도 id는 Friday
        val btnAddTaskConfirm = findViewById<Button>(R.id.btnAddTaskConfirm)

        tvCategoryTitle.text = categoryName

        if (initialTitle != null) {
            findViewById<TextView>(R.id.tvDialogTitle).text = "일정 수정"
            etTaskTitle.setText(initialTitle)
            btnAddTaskConfirm.text = "수정하기"
            findViewById<TextView>(R.id.tvRepeatLabel).visibility = View.GONE
            cbRepeatDaily.visibility = View.GONE
            cbRepeatWeekly.visibility = View.GONE
        }

        // ✅ 버튼 클릭 처리
        btnAddTaskConfirm.setOnClickListener {
            val taskTitle = etTaskTitle.text.toString().trim()

            if (taskTitle.isEmpty()) {
                Toast.makeText(context, "일정명을 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val repeat = when {
                cbRepeatDaily.isChecked -> "daily"
                cbRepeatWeekly.isChecked -> "weekly"
                else -> "none"
            }
            onConfirm(taskTitle, repeat)
            dismiss()
        }
    }
}
