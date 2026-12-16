package com.uthmani.quran.holyquran.presentation.extras.language.ui

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.fcm.SonicFcmManager
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.LANGUAGE_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.common.repository.LanguageRepository
import com.uthmani.quran.holyquran.data.offline.language.DpLanguages
import com.uthmani.quran.holyquran.databinding.FragmentLanguageBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.presentation.extras.language.adapters.AdapterLanguage
import com.uthmani.quran.holyquran.presentation.extras.language.models.LanguageItem
import com.uthmani.quran.holyquran.utils.extentions.applyStatusBarPadding
import com.uthmani.quran.holyquran.utils.extentions.popFrom
import com.uthmani.quran.holyquran.utils.helpers.LocaleHelper.applyLanguage
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener
import kotlinx.coroutines.launch

class LanguageFragment :
    BaseFragment<FragmentLanguageBinding>(FragmentLanguageBinding::inflate) {

    private val dpLanguages by lazy { DpLanguages() }
    private val diComponent by lazy { DiComponent() }

    private val adapterLanguage by lazy {
        AdapterLanguage { languageItem ->
            onLanguageSelected(languageItem)
        }
    }

    private var selectedLanguage: LanguageItem? = null

    override fun onViewCreated() {
        LANGUAGE_SCREEN.postFirebaseEvent()
        binding.toolbar.toolbarContent.applyStatusBarPadding()
        binding.toolbar.toolbarTitle.text = getString(R.string.language)
        initRecyclerView()
        setupClicks()
        setupListener()
    }

    private fun initRecyclerView() {
        binding.languageRecyclerview.adapter = adapterLanguage
        loadLanguages()
    }

    private fun loadLanguages() {
        val list = dpLanguages.getLanguagesList(diComponent.sharedPrefManager.appLanguageCode)
        selectedLanguage = list.firstOrNull { it.selected }
        adapterLanguage.submitList(list)
        val selectedIndex = list.indexOfFirst { it.selected }
        if (selectedIndex > 0) {
            binding.languageRecyclerview.scrollToPosition(selectedIndex)
        }
    }

    private fun setupClicks() {
        binding.toolbar.btnBack.setOnRapidClickSafeListener {
            popFrom(R.id.languageFragment)
        }
        // Apply sits in the header next to the title
        binding.toolbar.btnAction.apply {
            setText(R.string.apply)
            visibility = View.VISIBLE
            setOnRapidClickSafeListener { onApplyClick() }
        }
    }

    private fun setupListener() {
        binding.etSearchText.doAfterTextChanged {
            searchLanguage(it.toString())
        }
    }

    private fun onApplyClick() {
        hideKeyboard()
        selectedLanguage?.let {
            val oldCode = diComponent.sharedPrefManager.appLanguageCode
            if (oldCode != it.languageCode) {
                diComponent.sharedPrefManager.appLanguageCode = it.languageCode
                viewLifecycleOwner.lifecycleScope.launch {
                    SonicFcmManager.updateLanguage(oldCode, it.languageCode)
                }
                popFrom(R.id.languageFragment)
                applyLanguage(requireContext().applicationContext)
            } else {
                popFrom(R.id.languageFragment)
            }
        } ?: popFrom(R.id.languageFragment)
    }

    private fun onLanguageSelected(languageItem: LanguageItem) {
        selectedLanguage = languageItem
        adapterLanguage.submitList(dpLanguages.getLanguagesList(languageItem.languageCode))
    }

    private fun searchLanguage(query: String) {
        val selectedCode = selectedLanguage?.languageCode
            ?: diComponent.sharedPrefManager.appLanguageCode
        LanguageRepository.searchLanguage(query, selectedCode) {
            try {
                binding.tvNothingFound.visibility =
                    if (it.isEmpty()) View.VISIBLE else View.GONE
                adapterLanguage.submitList(it)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    private fun hideKeyboard() {
        val imm = activity?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        activity?.currentFocus?.windowToken?.let { imm?.hideSoftInputFromWindow(it, 0) }
    }

    override fun onDestroyView() {
        binding.languageRecyclerview.adapter = null
        super.onDestroyView()
    }
}
