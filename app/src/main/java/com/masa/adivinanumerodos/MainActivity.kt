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

    private var secretNumber = 0
    private var maxNumber = 100 // Default difficulty
    private var attempts = 0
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

        konfettiView = findViewById(R.id.konfettiView)
        val buttonBaja = findViewById<Button>(R.id.buttonBaja)
        val buttonMedia = findViewById<Button>(R.id.buttonMedia)
        val buttonAlta = findViewById<Button>(R.id.buttonAlta)
        val editTextNumero = findViewById<EditText>(R.id.editTextNumero)
        val buttonComprobar = findViewById<Button>(R.id.buttonComprobar)
        val textViewInfo = findViewById<TextView>(R.id.textViewInfo)
        val buttonReset = findViewById<Button>(R.id.buttonReset)

        resetGame()

        buttonBaja.setOnClickListener {
            maxNumber = 10
            resetGame()
            textViewInfo.text = getString(R.string.baja_selected)
        }

        buttonMedia.setOnClickListener {
            maxNumber = 100
            resetGame()
            textViewInfo.text = getString(R.string.media_selected)
        }

        buttonAlta.setOnClickListener {
            maxNumber = 1000
            resetGame()
            textViewInfo.text = getString(R.string.alta_selected)
        }

        buttonComprobar.setOnClickListener {
            val numeroStr = editTextNumero.text.toString()
            if (numeroStr.isNotEmpty()) {
                attempts++
                val numero = numeroStr.toInt()
                when {
                    numero < secretNumber -> textViewInfo.text = getString(R.string.secret_is_higher)
                    numero > secretNumber -> textViewInfo.text = getString(R.string.secret_is_lower)
                    else -> {
                        textViewInfo.text = getString(R.string.congratulations_attempts, attempts)
                        showConfetti()
                        playSound()
                    }
                }
            } else {
                textViewInfo.text = getString(R.string.please_enter_number)
            }
        }

        buttonReset.setOnClickListener {
            resetGame()
            editTextNumero.text.clear()
            textViewInfo.text = getString(R.string.game_restarted)
        }
    }

    private fun resetGame() {
        secretNumber = Random.nextInt(1, maxNumber + 1)
        attempts = 0
    }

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

    private fun playSound() {
        // You need to create a 'raw' folder in 'res' and add a 'bell_sound.mp3' file.
        // The following code will only work once you have the sound file in the correct directory.
        val soundResourceId = resources.getIdentifier("bell_sound", "raw", packageName)
        if (soundResourceId != 0) {
            val mediaPlayer = MediaPlayer.create(this, soundResourceId)
            mediaPlayer?.start()
            mediaPlayer?.setOnCompletionListener {
                it.release()
            }
        }
    }
}