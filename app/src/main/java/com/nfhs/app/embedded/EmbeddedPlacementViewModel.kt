package com.nfhs.app.embedded

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.iterable.iterableapi.IterableApi
import com.iterable.iterableapi.IterableEmbeddedMessage
import com.iterable.iterableapi.IterableEmbeddedUpdateHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EmbeddedPlacementViewModel(
    application: Application,
    private val placementId: Long,
) : AndroidViewModel(application) {

    private val _messages = MutableStateFlow<List<IterableEmbeddedMessage>>(emptyList())
    val messages: StateFlow<List<IterableEmbeddedMessage>> = _messages.asStateFlow()

    private val iterableEmbeddedHandler: IterableEmbeddedUpdateHandler =
        EmbeddedMessagesUpdateBridge(
            {
                viewModelScope.launch(Dispatchers.Main) { refreshFromSdk() }
                Unit
            },
            {
                viewModelScope.launch(Dispatchers.Main) { _messages.value = emptyList() }
                Unit
            },
        )

    init {
        IterableApi.onSDKInitialized {
            refreshFromSdk()
            val handler: IterableEmbeddedUpdateHandler = this@EmbeddedPlacementViewModel.iterableEmbeddedHandler
            IterableApi.getInstance().embeddedManager.addUpdateListener(handler)
            if (IterableApi.getInstance().email != null) {
                IterableApi.getInstance().embeddedManager.syncMessages()
            }
        }
    }

    fun syncEmbeddedFromNetwork() {
        IterableApi.getInstance().embeddedManager.syncMessages()
    }

    private fun refreshFromSdk() {
        val next = IterableApi.getInstance().embeddedManager.getMessages(placementId).orEmpty()
        _messages.value = next
    }

    override fun onCleared() {
        val handler: IterableEmbeddedUpdateHandler = iterableEmbeddedHandler
        IterableApi.getInstance().embeddedManager.removeUpdateListener(handler)
        super.onCleared()
    }

    companion object {
        fun factory(placementId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                    val application =
                        checkNotNull(
                            extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY],
                        ) as Application
                    return EmbeddedPlacementViewModel(application, placementId) as T
                }
            }
    }
}
