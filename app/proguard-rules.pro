# Room entities / models
-keep class com.uthmani.quran.holyquran.data.database.** { *; }
-keep class com.uthmani.quran.holyquran.presentation.extras.language.models.** { *; }

# Subsampling image view decoders are created reflectively
-keep class com.uthmani.quran.holyquran.utils.views.subscaleview.decoder.** { *; }


# Ads / premium config parsed with Gson from assets and Firebase Remote Config
-keep class com.uthmani.quran.holyquran.ads.utils.models.** { *; }
-keep class com.uthmani.quran.holyquran.billing.model.** { *; }
