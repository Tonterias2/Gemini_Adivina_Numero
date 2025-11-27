package com.masa.adivinanumerodos

import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.xml.KonfettiView
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    // Número secreto que el usuario debe adivinar.
    private var secretNumber = 0
    // Número máximo para la generación de números aleatorios (define la dificultad).
    private var maxNumber = 100 // Dificultad por defecto
    // Contador de intentos del usuario.
    private var attempts = 0
    // Vista para la animación de confeti.
    private lateinit var konfettiView: KonfettiView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicialización de las vistas.
        konfettiView = findViewById(R.id.konfettiView)
        val buttonBaja = findViewById<Button>(R.id.buttonBaja)
        val buttonMedia = findViewById<Button>(R.id.buttonMedia)
        val buttonAlta = findViewById<Button>(R.id.buttonAlta)
        val editTextNumero = findViewById<EditText>(R.id.editTextNumero)
        val buttonComprobar = findViewById<Button>(R.id.buttonComprobar)
        val textViewInfo = findViewById<TextView>(R.id.textViewInfo)
        val buttonReset = findViewById<Button>(R.id.buttonReset)

        // Inicia el juego por primera vez.
        resetGame()

        // Listener para el botón de dificultad Baja.
        buttonBaja.setOnClickListener {
            maxNumber = 10
            resetGame()
            textViewInfo.text = getString(R.string.baja_selected)
        }

        // Listener para el botón de dificultad Media.
        buttonMedia.setOnClickListener {
            maxNumber = 100
            resetGame()
            textViewInfo.text = getString(R.string.media_selected)
        }

        // Listener para el botón de dificultad Alta.
        buttonAlta.setOnClickListener {
            maxNumber = 1000
            resetGame()
            textViewInfo.text = getString(R.string.alta_selected)
        }

        // Listener para el botón de Comprobar.
        buttonComprobar.setOnClickListener {
            val numeroStr = editTextNumero.text.toString()
            if (numeroStr.isNotEmpty()) {
                attempts++
                //val numero = numeroStr.toInt()
                when {
                    numeroStr.toInt() < secretNumber -> {
                        textViewInfo.text = getString(R.string.secret_is_higher) + ". Número de intentos: " + attempts
                        //textViewInfo.text = "${getString(R.string.secret_is_higher)}. Intentos: $attempts"
                        //textViewInfo.text = getString(R.string.secret_is_higher)
                        playFailSound()
                    } // Da una pista si el número es más bajo.
                    numeroStr.toInt() > secretNumber -> {
                        textViewInfo.text = getString(R.string.secret_is_lower) + ". Número de intentos: " + attempts
                        //textViewInfo.text = getString(R.string.secret_is_lower)
                        playFailSound()
                    } // Da una pista si el número es más alto.
                    else -> { // El usuario ha adivinado el número.
                        textViewInfo.text = getString(R.string.congratulations_attempts, attempts)
                        showConfetti() // Muestra la animación de confeti.
                        playSound() // Reproduce el sonido de campana.
                    }
                }
            } else {
                textViewInfo.text = getString(R.string.please_enter_number) // Pide al usuario que introduzca un número.
            }
        }

        // Listener para el botón de Reset.
        buttonReset.setOnClickListener {
            resetGame()
            editTextNumero.text.clear()
            textViewInfo.text = getString(R.string.game_restarted)
        }
    }

    /**
     * Reinicia el juego, generando un nuevo número secreto y reiniciando el contador de intentos.
     */
    private fun resetGame() {
        secretNumber = Random.nextInt(1, maxNumber + 1)
        attempts = 0
    }

    /**
     * Muestra una animación de confeti.
     */
    private fun showConfetti() {
        val party = Party(
            speed = 0f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
            emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100),
            position = Position.Relative(0.5, 0.3)
        )
        konfettiView.start(party)
    }

    /**
     * Reproduce un sonido de campana. Es necesario crear una carpeta 'raw' en 'res'
     * y añadir un fichero de sonido 'bell_sound.mp3'.
     */
    private fun playSound() {
        val soundResourceId = resources.getIdentifier("bell_sound", "raw", packageName)
        if (soundResourceId != 0) {
            val mediaPlayer = MediaPlayer.create(this, soundResourceId)
            mediaPlayer?.start()
            mediaPlayer?.setOnCompletionListener {
                it.release()
            }
        }
    }

    private fun playFailSound() {
        val soundResourceId = resources.getIdentifier("fail_sound", "raw", packageName)
        if (soundResourceId != 0) {
            val mediaPlayer = MediaPlayer.create(this, soundResourceId)
            mediaPlayer?.start()
            mediaPlayer?.setOnCompletionListener {
                it.release()
            }
        }
    }
}