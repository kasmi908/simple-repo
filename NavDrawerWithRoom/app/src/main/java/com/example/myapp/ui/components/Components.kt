package com.example.myapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapp.data.Word

/** Heart button that changes colour smoothly and "pops" with a spring when tapped. */
@Composable
fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    val scale = remember { Animatable(1f) }
    var previous by remember { mutableStateOf(isFavorite) }

    // Animate only on a real change, not when the row first appears.
    LaunchedEffect(isFavorite) {
        if (previous != isFavorite) {
            previous = isFavorite
            scale.animateTo(1.4f, tween(durationMillis = 120))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
        }
    }

    val tint by animateColorAsState(
        targetValue = if (isFavorite) Color(0xFFE53958) else MaterialTheme.colorScheme.outline,
        animationSpec = tween(durationMillis = 300),
        label = "favoriteTint"
    )

    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
            tint = tint,
            modifier = Modifier.scale(scale.value)
        )
    }
}

@Composable
fun WordCard(
    word: Word,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier) {
        ListItem(
            headlineContent = { Text(word.sourceText, fontWeight = FontWeight.SemiBold) },
            supportingContent = { Text(word.translation) },
            overlineContent = { Text(word.category) },
            trailingContent = { FavoriteButton(word.isFavorite, onToggleFavorite) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}

@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
