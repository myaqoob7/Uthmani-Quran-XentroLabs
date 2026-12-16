package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters

import android.util.TypedValue
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.databinding.ItemPdfQuranBinding
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener

/** One saved page: where it is in the Mushaf, with the Surah it belongs to. */
data class BookmarkItem(
    val page: Int,
    val juz: Int,
    val surahName: String,
    val surahArabicName: String
)

/** The bookmarked pages, opened on tap and removed with the bookmark button. */
class AdapterPdfQuranBookmark(
    private val onOpen: (BookmarkItem) -> Unit,
    private val onRemove: (BookmarkItem) -> Unit
) : ListAdapter<BookmarkItem, AdapterPdfQuranBookmark.ViewHolder>(diffUtil) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemPdfQuranBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.binding.root.context
        holder.binding.apply {
            mtvCount.text = item.page.toString()
            // Page numbers have up to three digits, smaller than a Surah number to fit the star
            mtvCount.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                context.resources.getDimension(com.intuit.ssp.R.dimen._8ssp)
            )
            mtvTitle.text = item.surahName
            mtvSubtitle.text = context.getString(R.string.juz_page, item.juz, item.page)
            suraParaArabicText.text = item.surahArabicName
            btnFavorite.setImageResource(R.drawable.ic_bookmark_filled)
            btnFavorite.contentDescription = context.getString(R.string.remove_bookmark)
            this.item.setOnRapidClickSafeListener { onOpen(item) }
            btnFavorite.setOnClickListener { onRemove(item) }
        }
    }

    class ViewHolder(val binding: ItemPdfQuranBinding) : RecyclerView.ViewHolder(binding.root)

    companion object {
        private val diffUtil = object : DiffUtil.ItemCallback<BookmarkItem>() {
            override fun areItemsTheSame(oldItem: BookmarkItem, newItem: BookmarkItem) =
                oldItem.page == newItem.page

            override fun areContentsTheSame(oldItem: BookmarkItem, newItem: BookmarkItem) =
                oldItem == newItem
        }
    }
}
