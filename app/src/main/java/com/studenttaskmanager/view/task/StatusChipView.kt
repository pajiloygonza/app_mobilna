package com.studenttaskmanager.view.task

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import com.studenttaskmanager.R
import com.studenttaskmanager.model.entity.TaskStatus

/** Chip statusu 28dp: ikona + tekst na kolorowym kontenerze. */
class StatusChipView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : AppCompatTextView(context, attrs) {

    init {
        val dp = resources.displayMetrics.density
        gravity = Gravity.CENTER_VERTICAL
        minHeight = (28 * dp).toInt()
        setPadding((10 * dp).toInt(), 0, (12 * dp).toInt(), 0)
        compoundDrawablePadding = (4 * dp).toInt()
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        setBackgroundResource(R.drawable.bg_chip)
        maxLines = 1
        if (isInEditMode) setStatus(TaskStatus.IN_PROGRESS)
    }

    fun setStatus(status: TaskStatus) {
        val content = ContextCompat.getColor(context, status.contentColorRes)
        setText(status.labelRes)
        setTextColor(content)
        backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, status.containerColorRes))

        val icon = ContextCompat.getDrawable(context, status.iconRes)?.mutate()
        val size = (14 * resources.displayMetrics.density).toInt()
        icon?.setBounds(0, 0, size, size)
        setCompoundDrawablesRelative(icon, null, null, null)
        TextViewCompat.setCompoundDrawableTintList(this, ColorStateList.valueOf(content))
    }
}
