package com.example.lab7.data.cloud

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class CloudStatus {
    ONLINE,
    OFFLINE,
    SYNCING
}

class CloudConnectionManager {

    private val _status = MutableStateFlow(CloudStatus.OFFLINE)
    val status: StateFlow<CloudStatus> = _status

    fun setOnline() { _status.value = CloudStatus.ONLINE }
    fun setOffline() { _status.value = CloudStatus.OFFLINE }
    fun setSyncing() { _status.value = CloudStatus.SYNCING }
}