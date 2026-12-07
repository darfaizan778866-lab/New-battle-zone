package com.example.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CafeConfig
import com.example.data.GamingStation
import com.example.data.StationCategory
import com.example.data.StationStatus
import com.example.ui.components.GoogleMapsReviewBanner
import com.example.ui.components.LiveCountdownBadge
import com.example.ui.components.NeonStatusPill
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.stationStatusColor
import com.example.ui.components.statusIconFor
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CustomerArenaScreen(
    stations: List<GamingStation>,
    config: CafeConfig,
    currentTimeMs: Long,
    onBookStation: (GamingStation) -> Unit,
    onBuyTekkenCoins: (packs: Long) -> Unit,
    onBookBoardGame: (gameName: String, matches: Long) -> Unit,
    onRateOnGoogleMaps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by remember { mutableStateOf<StationCategory?>(null) }
    var coinPacks by remember { mutableLongStateOf(1L) }
    var boardMatches by remember { mutableLongStateOf(1L) }
    var selectedBoardGame by remember { mutableStateOf("Carrom Board") }

    val availableCount = stations.count { it.statusEnum() == StationStatus.AVAILABLE }
    val occupiedCount = stations.count { it.statusEnum() == StationStatus.OCCUPIED }

    val filteredStations = remember(stations, selectedFilter) {
        if (selectedFilter == null) {
            stations
        } else if (selectedFilter == StationCategory.ARCADE || selectedFilter == StationCategory.BOARD_GAME) {
            emptyList()
        } else {
            stations.filter { it.categoryEnum() == selectedFilter }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Hero Arena Banner with Live Status Summary
        item(key = "hero_banner") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CarbonSurface,
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.height(190.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_arena_1796635663549),
                        contentDescription = "Battlezone9t Arena Hero",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianVoid.copy(alpha = 0.25f),
                                        ObsidianVoid.copy(alpha = 0.72f),
                                        ObsidianVoid.copy(alpha = 0.96f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NeonStatusPill(
                                label = "LIVE ARENA",
                                color = CyberEmerald,
                                icon = Icons.Default.Bolt,
                            )
                            NeonStatusPill(
                                label = "$availableCount/${stations.size} Open",
                                color = NeonCyan,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = config.cafeName.uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "PS5 • RTX PC • Logitech G29 • Meta Quest 3 • Tekken 3 • Carrom & Ludo",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "$availableCount Available",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CyberEmerald,
                                )
                                Text(
                                    text = "•",
                                    color = TextSecondary,
                                )
                                Text(
                                    text = "$occupiedCount In-Game",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrimsonPulse,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Prominent Google Maps Review CTA
        item(key = "google_maps_review") {
            GoogleMapsReviewBanner(onRateClick = onRateOnGoogleMaps)
        }

        // 3. Category Filter Strip
        item(key = "filter_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("All Zones") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = NeonCyan,
                        containerColor = CarbonSurface,
                        labelColor = TextSecondary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedFilter == null,
                        borderColor = BorderSlate,
                        selectedBorderColor = NeonCyan,
                    ),
                    modifier = Modifier.testTag("filter_all"),
                )
                StationCategory.entries.forEach { cat ->
                    val accent = categoryAccentColor(cat)
                    val isSelected = selectedFilter == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = if (isSelected) null else cat },
                        label = { Text(cat.shortLabel) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(cat),
                                contentDescription = null,
                                tint = if (isSelected) accent else TextSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.2f),
                            selectedLabelColor = accent,
                            containerColor = CarbonSurface,
                            labelColor = TextSecondary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = BorderSlate,
                            selectedBorderColor = accent,
                        ),
                        modifier = Modifier.testTag("filter_${cat.name.lowercase()}"),
                    )
                }
            }
        }

        // 4. Hardware Stations List (PS5-1..3, PC-1, G29-1, VR-1..2)
        if (filteredStations.isNotEmpty()) {
            item(key = "stations_header") {
                SectionHeading(
                    title = "TIMED GAMING STATIONS",
                    subtitle = "Real-time availability & live countdown timers",
                )
            }

            items(filteredStations, key = { it.id }) { station ->
                StationInventoryCard(
                    station = station,
                    hourlyRate = config.hourlyRateFor(station.categoryEnum()),
                    currentTimeMs = currentTimeMs,
                    onBookClick = { onBookStation(station) },
                )
            }
        }

        // 5. Arcade Section: Tekken 3 Coin-Based Tracking (₹10 = 4 Coins)
        if (selectedFilter == null || selectedFilter == StationCategory.ARCADE) {
            item(key = "arcade_tekken3") {
                TekkenArcadeCard(
                    config = config,
                    packs = coinPacks,
                    onPacksChange = { coinPacks = it.coerceIn(1L, 25L) },
                    onOrderCoins = { onBuyTekkenCoins(coinPacks) },
                )
            }
        }

        // 6. Board Games Section: Carrom Board & Ludo ("Lose to Pay" ₹20)
        if (selectedFilter == null || selectedFilter == StationCategory.BOARD_GAME) {
            item(key = "board_games_section") {
                BoardGamesLoseToPayCard(
                    config = config,
                    selectedGame = selectedBoardGame,
                    onSelectGame = { selectedBoardGame = it },
                    matches = boardMatches,
                    onMatchesChange = { boardMatches = it.coerceIn(1L, 10L) },
                    onBookMatch = { onBookBoardGame(selectedBoardGame, boardMatches) },
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
    }
}

@Composable
private fun StationInventoryCard(
    station: GamingStation,
    hourlyRate: Long,
    currentTimeMs: Long,
    onBookClick: () -> Unit,
) {
    val category = station.categoryEnum()
    val status = station.statusEnum()
    val accent = categoryAccentColor(category)
    val statusColor = stationStatusColor(status)
    val remainingMs = (station.sessionEndEpochMs - currentTimeMs).coerceAtLeast(0L)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CarbonSurface,
        border = BorderStroke(
            1.dp,
            if (status == StationStatus.AVAILABLE) accent.copy(alpha = 0.45f) else BorderSlate,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("station_card_${station.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                    modifier = Modifier.size(50.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIcon(category),
                            contentDescription = category.displayName,
                            tint = accent,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = station.stationCode,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        NeonStatusPill(
                            label = status.label,
                            color = statusColor,
                            icon = statusIconFor(status),
                        )
                    }
                    Text(
                        text = station.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹$hourlyRate",
                        style = MaterialTheme.typography.headlineSmall,
                        color = accent,
                    )
                    Text(
                        text = "/ hour",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }

            if (status == StationStatus.OCCUPIED) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedSlate)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (station.currentPlayerAlias.isNotBlank()) {
                            "In session: ${station.currentPlayerAlias}"
                        } else {
                            "Active gaming session"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    LiveCountdownBadge(remainingMs = remainingMs)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                if (status == StationStatus.MAINTENANCE) {
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Under Maintenance")
                    }
                } else {
                    Button(
                        onClick = onBookClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (status == StationStatus.AVAILABLE) accent else ElevatedSlate,
                            contentColor = if (status == StationStatus.AVAILABLE) ObsidianVoid else TextPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("book_station_${station.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventAvailable,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (status == StationStatus.AVAILABLE) {
                                "Book ${station.stationCode} Now"
                            } else {
                                "Reserve Next Slot"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TekkenArcadeCard(
    config: CafeConfig,
    packs: Long,
    onPacksChange: (Long) -> Unit,
    onOrderCoins: () -> Unit,
) {
    val totalCoins = packs * config.tekkenCoinsPerPack
    val totalInr = packs * config.tekkenPackPrice

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, CrimsonPulse.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("arcade_tekken_card"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            CrimsonPulse.copy(alpha = 0.14f),
                            CarbonSurface,
                            ElectricViolet.copy(alpha = 0.10f),
                        ),
                    ),
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CrimsonPulse.copy(alpha = 0.2f),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.VideogameAsset,
                                contentDescription = "Tekken 3 Arcade",
                                tint = CrimsonPulse,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "TEKKEN 3 ARCADE",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Classic Coin-Op Cabinet • ₹${config.tekkenPackPrice} = ${config.tekkenCoinsPerPack} Coins",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                NeonStatusPill(
                    label = "COIN PACKS",
                    color = SolarAmber,
                    icon = Icons.Default.MonetizationOn,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElevatedSlate)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onPacksChange(packs - 1) },
                        modifier = Modifier.testTag("tekken_minus_button"),
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease packs", tint = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$totalCoins COINS",
                            style = MaterialTheme.typography.titleLarge,
                            color = SolarAmber,
                        )
                        Text(
                            text = "$packs Pack${if (packs > 1) "s" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    IconButton(
                        onClick = { onPacksChange(packs + 1) },
                        modifier = Modifier.testTag("tekken_plus_button"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase packs", tint = TextPrimary)
                    }
                }

                Button(
                    onClick = onOrderCoins,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SolarAmber,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("buy_tekken_coins_button"),
                ) {
                    Text(
                        text = "Buy ₹$totalInr",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardGamesLoseToPayCard(
    config: CafeConfig,
    selectedGame: String,
    onSelectGame: (String) -> Unit,
    matches: Long,
    onMatchesChange: (Long) -> Unit,
    onBookMatch: () -> Unit,
) {
    val totalInr = matches * config.boardGamePrice

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("board_games_card"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            CyberEmerald.copy(alpha = 0.12f),
                            CarbonSurface,
                        ),
                    ),
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyberEmerald.copy(alpha = 0.18f),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = "Carrom and Ludo",
                                tint = CyberEmerald,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "CARROM & LUDO",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "\"Lose to Pay\" Mode • ₹${config.boardGamePrice} per match",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                NeonStatusPill(label = "LOSE TO PAY", color = CyberEmerald)
            }

            // Game Selector Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf("Carrom Board", "Ludo").forEach { game ->
                    val active = selectedGame == game
                    Surface(
                        onClick = { onSelectGame(game) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) CyberEmerald.copy(alpha = 0.2f) else ElevatedSlate,
                        border = BorderStroke(1.dp, if (active) CyberEmerald else BorderSlate),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("select_${game.lowercase().replace(" ", "_")}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = game,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) CyberEmerald else TextSecondary,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElevatedSlate)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onMatchesChange(matches - 1) },
                        modifier = Modifier.testTag("board_minus_button"),
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease matches", tint = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$matches MATCH${if (matches > 1) "ES" else ""}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Loser pays ₹$totalInr",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald,
                        )
                    }
                    IconButton(
                        onClick = { onMatchesChange(matches + 1) },
                        modifier = Modifier.testTag("board_plus_button"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase matches", tint = TextPrimary)
                    }
                }

                Button(
                    onClick = onBookMatch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberEmerald,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("book_board_match_button"),
                ) {
                    Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Play ₹$totalInr", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
