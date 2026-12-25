package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.GlossaryTerm
import com.example.data.model.KnowledgeItem
import com.example.data.model.LabDataset
import com.example.data.model.PeriodicElement
import com.example.ui.KnowFilterState
import com.example.ui.KnowTab
import com.example.ui.components.ApparatusThumb
import com.example.ui.components.FormulaPill
import com.example.ui.components.TagBadge
import com.example.ui.theme.LineSubtle
import com.example.ui.theme.LocalChemoraPalette
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun KnowScreen(
    dataset: LabDataset,
    state: KnowFilterState,
    onSelectTab: (KnowTab) -> Unit,
    onCatalogQueryChange: (String) -> Unit,
    onCatalogCategoryChange: (String) -> Unit,
    onGlossaryQueryChange: (String) -> Unit,
    onGlossaryCategoryChange: (String) -> Unit,
    onOpenKnowledgeItem: (KnowledgeItem?) -> Unit,
    onOpenElement: (PeriodicElement?) -> Unit,
    onToggleGlossaryTerm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.know_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PillTabButton(
                label = stringResource(R.string.know_tab_catalog),
                selected = state.activeTab == KnowTab.CATALOG,
                onClick = { onSelectTab(KnowTab.CATALOG) },
                modifier = Modifier.testTag("know_tab_catalog")
            )
            PillTabButton(
                label = stringResource(R.string.know_tab_periodic),
                selected = state.activeTab == KnowTab.PERIODIC,
                onClick = { onSelectTab(KnowTab.PERIODIC) },
                modifier = Modifier.testTag("know_tab_periodic")
            )
            PillTabButton(
                label = stringResource(R.string.know_tab_glossary),
                selected = state.activeTab == KnowTab.GLOSSARY,
                onClick = { onSelectTab(KnowTab.GLOSSARY) },
                modifier = Modifier.testTag("know_tab_glossary")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (state.activeTab) {
            KnowTab.CATALOG -> CatalogContent(
                items = dataset.knowledge,
                categories = dataset.knowledgeCategories,
                query = state.catalogQuery,
                selectedCategory = state.catalogCategory,
                onQueryChange = onCatalogQueryChange,
                onCategoryChange = onCatalogCategoryChange,
                onItemClick = onOpenKnowledgeItem,
                modifier = Modifier.weight(1f)
            )
            KnowTab.PERIODIC -> PeriodicTableContent(
                elements = dataset.elements,
                categories = dataset.elementCategories,
                onElementClick = onOpenElement,
                modifier = Modifier.weight(1f)
            )
            KnowTab.GLOSSARY -> GlossaryContent(
                terms = dataset.glossaryTerms,
                categories = dataset.glossaryCategories,
                query = state.glossaryQuery,
                selectedCategory = state.glossaryCategory,
                expandedIds = state.expandedGlossaryIds,
                onQueryChange = onGlossaryQueryChange,
                onCategoryChange = onGlossaryCategoryChange,
                onToggleTerm = onToggleGlossaryTerm,
                modifier = Modifier.weight(1f)
            )
        }
    }

    state.selectedKnowledgeItem?.let { item ->
        KnowledgeDetailDialog(
            item = item,
            onDismiss = { onOpenKnowledgeItem(null) }
        )
    }

    state.selectedElement?.let { element ->
        val categoryLabel = dataset.elementCategories.firstOrNull { it.first == element.category }?.second
            ?: element.category
        ElementDetailDialog(
            element = element,
            categoryLabel = categoryLabel,
            onDismiss = { onOpenElement(null) }
        )
    }
}

@Composable
private fun CatalogContent(
    items: List<KnowledgeItem>,
    categories: List<String>,
    query: String,
    selectedCategory: String,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onItemClick: (KnowledgeItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(items, query, selectedCategory) {
        val q = query.trim().lowercase()
        items.filter { item ->
            val catMatch = selectedCategory == "all" || item.category == selectedCategory
            val qMatch = q.isEmpty() ||
                "${item.name} ${item.description} ${item.formula} ${item.formulaName}"
                    .lowercase()
                    .contains(q)
            catMatch && qMatch
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        SearchInput(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(R.string.catalog_search_hint),
            testTag = "catalog_search_input"
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                val label = if (cat == "all") {
                    stringResource(R.string.catalog_all)
                } else {
                    cat.replaceFirstChar { it.uppercase() }
                }
                FilterChipPill(
                    label = label,
                    selected = selectedCategory == cat,
                    onClick = { onCategoryChange(cat) },
                    modifier = Modifier.testTag("catalog_chip_$cat")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (filtered.size == 1) {
                stringResource(R.string.catalog_count_one)
            } else {
                stringResource(R.string.catalog_count_many, filtered.size)
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.catalog_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Surface(
                        onClick = { onItemClick(item) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, LineSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("catalog_card_${item.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            ApparatusThumb(
                                imageAssetPath = item.image,
                                contentDescription = item.name,
                                height = 104.dp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            TagBadge(text = item.tag.ifBlank { item.category })
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.formula.isNotBlank() && item.formula != "—") {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.formula,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun GlossaryContent(
    terms: List<GlossaryTerm>,
    categories: List<String>,
    query: String,
    selectedCategory: String,
    expandedIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onToggleTerm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(terms, query, selectedCategory) {
        val q = query.trim().lowercase()
        terms.filter { term ->
            val catMatch = selectedCategory == "All Terms" || term.category == selectedCategory
            val qMatch = q.isEmpty() ||
                "${term.term} ${term.definition}".lowercase().contains(q)
            catMatch && qMatch
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        SearchInput(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(R.string.glossary_search_hint),
            testTag = "glossary_search_input"
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                FilterChipPill(
                    label = cat,
                    selected = selectedCategory == cat,
                    onClick = { onCategoryChange(cat) }
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.glossary_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { term ->
                    val expanded = term.id in expandedIds
                    val palette = LocalChemoraPalette.current
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (expanded) palette.border else LineSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("glossary_term_${term.id}")
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clickable { onToggleTerm(term.id) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = term.term,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    TagBadge(text = term.category)
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = TextMuted
                                )
                            }
                            AnimatedVisibility(
                                visible = expanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column(
                                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = term.definition,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    if (term.formula.isNotBlank()) {
                                        FormulaPill(formula = term.formula)
                                    }
                                    if (term.example.isNotBlank()) {
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(
                                                    SpanStyle(
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = TextPrimary
                                                    )
                                                ) {
                                                    append(stringResource(R.string.glossary_example_label))
                                                }
                                                append(term.example)
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextMuted
                                        )
                                    }
                                    if (term.relatedTerms.isNotEmpty()) {
                                        Text(
                                            text = stringResource(
                                                R.string.glossary_related_label,
                                                term.relatedTerms.joinToString(", ")
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeDetailDialog(
    item: KnowledgeItem,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val palette = LocalChemoraPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, palette.border.copy(alpha = 0.55f)),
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
                                colors = listOf(colorScheme.primary, com.example.ui.theme.AccentSky, Color(0xFFA78BFA))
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
                        TagBadge(text = item.tag.ifBlank { item.category })
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(36.dp))
                    }
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    if (item.image.isNotBlank()) {
                        ApparatusThumb(
                            imageAssetPath = item.image,
                            contentDescription = item.name,
                            height = 190.dp
                        )
                    }
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                    if (item.formula.isNotBlank() && item.formula != "—") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FormulaPill(formula = item.formula)
                            if (item.formulaName.isNotBlank()) {
                                Text(
                                    text = item.formulaName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                    if (item.info.isNotBlank()) {
                        Text(
                            text = item.info,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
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
                        modifier = Modifier.testTag("modal_close_button")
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

@Composable
private fun PillTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChemoraPalette.current
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) palette.tint else Color.Transparent,
        border = BorderStroke(1.dp, if (selected) palette.border else LineSubtle),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else TextMuted
            )
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChemoraPalette.current
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) palette.tint else Color.Transparent,
        border = BorderStroke(1.dp, if (selected) palette.border else LineSubtle),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = if (selected) accent else TextMuted
            )
        }
    }
}

@Composable
private fun SearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(text = placeholder, color = TextMuted)
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = TextMuted
            )
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colorScheme.primary,
            unfocusedBorderColor = LineSubtle,
            focusedContainerColor = colorScheme.surface,
            unfocusedContainerColor = colorScheme.surface,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = colorScheme.primary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
