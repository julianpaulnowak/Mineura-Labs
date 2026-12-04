package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.MineuraDatabase
import com.example.data.model.AppTab
import com.example.data.preferences.UserPrefsStore
import com.example.data.repository.MineuraRepository
import com.example.ui.MineuraViewModel
import com.example.ui.components.MiloGuideDock
import com.example.ui.screens.ExamplesScreen
import com.example.ui.screens.MethodScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.WalkScreen
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoftBg
import com.example.ui.theme.InkNavy
import com.example.ui.theme.IvorySurface
import com.example.ui.theme.LocalMineuraGlass
import com.example.ui.theme.MineuraAmbientBackdrop
import com.example.ui.theme.MineuraTheme
import com.example.ui.theme.NavyDeep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val db = MineuraDatabase.getInstance(applicationContext)
    val prefs = UserPrefsStore(applicationContext)
    val repository = MineuraRepository(db.mineuraDao(), prefs)

    setContent {
      val viewModel: MineuraViewModel = viewModel(
        factory = MineuraViewModel.Factory(repository)
      )
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      MineuraTheme(backdropTheme = uiState.backdropTheme) {
        MineuraApp(viewModel = viewModel)
      }
    }
  }
}

private data class NavTabMeta(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector
)

private val NAV_TABS = listOf(
  NavTabMeta(AppTab.STUDIO, R.string.nav_studio, Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance),
  NavTabMeta(AppTab.WALK, R.string.nav_walk, Icons.Filled.DirectionsWalk, Icons.Outlined.DirectionsWalk),
  NavTabMeta(AppTab.EXAMPLES, R.string.nav_examples, Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
  NavTabMeta(AppTab.METHOD, R.string.nav_method, Icons.Filled.Shield, Icons.Outlined.Shield)
)

@Composable
fun MineuraApp(viewModel: MineuraViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val glass = LocalMineuraGlass.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var pendingImportJson by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.consumeSnackbar()
    }
  }

  val exportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri: Uri? ->
    if (uri != null) {
      scope.launch {
        val json = viewModel.buildExportJson()
        val result = withContext(Dispatchers.IO) {
          runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
              out.write(json.toByteArray(Charsets.UTF_8))
            }
          }
        }
        if (result.isSuccess) {
          viewModel.postSnackbar("Exported mineura-palaces.json")
        } else {
          viewModel.postSnackbar("Could not write backup file.")
        }
      }
    }
  }

  val importLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    if (uri != null) {
      scope.launch {
        val raw = withContext(Dispatchers.IO) {
          runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
          }.getOrNull()
        }
        if (raw.isNullOrBlank()) {
          viewModel.postSnackbar("Could not read selected file.")
        } else {
          pendingImportJson = raw
        }
      }
    }
  }

  BackHandler(
    enabled = uiState.miloState.tourStepIndex != null ||
      uiState.walkState.isActive ||
      uiState.currentTab != AppTab.STUDIO
  ) {
    when {
      uiState.miloState.tourStepIndex != null -> viewModel.minimizeMiloBubble()
      uiState.walkState.isActive -> viewModel.exitWalk()
      uiState.currentTab != AppTab.STUDIO -> viewModel.selectTab(AppTab.STUDIO)
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    // Ambient glowing backdrop in Senfgelb (default), Weiß, or Schwarz
    MineuraAmbientBackdrop(backdropTheme = uiState.backdropTheme)

    val useRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail) {
        NavigationRail(
          containerColor = glass.barFill,
          modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
          Spacer(modifier = Modifier.padding(top = 12.dp))
          NAV_TABS.forEach { item ->
            val selected = uiState.currentTab == item.tab
            NavigationRailItem(
              selected = selected,
              onClick = { viewModel.selectTab(item.tab) },
              icon = {
                Icon(
                  imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                  contentDescription = stringResource(item.labelRes)
                )
              },
              label = { Text(stringResource(item.labelRes)) },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = CoralPrimary,
                selectedTextColor = glass.primaryInk,
                indicatorColor = CoralSoftBg.copy(alpha = if (glass.isDark) 0.25f else 0.85f),
                unselectedIconColor = glass.secondaryInk,
                unselectedTextColor = glass.secondaryInk
              ),
              modifier = Modifier.testTag("nav_${item.tab.route}")
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          MineuraTopBar(
            onBrandClick = { viewModel.selectTab(AppTab.STUDIO) },
            onStartTour = { viewModel.startGuidedTour(0) }
          )
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              containerColor = glass.barFill,
              windowInsets = WindowInsets.navigationBars,
              tonalElevation = 0.dp
            ) {
              NAV_TABS.forEach { item ->
                val selected = uiState.currentTab == item.tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(item.tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = stringResource(item.labelRes)
                    )
                  },
                  label = {
                    Text(
                      text = stringResource(item.labelRes),
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CoralPrimary,
                    selectedTextColor = glass.primaryInk,
                    indicatorColor = CoralSoftBg.copy(alpha = if (glass.isDark) 0.25f else 0.85f),
                    unselectedIconColor = glass.secondaryInk,
                    unselectedTextColor = glass.secondaryInk
                  ),
                  modifier = Modifier.testTag("nav_${item.tab.route}")
                )
              }
            }
          }
        }
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
          AnimatedContent(
            targetState = uiState.currentTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "mineura_tab_transition"
          ) { tab ->
            when (tab) {
              AppTab.STUDIO -> StudioScreen(
                uiState = uiState,
                onSelectPalace = viewModel::selectPalace,
                onCreatePalace = viewModel::createPalace,
                onUpdatePalace = viewModel::updatePalace,
                onDeletePalace = viewModel::deletePalace,
                onSaveStation = viewModel::saveStation,
                onDeleteStation = viewModel::deleteStation,
                onMoveStation = viewModel::moveStation,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSelectFilter = viewModel::setStationFilter,
                onToggleRouteMap = viewModel::toggleRouteMap,
                onStartWalk = { viewModel.startWalk(uiState.walkState.mode) },
                onStartWeakestWalk = viewModel::startWeakestWalk,
                onWalkFromStation = viewModel::startWalkFromStation,
                onQuickGrade = viewModel::quickGradeStation,
                onStartTour = { viewModel.startGuidedTour(0) },
                onOpenExamples = { viewModel.selectTab(AppTab.EXAMPLES) }
              )

              AppTab.WALK -> WalkScreen(
                uiState = uiState,
                onSelectWalkMode = viewModel::setWalkMode,
                onSetTimedSeconds = viewModel::setTimedWalkDuration,
                onStartWalk = { mode -> viewModel.startWalk(mode) },
                onToggleReveal = viewModel::toggleWalkReveal,
                onGradeStation = viewModel::gradeAndAdvanceWalk,
                onStepWalk = viewModel::stepWalk,
                onExitWalk = viewModel::exitWalk,
                onBackToStudio = { viewModel.selectTab(AppTab.STUDIO) }
              )

              AppTab.EXAMPLES -> ExamplesScreen(
                highlightedSectionId = uiState.miloState.spotlightSectionId,
                onLoadTemplate = viewModel::loadExampleTemplate
              )

              AppTab.METHOD -> MethodScreen(
                uiState = uiState,
                onSelectBackdropTheme = viewModel::setBackdropTheme,
                onExportJson = { exportLauncher.launch("mineura-palaces.json") },
                onImportJson = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
              )
            }
          }

          MiloGuideDock(
            miloState = uiState.miloState,
            onToggleBubble = viewModel::toggleMiloBubble,
            onMinimize = viewModel::minimizeMiloBubble,
            onStartTour = { viewModel.startGuidedTour(0) },
            onPrevTour = viewModel::prevTourStep,
            onNextTour = viewModel::nextTourStep,
            onAskSceneIdea = viewModel::askMiloForVividIdea,
            onAskCoachTip = viewModel::askMiloContextualAdvice,
            onJumpExamples = {
              viewModel.minimizeMiloBubble()
              viewModel.selectTab(AppTab.EXAMPLES)
            },
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .let { mod ->
                if (useRail) mod.windowInsetsPadding(WindowInsets.navigationBars) else mod
              }
              .padding(end = 14.dp, bottom = 14.dp, start = 14.dp)
          )
        }
      }
    }
  }

  pendingImportJson?.let { raw ->
    AlertDialog(
      onDismissRequest = { pendingImportJson = null },
      containerColor = IvorySurface,
      title = {
        Text(
          text = "Import Mineura Backup",
          style = MaterialTheme.typography.headlineSmall,
          color = InkNavy
        )
      },
      text = {
        Text(
          text = "Would you like to merge these palaces alongside your existing ones, or replace your current palaces?",
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFF3D506B)
        )
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.importBackupJson(raw, replaceExisting = false)
            pendingImportJson = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
        ) {
          Text("Merge Palaces", color = Color.White)
        }
      },
      dismissButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = {
              viewModel.importBackupJson(raw, replaceExisting = true)
              pendingImportJson = null
            },
            border = BorderStroke(1.5.dp, InkNavy)
          ) {
            Text("Replace All", color = InkNavy)
          }
          TextButton(onClick = { pendingImportJson = null }) {
            Text("Cancel", color = InkNavy)
          }
        }
      }
    )
  }
}

@Composable
private fun MineuraTopBar(
  onBrandClick: () -> Unit,
  onStartTour: () -> Unit
) {
  val glass = LocalMineuraGlass.current
  Surface(
    color = glass.barFill,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.statusBarsPadding()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          onClick = onBrandClick,
          color = Color.Transparent,
          shape = RoundedCornerShape(12.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(end = 6.dp)
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_mineura_palace_icon),
              contentDescription = "Mineura Memory Palace Logo",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .border(1.2.dp, glass.hairlineColor, RoundedCornerShape(11.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "MINEURA",
              style = MaterialTheme.typography.titleLarge,
              color = glass.primaryInk,
              fontWeight = FontWeight.Bold
            )
          }
        }

        Button(
          onClick = onStartTour,
          colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier = Modifier.testTag("top_tour_button")
        ) {
          Text(
            text = "Guided Tour",
            style = MaterialTheme.typography.labelMedium,
            color = IvorySurface
          )
        }
      }
      HorizontalDivider(thickness = 1.dp, color = glass.hairlineColor)
    }
  }
}
