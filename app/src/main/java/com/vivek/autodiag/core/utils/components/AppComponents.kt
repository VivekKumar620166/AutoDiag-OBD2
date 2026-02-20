package com.vivek.autodiag.core.utils.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.vivek.autodiag.core.utils.theme.DiagTokens

@Composable
fun DiagCard(
    modifier: Modifier = Modifier,
    borderColor: Color = DiagTokens.colors.border,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = DiagTokens.colors
    val dimens = DiagTokens.dimens
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusCard),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(dimens.borderStroke, borderColor),
    ) {
        Column(modifier = Modifier.padding(dimens.spaceLg), content = content)
    }
}

@Composable
fun DiagMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = DiagTokens.colors.textPrimary,
) {
    val dimens = DiagTokens.dimens
    DiagCard(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = dimens.spaceXs),
        )
    }
}

@Composable
fun DiagBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val dimens = DiagTokens.dimens
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(dimens.radiusChip))
            .background(containerColor)
            .padding(horizontal = dimens.spaceSm, vertical = dimens.spaceXs),
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun DiagPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = DiagTokens.colors.evCyan,
) {
    val colors = DiagTokens.colors
    val dimens = DiagTokens.dimens
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = colors.textOnAccent,
        ),
        shape = RoundedCornerShape(dimens.radiusChip),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(text = text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DiagOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = DiagTokens.dimens
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(dimens.radiusChip),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(text = text)
    }
}

@Composable
fun <T> DiagChipStrip(
    items: List<T>,
    selectedItem: T,
    itemKey: (T) -> Any,
    itemLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = DiagTokens.dimens
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
    ) {
        items(items, key = itemKey) { item ->
            FilterChip(
                selected = item == selectedItem,
                onClick = { onSelect(item) },
                label = { Text(text = itemLabel(item)) },
            )
        }
    }
}

@Composable
fun DiagHeaderRow(
    title: String,
    trailingBadge: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        trailingBadge()
    }
}

@Composable
fun DiagSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholderText: String,
    modifier: Modifier = Modifier,
) {
    val colors = DiagTokens.colors
    val dimens = DiagTokens.dimens
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholderText) },
        singleLine = true,
        shape = RoundedCornerShape(dimens.radiusCard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.evCyan,
            unfocusedBorderColor = colors.border,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}
