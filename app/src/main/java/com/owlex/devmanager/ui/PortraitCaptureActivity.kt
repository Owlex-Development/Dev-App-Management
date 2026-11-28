package com.owlex.devmanager.ui

import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.ScanOptions

/** Barcode scanner screen that stays in portrait; the library default is landscape. */
class PortraitCaptureActivity : CaptureActivity()

fun portraitScanOptions(prompt: String): ScanOptions = ScanOptions()
    .setCaptureActivity(PortraitCaptureActivity::class.java)
    .setOrientationLocked(false)
    .setBeepEnabled(false)
    .setPrompt(prompt)
