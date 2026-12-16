package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.TermEntity
import com.example.data.repository.TermRepository
import com.example.ui.navigation.Screen
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class DictionaryViewModel(
    private val repository: TermRepository
) : ViewModel() {

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val screenBackStack = mutableListOf<Screen>(Screen.Home)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDomain = MutableStateFlow("All")
    val selectedDomain: StateFlow<String> = _selectedDomain.asStateFlow()

    private val _selectedDatasetSource = MutableStateFlow("All")
    val selectedDatasetSource: StateFlow<String> = _selectedDatasetSource.asStateFlow()

    private val _savedDomainFilter = MutableStateFlow("All")
    val savedDomainFilter: StateFlow<String> = _savedDomainFilter.asStateFlow()

    private val _selectedTerm = MutableStateFlow<TermEntity?>(null)
    val selectedTerm: StateFlow<TermEntity?> = _selectedTerm.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _datasetStats = MutableStateFlow<Map<String, Int>>(emptyMap())
    val datasetStats: StateFlow<Map<String, Int>> = _datasetStats.asStateFlow()

    val allDomains: StateFlow<List<String>> = repository.getAllDomains()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf(
                "Software Engineering",
                "Web Development",
                "Frontend Development",
                "Backend Development",
                "Cybersecurity",
                "Cloud & DevOps",
                "AI & Machine Learning",
                "Data & Databases",
                "Networking",
                "UI/UX & Design"
            )
        )

    val allDatasetSources: StateFlow<List<String>> = repository.getAllDatasetSources()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf("Core", "StackOverflow", "GitHub", "Syntax Tokens")
        )

    val searchResults: StateFlow<List<TermEntity>> = combine(
        _searchQuery.debounce(150L).distinctUntilChanged(),
        _selectedDomain,
        _selectedDatasetSource
    ) { query, domain, dataset ->
        Triple(query, domain, dataset)
    }.flatMapLatest { (query, domain, dataset) ->
        repository.searchTerms(query, domain, dataset)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedTerms: StateFlow<List<TermEntity>> = _savedDomainFilter
        .flatMapLatest { domain ->
            repository.getSavedTerms(domain)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val historyTerms: StateFlow<List<TermEntity>> = repository.getHistoryTerms()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.initializeIfNeeded()
            refreshDatasetStats()
        }
    }

    fun refreshDatasetStats() {
        viewModelScope.launch {
            _datasetStats.value = repository.getDatasetStats()
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onDomainSelected(domain: String) {
        _selectedDomain.value = domain
    }

    fun onDatasetSourceSelected(source: String) {
        _selectedDatasetSource.value = source
    }

    fun onSavedDomainFilterSelected(domain: String) {
        _savedDomainFilter.value = domain
    }

    fun navigateTo(screen: Screen) {
        if (_currentScreen.value != screen) {
            screenBackStack.add(screen)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        if (screenBackStack.size > 1) {
            screenBackStack.removeAt(screenBackStack.lastIndex)
            _currentScreen.value = screenBackStack.last()
            return true
        } else if (_currentScreen.value != Screen.Home) {
            _currentScreen.value = Screen.Home
            screenBackStack.clear()
            screenBackStack.add(Screen.Home)
            return true
        }
        return false
    }

    fun openTerm(term: TermEntity) {
        _selectedTerm.value = term
        viewModelScope.launch {
            repository.recordTermView(term.id)
        }
        navigateTo(Screen.TermDetail(term.id))
    }

    fun openTermByName(termName: String) {
        viewModelScope.launch {
            val term = repository.getTermByName(termName)
            if (term != null) {
                openTerm(term)
            } else {
                _snackbarMessage.value = "Term '$termName' not found"
            }
        }
    }

    fun refreshSelectedTerm(termId: String) {
        viewModelScope.launch {
            val term = repository.getTermById(termId)
            if (term != null) {
                _selectedTerm.value = term
            }
        }
    }

    fun toggleBookmark(term: TermEntity) {
        viewModelScope.launch {
            val newSavedState = !term.isSaved
            repository.toggleSaved(term.id, term.isSaved)
            if (_selectedTerm.value?.id == term.id) {
                _selectedTerm.value = _selectedTerm.value?.copy(isSaved = newSavedState)
            }
            _snackbarMessage.value = if (newSavedState) "Saved to Favourites" else "Removed from Favourites"
        }
    }

    fun toggleSelectedTermBookmark() {
        _selectedTerm.value?.let { toggleBookmark(it) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _snackbarMessage.value = "Search and view history cleared"
        }
    }

    fun removeFromHistory(termId: String) {
        viewModelScope.launch {
            repository.removeFromHistory(termId)
            _snackbarMessage.value = "Removed from history"
        }
    }

    fun clearAllSaved() {
        viewModelScope.launch {
            repository.clearAllSaved()
            _snackbarMessage.value = "All saved terms cleared"
        }
    }

    fun installDatasetPack(packName: String) {
        viewModelScope.launch {
            val res = repository.installDatasetPack(packName)
            res.onSuccess { count ->
                _snackbarMessage.value = "Installed $count terms from $packName Dataset"
                refreshDatasetStats()
            }.onFailure {
                _snackbarMessage.value = "Failed to install $packName dataset"
            }
        }
    }

    fun removeDatasetPack(packName: String) {
        viewModelScope.launch {
            repository.removeDatasetPack(packName)
            _snackbarMessage.value = "Removed $packName dataset"
            refreshDatasetStats()
        }
    }

    fun importKaggleHfDataset(rawText: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val res = repository.importKaggleHfTokens(rawText)
            res.onSuccess { count ->
                _snackbarMessage.value = "Successfully imported $count tokens from Open Dataset!"
                refreshDatasetStats()
                onComplete()
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Failed to import tokens"
            }
        }
    }

    fun addCustomWord(
        name: String,
        domain: String,
        category: String,
        partOfSpeech: String,
        definition: String,
        fullExplanation: String,
        codeSnippet: String?,
        codeLanguage: String?,
        relatedTerms: String,
        source: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.addCustomTerm(
                name = name,
                domain = domain,
                category = category,
                partOfSpeech = partOfSpeech,
                shortDefinition = definition,
                fullExplanation = fullExplanation,
                codeSnippet = codeSnippet,
                codeLanguage = codeLanguage,
                relatedTerms = relatedTerms,
                sourceCitation = source
            )
            result.onSuccess { newTerm ->
                _snackbarMessage.value = "Added '${newTerm.name}' to Dev Dictionary!"
                refreshDatasetStats()
                onSuccess()
                openTerm(newTerm)
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Failed to add word"
            }
        }
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun dismissSnackbar() {
        _snackbarMessage.value = null
    }

    class Factory(private val repository: TermRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DictionaryViewModel::class.java)) {
                return DictionaryViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
