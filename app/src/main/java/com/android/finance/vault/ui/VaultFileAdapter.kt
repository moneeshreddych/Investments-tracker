package com.android.finance.vault.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.android.finance.R
import com.android.finance.vault.model.VaultDocument
import java.text.DateFormat
import java.util.Date

class VaultFileAdapter(
    private val onOpen: (VaultDocument) -> Unit,
    private val onDelete: (VaultDocument) -> Unit,
) : ListAdapter<VaultDocument, VaultFileAdapter.VaultFileViewHolder>(DiffCallback) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VaultFileViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_vault_file, parent, false)
        return VaultFileViewHolder(view, onOpen, onDelete)
    }

    override fun onBindViewHolder(holder: VaultFileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class VaultFileViewHolder(
        itemView: View,
        private val onOpen: (VaultDocument) -> Unit,
        private val onDelete: (VaultDocument) -> Unit,
    ) : RecyclerView.ViewHolder(itemView) {
        private val icon: ImageView = itemView.findViewById(R.id.vaultFileIcon)
        private val title: TextView = itemView.findViewById(R.id.vaultFileTitle)
        private val subtitle: TextView = itemView.findViewById(R.id.vaultFileSubtitle)
        private val delete: ImageButton = itemView.findViewById(R.id.vaultFileDelete)

        fun bind(document: VaultDocument) {
            title.text = document.title.ifBlank { document.fileName }
            subtitle.text = "${document.fileType.label} - ${DateFormat.getDateInstance().format(Date(document.uploadedAt))}"
            icon.setImageResource(
                when (document.fileType) {
                    com.android.finance.vault.model.VaultFileType.PDF -> android.R.drawable.ic_menu_upload
                    com.android.finance.vault.model.VaultFileType.IMAGE -> android.R.drawable.ic_menu_gallery
                    com.android.finance.vault.model.VaultFileType.VIDEO -> android.R.drawable.ic_media_play
                    else -> android.R.drawable.ic_menu_save
                }
            )
            itemView.setOnClickListener { onOpen(document) }
            delete.setOnClickListener { onDelete(document) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<VaultDocument>() {
        override fun areItemsTheSame(oldItem: VaultDocument, newItem: VaultDocument): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: VaultDocument, newItem: VaultDocument): Boolean = oldItem == newItem
    }
}
