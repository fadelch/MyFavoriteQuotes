package com.example.myfavoritequotes.base.extensions

import android.content.Context
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.myfavoritequotes.R
import android.content.Intent
import android.content.ActivityNotFoundException
import androidx.core.net.toUri
fun AppCompatActivity.showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

fun Fragment.showToast(message: String) {
    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
}
fun Fragment.showConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit
) {

    val dialogContext = context ?: return

    MaterialAlertDialogBuilder(dialogContext)
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton(R.string.delete) { _, _ ->
            onConfirm()
        }
        .setNegativeButton(R.string.cancel) { dialog, _ ->
            dialog.dismiss()
        }
        .show()
}
fun Fragment.showQuoteDialog(
    quote: String,
    author: String
) {

    val dialogContext = context ?: return

    MaterialAlertDialogBuilder(dialogContext)
        .setTitle(author)
        .setMessage(quote)
        .setPositiveButton(R.string.close) { dialog, _ ->

            dialog.dismiss()

        }
        .show()
}

fun Fragment.openWebsite(url: String) {

    val fragmentContext = context ?: return

    try {

        val intent = Intent(
            Intent.ACTION_VIEW,
            url.toUri()
        )

        fragmentContext.startActivity(intent)

    } catch (e: ActivityNotFoundException) {

        showToast(getString(R.string.browser_error))

    }
}