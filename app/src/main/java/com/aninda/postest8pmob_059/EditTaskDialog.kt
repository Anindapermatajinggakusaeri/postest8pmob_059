package com.aninda.postest8pmob_059

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditTaskDialog(
    private val context: Context,
    private val ref: DatabaseReference,
    private val task: Task,
    private val onUpdated: () -> Unit
) {

    fun show() {

        val v = LayoutInflater.from(context).inflate(R.layout.dialog_task, null)

        val inputTitle = v.findViewById<EditText>(R.id.inputTitle)
        val inputDesc = v.findViewById<EditText>(R.id.inputDesc)
        val inputDeadline = v.findViewById<EditText>(R.id.inputDeadline)
        val tvTitle = v.findViewById<TextView>(R.id.tvDialogTitle)

        tvTitle.text = "Edit Tugas"

        // Isi data lama
        inputTitle.setText(task.title)
        inputDesc.setText(task.desc)
        inputDeadline.setText(task.deadline)

        // ===========================
        // DATE PICKER (TIDAK MUNDUR)
        // ===========================
        inputDeadline.setOnClickListener {
            val c = Calendar.getInstance()
            val dp = DatePickerDialog(
                context,
                { _, y, m, d ->
                    val cal = Calendar.getInstance()
                    cal.set(y, m, d)
                    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    inputDeadline.setText(format.format(cal.time))
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            )

            // batas tanggal
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            dp.datePicker.minDate = today.timeInMillis

            dp.show()
        }

        // ===========================
        // SHOW DIALOG
        // ===========================
        MaterialAlertDialogBuilder(context)
            .setView(v)
            .setPositiveButton("Update") { _, _ ->

                val title = inputTitle.text.toString().trim()
                val desc = inputDesc.text.toString().trim()
                val deadline = inputDeadline.text.toString().trim()

                if (title.isEmpty() || desc.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Semua form wajib diisi", Toast.LENGTH_SHORT).show()
                    show()
                    return@setPositiveButton
                }

                val updatedTask = task.copy(
                    title = title,
                    desc = desc,
                    deadline = deadline
                )

                ref.child(task.id).setValue(updatedTask)
                onUpdated()
            }
            .setNeutralButton("Hapus") { _, _ ->
                ref.child(task.id).removeValue()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
