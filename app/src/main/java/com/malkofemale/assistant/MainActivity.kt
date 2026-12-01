package com.malkofemale.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private var tts: TextToSpeech? = null
    private val requestAudio = 41
    private val requestSpeech = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(0xFF10152C.toInt())
        }
        val title = TextView(this).apply {
            text = "MALKO"
            textSize = 34f
            setTextColor(0xFF69B9FF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Aapki Personal AI Assistant"
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 28)
        }
        status = TextView(this).apply {
            text = "Assalam-o-alaikum! Main Malkofemale hoon."
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 28)
        }
        val listen = Button(this).apply {
            text = "🎙 Baat Karein"
            textSize = 18f
            setOnClickListener { listenNow() }
        }
        val note = TextView(this).apply {
            text = "Filhal voice se supported apps open hoti hain. App ke andar taps aur messages ka feature aglay marhalay mein add hoga."
            textSize = 13f
            setTextColor(0xFFCAD4F0.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 0)
        }
        layout.addView(title, match())
        layout.addView(subtitle, match())
        layout.addView(status, match())
        layout.addView(listen, match())
        layout.addView(note, match())
        setContentView(layout)
    }

    private fun match() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

    private fun listenNow() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Malko se kahiye, kaunsi app kholni hai")
        }
        try { startActivityForResult(intent, requestSpeech) }
        catch (_: Exception) { say("Voice recognition is waqt available nahi hai.") }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == requestAudio && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) listenNow()
        else if (requestCode == requestAudio) say("Microphone permission ke baghair main aapki awaaz nahi sun sakti.")
    }

    @Deprecated("Legacy speech result callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestSpeech && resultCode == RESULT_OK) {
            val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            status.text = "Aap ne kaha: $words"
            handleCommand(words.lowercase(Locale.ROOT))
        }
    }

    private fun handleCommand(command: String) {
        val targets = listOf(
            Triple("whatsapp", "com.whatsapp", "WhatsApp"),
            Triple("youtube", "com.google.android.youtube", "YouTube"),
            Triple("facebook", "com.facebook.katana", "Facebook"),
            Triple("instagram", "com.instagram.android", "Instagram"),
            Triple("tiktok", "com.zhiliaoapp.musically", "TikTok"),
            Triple("chrome", "com.android.chrome", "Chrome")
        )
        val match = targets.firstOrNull { command.contains(it.first) }
        if (match == null) {
            say("Abhi main WhatsApp, YouTube, Facebook, Instagram, TikTok aur Chrome open kar sakti hoon. App ka naam boliye.")
            return
        }
        val launch = packageManager.getLaunchIntentForPackage(match.second)
        if (launch != null) {
            say("${match.third} khol rahi hoon.")
            startActivity(launch)
        } else say("${match.third} aapke phone mein install nahi hai.")
    }

    private fun say(message: String) {
        status.text = message
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "malko_reply")
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts?.language = Locale("ur", "PK")
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
