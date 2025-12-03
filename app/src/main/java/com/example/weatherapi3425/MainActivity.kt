package com.example.weatherapi3425

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    //fc utk get data cuaca dari API (open weather map)
    private fun getWeather(city:String, callback:(String)-> Unit){
        val apiKey = "f03a4bd03a33ff0ef21031861e0c03d2"
        val url = "https://api.openweathermap.org/data/2.5/weather?q=$city&appid=$apiKey"

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val client = OkHttpClient()
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                val body = response.body?.string()

                if (body != null){
                    val json = JSONObject(body)
                    if (json.getInt("cod")!=200){
                        callback("Error: ${json.getString(("Message"))}")
                        return@launch
                    }
                    val temp = json.getJSONObject("main").getDouble("temp")
                    val weatherDesc = json.getJSONArray("weather").getJSONObject(0).
                            getString("description")
                    val humidity = json.getJSONObject("main").getInt("humidity")

                    callback("City: $city\nTemperature: $temp C\nWeather: $weatherDesc" +
                            "\nHumidity: $humidity%")
                } else {
                    callback("Failed to get data")
                }
            } catch (e: Exception) {
                callback("Error: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val inputCity = findViewById<EditText>(R.id.inputCity)
        val btnGetWeather = findViewById<Button>(R.id.btnGetWeather)
        val resultText = findViewById<TextView>(R.id.resultText)

        btnGetWeather.setOnClickListener {
            val city = inputCity.text.toString()
            getWeather(city) { result ->
                runOnUiThread {
                    resultText.text = result
                }
            }
        }
    }
}