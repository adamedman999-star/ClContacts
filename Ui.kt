package com.tim.clcontacts

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun sectionOf(name: String): String {
    val ch = name.trim().firstOrNull() ?: return "#"
    return if (ch.isLetter()) ch.uppercase() else "#"
}

private fun openContact(ctx: Context, ct: Contact) {
    val uri = Repo.lookupUri(ct) ?: return
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
    }
}

private fun call(ctx: Context, number: String) {
    val action = if (hasPerm(ctx, Manifest.permission.CALL_PHONE)) Intent.ACTION_CALL else Intent.ACTION_DIAL
    try {
        ctx.startActivity(Intent(action, Uri.parse("tel:${Uri.encode(number)}")))
    } catch (_: Exception) {
    }
}

@Composable
fun ClContactsApp() {
    val ctx = LocalContext.current
    val c = MaterialTheme.colorScheme
    var ver by remember { mutableIntStateOf(0) }
    var contacts by remember { mutableStateOf(emptyList<Contact>()) }
    var query by remember { mutableStateOf("") }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { ver++ }

    LaunchedEffect(Unit) {
        permLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE))
    }
    LaunchedEffect(ver) {
        contacts = withContext(Dispatchers.IO) { Repo.loadContacts(ctx) }
    }

    val filtered = remember(contacts, query) {
        val q = query.trim()
        val qd = digitsOf(q)
        if (q.isEmpty()) contacts
        else contacts.filter {
            it.name.contains(q, ignoreCase = true) ||
                (qd.isNotEmpty() && digitsOf(it.number).contains(qd))
        }
    }
    val sections = remember(filtered) {
        filtered.groupBy { sectionOf(it.name) }
            .toList()
            .sortedWith(compareBy<Pair<String, List<Contact>>>({ it.first == "#" }, { it.first }))
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 16.dp, top = 6.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Logo("Contacts", 24.sp)
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Поиск контактов") },
            leadingIcon = { Ico(R.drawable.ic_search, 20.dp, c.onSurfaceVariant) },
            singleLine = true,
            shape = RoundedCornerShape(23.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
        )

        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        ) {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        if (contacts.isEmpty()) "Контактов пока нет" else "Ничего не найдено",
                        fontSize = 14.sp,
                        color = c.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            sections.forEach { (letter, group) ->
                item(key = "h_$letter") { SectionChip(letter) }
                items(group, key = { it.id }) { ct ->
                    ContactCard(
                        ct = ct,
                        onOpen = { openContact(ctx, ct) },
                        onCall = { call(ctx, ct.number) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionChip(title: String) {
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(ClDim.chip)
    Text(
        title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = c.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(top = 12.dp, bottom = 6.dp)
            .clip(shape)
            .background(c.surface)
            .border(1.dp, c.outline, shape)
            .padding(horizontal = 14.dp, vertical = 5.dp),
    )
}

@Composable
private fun ContactCard(ct: Contact, onOpen: () -> Unit, onCall: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(ClDim.card)
    Row(
        Modifier
            .padding(bottom = 6.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface)
            .border(1.dp, c.outline, shape)
            .clickable(onClick = onOpen)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(ct.name, ClDim.rowAvatar)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                ct.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                listOfNotNull(ct.label, pretty(ct.number)).joinToString(" · "),
                fontSize = 12.sp,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        CircleBtn(R.drawable.ic_phone, c.surfaceVariant, c.onSurface, 38.dp, 18.dp, onCall)
    }
}
