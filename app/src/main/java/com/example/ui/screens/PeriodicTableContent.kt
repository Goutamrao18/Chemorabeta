package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.PeriodicElement
import com.example.ui.components.TagBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.elementCategoryColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeriodicTableContent(
    elements: List<PeriodicElement>,
    categories: List<Pair<String, String>>,
    onElementClick: (PeriodicElement) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridMap = remember(elements) {
        buildMap<Pair<Int, Int>, PeriodicElement> {
            elements.forEach { el ->
                val row: Int
                val col: Int
                when (el.category) {
                    "lanthanoid" -> {
                        row = 9
                        col = el.number - 57 + 3
                    }
                    "actinoid" -> {
                        row = 10
                        col = el.number - 89 + 3
                    }
                    else -> {
                        row = el.period
                        col = el.group
                    }
                }
                put(row to col, el)
            }
        }
    }

    val cellSize = 54.dp
    val cellHeight = 58.dp
    val cellGap = 3.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.periodic_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            categories.forEach { (key, label) ->
                val palette = elementCategoryColors(key)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(palette.dot)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
                for (row in 1..10) {
                    if (row == 8) {
                        Spacer(modifier = Modifier.height(10.dp))
                        continue
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
                        for (col in 1..18) {
                            val element = gridMap[row to col]
                            when {
                                element != null -> ElementCell(
                                    element = element,
                                    onClick = { onElementClick(element) },
                                    modifier = Modifier
                                        .width(cellSize)
                                        .height(cellHeight)
                                )
                                row == 6 && col == 3 -> PlaceholderCell(
                                    text = "57–71",
                                    modifier = Modifier
                                        .width(cellSize)
                                        .height(cellHeight)
                                )
                                row == 7 && col == 3 -> PlaceholderCell(
                                    text = "89–103",
                                    modifier = Modifier
                                        .width(cellSize)
                                        .height(cellHeight)
                                )
                                else -> Spacer(
                                    modifier = Modifier
                                        .width(cellSize)
                                        .height(cellHeight)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ElementCell(
    element: PeriodicElement,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = elementCategoryColors(element.category)
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.background)
            .border(1.dp, palette.border, shape)
            .clickable(onClick = onClick)
            .testTag("element_cell_${element.symbol.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 3.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = element.number.toString(),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                color = TextMuted,
                lineHeight = 10.sp
            )
            Text(
                text = element.symbol,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 16.sp
                ),
                color = TextPrimary,
                maxLines = 1
            )
            Text(
                text = element.name,
                fontSize = 8.sp,
                lineHeight = 9.sp,
                color = TextPrimary.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PlaceholderCell(
    text: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(7.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, LineSubtle, shape)
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 9.sp,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ElementDetailDialog(
    element: PeriodicElement,
    categoryLabel: String,
    onDismiss: () -> Unit
) {
    val palette = elementCategoryColors(element.category)
    val unknown = stringResource(R.string.fact_unknown)
    val periodGroup = if (element.category == "lanthanoid" || element.category == "actinoid") {
        "${element.period} / ${stringResource(R.string.fact_f_block)}"
    } else {
        "${element.period} / ${element.group}"
    }

    val facts = listOf(
        stringResource(R.string.fact_atomic_number) to element.number.toString(),
        stringResource(R.string.fact_atomic_mass) to element.atomicMass.ifBlank { unknown },
        stringResource(R.string.fact_period_group) to periodGroup,
        stringResource(R.string.fact_block) to element.block,
        stringResource(R.string.fact_phase) to element.phase.ifBlank { unknown },
        stringResource(R.string.fact_electron_config) to (element.electronConfiguration ?: unknown),
        stringResource(R.string.fact_electronegativity) to (element.electronegativity?.toString() ?: unknown),
        stringResource(R.string.fact_melting_point) to (element.meltingPoint?.let { "$it K" } ?: unknown),
        stringResource(R.string.fact_boiling_point) to (element.boilingPoint?.let { "$it K" } ?: unknown),
        stringResource(R.string.fact_density) to (element.density?.let { "$it g/cm³ (g/L for gases)" } ?: unknown),
        stringResource(R.string.fact_oxidation_states) to (element.oxidationStates ?: unknown),
        stringResource(R.string.fact_discovered) to (element.discoveredYear ?: unknown)
    )

    val colorScheme = MaterialTheme.colorScheme
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(palette.dot, palette.dot.copy(alpha = 0.25f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TagBadge(
                            text = categoryLabel,
                            color = palette.dot,
                            background = palette.background
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(36.dp))
                    }

                    Text(
                        text = "${element.name} (${element.symbol})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )

                    if (element.shells.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colorScheme.surfaceVariant.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, LineSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                com.example.ui.components.ElectronShellOrbital(
                                    symbol = element.symbol,
                                    shells = element.shells,
                                    accentColor = palette.dot
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(
                                        R.string.shells_label,
                                        element.shells.joinToString(" · ")
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    Text(
                        text = element.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary.copy(alpha = 0.9f)
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, LineSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            facts.forEach { (label, value) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                        modifier = Modifier.weight(0.45f)
                                    )
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = TextPrimary,
                                        modifier = Modifier.weight(0.55f)
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, LineSubtle),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("element_modal_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
