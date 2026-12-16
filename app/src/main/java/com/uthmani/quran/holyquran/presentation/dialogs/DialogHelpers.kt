package com.uthmani.quran.holyquran.presentation.dialogs

import android.app.Activity
import android.app.Dialog
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.databinding.DialogPdfQuranPagerBinding
import com.uthmani.quran.holyquran.databinding.DialogPdfQuranSettingsBinding
import com.uthmani.quran.holyquran.databinding.ItemSwitchRowBinding
import com.uthmani.quran.holyquran.presentation.main.quran.utils.UthmaniMushaf
import com.uthmani.quran.holyquran.utils.extentions.isActivityExist

/**
 * Closes the dialog with its screen. Turning the device rebuilds the screen; a dialog
 * left open would belong to the old one and leak its window.
 */
internal fun <T : Dialog> T.dismissWith(activity: Activity): T {
    val owner = activity as? LifecycleOwner ?: return this
    val observer = object : DefaultLifecycleObserver {
        override fun onDestroy(owner: LifecycleOwner) {
            if (isShowing) dismiss()
        }
    }
    owner.lifecycle.addObserver(observer)
    setOnDismissListener { owner.lifecycle.removeObserver(observer) }
    return this
}

fun Activity?.exitDialog(onExit: () -> Unit) {
    this?.let { mActivity ->
        if (mActivity.isActivityExist().not()) return
        MaterialAlertDialogBuilder(mActivity)
            .setTitle(R.string.exit_title)
            .setMessage(R.string.exit_desc)
            .setPositiveButton(R.string.exit) { dialog, _ ->
                dialog.dismiss()
                onExit()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
            .show()
            .dismissWith(mActivity)
    }
}

/**
 * @param currentMode 0 -> Dark, 1 -> Light, -1 -> System Default
 */
fun Activity?.showThemeDialog(currentMode: Int, onSelected: (Int) -> Unit) {
    this?.let { mActivity ->
        if (mActivity.isActivityExist().not()) return
        val modes = intArrayOf(-1, 1, 0)
        val labels = arrayOf(
            mActivity.getString(R.string.theme_system),
            mActivity.getString(R.string.theme_light),
            mActivity.getString(R.string.theme_dark)
        )
        val checked = modes.indexOf(currentMode).coerceAtLeast(0)
        MaterialAlertDialogBuilder(mActivity)
            .setTitle(R.string.theme)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                if (modes[which] != currentMode) onSelected(modes[which])
            }
            .setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
            .show()
            .dismissWith(mActivity)
    }
}

private fun ItemSwitchRowBinding.setup(
    iconRes: Int,
    titleRes: Int,
    subtitleRes: Int,
    isChecked: Boolean,
    onChanged: (Boolean) -> Unit
) {
    ivIcon.setImageResource(iconRes)
    mtvTitle.setText(titleRes)
    mtvSubtitle.setText(subtitleRes)
    swToggle.isChecked = isChecked
    swToggle.setOnCheckedChangeListener { _, checked -> onChanged(checked) }
    row.setOnClickListener { swToggle.toggle() }
}

fun Activity?.pdfQuranSettingsDialog(
    vertical: Boolean,
    eyeShield: Boolean,
    quickToolbar: Boolean,
    vibration: Boolean,
    sound: Boolean,
    keepScreenOn: Boolean,
    currentPage: Int,
    gotoPageFunction: () -> Unit,
    verticalFunction: (Boolean) -> Unit,
    eyeShieldFunction: (Boolean) -> Unit,
    quickToolbarFunction: (Boolean) -> Unit,
    vibrationFunction: (Boolean) -> Unit,
    soundFunction: (Boolean) -> Unit,
    keepScreenOnFunction: (Boolean) -> Unit,
) {
    this?.let { mActivity ->
        if (!mActivity.isActivityExist()) return

        val mDialog = BottomSheetDialog(mActivity)
        val dialogBinding = DialogPdfQuranSettingsBinding.inflate(mActivity.layoutInflater)
        mDialog.setContentView(dialogBinding.root)
        mDialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        mDialog.behavior.skipCollapsed = true

        dialogBinding.apply {
            btnClose.setOnClickListener { mDialog.dismiss() }

            rowVertical.setup(
                R.drawable.ic_swap_vertical, R.string.vertical, R.string.vertical_desc,
                vertical, verticalFunction
            )
            rowEyeShield.setup(
                R.drawable.ic_eye_shield_outline, R.string.eye_shield, R.string.eye_shield_desc,
                eyeShield, eyeShieldFunction
            )

            rowGotoPage.ivIcon.setImageResource(R.drawable.ic_page)
            rowGotoPage.mtvTitle.setText(R.string.go_to_page)
            rowGotoPage.mtvValue.text = mActivity.getString(R.string.page_x, currentPage)
            rowGotoPage.row.setOnClickListener {
                mDialog.dismiss()
                gotoPageFunction()
            }

            rowQuickToolbar.setup(
                R.drawable.ic_toolbar, R.string.quick_toolbar, R.string.quick_toolbar_desc,
                quickToolbar, quickToolbarFunction
            )
            rowVibration.setup(
                R.drawable.ic_vibration, R.string.page_vibration, R.string.page_vibration_desc,
                vibration, vibrationFunction
            )
            rowSound.setup(
                R.drawable.ic_sound_on, R.string.page_sound, R.string.page_sound_desc,
                sound, soundFunction
            )
            rowKeepScreen.setup(
                R.drawable.ic_screen_on, R.string.keep_screen_on, R.string.keep_screen_on_desc,
                keepScreenOn, keepScreenOnFunction
            )
        }

        mDialog.dismissWith(mActivity)
        mDialog.show()
    }
}

fun Activity?.pdfQuranPagerDialog(
    goFunction: (Int) -> Unit
) {
    this?.let { mActivity ->
        if (!mActivity.isActivityExist()) return

        val mDialog = BottomSheetDialog(mActivity)
        val dialogBinding = DialogPdfQuranPagerBinding.inflate(mActivity.layoutInflater)
        mDialog.setContentView(dialogBinding.root)
        mDialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        mDialog.behavior.skipCollapsed = true

        val numberList = listOf(
            dialogBinding.btn0 to "0",
            dialogBinding.btn1 to "1",
            dialogBinding.btn2 to "2",
            dialogBinding.btn3 to "3",
            dialogBinding.btn4 to "4",
            dialogBinding.btn5 to "5",
            dialogBinding.btn6 to "6",
            dialogBinding.btn7 to "7",
            dialogBinding.btn8 to "8",
            dialogBinding.btn9 to "9"
        )

        val inputBuilder = StringBuilder()

        fun updateDisplay() {
            dialogBinding.mtvCustomCounter.text = inputBuilder.toString()
            val value = inputBuilder.toString().toIntOrNull()
            val isValid = value != null && value in UthmaniMushaf.START_PAGE..UthmaniMushaf.END_PAGE
            dialogBinding.btnDone.isEnabled = isValid
            dialogBinding.btnDone.alpha = if (isValid) 1f else 0.4f
        }

        dialogBinding.apply {
            numberList.forEach { (button, value) ->
                button.setOnClickListener {
                    if (inputBuilder.length < 3) {
                        // Prevent leading zero
                        if (inputBuilder.isEmpty() && value == "0") return@setOnClickListener
                        inputBuilder.append(value)
                        updateDisplay()
                    }
                }
            }

            mtvCustomCounter.hint =
                mActivity.getString(R.string.page_range, UthmaniMushaf.START_PAGE, UthmaniMushaf.END_PAGE)

            btnBackspace.setOnClickListener {
                if (inputBuilder.isNotEmpty()) {
                    inputBuilder.deleteCharAt(inputBuilder.length - 1)
                    updateDisplay()
                }
            }
            btnBackspace.setOnLongClickListener {
                inputBuilder.clear()
                updateDisplay()
                true
            }

            btnDone.setOnClickListener {
                val value = inputBuilder.toString().toIntOrNull()
                if (value != null && value in UthmaniMushaf.START_PAGE..UthmaniMushaf.END_PAGE) {
                    goFunction(value)
                    mDialog.dismiss()
                }
            }

            btnClose.setOnClickListener { mDialog.dismiss() }
            updateDisplay()
        }

        mDialog.dismissWith(mActivity)
        mDialog.show()
    }
}
