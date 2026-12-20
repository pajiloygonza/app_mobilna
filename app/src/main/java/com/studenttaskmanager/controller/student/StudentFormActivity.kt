package com.studenttaskmanager.controller.student

import android.os.Bundle
import androidx.annotation.StringRes
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseFormActivity
import com.studenttaskmanager.databinding.ActivityStudentFormBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.setText
import com.studenttaskmanager.view.common.text
import com.studenttaskmanager.view.common.validateAll
import com.studenttaskmanager.view.common.validateEmail
import com.studenttaskmanager.view.common.validateRequired

/**
 * Общая форма студента. Создание и редактирование — два наследника
 * ([CreateStudentActivity], [EditStudentActivity]): у них разные заголовок,
 * начальные данные и вызов репозитория, всё остальное общее.
 */
abstract class StudentFormActivity : BaseFormActivity() {

    protected lateinit var binding: ActivityStudentFormBinding

    override val stateView by lazy { StateView(binding.state, binding.content) }
    override val saveButton get() = binding.saveButton
    override val savedMessageRes = R.string.student_saved

    @get:StringRes
    protected abstract val titleRes: Int

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentFormBinding.inflate(layoutInflater)
        setContentRoot(binding.root, binding.appBar.toolbar, getString(titleRes))
        setupForm()
    }

    override fun validate(): Boolean = validateAll(
        binding.firstNameLayout::validateRequired,
        binding.lastNameLayout::validateRequired,
        binding.emailLayout::validateEmail,
        binding.groupLayout::validateRequired,
    )

    protected fun readForm(id: Long?) = Student(
        id = id,
        firstName = binding.firstNameLayout.text,
        lastName = binding.lastNameLayout.text,
        email = binding.emailLayout.text,
        group = binding.groupLayout.text,
    )

    protected fun fillForm(student: Student) {
        binding.firstNameLayout.setText(student.firstName)
        binding.lastNameLayout.setText(student.lastName)
        binding.emailLayout.setText(student.email)
        binding.groupLayout.setText(student.group)
    }
}
