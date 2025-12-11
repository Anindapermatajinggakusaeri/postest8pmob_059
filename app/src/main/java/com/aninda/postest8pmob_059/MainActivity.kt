package com.aninda.postest8pmob_059

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.aninda.postest8pmob_059.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var ref: DatabaseReference
    private lateinit var adapter: TaskAdapter
    private val list = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        ref = FirebaseDatabase.getInstance().getReference("tasks")

        b.rvTasks.layoutManager = LinearLayoutManager(this)

        adapter = TaskAdapter(
            list,
            onEdit = {
                EditTaskDialog(this, ref, it) {
                    showCustomSnackbar("Tugas diperbarui")
                }.show()
            },
            onDelete = {
                ref.child(it.id).removeValue()
                showCustomSnackbar("Tugas dihapus")
            },
            onCheck = { task, checked ->
                if (task.id.isBlank()) return@TaskAdapter

                ref.child(task.id).child("isDone").setValue(checked)

                // Urutkan ulang
                list.sortBy { it.isDone }

                // FIX: notifyDataSetChanged() tidak boleh dipanggil langsung!
                b.rvTasks.post {
                    adapter.notifyDataSetChanged()
                }

                showCustomSnackbar(
                    if (checked) "Tugas diselesaikan" else "Tugas belum selesai"
                )
            }
        )

        b.rvTasks.adapter = adapter
        b.fabAdd.setOnClickListener { AddTaskDialog(this, ref).show() }

        loadData()
    }

    private fun loadData() {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {

                list.clear()
                for (d in snap.children) {
                    val task = d.getValue(Task::class.java)
                    if (task != null) {
                        task.id = d.key ?: ""   // Anti null ID
                        list.add(task)
                    }
                }

                list.sortBy { it.isDone }
                adapter.notifyDataSetChanged()

                b.emptyLayout.visibility =
                    if (list.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // ==============================
    // Custom Snackbar
    // ==============================
    private fun showCustomSnackbar(message: String) {
        val view = LayoutInflater.from(this).inflate(R.layout.snackbar_custom, null)
        val text = view.findViewById<TextView>(R.id.snackbarText)
        val icon = view.findViewById<ImageView>(R.id.snackbarIcon)

        text.text = message

        when {
            message.contains("hapus", true) ->
                icon.setImageResource(android.R.drawable.ic_menu_delete)

            else ->
                icon.setImageResource(R.drawable.ic_snackbar_success)
        }

        val snackbar = Snackbar.make(b.root, "", Snackbar.LENGTH_SHORT)
        val layout = snackbar.view as Snackbar.SnackbarLayout

        layout.setPadding(0, 0, 0, 0)
        layout.setBackgroundColor(Color.TRANSPARENT)
        layout.removeAllViews()
        layout.addView(view)

        snackbar.show()
    }
}
