package com.playereden.sudokutogether

import android.os.Bundle
import android.net.Uri
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    private val model: GameViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val background = Cream.toArgb()
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(background, Forest.toArgb()), navigationBarStyle = SystemBarStyle.light(background, Forest.toArgb()))
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            val giftFeedback by model.giftMessage.collectAsStateWithLifecycle()
            val progressBackup by model.progressBackup.collectAsStateWithLifecycle()
            val modelReadiness by model.startup.collectAsStateWithLifecycle()
            val readiness = if (BuildConfig.DEBUG) StartupReadinessTestControl.override.value ?: modelReadiness else modelReadiness
            var startupFinished by rememberSaveable { mutableStateOf(savedInstanceState != null) }
            val showGame = startupCanShowGame(startupFinished, readiness)
            var gameLayoutReady by remember(showGame) { mutableStateOf(false) }
            val handoffReady = showGame && gameLayoutReady
            LaunchedEffect(handoffReady) {
                if (handoffReady && BuildConfig.DEBUG) StartupMusicDiagnostics.record("initial interface layout verified; handoff enabled")
            }
            LaunchedEffect(readiness, startupFinished) {
                if (BuildConfig.DEBUG) StartupMusicDiagnostics.record("startup readiness=$readiness brandingFinished=$startupFinished")
            }
            val musicPanel: @Composable () -> Unit = if (BuildConfig.DEBUG || BuildConfig.BETA3_AUDIO_CANDIDATE) {
                rememberPrivateMusicPilot(enabled = handoffReady && startupCanPlayMusic(startupFinished, readiness, progressBackup.working || progressBackup.recoveryRequired), allowPrivateImport = BuildConfig.DEBUG && !BuildConfig.BETA3_FULL_QA,
                    prewarm = readiness == StartupReadiness.READY && !progressBackup.working && !progressBackup.recoveryRequired && !handoffReady)
            } else { {} }
            var pendingExport by rememberSaveable { mutableStateOf<Uri?>(null) }
            var pendingRestore by rememberSaveable { mutableStateOf<Uri?>(null) }
            val saveProgress = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
                pendingExport = uri
            }
            val openProgress = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                pendingRestore = uri
            }
            LaunchedEffect(pendingExport, pendingRestore, state.busy) {
                if (state.busy) return@LaunchedEffect
                val export = pendingExport
                val restore = pendingRestore
                if (export != null) {
                    pendingExport = null
                    model.exportProgressBackup(export)
                } else if (restore != null) {
                    pendingRestore = null
                    model.previewProgressBackup(restore)
                }
            }
            val actions = remember {
                GameActions(
                    model::setName, model::host, model::showJoin, model::home, model::join,
                    model::select, model::number, model::toggleNotes, model::erase, model::undo,
                    model::replacePartner, model::newPuzzle, model::solo, model::showProfile, model::hostRace,
                    model::sendChat, model::chatVisible, model::chooseCosmetic, model::setUniformNumbers,
                    model::setTouchFeedback, model::setDifficulty, model::requestHint, model::dismissHint,
                    model::setAutoCleanNotes, model::daily, model::openDaily, model::checkWork,
                    model::setRequireRoomCode, rematch = model::rematch, soundEffects = model::setSoundEffects, partnerPing = model::sendPartnerPing, muteCommunication = model::setCommunicationMuted,
                    dismissNameMigrationNotice = model::dismissNameMigrationNotice,
                    toggleFeaturedAchievement = model::toggleFeaturedAchievement
                )
            }
            DisposableEffect(state.page) {
                if (state.page == Page.PLAY) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                onDispose { window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            }
            SudokuTogetherTheme {
                androidx.compose.foundation.layout.Box {
                if (showGame) {
                Box(Modifier.fillMaxSize().testTag("startup_game_root").onGloballyPositioned { coordinates ->
                    if (coordinates.isAttached && coordinates.size.width > 0 && coordinates.size.height > 0) {
                        gameLayoutReady = true
                    }
                }.then(if (!handoffReady) Modifier.semantics { invisibleToUser() } else Modifier)) {
                SudokuApp(
                    state,
                    actions,
                    null,
                    settingsLocked = progressBackup.working || progressBackup.recoveryRequired,
                    settingsExtra = {
                        musicPanel()
                        GiftRedeemSettings(giftFeedback, !state.busy && !state.localSaveBlocked && !progressBackup.working && !progressBackup.recoveryRequired, model::redeemGift)
                        ProgressBackupSettings(
                            progressBackup,
                            enabled = !state.busy && !state.localSaveBlocked,
                            export = { saveProgress.launch("GridMates-Sudoku-progress.json") },
                            open = { openProgress.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }
                        )
                    }
                )
                ProgressBackupRestoreDialog(
                    progressBackup.preview,
                    enabled = !state.busy,
                    dismiss = model::dismissProgressBackupPreview,
                    restore = model::confirmProgressBackupRestore
                )
                }
                }
                if (!handoffReady && startupFinished) {
                    StartupLoadingSurface(failed = readiness == StartupReadiness.FAILED, onClose = { finish() })
                }
                StartupBranding(showInitially = savedInstanceState == null, seriesDrawable = R.drawable.gridmates_v1_runtime_transparent, onFinished = { startupFinished = true })
                }
            }
        }
    }
    override fun onStart() { super.onStart(); model.foreground(true) }
    override fun onStop() { if (!isChangingConfigurations) model.foreground(false); super.onStop() }
}
