package com.example.savallreceptionist

import ApiResponse
import Room
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    private val customerNames: MutableList<String> = mutableListOf()
    private val roomNames: MutableList<List<Room>?> = mutableListOf()
    private val updateInterval: Long = 2 * 60 * 1000
    private var fetchJob: Job? = null // Used to cancel the periodic fetch task if needed

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val imageView: ImageView = findViewById(R.id.myImageView)
        val assetManager = assets
        val inputStream = assetManager.open("savall.png")
        imageView.setImageBitmap(BitmapFactory.decodeStream(inputStream))


        startFetchingReservations()
    }

    private fun startFetchingReservations() {
        fetchJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) { // Runs as long as the coroutine is active
                fetchReservationsAndUpdateUI()
                delay(updateInterval) // Wait for 5 minutes
            }
        }
    }

    private fun fetchReservationsAndUpdateUI() {

        val buttonContainer = findViewById<LinearLayout>(R.id.buttonContainer)
        fetchReservations {

            if (customerNames.size != roomNames.size) {
                Toast.makeText(this, "Lists must be the same size!", Toast.LENGTH_LONG).show()
                return@fetchReservations
            }

            buttonContainer.removeAllViews()

            customerNames.zip(roomNames).forEach { (customerName: String, oRoom ) ->
                val firstRoom = oRoom?.get(0)?.roomName
                val button = Button(this).apply {
                    text = customerName
                    textSize = 20f
                    setOnClickListener {
                        if (oRoom?.size == 1) {
                            val intent =
                                Intent(this@MainActivity, MessageActivity::class.java).apply {
                                    putExtra("MESSAGE", "$customerName#$firstRoom")
                                }

                            startActivity(intent)

                        } else {
                            var roomString = ""
                            if (oRoom != null) {
                                for (room in oRoom) {
                                    roomString += room.roomName + "#"
                                }
                                roomString =roomString.dropLast(1)
                            }
                            val intent =
                                Intent(this@MainActivity, RoomActivity::class.java).apply {
                                    putExtra("MESSAGE", "$customerName#$roomString")
                                }

                            startActivity(intent)
                         }
                        }

                    }
                buttonContainer.addView(button)
                }

            }

    }



    private fun fetchReservations(callback: () -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val todayDate = LocalDate.now().toString()

                val apiKey = "cbat_tm0Cft2u4aZ1sIWdlYYzkJ7khtlz4ZST"
                val url = "https://hotels.cloudbeds.com/api/v1.1/getReservations?checkInFrom=$todayDate&checkInTo=$todayDate&includeGuestsDetails=True"
                val client = OkHttpClient()
                val request = Request.Builder()
                    .url(url)
                    .addHeader("x-api-key", apiKey)
                    .get()
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body()?.string()

                customerNames.clear()
                roomNames.clear()

                if (response.isSuccessful && !responseBody.isNullOrEmpty()) {
                    val apiResponse = parseApiResponse(responseBody)
                    apiResponse?.data?.forEach { res ->

                        if(res.status != "canceled") {
                            customerNames.add(res.guestName)
                            var oRooms  = res.guestList[res.guestId]?.rooms
                            roomNames.add(oRooms)
                        }
                    }

                    withContext(Dispatchers.Main) {
                        callback()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@MainActivity,
                            "Error: ${response.code()} - ${response.message()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            catch (e: java.net.SocketTimeoutException) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity,
                        "Request timed out. Continuing execution.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_LONG)
                        .show()
                }
            }
        }
    }

    private fun parseApiResponse(json: String): ApiResponse? {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val adapter = moshi.adapter(ApiResponse::class.java)
        return adapter.fromJson(json)
    }

    override fun onDestroy() {
        super.onDestroy()
        fetchJob?.cancel() // Stop the periodic task when the activity is destroyed
    }
}
