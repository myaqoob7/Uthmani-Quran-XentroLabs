plugins {
    id("com.android.asset-pack")
}

// The 521 pages of the Uthmani Mushaf. Installed together with the app by Google Play,
// so they are on the device from the first launch and read straight from the APK assets.
assetPack {
    packName.set("uthmani_pages")
    dynamicDelivery {
        deliveryType.set("install-time")
    }
}
