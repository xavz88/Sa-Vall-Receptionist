package com.example.savallreceptionist


import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import pl.droidsonroids.gif.GifDrawable
import pl.droidsonroids.gif.GifImageView
import java.io.IOException


class MessageActivity : AppCompatActivity() {

    private lateinit var handler: Handler
    private lateinit var navigationRunnable: Runnable


    override fun onCreate(savedInstanceState: Bundle?) {

        val roomInstructions  = mapOf(
            "geranio" to "1.Take the G key.\n2. Room G: upstairs to the right. ",
            "amapola" to "1.Take the A key.\n2. Room A: upstairs to the left.",
            "margarita" to "1.Take the M key.\n2. Room is the door left to this desktop, the one with an M. ",
            "rosa" to "1.Take the R key.\n2. Room is upstairs front-side. ",
            "salvia" to "1.Take the S key.\n2. Go outside and go up this stairs, that's your room...",
            "lavanda" to "1.Take the L key.\n2. The room is the one near the pool. Follow this path...",
            "dhalia" to "1.Take the D key.\n2. Follow this path, go beyond the black gates, room 14 (second to the left). ",
            "bouganvilia" to "1.Take the B key.\n2. Follow this path, go beyond the black gates, room 16 (first to the left). ",
            "orquidea" to "1.Take the O key.\n2. To go to the room you must go outside on the opposite side. Follow this path..."
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_message)

        // Enable the Back button in the toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Retrieve the message passed from MainActivity
        val message = intent.getStringExtra("MESSAGE") ?: "No message provided"
        val GIFFileName = message.split("#")[1].first().toString() + ".gif"
        // Display the message

        val messageTextView = findViewById<TextView>(R.id.messageTextView)

        val gifImageView: GifImageView = findViewById(R.id.gifImageView)

        try {
            val gifFromAssets = GifDrawable(assets, GIFFileName)
            gifImageView.setImageDrawable(gifFromAssets)
        } catch (e: IOException) {
            println("GIF file not found: ${e.message}")

            gifImageView.setImageDrawable(null)
        }

        val nameTextView =findViewById<TextView>(R.id.headerTextView)

        nameTextView.text = "Dear "+ message.split("#")[0]+", your room is "+ message.split("#")[1]
        messageTextView.text = roomInstructions[message.lowercase().split("#")[1]]

        // Set up a handler for auto-back after 4 minutes
        handler = Handler(Looper.getMainLooper())
        navigationRunnable = Runnable {
            val intent = Intent(this@MessageActivity, MainActivity::class.java)
            startActivity(intent)
            finish() // Optional: Close the current activity after navigating
        }

        // Post the runnable to be executed after the specified delay
        handler.postDelayed(navigationRunnable, 2 * 60 * 1000)
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        // Handle Back button click in the toolbar
        return if (item.itemId == android.R.id.home) {
            finish() // Finish the activity and go back
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Remove the auto-back callback to avoid memory leaks
        handler.removeCallbacks(navigationRunnable)
    }


}
