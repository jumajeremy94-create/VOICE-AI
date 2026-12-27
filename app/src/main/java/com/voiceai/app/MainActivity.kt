package com.voiceai.app

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var texto: EditText
    private lateinit var voz: Spinner
    private lateinit var estado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 35, 28, 28)
            setBackgroundColor(Color.rgb(15, 17, 35))
        }

        fun titulo(s: String, size: Float) = TextView(this).apply {
            text = s
            textSize = size
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(5, 15, 5, 15)
        }

        layout.addView(titulo("🎙️ VOICE AI", 30f))
        layout.addView(titulo("Tu estudio de voces IA", 16f))

        texto = EditText(this).apply {
            hint = "Escribe tu guion aquí..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(15, 20, 15, 20)
            minLines = 5
            gravity = Gravity.TOP
            setBackgroundColor(Color.rgb(35, 39, 65))
        }
        layout.addView(texto)

        layout.addView(titulo("Selecciona tu voz", 18f))

        voz = Spinner(this)
        voz.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            arrayOf("Masculina", "Femenina")
        )
        layout.addView(voz)

        val generar = Button(this).apply {
            text = "▶ GENERAR VOZ"
            setOnClickListener { generarVoz() }
        }
        layout.addView(generar)

        estado = titulo("Listo para narrar", 16f)
        layout.addView(estado)

        setContentView(layout)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("es", "ES")
            estado.text = "Motor de voz preparado"
        }
    }

    private fun generarVoz() {
        val contenido = texto.text.toString().trim()
        if (contenido.isEmpty()) {
            estado.text = "Escribe un texto primero"
            return
        }

        val masculino = voz.selectedItemPosition == 0
        val disponibles = tts.voices?.filter {
            it.locale.language == "es"
        } ?: emptyList()

        val elegida = disponibles.firstOrNull {
            it.isNetworkConnectionRequired.not() &&
            it.name.contains(if (masculino) "male" else "female", true)
        } ?: disponibles.firstOrNull()

        if (elegida != null) tts.voice = elegida

        val archivo = java.io.File(getExternalFilesDir(null), "VOICE_AI.mp3")
        val resultado = tts.synthesizeToFile(
            contenido,
            android.os.Bundle(),
            archivo,
            "voice_ai_audio"
        )

        estado.text = if (resultado == TextToSpeech.SUCCESS)
            "Generando MP3..."
        else "No se pudo iniciar la generación"
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
