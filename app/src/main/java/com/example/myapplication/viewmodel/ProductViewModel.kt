package com.example.myapplication.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel(assistedFactory = ProductViewModel.Factory::class)
class ProductViewModel @AssistedInject constructor(
    @Assisted private val productID : String,
    private val savedStateHandle: SavedStateHandle // hilt knows of  Android ViewModel lifecycle, so it creates viewmodel and automatically injects it
) : ViewModel() {



//  it is initialized immediately when the ViewModel instance is created.
val searchQuery : StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

/*    val searchResult = searchQuery
        .transformLatest { query ->
            if (query.isEmpty()) {
                emit(EmptyState)
            } else {
                // If the user types 'A', then quickly 'AB',
                // the API call for 'A' is CANCELLED immediately.
                val result = repository.search(query)
                emit(Success(result))
            }
        }
        .stateIn(viewModelScope, WhileSubscribed(5000), Loading)*/

     fun onQueryChanged(newQuery: String) {
        // can be launched on ViewModelScope on Dispatchers.Default or IO

         viewModelScope.launch {

             withContext(Dispatchers.Default) {
                 savedStateHandle[QUERY_KEY] = newQuery
             }
         }
    }



    @AssistedFactory
    interface Factory {
        fun create(productId: String): ProductViewModel
    }
    companion object {
        private const val QUERY_KEY = "search_query"
    }

}