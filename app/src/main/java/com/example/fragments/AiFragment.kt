package com.example.fragments

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.appbar.MaterialToolbar

class AiFragment : Fragment() {

    private var prevToolbarBg: ColorStateList? = null
    private var prevToolbarTitleColor: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )

            setContent {
                MaterialTheme {
                    AiScreen(
                        onBack = { findNavController().navigateUp() },
                        onNavigateToSecond = {
                            findNavController().navigate(R.id.action_AiFragment_to_SecondFragment)
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Change the XML Toolbar scheme while this fragment is visible
        val toolbar = activity?.findViewById<MaterialToolbar>(R.id.toolbar) ?: return

        prevToolbarBg = toolbar.backgroundTintList
//        prevToolbarTitleColor = toolbar.titleTextColor

        // Pick a scheme that is visibly different for testing:
        toolbar.setBackgroundColor(Color.parseColor("#111111"))
        toolbar.setTitleTextColor(Color.WHITE)
        toolbar.subtitle = "AI"
    }

    override fun onPause() {
        // Restore toolbar scheme
        val toolbar = activity?.findViewById<MaterialToolbar>(R.id.toolbar)
        if (toolbar != null) {
            prevToolbarBg?.let { toolbar.backgroundTintList = it }
            prevToolbarTitleColor?.let { toolbar.setTitleTextColor(it) }
            toolbar.subtitle = null
        }
        super.onPause()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiScreen(
    onBack: () -> Unit,
    onNavigateToSecond: () -> Unit
) {
    val itemsList = remember { (1..40).map { "Scrollable item #$it" } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AiFragment") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Right side buttons (menu / refresh etc.)
                    IconButton(onClick = { /* no-op for now */ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { /* no-op for now */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Composable Screen", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Use the button below to navigate to SecondFragment and test the back button returning to AiFragment."
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onNavigateToSecond) {
                            Text("Go to SecondFragment")
                        }
                    }
                }
            }

            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Left / Right actions demo", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text("Top bar has Back on the left and Refresh / More on the right.")
                    }
                }
            }

            items(itemsList) { row ->
                Card {
                    Text(
                        text = row,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}
