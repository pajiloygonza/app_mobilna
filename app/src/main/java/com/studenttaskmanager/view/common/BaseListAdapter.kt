package com.studenttaskmanager.view.common

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.studenttaskmanager.model.entity.Identifiable

/**
 * Общий адаптер списка: DiffUtil по id, нажатие на строку, ViewBinding.
 * Наследник описывает только, как создать разметку строки и как её заполнить.
 */
abstract class BaseListAdapter<T : Identifiable, VB : ViewBinding>(
    private val onItemClick: (T) -> Unit,
) : ListAdapter<T, BaseListAdapter.Holder<VB>>(IdDiffCallback()) {

    class Holder<VB : ViewBinding>(val binding: VB) : RecyclerView.ViewHolder(binding.root)

    protected abstract fun inflate(inflater: LayoutInflater, parent: ViewGroup): VB

    protected abstract fun bind(binding: VB, item: T)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder<VB> {
        val holder = Holder(inflate(LayoutInflater.from(parent.context), parent))
        holder.binding.root.setOnClickListener {
            val position = holder.bindingAdapterPosition
            if (position != RecyclerView.NO_POSITION) onItemClick(getItem(position))
        }
        return holder
    }

    override fun onBindViewHolder(holder: Holder<VB>, position: Int) {
        bind(holder.binding, getItem(position))
    }

    private class IdDiffCallback<T : Identifiable> : DiffUtil.ItemCallback<T>() {
        override fun areItemsTheSame(oldItem: T, newItem: T) = oldItem.id == newItem.id

        // Сущности — data class, у них структурное равенство.
        @SuppressLint("DiffUtilEquals")
        override fun areContentsTheSame(oldItem: T, newItem: T) = oldItem == newItem
    }
}
