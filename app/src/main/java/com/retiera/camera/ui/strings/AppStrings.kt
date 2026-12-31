package com.retiera.camera.ui.strings

enum class AppLanguage {
    EN,
    FA
}

interface AppStrings {
    val appName: String
    val cameraPermissionMessage: String
    val grantPermission: String
    val pickReference: String
    val clearReference: String
    val overlayGhost: String
    val overlayEdge: String
    val opacityLabel: String
    val colorLabel: String
    val colorWhite: String
    val colorGreen: String
    val colorOrange: String
    val colorBlack: String
    val profilesTitle: String
    val saveProfile: String
    val profileNameHint: String
    val noProfilesYet: String
    val presetProducts: String
    val presetTravelPoses: String
    val presetBeforeAfter: String
    val presetProgress: String
    val presetCustom: String
    val deleteLabel: String
    val saveLabel: String
    val cancelLabel: String
    val settingsTitle: String
    val languageLabel: String
    val englishLabel: String
    val persianLabel: String
    val crashLogTitle: String
    val noCrashLog: String
    val copyLog: String
    val clearLog: String
    val logCopied: String
    val photoSaved: String
    val photoSaveFailed: String
    val referenceLoadFailed: String
    val cameraInitFailed: String
    val tiltMatched: String
    val exposureLabel: String
    val aeAfLocked: String
    val aeAfUnlocked: String
    val profileSaved: String
}

object EnglishStrings : AppStrings {
    override val appName: String get() = "Retiera"
    override val cameraPermissionMessage: String
        get() = "Retiera needs camera access to preview and capture aligned shots offline."
    override val grantPermission: String get() = "Grant Camera Access"
    override val pickReference: String get() = "Reference"
    override val clearReference: String get() = "Clear"
    override val overlayGhost: String get() = "Ghost"
    override val overlayEdge: String get() = "Edge"
    override val opacityLabel: String get() = "Opacity"
    override val colorLabel: String get() = "Line Color"
    override val colorWhite: String get() = "White"
    override val colorGreen: String get() = "Green"
    override val colorOrange: String get() = "Orange"
    override val colorBlack: String get() = "Black"
    override val profilesTitle: String get() = "Reference Profiles"
    override val saveProfile: String get() = "Save Current Reference"
    override val profileNameHint: String get() = "Profile name"
    override val noProfilesYet: String
        get() = "Pick any photo to align products, travel poses, before & after, or progress shots."
    override val presetProducts: String get() = "Products"
    override val presetTravelPoses: String get() = "Travel & Poses"
    override val presetBeforeAfter: String get() = "Before & After"
    override val presetProgress: String get() = "Progress"
    override val presetCustom: String get() = "Custom"
    override val deleteLabel: String get() = "Delete"
    override val saveLabel: String get() = "Save"
    override val cancelLabel: String get() = "Cancel"
    override val settingsTitle: String get() = "Settings"
    override val languageLabel: String get() = "Language"
    override val englishLabel: String get() = "English"
    override val persianLabel: String get() = "فارسی"
    override val crashLogTitle: String get() = "Offline Crash Log"
    override val noCrashLog: String get() = "No crash recorded."
    override val copyLog: String get() = "Copy Log"
    override val clearLog: String get() = "Clear Log"
    override val logCopied: String get() = "Crash log copied"
    override val photoSaved: String get() = "Saved to Pictures/Retiera"
    override val photoSaveFailed: String get() = "Could not save photo"
    override val referenceLoadFailed: String get() = "Could not load reference image"
    override val cameraInitFailed: String get() = "Camera unavailable"
    override val tiltMatched: String get() = "LEVEL"
    override val exposureLabel: String get() = "Exposure"
    override val aeAfLocked: String get() = "AE/AF LOCK"
    override val aeAfUnlocked: String get() = "AE/AF"
    override val profileSaved: String get() = "Profile saved"
}

object PersianStrings : AppStrings {
    override val appName: String get() = "Retiera"
    override val cameraPermissionMessage: String
        get() = "Retiera برای نمایش زنده و ثبت عکس‌های تراز‌شده و آفلاین به دسترسی دوربین نیاز دارد."
    override val grantPermission: String get() = "اجازه دسترسی دوربین"
    override val pickReference: String get() = "عکس مرجع"
    override val clearReference: String get() = "حذف"
    override val overlayGhost: String get() = "شبح"
    override val overlayEdge: String get() = "خطوط"
    override val opacityLabel: String get() = "شفافیت"
    override val colorLabel: String get() = "رنگ خط"
    override val colorWhite: String get() = "سفید"
    override val colorGreen: String get() = "سبز"
    override val colorOrange: String get() = "نارنجی"
    override val colorBlack: String get() = "مشکی"
    override val profilesTitle: String get() = "پروفایل‌های مرجع"
    override val saveProfile: String get() = "ذخیره مرجع فعلی"
    override val profileNameHint: String get() = "نام پروفایل"
    override val noProfilesYet: String
        get() = "هر عکسی را برای تراز محصولات، ژست‌های سفر، قبل و بعد یا روند پیشرفت انتخاب کنید."
    override val presetProducts: String get() = "محصولات"
    override val presetTravelPoses: String get() = "سفر و ژست"
    override val presetBeforeAfter: String get() = "قبل و بعد"
    override val presetProgress: String get() = "پیشرفت"
    override val presetCustom: String get() = "دلخواه"
    override val deleteLabel: String get() = "حذف"
    override val saveLabel: String get() = "ذخیره"
    override val cancelLabel: String get() = "انصراف"
    override val settingsTitle: String get() = "تنظیمات"
    override val languageLabel: String get() = "زبان"
    override val englishLabel: String get() = "English"
    override val persianLabel: String get() = "فارسی"
    override val crashLogTitle: String get() = "لاگ کرش آفلاین"
    override val noCrashLog: String get() = "هیچ کرشی ثبت نشده است."
    override val copyLog: String get() = "کپی لاگ"
    override val clearLog: String get() = "پاک کردن"
    override val logCopied: String get() = "لاگ کرش کپی شد"
    override val photoSaved: String get() = "در Pictures/Retiera ذخیره شد"
    override val photoSaveFailed: String get() = "ذخیره عکس ناموفق بود"
    override val referenceLoadFailed: String get() = "بارگذاری عکس مرجع ناموفق بود"
    override val cameraInitFailed: String get() = "دوربین در دسترس نیست"
    override val tiltMatched: String get() = "تراز"
    override val exposureLabel: String get() = "نوردهی"
    override val aeAfLocked: String get() = "قفل AE/AF"
    override val aeAfUnlocked: String get() = "AE/AF"
    override val profileSaved: String get() = "پروفایل ذخیره شد"
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EN -> EnglishStrings
    AppLanguage.FA -> PersianStrings
}
