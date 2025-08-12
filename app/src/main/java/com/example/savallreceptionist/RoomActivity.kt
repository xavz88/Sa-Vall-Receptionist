package com.example.savallreceptionist

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MenuItem
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class RoomActivity : AppCompatActivity() { // Extend AppCompatActivity instead of ComponentActivity
    private lateinit var handler: Handler
    private lateinit var autoBackRunnable: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room)

        // Enable the action bar and the back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val imageView: ImageView = findViewById(R.id.saVall)
        val assetManager = assets
        val inputStream = assetManager.open("savall.png")
        imageView.setImageBitmap(BitmapFactory.decodeStream(inputStream))
        val message = intent.getStringExtra("MESSAGE") ?: "No message provided"
        var buttonContainer = findViewById<LinearLayout>(R.id.roomButtonContainer)

        val customerName = message.split("#")[0]
        val roomNames = message.split("#").drop(1)

        val headerTextView = findViewById<TextView>(R.id.headerTextView)
        headerTextView.text = "Dear " + customerName + ", you have all these rooms for you:"

        for (roomName in roomNames) {
            val button = android.widget.Button(this).apply {
                text = roomName
                textSize = 20f
                setOnClickListener {
                    val intent =
                        Intent(this@RoomActivity, MessageActivity::class.java).apply {
                            putExtra("MESSAGE", "$customerName#$roomName")
                        }
                    startActivity(intent)
                }
            }
            buttonContainer.addView(button)
        }

        handler = Handler(Looper.getMainLooper())
        autoBackRunnable = Runnable {
            finish() // Finish the activity and go back to the previous screen
        }
        handler.postDelayed(autoBackRunnable, 1 * 60 * 1000) // 1 minute in milliseconds (corrected from 2)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle Back button click in the toolbar
        return when (item.itemId) {
            android.R.id.home -> {
                finish() // Finish the activity and go back
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}