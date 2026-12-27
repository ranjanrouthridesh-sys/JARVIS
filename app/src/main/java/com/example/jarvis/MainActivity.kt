 
package com.example.jarvis

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        setContent {
            JarvisScreen()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hi", "IN")
        }
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
    }

    @Composable
    private fun JarvisScreen() {
        var heard by remember { mutableStateOf("") }
        var answer by remember {
            mutableStateOf("नमस्ते! मैं JARVIS हूँ।")
        }

        val scope = rememberCoroutineScope()

        val permissionLauncher =
            rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    startListening {
                        heard = it
                        scope.launch {
                            answer = handleCommand(it)
                            speak(answer)
                        }
                    }
                } else {
                    answer = "Microphone permission जरूरी है।"
                }
            }

        MaterialTheme {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "J.A.R.V.I.S",
                    style = MaterialTheme.typography.headlineLarge
                )

                Text("Your Personal Voice Assistant")

                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("आपने कहा:")
                        Text(heard)

                        Spacer(Modifier.height(12.dp))

                        Text("JARVIS:")
                        Text(answer)
                    }
                }

                Button(
                    onClick = {
                        if (
                            ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            startListening {
                                heard = it
                                scope.launch {
                                    answer = handleCommand(it)
                                    speak(answer)
                                }
                            }
                        } else {
                            permissionLauncher.launch(
                                Manifest.permission.RECORD_AUDIO
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🎙 बोलने के लिए दबाएँ")
                }

                Text("Try these commands:")
                Text("• YouTube खोलो")
                Text("• Wi-Fi settings खोलो")
                Text("• Calculator खोलो")
                Text("• Battery कितनी है")
            }
        }
    }

    private fun startListening(onResult: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Speech recognition उपलब्ध नहीं है।")
            return
        }

        val recognizer =
            SpeechRecognizer.createSpeechRecognizer(this)

        val intent = Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        ).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "hi-IN"
            )
        }

        recognizer.setRecognitionListener(
            object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}

                override fun onError(error: Int) {
                    speak("फिर से बोलने की कोशिश करें।")
                    recognizer.destroy()
                }

                override fun onResults(results: Bundle?) {
                    val text = results
                        ?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )?.firstOrNull().orEmpty()

                    if (text.isNotBlank()) onResult(text)
                    recognizer.destroy()
                }
            }
        )

        recognizer.startListening(intent)
    }

    private fun handleCommand(text: String): String {
        val q = text.lowercase(Locale.ROOT)

        return when {
            q.contains("youtube") || q.contains("यूट्यूब") -> {
                openApp(
                    "com.google.android.youtube",
                    "https://www.youtube.com"
                )
                "YouTube खोल रहा हूँ।"
            }

            q.contains("calculator") ||
            q.contains("कैलकुलेटर") -> {
                val launch = packageManager
                    .getLaunchIntentForPackage(
                        "com.google.android.calculator"
                    )

                if (launch != null) {
                    startActivity(launch)
                    "Calculator खोल रहा हूँ।"
                } else {
                    "Calculator app नहीं मिला।"
                }
            }

            q.contains("wifi") || q.contains("वाईफाई") -> {
                startActivity(
                    Intent(Settings.ACTION_WIFI_SETTINGS)
                )
                "Wi-Fi settings खोल रहा हूँ।"
            }

            q.contains("battery") || q.contains("बैटरी") -> {
                val battery = registerReceiver(
                    null,
                    android.content.IntentFilter(
                        Intent.ACTION_BATTERY_CHANGED
                    )
                )

                val level = battery?.getIntExtra("level", -1) ?: -1

                if (level >= 0) {
                    "आपके फोन की बैटरी $level प्रतिशत है।"
                } else {
                    "बैटरी की जानकारी नहीं मिली।"
                }
            }

            else -> "माफ कीजिए, यह command अभी समझ नहीं आया।"
        }
    }

    private fun openApp(packageName: String, url: String) {
        val launch =
            packageManager.getLaunchIntentForPackage(packageName)

        if (launch != null) {
            startActivity(launch)
        } else {
            startActivity(
                Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
            )
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
