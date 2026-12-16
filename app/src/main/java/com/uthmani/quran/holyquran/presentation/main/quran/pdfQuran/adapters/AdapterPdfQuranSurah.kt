package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import com.uthmani.quran.holyquran.databinding.ItemPdfQuranBinding
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.interfaces.OnPdfQuranSurahItemClickListener

class AdapterPdfQuranSurah(private val listener: OnPdfQuranSurahItemClickListener) :
    ListAdapter<PdfQuranEntity, AdapterPdfQuranSurah.ItemViewHolder>(diffUtilIsm) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding =
            ItemPdfQuranBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        PdfQuranItemBinder.bind(holder.binding, getItem(position), listener)
    }

    class ItemViewHolder(val binding: ItemPdfQuranBinding) :
        RecyclerView.ViewHolder(binding.root)

    companion object {
        val diffUtilIsm = object : DiffUtil.ItemCallback<PdfQuranEntity>() {
            override fun areItemsTheSame(
                oldItem: PdfQuranEntity,
                newItem: PdfQuranEntity
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: PdfQuranEntity,
                newItem: PdfQuranEntity
            ): Boolean {
                return oldItem == newItem
            }
        }
    }

}
