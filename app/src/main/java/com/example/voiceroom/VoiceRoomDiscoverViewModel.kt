package com.example.voiceroom

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.VoiceRoomRepository
import com.example.model.*
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VoiceRoomDiscoverViewModel(
    private val repository: VoiceRoomRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(DiscoverPrimaryTab.RELATED)
    val selectedTab: StateFlow<DiscoverPrimaryTab> = _selectedTab.asStateFlow()

    private val _relatedSubTab = MutableStateFlow(RelatedSubTab.RECENTS)
    val relatedSubTab: StateFlow<RelatedSubTab> = _relatedSubTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow<RoomCategory?>(null)
    val selectedCategory: StateFlow<RoomCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _refreshTrigger = MutableStateFlow(0)
    private val _pageLimit = MutableStateFlow(20)
    val pageLimit: StateFlow<Int> = _pageLimit.asStateFlow()

    private val _contactIds = MutableStateFlow<Set<String>>(emptySet())

    fun updateKnownContactIds(ids: Set<String>) {
        _contactIds.value = ids
    }

    fun selectTab(tab: DiscoverPrimaryTab) {
        _selectedTab.value = tab
    }

    fun selectRelatedSubTab(subTab: RelatedSubTab) {
        _relatedSubTab.value = subTab
    }

    fun selectCategory(category: RoomCategory?) {
        _selectedCategory.value = category
    }

    fun openSearch() {
        _isSearchOpen.value = true
    }

    fun closeSearch() {
        _isSearchOpen.value = false
        _searchQuery.value = ""
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _refreshTrigger.value += 1
            kotlinx.coroutines.delay(450L)
            _isRefreshing.value = false
        }
    }

    fun loadMore() {
        _pageLimit.value += 20
    }

    fun retry() {
        _refreshTrigger.value += 1
    }

    val discoverState: StateFlow<UiState<List<VoiceRoom>>> = combine(
        _selectedCategory,
        _refreshTrigger
    ) { category, _ -> category }
        .flatMapLatest { category ->
            val publicFlow = repository.observePublicRooms(category)
            val ownedFlow = repository.observeOwnedRooms(currentUserId)
            val followingFlow = repository.observeFollowingUids(currentUserId)
            val historyFlow = repository.observeVoiceHistoryRoomIds(currentUserId)

            combine(
                publicFlow,
                ownedFlow,
                followingFlow,
                historyFlow,
                _selectedTab,
                _relatedSubTab,
                _searchQuery,
                _contactIds,
                _pageLimit
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val publicRooms = values[0] as List<VoiceRoom>
                @Suppress("UNCHECKED_CAST")
                val ownedRooms = values[1] as List<VoiceRoom>
                @Suppress("UNCHECKED_CAST")
                val following = values[2] as Set<String>
                @Suppress("UNCHECKED_CAST")
                val historyIds = values[3] as List<String>
                val tab = values[4] as DiscoverPrimaryTab
                val subTab = values[5] as RelatedSubTab
                val query = values[6] as String
                @Suppress("UNCHECKED_CAST")
                val contacts = values[7] as Set<String>
                val limit = values[8] as Int

                val matchingOwned = if (category == null) {
                    ownedRooms
                } else {
                    ownedRooms.filter {
                        RoomCategory.fromWire(it.category) == category
                    }
                }
                val combinedById = linkedMapOf<String, VoiceRoom>()
                publicRooms.forEach { combinedById[it.id] = it }
                matchingOwned.forEach { combinedById.putIfAbsent(it.id, it) }

                val filteredByTab = when (tab) {
                    DiscoverPrimaryTab.ALL -> combinedById.values
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                    DiscoverPrimaryTab.POPULAR -> combinedById.values
                        .sortedWith(
                            compareByDescending<VoiceRoom> { it.onlineCount }
                                .thenByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                        )
                    DiscoverPrimaryTab.RELATED -> {
                        val relatedOwners = following + contacts + currentUserId
                        val historySet = historyIds.toSet()
                        val ownedIds = ownedRooms.map { it.id }.toSet()
                        when (subTab) {
                            RelatedSubTab.RECENTS -> combinedById.values
                                .filter { it.id in historySet || it.ownerId == currentUserId }
                                .sortedWith(
                                    compareByDescending<VoiceRoom> { it.id in historySet }
                                        .thenByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                                )
                            RelatedSubTab.JOINED -> combinedById.values
                                .filter { it.id in ownedIds || it.id in historySet || currentUserId in it.adminUids }
                                .sortedWith(
                                    compareByDescending<VoiceRoom> { it.ownerId == currentUserId }
                                        .thenByDescending { it.onlineCount }
                                )
                            RelatedSubTab.FOLLOWING -> combinedById.values
                                .filter { it.ownerId in relatedOwners && it.ownerId != currentUserId }
                                .sortedByDescending { it.onlineCount }
                        }
                    }
                }

                val q = query.trim()
                val searched = if (q.isBlank()) {
                    filteredByTab
                } else {
                    filteredByTab.filter { room ->
                        room.title.contains(q, ignoreCase = true) ||
                            room.publicRoomId.contains(q, ignoreCase = true) ||
                            room.id.contains(q, ignoreCase = true) ||
                            room.ownerName.contains(q, ignoreCase = true)
                    }
                }

                UiState.Success(searched.take(limit)) as UiState<List<VoiceRoom>>
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            val isOffline = firestoreError?.code == FirebaseFirestoreException.Code.UNAVAILABLE
            Log.w("VoiceRoomDiscoverVM", "Discover stream failed", root)
            emit(
                UiState.Error(
                    message = root.localizedMessage ?: "Unable to load live Voice Rooms.",
                    isOffline = isOffline
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )
}
