package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.repository.ImageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ImageViewModel @Inject constructor(
    private val repository: ImageRepository) : ViewModel() {

    // UI observes this state to show loading/success
    val uploadWorkInfo = repository.uploadStatus.asLiveData()

    //As of 2026 this is the best way to handle the flow for workmanager status by stateIn


    val cwf = repository.compressWStatus1.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    val compressWorkInfo = repository.compressionGroupStatus.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    fun onUploadButtonClicked(uri: String) {
        repository.uploadImage(uri)
    }
}