package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.FirebaseAiRepository
import com.example.data.local.ShayariDatabase
import com.example.data.local.ThemePreferences
import com.example.data.repository.ShayariRepository
import com.example.model.ShayariItem
import com.example.ui.GenerationUiState
import com.example.ui.GeneratorMode
import com.example.ui.ShayariViewModel
import com.example.ui.SpecialSectionTab
import com.example.ui.components.DreamyAuroraBackground
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.components.FloatingNavItem
import com.example.ui.components.ShareOptionsBottomSheet
import com.example.ui.components.ShayariCelebrationOverlay
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.GeneratorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LibraryTab
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SpecialsScreen
import com.example.ui.theme.CelebrationStyle
import com.example.ui.theme.GoldenGlow
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.ShayariKingTheme
import com.example.ui.theme.SoftCyan
import com.example.ui.theme.visualAccentForCategoryTitle
import com.example.util.ShayariActionsHelper
import com.example.util.configureAppCheck
import kotlinx.coroutines.launch

enum class AppTab(val route: String, val label: String) {
    HOME("home", "Home"),
    CATEGORIES("categories", "Categories"),
    GENERATE("generate", "Generate"),
    FAVORITES("favorites", "Favorites"),
    PROFILE("profile", "Profile")
}

enum class SubDestination {
    NONE,
    SPECIALS,
    CHAT
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ShayariKingApp()
        }
    }
}

@Composable
fun ShayariKingApp() {
    val viewModel: ShayariViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = ShayariDatabase.getInstance(app)
                val prefs = ThemePreferences(app)
                val repo = ShayariRepository(db.shayariDao(), db.chatDao(), prefs)
                val aiRepo = FirebaseAiRepository(app)
                ShayariViewModel(repo, aiRepo)
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var subDestination by rememberSaveable { mutableStateOf(SubDestination.NONE) }
    var libraryInitialTab by rememberSaveable { mutableStateOf(LibraryTab.FAVORITES) }
    var shareTargetItem by remember { mutableStateOf<ShayariItem?>(null) }

    // Celebration particles trigger (Birthday confetti, Love/Sister hearts, Starlight sparkle)
    var celebrationKey by remember { mutableLongStateOf(0L) }
    var celebrationStyle by remember { mutableStateOf(CelebrationStyle.STARLIGHT_SPARKLE) }
    var lastCelebratedId by remember { mutableStateOf<String?>(null) }

    val mainGenSuccessId = (uiState.generatorState as? GenerationUiState.Success)?.item
    val sisterGenSuccessId = (uiState.sisterState as? GenerationUiState.Success)?.item
    val birthdayGenSuccessId = (uiState.birthdayState as? GenerationUiState.Success)?.item

    LaunchedEffect(mainGenSuccessId?.id, sisterGenSuccessId?.id, birthdayGenSuccessId?.id) {
        val newestItem = when (subDestination) {
            SubDestination.SPECIALS -> {
                if (uiState.activeSpecialTab == SpecialSectionTab.BIRTHDAY) birthdayGenSuccessId else sisterGenSuccessId
            }
            SubDestination.NONE -> if (currentTab == AppTab.GENERATE) mainGenSuccessId else null
            SubDestination.CHAT -> null
        }
        if (newestItem != null && newestItem.id != lastCelebratedId) {
            lastCelebratedId = newestItem.id
            celebrationStyle = visualAccentForCategoryTitle(newestItem.categoryTitle).celebrationStyle
            celebrationKey = System.currentTimeMillis()
        }
    }

    if (subDestination != SubDestination.NONE) {
        BackHandler {
            subDestination = SubDestination.NONE
        }
    } else if (currentTab != AppTab.HOME) {
        BackHandler {
            currentTab = AppTab.HOME
        }
    }

    val onCopyItem: (ShayariItem) -> Unit = { item ->
        ShayariActionsHelper.copyToClipboard(context, item)
        scope.launch {
            snackbarHostState.showSnackbar("Copied with Shayari King AI & @yash_bro1964 branding!")
        }
    }

    val onDownloadImageItem: (ShayariItem) -> Unit = { item ->
        scope.launch {
            val result = ShayariActionsHelper.saveShayariImageToGallery(context, item)
            result.fold(
                onSuccess = { msg -> snackbarHostState.showSnackbar("🎨 $msg") },
                onFailure = { err -> snackbarHostState.showSnackbar("Could not save image: ${err.localizedMessage}") }
            )
        }
    }

    val onToggleFavoriteItem: (ShayariItem) -> Unit = { item ->
        val willSave = !item.isFavorite
        viewModel.toggleFavorite(item)
        scope.launch {
            snackbarHostState.showSnackbar(
                if (willSave) "Saved to Favorites ❤️" else "Removed from Favorites"
            )
        }
    }

    val navItems = remember {
        listOf(
            FloatingNavItem(
                id = AppTab.HOME.route,
                label = AppTab.HOME.label,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                accentColor = SoftCyan
            ),
            FloatingNavItem(
                id = AppTab.CATEGORIES.route,
                label = AppTab.CATEGORIES.label,
                selectedIcon = Icons.Filled.GridView,
                unselectedIcon = Icons.Outlined.GridView,
                accentColor = LavenderGlow
            ),
            FloatingNavItem(
                id = AppTab.GENERATE.route,
                label = AppTab.GENERATE.label,
                selectedIcon = Icons.Filled.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome,
                accentColor = GoldenGlow,
                isHeroCenter = true
            ),
            FloatingNavItem(
                id = AppTab.FAVORITES.route,
                label = AppTab.FAVORITES.label,
                selectedIcon = Icons.Filled.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder,
                accentColor = NeonPink
            ),
            FloatingNavItem(
                id = AppTab.PROFILE.route,
                label = AppTab.PROFILE.label,
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                accentColor = PurpleGlow
            )
        )
    }

    ShayariKingTheme(darkTheme = uiState.isDarkTheme) {
        DreamyAuroraBackground(isDarkTheme = uiState.isDarkTheme) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = 84.dp)
                    )
                },
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val activeKey = if (subDestination != SubDestination.NONE) subDestination.name else currentTab.route
                    AnimatedContent(
                        targetState = activeKey,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                        },
                        label = "screenTransition"
                    ) { key ->
                        when (key) {
                            SubDestination.SPECIALS.name -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .statusBarsPadding()
                                ) {
                                    SubScreenTopBar(
                                        title = if (uiState.activeSpecialTab == SpecialSectionTab.SISTER) {
                                            "Sister Special Studio 👧"
                                        } else {
                                            "Birthday Special Studio 🎂"
                                        },
                                        onBack = { subDestination = SubDestination.NONE }
                                    )
                                    SpecialsScreen(
                                        uiState = uiState,
                                        onSelectTab = viewModel::setSpecialTab,
                                        onUpdateSisterName = viewModel::updateSisterName,
                                        onSelectSisterRole = viewModel::selectSisterRole,
                                        onSelectSisterType = viewModel::selectSisterType,
                                        onUpdateSisterFeelings = viewModel::updateSisterFeelings,
                                        onSelectSisterLines = viewModel::selectSisterLineCount,
                                        onGenerateSister = viewModel::generateSisterShayari,
                                        onUpdateBirthdayName = viewModel::updateBirthdayName,
                                        onSelectBirthdayType = viewModel::selectBirthdayType,
                                        onUpdateBirthdayFeelings = viewModel::updateBirthdayFeelings,
                                        onSelectBirthdayLines = viewModel::selectBirthdayLineCount,
                                        onGenerateBirthday = viewModel::generateBirthdayShayari,
                                        onCopy = onCopyItem,
                                        onShare = { shareTargetItem = it },
                                        onToggleFavorite = onToggleFavoriteItem,
                                        onDownloadImage = onDownloadImageItem
                                    )
                                }
                            }

                            SubDestination.CHAT.name -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .statusBarsPadding()
                                ) {
                                    SubScreenTopBar(
                                        title = "Ustad Shayari AI Chat 🤖",
                                        onBack = { subDestination = SubDestination.NONE }
                                    )
                                    ChatScreen(
                                        uiState = uiState,
                                        onSelectPersona = viewModel::selectChatPersona,
                                        onUpdateInput = viewModel::updateChatInput,
                                        onSendMessage = viewModel::sendChatMessage,
                                        onClearChat = viewModel::clearChatHistory,
                                        onCopy = onCopyItem,
                                        onShare = { shareTargetItem = it },
                                        onToggleFavorite = onToggleFavoriteItem,
                                        onDownloadImage = onDownloadImageItem,
                                        modifier = Modifier.padding(bottom = 88.dp)
                                    )
                                }
                            }

                            AppTab.HOME.route -> {
                                HomeScreen(
                                    uiState = uiState,
                                    onToggleTheme = viewModel::toggleTheme,
                                    onUpdateSearch = viewModel::updateSearchQuery,
                                    onOpenSearch = {
                                        currentTab = AppTab.CATEGORIES
                                    },
                                    onOpenCategories = {
                                        currentTab = AppTab.CATEGORIES
                                    },
                                    onOpenGenerator = { category ->
                                        if (category != null) {
                                            viewModel.selectCategory(category)
                                        } else {
                                            viewModel.setGeneratorMode(GeneratorMode.CATEGORY)
                                        }
                                        currentTab = AppTab.GENERATE
                                    },
                                    onOpenSisterSpecial = {
                                        viewModel.setSpecialTab(SpecialSectionTab.SISTER)
                                        subDestination = SubDestination.SPECIALS
                                    },
                                    onOpenBirthdaySpecial = {
                                        viewModel.setSpecialTab(SpecialSectionTab.BIRTHDAY)
                                        subDestination = SubDestination.SPECIALS
                                    },
                                    onOpenChat = {
                                        subDestination = SubDestination.CHAT
                                    },
                                    onOpenFavorites = {
                                        libraryInitialTab = LibraryTab.FAVORITES
                                        currentTab = AppTab.FAVORITES
                                    },
                                    onCopy = onCopyItem,
                                    onShare = { shareTargetItem = it },
                                    onToggleFavorite = onToggleFavoriteItem,
                                    onDownloadImage = onDownloadImageItem,
                                    onRetryDaily = viewModel::retryDailyShayari,
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }

                            AppTab.CATEGORIES.route -> {
                                CategoriesScreen(
                                    uiState = uiState,
                                    onUpdateSearch = viewModel::updateSearchQuery,
                                    onSelectCategory = { cat ->
                                        viewModel.selectCategory(cat)
                                        currentTab = AppTab.GENERATE
                                    },
                                    onOpenSisterSpecial = {
                                        viewModel.setSpecialTab(SpecialSectionTab.SISTER)
                                        subDestination = SubDestination.SPECIALS
                                    },
                                    onOpenBirthdaySpecial = {
                                        viewModel.setSpecialTab(SpecialSectionTab.BIRTHDAY)
                                        subDestination = SubDestination.SPECIALS
                                    },
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }

                            AppTab.GENERATE.route -> {
                                GeneratorScreen(
                                    uiState = uiState,
                                    onSetMode = viewModel::setGeneratorMode,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSelectStyle = viewModel::selectStyle,
                                    onSelectLineCount = viewModel::selectLineCount,
                                    onUpdatePersonName = viewModel::updatePersonName,
                                    onUpdateCustomPrompt = viewModel::updateCustomPrompt,
                                    onGenerate = viewModel::generateMainShayari,
                                    onOpenSisterSpecial = {
                                        viewModel.setSpecialTab(SpecialSectionTab.SISTER)
                                        subDestination = SubDestination.SPECIALS
                                    },
                                    onOpenBirthdaySpecial = {
                                        viewModel.setSpecialTab(SpecialSectionTab.BIRTHDAY)
                                        subDestination = SubDestination.SPECIALS
                                    },
                                    onOpenChat = {
                                        subDestination = SubDestination.CHAT
                                    },
                                    onCopy = onCopyItem,
                                    onShare = { shareTargetItem = it },
                                    onToggleFavorite = onToggleFavoriteItem,
                                    onDownloadImage = onDownloadImageItem,
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }

                            AppTab.FAVORITES.route -> {
                                LibraryScreen(
                                    uiState = uiState,
                                    initialTab = libraryInitialTab,
                                    onUpdateSearch = viewModel::updateSearchQuery,
                                    onClearHistory = viewModel::clearHistory,
                                    onDeleteItem = viewModel::deleteSavedShayari,
                                    onCopy = onCopyItem,
                                    onShare = { shareTargetItem = it },
                                    onToggleFavorite = onToggleFavoriteItem,
                                    onDownloadImage = onDownloadImageItem,
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }

                            AppTab.PROFILE.route -> {
                                ProfileScreen(
                                    uiState = uiState,
                                    onToggleTheme = viewModel::toggleTheme,
                                    onOpenChat = { subDestination = SubDestination.CHAT },
                                    onOpenSisterSpecial = {
                                        viewModel.setSpecialTab(SpecialSectionTab.SISTER)
                                        subDestination = SubDestination.SPECIALS
                                    },
                                    onOpenBirthdaySpecial = {
                                        viewModel.setSpecialTab(SpecialSectionTab.BIRTHDAY)
                                        subDestination = SubDestination.SPECIALS
                                    },
                                    onOpenHistory = {
                                        libraryInitialTab = LibraryTab.HISTORY
                                        currentTab = AppTab.FAVORITES
                                    },
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }
                        }
                    }

                    // Celebration Overlay (Birthday Confetti, Love/Sister Hearts, Starlight)
                    ShayariCelebrationOverlay(
                        triggerKey = celebrationKey,
                        style = celebrationStyle
                    )

                    // Stylish Floating Bottom Navigation Bar
                    FloatingBottomNavBar(
                        items = navItems,
                        selectedId = if (subDestination == SubDestination.NONE) currentTab.route else "",
                        onSelect = { navItem ->
                            subDestination = SubDestination.NONE
                            currentTab = AppTab.entries.first { it.route == navItem.id }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            shareTargetItem?.let { item ->
                ShareOptionsBottomSheet(
                    item = item,
                    onDismiss = { shareTargetItem = null },
                    onShareTarget = { target ->
                        ShayariActionsHelper.shareText(context, item, target)
                    },
                    onDownloadImage = {
                        onDownloadImageItem(item)
                    }
                )
            }
        }
    }
}

@Composable
private fun SubScreenTopBar(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onBack)
                .testTag("subscreen_back_button"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = SoftCyan
                )
                Text(
                    text = "Back",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
