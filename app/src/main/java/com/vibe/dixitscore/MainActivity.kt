package com.vibe.dixitscore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.vibe.dixitscore.ui.GameScreen
import com.vibe.dixitscore.ui.theme.DixitScoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DixitScoreTheme {
                GameScreen()
            }
        }
    }
}
