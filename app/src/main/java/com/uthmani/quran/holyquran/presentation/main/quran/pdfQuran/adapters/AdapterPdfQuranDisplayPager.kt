package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.utils.views.QuranReaderView
import com.uthmani.quran.holyquran.presentation.main.quran.utils.UthmaniMushaf

class AdapterPdfQuranDisplayPager(
    private val pages: List<Int>,
    private val onTapCallback: () -> Unit,
) : RecyclerView.Adapter<AdapterPdfQuranDisplayPager.QuranViewHolder>() {

    inner class QuranViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val readerView: QuranReaderView =
            itemView.findViewById(R.id.photoView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuranViewHolder {
        val view =
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_quran_page, parent, false)
        return QuranViewHolder(view)
    }

    override fun getItemCount(): Int = pages.size

    override fun onBindViewHolder(holder: QuranViewHolder, position: Int) {
        val mPosition = holder.bindingAdapterPosition
        if (mPosition == RecyclerView.NO_POSITION) return
        // Pages ship inside the APK (install-time asset pack), read straight from assets.
        val assetUri = "file:///android_asset/" + UthmaniMushaf.pageAssetPath(pages[mPosition])

        holder.readerView.clearColorFilter()
        holder.readerView.setImage(assetUri)
        holder.readerView.setOnReaderTapListener {
            onTapCallback()
        }
    }
}
