package com.music.spotui.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.spotui.ui.theme.AppAccent
import com.music.spotui.ui.theme.AppBackground
import com.music.spotui.ui.theme.AppMuted
import com.music.spotui.ui.theme.AppText

enum class AccountType { SPOTIFY, YTMUSIC, NONE }

@Composable
fun AccountChoiceScreen(
    onSpotify: () -> Unit,
    onYouTube: () -> Unit,
    onNone: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf(AccountType.SPOTIFY) }
    var mirrorOn by remember { mutableStateOf(false) }
    
    androidx.activity.compose.BackHandler(onBack = onBack)
    
    Column(
        Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Your music account",
            color = AppText,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Your library, playlists and recommendations come from it.\nOne at a time; you can change it in Settings.",
            color = AppMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(8.dp))
        
        // Spotify option
        AccountCard(
            title = "Spotify",
            detail = "Μετά συνδέεσαι στη σελίδα του Spotify. Το Revera δεν βλέπει ποτέ τον κωδικό σου.",
            selected = selected == AccountType.SPOTIFY,
            onClick = { selected = AccountType.SPOTIFY },
            showMirror = selected == AccountType.SPOTIFY,
            mirrorOn = mirrorOn,
            onMirrorChange = { mirrorOn = it }
        )
        
        // YouTube Music option
        AccountCard(
            title = "YouTube Music",
            detail = "Sign in with your Google account, on YouTube Music's own page.",
            selected = selected == AccountType.YTMUSIC,
            onClick = { selected = AccountType.YTMUSIC },
            showMirror = selected == AccountType.YTMUSIC,
            mirrorOn = mirrorOn,
            onMirrorChange = { mirrorOn = it }
        )
        
        // None option
        AccountCard(
            title = "Κανένας",
            detail = "No account: open catalogues and your extensions only.",
            selected = selected == AccountType.NONE,
            onClick = { selected = AccountType.NONE },
            showMirror = false,
            mirrorOn = false,
            onMirrorChange = {}
        )
        
        Spacer(Modifier.height(16.dp))
        
        // Continue button
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(AppAccent)
                .clickable {
                    when (selected) {
                        AccountType.SPOTIFY -> onSpotify()
                        AccountType.YTMUSIC -> onYouTube()
                        AccountType.NONE -> onNone()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("Συνέχεια", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AccountCard(
    title: String,
    detail: String,
    selected: Boolean,
    onClick: () -> Unit,
    showMirror: Boolean,
    mirrorOn: Boolean,
    onMirrorChange: (Boolean) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A1A1A))
            .then(if (selected) Modifier.border(2.dp, AppAccent, RoundedCornerShape(12.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = AppText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(detail, color = AppMuted, fontSize = 13.sp, lineHeight = 18.sp)
            }
            if (selected) {
                androidx.compose.material3.Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = AppAccent,
                    modifier = Modifier.padding(start = 12.dp).size(26.dp)
                )
            }
        }
        if (showMirror) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 12.dp).fillMaxWidth().clickable { onMirrorChange(!mirrorOn) }
            ) {
                Checkbox(checked = mirrorOn, onCheckedChange = onMirrorChange)
                Column(Modifier.padding(start = 8.dp)) {
                    Text(
                        "Μέτρηση των αναπαραγωγών επεκτάσεων στον λογαριασμό μουσικής σας",
                        color = AppText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Παίξει το τραγούδι σε σίγαση στο παρασκήνιο στον λογαριασμό μουσικής που επιλέξατε, ώστε να μετράει στο ιστορικό σας.",
                        color = AppMuted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
