package com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.adapters

import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.usecase.PdfQuranUsecase
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity
import com.uthmani.quran.holyquran.databinding.ItemPdfQuranBinding
import com.uthmani.quran.holyquran.presentation.main.quran.pdfQuran.interfaces.OnPdfQuranSurahItemClickListener
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener

/**
 * Shared row binding for Surah, Juz and Favorite lists.
 */
internal object PdfQuranItemBinder {

    private val pdfQuranUsecase = PdfQuranUsecase()

    fun bind(
        binding: ItemPdfQuranBinding,
        currentItem: PdfQuranEntity,
        listener: OnPdfQuranSurahItemClickListener?
    ) {
        val context = binding.root.context
        val isSurah = currentItem.category == "SURAH"
        val pageNo = pdfQuranUsecase.getPageNumber(currentItem)

        binding.apply {
            mtvCount.text = "${currentItem.surahJuzNo}"
            mtvTitle.text = currentItem.englishName
            mtvSubtitle.text = if (isSurah) {
                context.getString(
                    R.string.surah_subtitle,
                    currentItem.surahRevealed,
                    currentItem.totalAyat
                )
            } else {
                context.getString(R.string.page_no, pageNo)
            }

            suraParaArabicText.text = currentItem.arabicName

            btnFavorite.setImageResource(
                if (pdfQuranUsecase.isFavorite(currentItem)) R.drawable.ic_star_filled
                else R.drawable.ic_star
            )

            item.setOnRapidClickSafeListener { listener?.onItemClick(currentItem) }
            btnFavorite.setOnClickListener { listener?.onFavoriteClick(currentItem) }
        }
    }
}
