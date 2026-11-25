package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Contact
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

/**
 * S-PR7 — Add Contact (Search User ID, copy own ID, 3 circular Shell shortcuts: My QR Code, Scan to add, Invite Friends)
 */
@Composable
fun AddContactScreen(
    currentUserId: String,
    currentUserYukiId: String,
    contacts: List<Contact>,
    blockedUsers: List<Contact>,
    onLookup: (String) -> Contact?,
    onMemberFound: (Contact) -> Unit,
    onOpenQrScanner: () -> Unit,
    onNewGroup: () -> Unit,
    onNewCommunity: () -> Unit,
    onBack: () -> Unit,
    onOpenMyQr: () -> Unit = {},
    onLookupRemote: (suspend (String) -> Result<Contact?>)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var queryInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var foundContact by remember { mutableStateOf<Contact?>(null) }

    val cleanDigitsOnly = remember(queryInput) {
        queryInput.replace("YK-", "", ignoreCase = true)
            .replace("yk", "", ignoreCase = true)
            .replace(" ", "")
            .replace("-", "")
            .trim()
    }

    val isInputPlausible = cleanDigitsOnly.length in 6..12

    fun performSearch() {
        val cleanSelf = currentUserYukiId.replace("YK-", "").replace(" ", "").trim()

        if (cleanDigitsOnly.isBlank()) {
            errorMessage = "Please enter a valid YUKI ID"
            return
        }
        if (cleanDigitsOnly.equals(cleanSelf, ignoreCase = true)) {
            errorMessage = "That's your own YUKI ID"
            return
        }
        if (blockedUsers.any { it.yukiId.replace(" ", "") == cleanDigitsOnly }) {
            errorMessage = "This member is blocked in Privacy Settings."
            return
        }

        keyboardController?.hide()
        errorMessage = null
        foundContact = null

        val local = onLookup(queryInput)
        if (local != null) {
            foundContact = local
            onMemberFound(local)
            return
        }

        if (onLookupRemote != null) {
            isSearching = true
            scope.launch {
                val res = onLookupRemote(queryInput)
                isSearching = false
                val remote = res.getOrNull()
                if (remote != null) {
                    foundContact = remote
                    onMemberFound(remote)
                } else {
                    errorMessage = res.exceptionOrNull()?.message
                        ?: "YUKI ID not found. Check the number and try again."
                }
            }
        } else {
            errorMessage = "YUKI ID not found. Check the number and try again."
        }
    }

    fun copyOwnId() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("YUKI ID", "YK-$currentUserYukiId"))
        Toast.makeText(context, "YUKI ID copied", Toast.LENGTH_SHORT).show()
    }

    fun inviteFriends() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Add me on 雪 YUKI! My YUKI ID is YK-$currentUserYukiId\nhttps://yuki.app"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Invite Friends to 雪 YUKI"))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
            .imePadding()
    ) {
        YukiPushedTopBar(
            title = "Add Contact",
            onBack = onBack
        )
        HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.screenMargin, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            YukiSearchField(
                value = queryInput,
                onValueChange = {
                    queryInput = it
                    errorMessage = null
                    foundContact = null
                },
                placeholder = "Search User ID",
                onSearch = { if (isInputPlausible && !isSearching) performSearch() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_contact_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Copyable Own ID line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(YukiThemeTokens.shapes.pill)
                    .clickable { copyOwnId() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "ID: YK-$currentUserYukiId",
                    style = typo.support12,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.width(6.dp))
                AppIcon(
                    name = YukiIconName.COPY_OUTLINE,
                    contentDescription = "Copy YUKI ID",
                    tint = colors.primary,
                    size = 14.dp
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = YukiThemeTokens.shapes.inputField,
                    color = colors.pinkTint12,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        style = typo.support12,
                        color = colors.pink,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            YukiPrimaryButton(
                text = "Find YUKI Member",
                enabled = isInputPlausible,
                isLoading = isSearching,
                icon = YukiIconName.SEARCH,
                onClick = { performSearch() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_contact_find_button")
            )

            foundContact?.let { contact ->
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = YukiThemeTokens.shapes.card,
                    color = colors.cyanTint8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onMemberFound(contact) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        YukiAvatar(
                            imageUrl = contact.avatarUrl,
                            name = contact.name,
                            size = 48.dp,
                            isOnline = contact.isOnline
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = contact.name, style = typo.body16, color = colors.textPrimary)
                            Text(text = "ID: ${contact.maskedYukiId}", style = typo.support12, color = colors.textSecondary)
                        }
                        YukiOutlineButton(
                            text = if (contacts.any { it.id == contact.id }) "View" else "Add",
                            onClick = { onMemberFound(contact) },
                            height = 36.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Row of 3 × 66dp Circular Shell Shortcuts: My QR Code, Scan to add, Invite Friends
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AddContactCircularShortcut(
                    icon = YukiIconName.QR_CODE,
                    label = "My QR Code",
                    onClick = onOpenMyQr
                )
                AddContactCircularShortcut(
                    icon = YukiIconName.SEARCH,
                    label = "Scan to add",
                    onClick = onOpenQrScanner
                )
                AddContactCircularShortcut(
                    icon = YukiIconName.EXPORT_SHARE,
                    label = "Invite Friends",
                    onClick = { inviteFriends() }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            YukiSettingsGroup {
                YukiSettingsRow(
                    icon = YukiIconName.PERSON_ADD,
                    label = "New Group",
                    showDivider = true,
                    onClick = onNewGroup
                )
                YukiSettingsRow(
                    icon = YukiIconName.GROUPS,
                    label = "New Community",
                    showDivider = false,
                    onClick = onNewCommunity
                )
            }
        }
    }
}

@Composable
private fun AddContactCircularShortcut(
    icon: YukiIconName,
    label: String,
    onClick: () -> Unit
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(colors.shell),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = icon,
                contentDescription = label,
                tint = colors.textPrimary,
                size = 28.dp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = typo.body14,
            color = colors.textPrimary
        )
    }
}
