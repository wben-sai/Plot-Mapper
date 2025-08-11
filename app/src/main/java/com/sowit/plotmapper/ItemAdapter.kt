package com.sowit.plotmapper

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.sowit.plotmapper.db.PlotEntity

class ItemAdapter(private val itemList: List<PlotEntity>, private val onItemDelete: (PlotEntity) -> Unit, private val onSelect: (PlotEntity) -> Unit) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    inner class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtId: TextView = itemView.findViewById(R.id.txtId)
        val txtTitle: TextView = itemView.findViewById(R.id.txtTitle)
        private val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)

        init {
            btnDelete.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemDelete(itemList[position])
                }
            }
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onSelect(itemList[position])
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_row, parent, false)
        return ItemViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = itemList[position]
        holder.txtId.text = "ID : ${item.id}"
        holder.txtTitle.text = "title : ${item.title}"
    }

    override fun getItemCount(): Int = itemList.size
}