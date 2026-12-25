package com.example.game.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backpack
import androidx.compose.material.icons.outlined.CatchingPokemon
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CatchingPokemon
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.game.MonQuestViewModel
import com.example.game.model.AppScreen
import com.example.game.ui.screens.BagScreen
import com.example.game.ui.screens.BattleScreen
import com.example.game.ui.screens.DexScreen
import com.example.game.ui.screens.MonQuestOverlayHost
import com.example.game.ui.screens.StarterScreen
import com.example.game.ui.screens.TeamScreen
import com.example.game.ui.screens.TitleScreen
import com.example.game.ui.screens.WorldScreen
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SlateInk

@Composable
fun MonQuestApp(viewModel: MonQuestViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity
    var bagInitialTab by remember { mutableStateOf("ALL") }

    if (!state.isLoaded) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator()
        }
        return
    }

    // Back press on secondary tabs returns cleanly to the World Map
    if (state.screen in listOf(AppScreen.TEAM, AppScreen.BAG, AppScreen.DEX)) {
        BackHandler { viewModel.navigateTo(AppScreen.WORLD) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.screen) {
            AppScreen.TITLE -> {
                TitleScreen(
                    hasSavedGame = state.save.started && state.monsters.isNotEmpty(),
                    caughtCount = state.save.caughtSpecies.size,
                    badgeCount = state.save.badgeCount,
                    onContinue = viewModel::continueGame,
                    onNewGame = viewModel::openStarterSelection
                )
            }

            AppScreen.STARTER -> {
                StarterScreen(
                    selectedStarterId = state.selectedStarterId,
                    onSelectStarter = viewModel::selectStarterCandidate,
                    onConfirm = viewModel::confirmStarter
                )
            }

            AppScreen.BATTLE -> {
                val battle = state.battle
                if (battle != null) {
                    BattleScreen(
                        battle = battle,
                        team = state.team,
                        bag = state.bag,
                        caughtSpecies = state.save.caughtSpecies,
                        onSetMenu = viewModel::setBattleMenu,
                        onUseMove = viewModel::useMove,
                        onUseItem = viewModel::useBattleItem,
                        onSwitchMonster = viewModel::switchBattleMonster,
                        onRun = viewModel::attemptRun,
                        onFinish = viewModel::finishBattle,
                        winStreak = state.winStreak
                    )
                }
            }

            AppScreen.WORLD, AppScreen.TEAM, AppScreen.BAG, AppScreen.DEX -> {
                val totalBalls = (state.bag["fangball"] ?: 0) + (state.bag["superball"] ?: 0) + (state.bag["meisterball"] ?: 0)
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            NavigationBarItem(
                                selected = state.screen == AppScreen.WORLD,
                                onClick = { viewModel.navigateTo(AppScreen.WORLD) },
                                icon = {
                                    Icon(
                                        if (state.screen == AppScreen.WORLD) Icons.Rounded.Map else Icons.Outlined.Map,
                                        contentDescription = stringResource(R.string.nav_world)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_world)) },
                                modifier = Modifier.testTag("nav_world")
                            )
                            NavigationBarItem(
                                selected = state.screen == AppScreen.TEAM,
                                onClick = { viewModel.navigateTo(AppScreen.TEAM) },
                                icon = {
                                    Icon(
                                        if (state.screen == AppScreen.TEAM) Icons.Rounded.Groups else Icons.Outlined.Groups,
                                        contentDescription = stringResource(R.string.nav_team)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_team)) },
                                modifier = Modifier.testTag("nav_team")
                            )
                            NavigationBarItem(
                                selected = state.screen == AppScreen.BAG,
                                onClick = {
                                    bagInitialTab = "ALL"
                                    viewModel.navigateTo(AppScreen.BAG)
                                },
                                icon = {
                                    Icon(
                                        if (state.screen == AppScreen.BAG) Icons.Rounded.Backpack else Icons.Outlined.Backpack,
                                        contentDescription = stringResource(R.string.nav_bag)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_bag)) },
                                modifier = Modifier.testTag("nav_bag")
                            )
                            NavigationBarItem(
                                selected = state.screen == AppScreen.DEX,
                                onClick = { viewModel.navigateTo(AppScreen.DEX) },
                                icon = {
                                    Icon(
                                        if (state.screen == AppScreen.DEX) Icons.Rounded.CatchingPokemon else Icons.Outlined.CatchingPokemon,
                                        contentDescription = stringResource(R.string.nav_dex)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_dex)) },
                                modifier = Modifier.testTag("nav_dex")
                            )
                        }
                    }
                ) { innerPadding ->
                    when (state.screen) {
                        AppScreen.WORLD -> {
                            WorldScreen(
                                save = state.save,
                                areaName = state.areaName,
                                ballCount = totalBalls,
                                leadMonster = state.leadMonster,
                                followerX = state.followerX,
                                followerY = state.followerY,
                                onMove = { viewModel.movePlayer(it) },
                                onInteract = viewModel::interact,
                                onTapTile = viewModel::walkTowardTile,
                                onStopWalk = viewModel::stopWalk,
                                onOpenMap = viewModel::openTownMap,
                                onOpenShop = {
                                    bagInitialTab = "PREMIUM"
                                    viewModel.navigateTo(AppScreen.BAG)
                                },
                                onStartTower = viewModel::startTowerBattle,
                                onToggleSound = viewModel::toggleSound,
                                onResetGame = viewModel::requestResetGame,
                                hasOverlay = state.overlay != null,
                                winStreak = state.winStreak,
                                towerFloor = state.towerFloor,
                                tapTargetTile = state.tapTargetTile,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        AppScreen.TEAM -> {
                            TeamScreen(
                                team = state.team,
                                box = state.box,
                                bag = state.bag,
                                onSetLead = viewModel::setLeadMonster,
                                onToggleTeamMembership = viewModel::toggleTeamMembership,
                                onOpenDetail = viewModel::openMonsterDetail,
                                onQuickHeal = viewModel::useItemOutOfBattle,
                                onHealCenterShortcut = viewModel::healAllTeam,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        AppScreen.BAG -> {
                            BagScreen(
                                coins = state.save.coins,
                                bag = state.bag,
                                team = state.team,
                                save = state.save,
                                billingConnected = state.billingConnected,
                                billingStatusText = state.billingStatusText,
                                storePrices = state.storePrices,
                                initialTab = bagInitialTab,
                                onBuyItem = viewModel::buyItem,
                                onUseItemOnMonster = viewModel::useItemOutOfBattle,
                                onUseWorldItem = viewModel::useWorldItem,
                                onBuyStoreProduct = { product -> viewModel.buyStoreProduct(activity, product) },
                                onClaimDailyBonus = viewModel::claimDailyBonus,
                                onRestorePurchases = viewModel::restoreStorePurchases,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        AppScreen.DEX -> {
                            DexScreen(
                                seenSpecies = state.save.seenSpecies,
                                caughtSpecies = state.save.caughtSpecies,
                                onChallengeLegendary = viewModel::startLegendaryBattle,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        else -> Unit
                    }
                }
            }
        }

        // Transient German toast banner
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp, start = 24.dp, end = 24.dp)
        ) {
            Surface(
                color = SlateInk.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = state.toastMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentLight,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Modal overlays (Dialog, Shop, TownMap, MonsterDetail, HallOfFame, Reset)
        MonQuestOverlayHost(
            overlay = state.overlay,
            save = state.save,
            monsters = state.monsters,
            bag = state.bag,
            onBuyItem = viewModel::buyItem,
            onOpenPremiumShop = {
                bagInitialTab = "PREMIUM"
                viewModel.navigateTo(AppScreen.BAG)
            },
            onTravelTo = viewModel::travelTo,
            onRenameMonster = viewModel::renameMonster,
            onReleaseMonster = viewModel::releaseMonster,
            onDismiss = viewModel::dismissOverlay,
            onConfirmReset = viewModel::confirmResetGame
        )
    }
}
