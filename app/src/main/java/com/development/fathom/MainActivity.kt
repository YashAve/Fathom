package com.development.fathom

import android.content.ComponentCallbacks
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.createFontFamilyResolver
import com.development.fathom.core.designsystem.theme.FathomFonts
import com.development.fathom.core.designsystem.theme.FathomTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val fontResolver = createFontFamilyResolver(applicationContext, backgroundScope.coroutineContext)
        backgroundScope.launch {
            fontResolver.apply {
                resolve(FathomFonts.spaceGrotesk)
                resolve(FathomFonts.jetbrainsMono)
            }
        }

        setContent {
            FathomTheme {
                val context = LocalContext.current
                DisposableEffect(Unit) {
                    val callback = object : ComponentCallbacks {
                        override fun onConfigurationChanged(newConfig: Configuration) {
                            onConfigurationChanged(newConfig)
                        }

                        override fun onLowMemory() {
                            TODO("Not yet implemented")
                        }
                    }
                    context.registerComponentCallbacks(callback)
                    onDispose {
                        context.unregisterComponentCallbacks(callback)
                    }
                }
            }
        }
    }
}
