package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.repository.ShayariRepository
import com.example.model.BirthdayShayariType
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.model.LineCountOption
import com.example.model.ShayariCategory
import com.example.model.ShayariItem
import com.example.model.ShayariStyle
import com.example.model.SisterRole
import com.example.model.SisterShayariType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data object Loading : GenerationUiState
    data class Success(val item: ShayariItem) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

enum class GeneratorMode {
    CATEGORY,
    CUSTOM
}

enum class SpecialSectionTab {
    SISTER,
    BIRTHDAY
}

data class ShayariAppUiState(
    val isDarkTheme: Boolean = true,
    val isSampleAiMode: Boolean = false,
    val dailyShayari: ShayariItem? = null,
    val isDailyLoading: Boolean = false,
    val dailyShayariError: String? = null,
    val trendingShayari: List<ShayariItem> = emptyList(),
    val historyShayari: List<ShayariItem> = emptyList(),
    val favoriteShayari: List<ShayariItem> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),

    // Main Generator state
    val generatorMode: GeneratorMode = GeneratorMode.CATEGORY,
    val selectedCategory: ShayariCategory = ShayariCategory.LOVE,
    val selectedStyle: ShayariStyle = ShayariStyle.HEART_TOUCHING,
    val selectedLineCount: LineCountOption = LineCountOption.FOUR,
    val personName: String = "",
    val customPrompt: String = "",
    val generatorState: GenerationUiState = GenerationUiState.Idle,

    // Sister Special Generator state
    val activeSpecialTab: SpecialSectionTab = SpecialSectionTab.SISTER,
    val sisterName: String = "",
    val sisterRole: SisterRole = SisterRole.BADI_BEHEN,
    val sisterType: SisterShayariType = SisterShayariType.HEART_TOUCHING,
    val sisterFeelings: String = "",
    val sisterLineCount: LineCountOption = LineCountOption.FOUR,
    val sisterState: GenerationUiState = GenerationUiState.Idle,

    // Birthday Special Generator state
    val birthdayName: String = "",
    val birthdayType: BirthdayShayariType = BirthdayShayariType.GENERAL,
    val birthdayFeelings: String = "",
    val birthdayLineCount: LineCountOption = LineCountOption.FOUR,
    val birthdayState: GenerationUiState = GenerationUiState.Idle,

    // Ustad Multi-Turn Chat state
    val selectedChatPersona: ChatPersona = ChatPersona.SHAYAR_USTAD,
    val chatMessages: List<ChatMessage> = emptyList(),
    val chatInput: String = "",
    val isChatLoading: Boolean = false,
    val chatError: String? = null,

    // Search
    val searchQuery: String = ""
)

class ShayariViewModel(
    private val repository: ShayariRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _localState = MutableStateFlow(
        ShayariAppUiState(
            isSampleAiMode = aiRepository.isSampleMode,
            trendingShayari = repository.getTrendingShayari()
        )
    )

    private val generatedTextsCache = mutableSetOf<String>()

    val uiState: StateFlow<ShayariAppUiState> = combine(
        _localState,
        repository.isDarkTheme,
        repository.historyFlow,
        repository.favoritesFlow,
        repository.chatMessagesFlow
    ) { local, dark, history, favorites, chatMsgs ->
        val favIds = favorites.map { it.id }.toSet()
        local.copy(
            isDarkTheme = dark,
            historyShayari = history,
            favoriteShayari = favorites,
            favoriteIds = favIds,
            trendingShayari = local.trendingShayari.map { it.copy(isFavorite = it.id in favIds) },
            dailyShayari = local.dailyShayari?.let { it.copy(isFavorite = it.id in favIds) },
            generatorState = syncFavoriteOnState(local.generatorState, favIds),
            sisterState = syncFavoriteOnState(local.sisterState, favIds),
            birthdayState = syncFavoriteOnState(local.birthdayState, favIds),
            chatMessages = chatMsgs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = _localState.value
    )

    init {
        loadDailyShayari()
        viewModelScope.launch {
            repository.ensureWelcomeChatMessage(_localState.value.selectedChatPersona)
        }
    }

    private fun syncFavoriteOnState(state: GenerationUiState, favIds: Set<String>): GenerationUiState {
        return if (state is GenerationUiState.Success) {
            state.copy(item = state.item.copy(isFavorite = state.item.id in favIds))
        } else state
    }

    fun retryDailyShayari() {
        loadDailyShayari()
    }

    private fun loadDailyShayari() {
        viewModelScope.launch {
            _localState.update { it.copy(isDailyLoading = true, dailyShayariError = null) }
            try {
                val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val res = aiRepository.generateDailyShayari(todayKey)
                res.fold(
                    onSuccess = { daily ->
                        repository.saveDailyShayari(todayKey, daily.text, daily.categoryTitle)
                        _localState.update {
                            it.copy(
                                dailyShayari = daily,
                                isDailyLoading = false,
                                dailyShayariError = null
                            )
                        }
                    },
                    onFailure = { err ->
                        _localState.update {
                            it.copy(
                                isDailyLoading = false,
                                dailyShayariError = err.localizedMessage
                                    ?: "Unable to load Daily AI Shayari."
                            )
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _localState.update {
                    it.copy(
                        isDailyLoading = false,
                        dailyShayariError = e.localizedMessage ?: "Unable to load Daily AI Shayari."
                    )
                }
            }
        }
    }

    fun toggleTheme() {
        val next = !uiState.value.isDarkTheme
        viewModelScope.launch {
            repository.setDarkTheme(next)
        }
    }

    fun setGeneratorMode(mode: GeneratorMode) {
        _localState.update { it.copy(generatorMode = mode) }
    }

    fun selectCategory(category: ShayariCategory) {
        _localState.update { it.copy(selectedCategory = category, generatorMode = GeneratorMode.CATEGORY) }
    }

    fun selectStyle(style: ShayariStyle) {
        _localState.update { it.copy(selectedStyle = style) }
    }

    fun updatePersonName(name: String) {
        _localState.update { it.copy(personName = name) }
    }

    fun selectLineCount(option: LineCountOption) {
        _localState.update { it.copy(selectedLineCount = option) }
    }

    fun updateCustomPrompt(text: String) {
        _localState.update { it.copy(customPrompt = text) }
    }

    fun generateMainShayari() {
        val state = _localState.value
        viewModelScope.launch {
            _localState.update { it.copy(generatorState = GenerationUiState.Loading) }
            try {
                val result = if (state.generatorMode == GeneratorMode.CUSTOM) {
                    aiRepository.generateCustomShayari(
                        prompt = state.customPrompt,
                        lineCount = state.selectedLineCount,
                        avoidTexts = generatedTextsCache,
                        recipientName = state.personName.takeIf { it.isNotBlank() },
                        style = state.selectedStyle
                    )
                } else {
                    aiRepository.generateCategoryShayari(
                        category = state.selectedCategory,
                        lineCount = state.selectedLineCount,
                        customFeeling = state.customPrompt.takeIf { it.isNotBlank() },
                        avoidTexts = generatedTextsCache,
                        recipientName = state.personName.takeIf { it.isNotBlank() },
                        style = state.selectedStyle
                    )
                }
                result.fold(
                    onSuccess = { item ->
                        generatedTextsCache.add(item.text)
                        repository.saveToHistory(item)
                        _localState.update { it.copy(generatorState = GenerationUiState.Success(item)) }
                    },
                    onFailure = { err ->
                        _localState.update {
                            it.copy(generatorState = GenerationUiState.Error(err.localizedMessage ?: "Shayari generate nahi ho payi."))
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _localState.update {
                    it.copy(generatorState = GenerationUiState.Error(e.localizedMessage ?: "Unexpected error occurred."))
                }
            }
        }
    }

    fun setSpecialTab(tab: SpecialSectionTab) {
        _localState.update { it.copy(activeSpecialTab = tab) }
    }

    fun updateSisterName(name: String) = _localState.update { it.copy(sisterName = name) }
    fun selectSisterRole(role: SisterRole) = _localState.update { it.copy(sisterRole = role) }
    fun selectSisterType(type: SisterShayariType) = _localState.update { it.copy(sisterType = type) }
    fun updateSisterFeelings(feelings: String) = _localState.update { it.copy(sisterFeelings = feelings) }
    fun selectSisterLineCount(option: LineCountOption) = _localState.update { it.copy(sisterLineCount = option) }

    fun generateSisterShayari() {
        val s = _localState.value
        viewModelScope.launch {
            _localState.update { it.copy(sisterState = GenerationUiState.Loading) }
            try {
                val result = aiRepository.generateSisterShayari(
                    type = s.sisterType,
                    role = s.sisterRole,
                    sisterName = s.sisterName,
                    feelings = s.sisterFeelings,
                    lineCount = s.sisterLineCount,
                    avoidTexts = generatedTextsCache
                )
                result.fold(
                    onSuccess = { item ->
                        generatedTextsCache.add(item.text)
                        repository.saveToHistory(item)
                        _localState.update { it.copy(sisterState = GenerationUiState.Success(item)) }
                    },
                    onFailure = { err ->
                        _localState.update {
                            it.copy(sisterState = GenerationUiState.Error(err.localizedMessage ?: "Sister Shayari generate nahi ho payi."))
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _localState.update {
                    it.copy(sisterState = GenerationUiState.Error(e.localizedMessage ?: "Failed to generate Sister Shayari."))
                }
            }
        }
    }

    fun updateBirthdayName(name: String) = _localState.update { it.copy(birthdayName = name) }
    fun selectBirthdayType(type: BirthdayShayariType) {
        _localState.update {
            it.copy(
                birthdayType = type,
                birthdayLineCount = if (type == BirthdayShayariType.SHORT || type == BirthdayShayariType.LONG) {
                    type.defaultLines
                } else {
                    it.birthdayLineCount
                }
            )
        }
    }
    fun updateBirthdayFeelings(feelings: String) = _localState.update { it.copy(birthdayFeelings = feelings) }
    fun selectBirthdayLineCount(option: LineCountOption) = _localState.update { it.copy(birthdayLineCount = option) }

    fun generateBirthdayShayari() {
        val s = _localState.value
        viewModelScope.launch {
            _localState.update { it.copy(birthdayState = GenerationUiState.Loading) }
            try {
                val result = aiRepository.generateBirthdayShayari(
                    type = s.birthdayType,
                    recipientName = s.birthdayName,
                    feelings = s.birthdayFeelings,
                    lineCount = s.birthdayLineCount,
                    avoidTexts = generatedTextsCache
                )
                result.fold(
                    onSuccess = { item ->
                        generatedTextsCache.add(item.text)
                        repository.saveToHistory(item)
                        _localState.update { it.copy(birthdayState = GenerationUiState.Success(item)) }
                    },
                    onFailure = { err ->
                        _localState.update {
                            it.copy(birthdayState = GenerationUiState.Error(err.localizedMessage ?: "Birthday Shayari generate nahi ho payi."))
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _localState.update {
                    it.copy(birthdayState = GenerationUiState.Error(e.localizedMessage ?: "Failed to generate Birthday Shayari."))
                }
            }
        }
    }

    fun toggleFavorite(item: ShayariItem) {
        viewModelScope.launch {
            repository.toggleFavorite(item)
        }
    }

    fun deleteSavedShayari(id: String) {
        viewModelScope.launch {
            repository.deleteItem(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun updateSearchQuery(query: String) {
        _localState.update { it.copy(searchQuery = query) }
    }

    // Chat actions
    fun selectChatPersona(persona: ChatPersona) {
        _localState.update { it.copy(selectedChatPersona = persona, chatError = null) }
    }

    fun updateChatInput(text: String) {
        _localState.update { it.copy(chatInput = text) }
    }

    fun sendChatMessage(overrideMessage: String? = null) {
        val msgText = (overrideMessage ?: _localState.value.chatInput).trim()
        if (msgText.isEmpty() || _localState.value.isChatLoading) return

        val persona = _localState.value.selectedChatPersona
        val historySnapshot = uiState.value.chatMessages

        _localState.update {
            it.copy(
                chatInput = if (overrideMessage == null) "" else it.chatInput,
                isChatLoading = true,
                chatError = null
            )
        }

        viewModelScope.launch {
            try {
                val userMsg = ChatMessage(
                    isUser = true,
                    text = msgText,
                    personaId = persona.id,
                    containsShayari = false,
                    isSamplePreview = false
                )
                repository.addChatMessage(userMsg)

                val result = aiRepository.sendChatMessage(
                    persona = persona,
                    history = historySnapshot,
                    userMessage = msgText
                )
                result.fold(
                    onSuccess = { reply ->
                        repository.addChatMessage(reply)
                        _localState.update { it.copy(isChatLoading = false) }
                    },
                    onFailure = { err ->
                        _localState.update {
                            it.copy(
                                isChatLoading = false,
                                chatError = err.localizedMessage ?: "Reply generate nahi ho paya."
                            )
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _localState.update {
                    it.copy(
                        isChatLoading = false,
                        chatError = e.localizedMessage ?: "Chat error occurred."
                    )
                }
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChat(_localState.value.selectedChatPersona)
        }
    }
}
