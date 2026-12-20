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
 * Wspólny formularz studenta. Dodawanie i edycja to dwie podklasy
 * ([CreateStudentActivity], [EditStudentActivity]) — różnią się tytułem,
 * danymi startowymi i wywołaniem repozytorium, reszta jest wspólna.
 */
abstract class StudentFormActivity : BaseFormActivity() {

    protected lateinit var binding: ActivityStudentFormBinding

    override val stateView by lazy { StateView(binding.state, binding.content) }
    override val saveButton get() = binding.saveButton
    override val cancelButton get() = binding.cancelButton

    @get:StringRes
    protected abstract val titleRes: Int

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupForm(binding.root, binding.toolbar, getString(titleRes))
    }

    override fun validate(): Boolean = validateAll(
        { binding.firstNameLayout.validateRequired(R.string.student_error_first_name) },
        { binding.lastNameLayout.validateRequired(R.string.student_error_last_name) },
        { binding.emailLayout.validateEmail(R.string.student_error_email) },
    )

    override val serverFields
        get() = mapOf(
            "firstName" to binding.firstNameLayout,
            "lastName" to binding.lastNameLayout,
            "email" to binding.emailLayout,
        )

    /** Jedyne ograniczenie studenta w bazie: unikalny e-mail (także wśród usuniętych). */
    override fun onConflict(): Boolean {
        binding.emailLayout.error = getString(R.string.student_error_email_taken)
        binding.emailLayout.requestFocus()
        return true
    }

    protected fun readForm(id: Long?) = Student(
        id = id,
        firstName = binding.firstNameLayout.text,
        lastName = binding.lastNameLayout.text,
        email = binding.emailLayout.text,
    )

    protected fun fillForm(student: Student) {
        binding.firstNameLayout.setText(student.firstName)
        binding.lastNameLayout.setText(student.lastName)
        binding.emailLayout.setText(student.email)
    }
}
