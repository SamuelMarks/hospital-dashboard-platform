/**
 * Marketplace template browsing, category filtering, search, and custom widget creation source step.
 */
package io.healthplatform.pulsequery.ui.screens.wizard

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.TemplateResponse
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.a11y_template_card
import pulsequery.composeapp.generated.resources.all_categories
import pulsequery.composeapp.generated.resources.creation_source
import pulsequery.composeapp.generated.resources.no_templates_found
import pulsequery.composeapp.generated.resources.search_templates
import pulsequery.composeapp.generated.resources.search_templates_input
import pulsequery.composeapp.generated.resources.source_custom_http
import pulsequery.composeapp.generated.resources.source_custom_sql
import pulsequery.composeapp.generated.resources.source_custom_text
import pulsequery.composeapp.generated.resources.source_templates

/**
 * Renders the marketplace template list with category chips, custom widget creation shortcuts, and search filter.
 *
 * @param state Active template selection state.
 * @param onCategorySelected Callback when category filter chip is toggled.
 * @param onSearchChanged Callback when search text changes.
 * @param onTemplateSelected Callback when a specific template is selected.
 * @param onStartCustom Callback when initiating custom widget authoring.
 */
@Composable
fun TemplateSelectionContent(
    state: WizardState.TemplateSelection,
    onCategorySelected: (String?) -> Unit,
    onSearchChanged: (String) -> Unit,
    onTemplateSelected: (TemplateResponse) -> Unit,
    onStartCustom: (String) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TemplateCreationSourceRow(onStartCustom = onStartCustom)
        }

        item {
            val searchTemplatesDesc = stringResource(Res.string.search_templates_input)
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChanged,
                placeholder = { Text(stringResource(Res.string.search_templates)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = searchTemplatesDesc }
            )
        }

        item {
            TemplateCategoryChipsRow(
                categories = state.categories,
                selectedCategory = state.selectedCategory,
                onCategorySelected = onCategorySelected
            )
        }

        item {
            TemplateEmptyPlaceholderSection(isEmpty = state.filteredTemplates.isEmpty())
        }

        items(state.filteredTemplates) { template ->
            TemplateCard(
                template = template,
                onClick = { onTemplateSelected(template) }
            )
        }
    }
}

/**
 * Renders the creation source filter chips row inside [TemplateSelectionContent].
 *
 * @param onStartCustom Callback invoked when a custom creation source chip is clicked.
 */
@Composable
@NonRestartableComposable
private fun TemplateCreationSourceRow(onStartCustom: (String) -> Unit) {
    Text(
        text = stringResource(Res.string.creation_source),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.semantics { heading() }
    )
    Spacer(modifier = Modifier.height(4.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = true,
            onClick = {},
            label = { Text(stringResource(Res.string.source_templates)) },
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        )
        FilterChip(
            selected = false,
            onClick = { onStartCustom("SQL") },
            label = { Text(stringResource(Res.string.source_custom_sql)) },
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        )
        FilterChip(
            selected = false,
            onClick = { onStartCustom("HTTP") },
            label = { Text(stringResource(Res.string.source_custom_http)) },
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        )
        FilterChip(
            selected = false,
            onClick = { onStartCustom("TEXT") },
            label = { Text(stringResource(Res.string.source_custom_text)) },
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
}

/**
 * Renders the category filter chips row inside [TemplateSelectionContent].
 *
 * @param categories Available template category names.
 * @param selectedCategory Currently selected category or null for all.
 * @param onCategorySelected Callback invoked when a category chip is clicked.
 */
@Composable
private fun TemplateCategoryChipsRow(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onCategorySelected(null) },
            label = { Text(stringResource(Res.string.all_categories)) },
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        )
        categories.forEach { category ->
            FilterChip(
                selected = selectedCategory.equals(category, ignoreCase = true),
                onClick = { onCategorySelected(category) },
                label = { Text(category) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            )
        }
    }
}

/**
 * Renders the empty state box when no templates match the current search/category filter.
 *
 * @param isEmpty Whether the filtered template list is empty.
 */
@Composable
private fun TemplateEmptyPlaceholderSection(isEmpty: Boolean) {
    if (isEmpty) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(Res.string.no_templates_found),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Renders an individual template card in the marketplace with button role and 48.dp touch target.
 *
 * @param template The template item to render.
 * @param onClick Callback when the card is clicked.
 */
@Composable
fun TemplateCard(
    template: TemplateResponse,
    onClick: () -> Unit
) {
    val cardDescription = stringResource(
        Res.string.a11y_template_card,
        template.title
    )
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .semantics {
                role = Role.Button
                contentDescription = cardDescription
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        TemplateCardContent(template = template)
    }
}

/**
 * Renders the interior content of [TemplateCard].
 *
 * @param template The template item to render.
 */
@Composable
private fun TemplateCardContent(template: TemplateResponse) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = template.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
            SuggestionChip(
                onClick = {},
                label = { Text(template.category) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            )
        }
        if (!template.description.isNullOrBlank()) {
            Text(
                text = template.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
