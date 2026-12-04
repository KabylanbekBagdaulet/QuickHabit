package com.example.quickhabit.presentation.quotes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quickhabit.domain.model.Quote
import com.example.quickhabit.presentation.components.EmptyState
import com.example.quickhabit.presentation.components.ErrorState
import com.example.quickhabit.presentation.components.LoadingState
import com.example.quickhabit.presentation.theme.QuickHabitTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun QuotesRoute(onBack: () -> Unit, viewModel: QuotesViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    QuotesScreen(uiState = uiState, onRefresh = viewModel::refresh, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotesScreen(uiState: QuotesUiState, onRefresh: () -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Motivation") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh quotes")
                    }
                }
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when {
            uiState.isLoading -> LoadingState(modifier = contentModifier)
            uiState.error != null -> ErrorState(message = uiState.error, onRetry = onRefresh, modifier = contentModifier)
            uiState.quotes.isEmpty() -> EmptyState(
                title = "No quotes yet",
                subtitle = "Load fresh quotes from the internet",
                buttonText = "Retry",
                onButtonClick = onRefresh,
                modifier = contentModifier
            )
            else -> Column(modifier = contentModifier) {
                if (uiState.isRefreshing) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                AnimatedVisibility(visible = uiState.isOffline) {
                    Text(
                        text = "Offline: showing saved quotes",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.quotes, key = { it.id }) { quote -> QuoteCard(quote) }
                }
            }
        }
    }
}

@Composable
fun QuoteCard(quote: Quote, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "“${quote.text}”", style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "— ${quote.author}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuotesScreenPreview() {
    QuickHabitTheme {
        QuotesScreen(
            uiState = QuotesUiState(
                quotes = listOf(Quote(1, "Small steps every day.", "Unknown")),
                isLoading = false,
                isOffline = true
            ),
            onRefresh = {},
            onBack = {}
        )
    }
}
