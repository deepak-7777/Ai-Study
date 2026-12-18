package com.aistudyos.app.presentation.material

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.aistudyos.app.databinding.ItemMaterialBinding
import com.aistudyos.app.domain.model.Material

class MaterialAdapter(
    private val onClick: (Material) -> Unit,
    private val onLongClick: (View, Material) -> Unit
) : RecyclerView.Adapter<MaterialAdapter.VH>() {

    private val list = mutableListOf<Material>()

    fun submitList(newList: List<Material>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemMaterialBinding) :
        RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VH {
        return VH(
            ItemMaterialBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(
        holder: VH,
        position: Int
    ) {

        val item = list[position]

        holder.b.tvTitle.text = item.title
        holder.b.tvType.text = item.type.toString()

        // 📌 Pin icon
        holder.b.ivPinned.isVisible = item.isPinned

        // Click
        holder.b.root.setOnClickListener {
            onClick(item)
        }

        // Long Click
        holder.b.root.setOnLongClickListener {
            onLongClick(it, item)
            true
        }
    }

    override fun getItemCount() = list.size
}