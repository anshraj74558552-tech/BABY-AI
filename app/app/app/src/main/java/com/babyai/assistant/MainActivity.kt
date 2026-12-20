
package com.babyai.assistant

import android.app.Activity
import android.os.Bundle
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import android.speech.RecognizerIntent
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import android.widget.LinearLayout
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        status = TextView(this).apply {
            text = "नमस्ते! मैं BABY AI हूँ।"
            textSize = 22f
            setPadding(24, 60, 24, 30)
        }

        val button = Button(this).apply {
            text = "🎤 BABY AI से बात करें"
            setOnClickListener { startListening() }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 40, 24, 24)
            addView(status)
            addView(button)
        }

        setContentView(layout)
        tts = TextToSpeech(this, this)

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 101
            )
        }
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hi", "IN")
            speak("नमस्ते! BABY AI तैयार है।")
        }
    }

    private fun speak(message: String) {
        status.text = message
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "baby_ai")
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 101
            )
            return
        }

        if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
            speak("ऑफलाइन आवाज पहचान उपलब्ध नहीं है।")
            return
        }

        if (recognizer == null) {
            recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
            recognizer?.setRecognitionListener(
                object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        status.text = "सुन रहा हूँ..."
                    }

                    override fun onResults(results: Bundle?) {
                        val words = results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )
                        runCommand(words?.firstOrNull() ?: "")
                    }

                    override fun onError(error: Int) {
                        status.text = "फिर से बोलकर कोशिश करें।"
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                }
            )
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        }

        recognizer?.startListening(intent)
    }

    private fun runCommand(raw: String) {
        val command = raw.lowercase(Locale.ROOT)

        when {
            command.contains("समय") || command.contains("time") -> {
                val time = java.text.SimpleDateFormat(
                    "hh:mm a", Locale("hi", "IN")
                ).format(java.util.Date())
                speak("अभी समय है $time")
            }

            command.contains("सेटिंग") || command.contains("settings") -> {
                speak("सेटिंग खोल रहा हूँ।")
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
            }

            command.contains("कैमरा") || command.contains("camera") -> {
                speak("कैमरा खोल रहा हूँ।")
                startActivity(Intent("android.media.action.IMAGE_CAPTURE"))
            }

            command.contains("यूट्यूब") || command.contains("youtube") -> {
                openApp("com.google.android.youtube")
            }

            command.contains("क्रोम") || command.contains("chrome") -> {
                openApp("com.android.chrome")
            }

            command.contains("बंद") || command.contains("stop") -> {
                speak("ठीक है।")
            }

            else -> speak("यह कमांड अभी समझ नहीं आई।")
        }
    }

    private fun openApp(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            speak("ऐप खोल रहा हूँ।")
            startActivity(launch)
        } else {
            speak("यह ऐप इंस्टॉल नहीं है।")
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
