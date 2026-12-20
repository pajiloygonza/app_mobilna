package com.studenttaskmanager.view.common

import android.content.Context
import android.text.Html
import android.text.Spanned
import android.text.TextUtils
import android.view.LayoutInflater
import androidx.annotation.StringRes
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.studenttaskmanager.databinding.DialogArchiveBinding
import com.studenttaskmanager.databinding.DialogHardDeleteBinding

/**
 * Dialogi usuwania z projektu:
 * 1) miękkie — „Przenieść do archiwum?” z linkiem „Usuń trwale…”,
 * 2) trwałe — ostrzeżenie, checkbox „Rozumiem…”, czerwony przycisk aktywny dopiero po zaznaczeniu.
 */
object DeleteDialogs {

    fun showArchive(
        context: Context,
        message: CharSequence,
        onArchive: () -> Unit,
        onDeleteForever: () -> Unit,
    ) {
        val binding = DialogArchiveBinding.inflate(LayoutInflater.from(context))
        binding.message.text = message
        val dialog = MaterialAlertDialogBuilder(context).setView(binding.root).create()
        binding.confirmButton.setOnClickListener { dialog.dismiss(); onArchive() }
        binding.cancelButton.setOnClickListener { dialog.dismiss() }
        binding.deleteForeverButton.setOnClickListener { dialog.dismiss(); onDeleteForever() }
        dialog.show()
    }

    fun showHardDelete(context: Context, message: CharSequence, onConfirm: () -> Unit) {
        val binding = DialogHardDeleteBinding.inflate(LayoutInflater.from(context))
        binding.message.text = message
        binding.confirmCheckbox.setOnCheckedChangeListener { _, checked -> binding.confirmButton.isEnabled = checked }
        val dialog = MaterialAlertDialogBuilder(context).setView(binding.root).create()
        binding.confirmButton.setOnClickListener { dialog.dismiss(); onConfirm() }
        binding.cancelButton.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    /** Tekst z zasobu z pogrubioną nazwą; nazwa jest escapowana, więc nie wstrzyknie HTML. */
    fun boldName(context: Context, @StringRes res: Int, name: String, vararg more: Any): Spanned =
        Html.fromHtml(context.getString(res, TextUtils.htmlEncode(name), *more), Html.FROM_HTML_MODE_LEGACY)
}
