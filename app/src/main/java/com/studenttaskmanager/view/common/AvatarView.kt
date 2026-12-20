package com.studenttaskmanager.view.common

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import com.studenttaskmanager.R
import com.studenttaskmanager.model.entity.Student

/**
 * Okrągły awatar z inicjałami. Kolor zależy od id studenta,
 * więc ten sam student ma ten sam kolor na każdym ekranie.
 */
class AvatarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : AppCompatTextView(context, attrs) {

    init {
        gravity = Gravity.CENTER
        maxLines = 1
        setBackgroundResource(R.drawable.bg_circle)
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        setTextSize(TypedValue.COMPLEX_UNIT_PX, h * 0.4f)
    }

    fun setStudent(student: Student?) {
        text = student?.initials.orEmpty()
        val (bg, fg) = PALETTE[Math.floorMod((student?.id ?: 1L) - 1, PALETTE.size.toLong()).toInt()]
        backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, bg))
        setTextColor(ContextCompat.getColor(context, fg))
    }

    private companion object {
        val PALETTE = listOf(
            R.color.avatar_1_bg to R.color.avatar_1_fg,
            R.color.avatar_2_bg to R.color.avatar_2_fg,
            R.color.avatar_3_bg to R.color.avatar_3_fg,
            R.color.avatar_4_bg to R.color.avatar_4_fg,
            R.color.avatar_5_bg to R.color.avatar_5_fg,
            R.color.avatar_6_bg to R.color.avatar_6_fg,
        )
    }
}
