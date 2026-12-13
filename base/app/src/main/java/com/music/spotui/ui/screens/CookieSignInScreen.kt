package com.music.spotui.ui.screens

import android.webkit.CookieManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.myspoti.host.android.MyspotiRuntime

/**
 * Sign in by pasting the sp_dc cookie from a browser.
 * After setting the cookie the player is loaded.
 */
@Composable
fun CookieSignInScreen(onDone: () -> Unit, onBack: () -> Unit) {
    var cookie by remember { mutableStateOf("") }
    Column(Modifier.padding(24.dp)) {
        Text("Sign in with cookie", color = Color.White, fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "Paste your sp_dc cookie from open.spotify.com (DevTools → Application → Cookies).",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = cookie,
            onValueChange = { cookie = it },
            label = { Text("sp_dc value") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            maxLines = 4,
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val value = cookie.trim()
                if (value.isNotEmpty()) {
                    val cm = CookieManager.getInstance()
                    cm.setAcceptCookie(true)
                    cm.setCookie("https://open.spotify.com", "sp_dc=$value; Domain=.spotify.com; Path=/; Secure")
                    cm.flush()
                    MyspotiRuntime.host.load()
                    onDone()
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("Continue")
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}
