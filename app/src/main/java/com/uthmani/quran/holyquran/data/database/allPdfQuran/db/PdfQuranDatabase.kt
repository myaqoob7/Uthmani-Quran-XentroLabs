package com.uthmani.quran.holyquran.data.database.allPdfQuran.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.uthmani.quran.holyquran.data.database.allPdfQuran.dao.PdfQuranDao
import com.uthmani.quran.holyquran.data.database.allPdfQuran.entities.PdfQuranEntity

@Database(
    entities = [PdfQuranEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PdfQuranDatabase : RoomDatabase() {
    abstract fun pdfQuranDao(): PdfQuranDao

    companion object {
        @Volatile
        private var INSTANCE: PdfQuranDatabase? = null
        fun getDatabase(context: Context): PdfQuranDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PdfQuranDatabase::class.java,
                    "pdf_quran_database"
                )
                    .createFromAsset("quran/pdf_quran.db")
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
