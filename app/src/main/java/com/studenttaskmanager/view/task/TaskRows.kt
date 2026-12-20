package com.studenttaskmanager.view.task

import android.view.LayoutInflater
import android.view.ViewGroup
import com.google.android.material.card.MaterialCardView
import com.studenttaskmanager.R
import com.studenttaskmanager.databinding.ItemTaskRowBinding
import com.studenttaskmanager.model.entity.Task

/**
 * Krótkie wiersze zadań (bez RecyclerView — jest ich kilka):
 * na stronie głównej w jednej karcie, u studenta — każdy w osobnej karcie.
 */
object TaskRows {

    fun fill(
        container: ViewGroup,
        tasks: List<Task>,
        subtitle: (Task) -> String,
        separateCards: Boolean,
        onClick: (Task) -> Unit,
    ) {
        container.removeAllViews()
        val inflater = LayoutInflater.from(container.context)
        tasks.forEach { task ->
            val row = ItemTaskRowBinding.inflate(inflater, container, false)
            row.title.text = task.title
            row.subtitle.text = subtitle(task)
            row.status.setStatus(task.status)
            row.root.setOnClickListener { onClick(task) }

            if (separateCards) {
                val card = MaterialCardView(container.context).apply {
                    layoutParams = ViewGroup.MarginLayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    ).apply { bottomMargin = resources.getDimensionPixelSize(R.dimen.card_gap) }
                    addView(row.root)
                }
                container.addView(card)
            } else {
                container.addView(row.root)
            }
        }
    }
}
