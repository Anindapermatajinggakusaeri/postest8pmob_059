package com.aninda.postest8pmob_059

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.aninda.postest8pmob_059.databinding.ItemTaskBinding

class TaskAdapter(
    private val list: MutableList<Task>,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onCheck: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    inner class VH(val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(
            ItemTaskBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: VH, pos: Int) {
        val t = list[pos]

        holder.b.tvTitle.text = t.title
        holder.b.tvDesc.text = t.desc
        holder.b.tvDeadline.text = t.deadline

        // MATIKAN LISTENER supaya tidak kepanggil saat bind
        holder.b.cbDone.setOnCheckedChangeListener(null)
        holder.b.cbDone.isChecked = t.isDone

        // ============================
        //   UI JIKA DONE (ABU & CORENG)
        // ============================
        if (t.isDone) {
            holder.b.root.alpha = 0.4f
            holder.b.tvTitle.paintFlags =
                holder.b.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.b.root.alpha = 1f
            holder.b.tvTitle.paintFlags =
                holder.b.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Listener checkbox
        holder.b.cbDone.setOnCheckedChangeListener { _, checked ->
            onCheck(t, checked)
        }

        // Tombol edit & delete
        holder.b.btnEdit.setOnClickListener { onEdit(t) }
        holder.b.btnDelete.setOnClickListener { onDelete(t) }
    }

    override fun getItemCount(): Int = list.size
}
