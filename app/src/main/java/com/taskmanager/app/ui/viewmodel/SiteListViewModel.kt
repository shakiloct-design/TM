package com.taskmanager.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.local.entity.SiteEntity
import com.taskmanager.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SiteListUiState(
    val query: String = "",
    val sites: List<SiteEntity> = emptyList(),
    val activeCount: Int = 0,
    val totalCount: Int = 0
)

class SiteListViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<SiteListUiState> = combine(
        container.siteRepository.observeAllSites(),
        searchQuery
    ) { sites, query ->
        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty()) sites else sites.filter {
            it.name.lowercase().contains(trimmed) ||
                it.code.lowercase().contains(trimmed) ||
                it.location.lowercase().contains(trimmed) ||
                it.contactPerson.lowercase().contains(trimmed)
        }
        SiteListUiState(
            query = query,
            sites = filtered,
            activeCount = sites.count { it.isActive },
            totalCount = sites.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SiteListUiState()
    )

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value
    }

    fun saveSite(
        existingId: Long,
        name: String,
        code: String,
        location: String,
        contactPerson: String,
        notes: String,
        isActive: Boolean
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            container.siteRepository.saveSite(
                SiteEntity(
                    id = existingId,
                    name = name.trim(),
                    code = code.trim(),
                    location = location.trim(),
                    contactPerson = contactPerson.trim(),
                    notes = notes.trim(),
                    isActive = isActive
                )
            )
        }
    }

    fun toggleSiteActive(site: SiteEntity) {
        viewModelScope.launch {
            container.siteRepository.setSiteActive(site.id, !site.isActive)
        }
    }

    fun deleteSite(site: SiteEntity) {
        viewModelScope.launch {
            container.siteRepository.deleteSite(site)
        }
    }

    fun seedDemoSites() {
        viewModelScope.launch {
            container.siteRepository.seedDebugDemoSitesIfAllowed()
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SiteListViewModel(container) as T
                }
            }
    }
}
