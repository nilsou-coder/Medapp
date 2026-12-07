package com.assistantclinique.mobile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.assistantclinique.mobile.data.db.entities.ProtocolEntity
import com.assistantclinique.mobile.data.db.entities.ProtocolSource

@Composable
fun ProtocolListScreen(
    protocols: List<ProtocolEntity>,
    onOpen: (String) -> Unit,
    onNewProtocol: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Protocoles") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewProtocol) {
                Icon(Icons.Filled.Add, contentDescription = "Nouveau protocole")
            }
        },
    ) { padding ->
        if (protocols.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Aucun protocole enregistré.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(protocols, key = { it.id }) { protocol ->
                    ListItem(
                        headlineContent = { Text(protocol.name) },
                        supportingContent = {
                            Text(
                                when (protocol.source) {
                                    ProtocolSource.SOCIETE_SAVANTE -> "Société savante" +
                                        (protocol.version?.let { " · v$it" } ?: "")
                                    ProtocolSource.LOCAL -> "Protocole local" +
                                        (if (protocol.isUserModified) " (modifié)" else "")
                                },
                            )
                        },
                        modifier = Modifier.fillMaxWidth().clickable { onOpen(protocol.id) },
                    )
                    Divider()
                }
            }
        }
    }
}
