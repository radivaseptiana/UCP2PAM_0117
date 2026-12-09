package com.example.ternakku.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object TokenStore {
    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    fun save(token: String) {
        _token.value = token
    }

    fun clear() {
        _token.value = null
    }

    fun clearIfCurrent(token: String) {
        _token.compareAndSet(token, null)
    }
}
