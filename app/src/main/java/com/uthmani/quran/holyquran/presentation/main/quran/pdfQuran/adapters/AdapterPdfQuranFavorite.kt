package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.uthmani.quran.holyquran.databinding.ItemPdfQuranBinding
import com.uthmani.quran.holyquran.databinding.ItemPdfQuranHeaderBinding
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.interfaces.OnPdfQuranSurahItemClickListener
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.sealed.PdfQuranListItem

class AdapterPdfQuranFavorite(
    private val listener: OnPdfQuranSurahItemClickListener,
) : ListAdapter<PdfQuranListItem, RecyclerView.ViewHolder>(diffUtil) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(ItemPdfQuranHeaderBinding.inflate(inflater, parent, false))
        } else {
            ItemViewHolder(ItemPdfQuranBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is PdfQuranListItem.Header -> (holder as HeaderViewHolder).binding.mtvTitle.text =
                item.title

            is PdfQuranListItem.ItemPdf -> PdfQuranItemBinder.bind(
                (holder as ItemViewHolder).binding, item.entity, listener
            )
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is PdfQuranListItem.Header -> TYPE_HEADER
            is PdfQuranListItem.ItemPdf -> TYPE_ITEM
        }
    }

    class HeaderViewHolder(val binding: ItemPdfQuranHeaderBinding) :
        RecyclerView.ViewHolder(binding.root)

    class ItemViewHolder(val binding: ItemPdfQuranBinding) :
        RecyclerView.ViewHolder(binding.root)

    companion object {
        const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1

        val diffUtil = object : DiffUtil.ItemCallback<PdfQuranListItem>() {
            override fun areItemsTheSame(
                oldItem: PdfQuranListItem,
                newItem: PdfQuranListItem
            ): Boolean {
                return when {
                    oldItem is PdfQuranListItem.Header && newItem is PdfQuranListItem.Header ->
                        oldItem.title == newItem.title

                    oldItem is PdfQuranListItem.ItemPdf && newItem is PdfQuranListItem.ItemPdf ->
                        oldItem.entity.id == newItem.entity.id

                    else -> false
                }
            }

            override fun areContentsTheSame(
                oldItem: PdfQuranListItem,
                newItem: PdfQuranListItem
            ): Boolean {
                return oldItem == newItem
            }
        }

    }

}
