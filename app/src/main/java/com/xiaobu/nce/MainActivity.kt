package com.xiaobu.nce

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.xiaobu.nce.ui.nav.NceNavHost
import com.xiaobu.nce.ui.theme.NceTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NceTheme {
                NceNavHost()
            }
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            (application as NceApp).container.audioController.release()
        }
        super.onDestroy()
    }
}
