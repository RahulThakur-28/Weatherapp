package com.example.weatherapp

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.weatherapp.databinding.ActivityMainBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import weatherapp

import java.text.SimpleDateFormat
import java.util.Locale

//1ba7b5f5b85318de85febec14c59fc4d  // api id


class MainActivity : AppCompatActivity() {
    private  val binding: ActivityMainBinding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        fetchWeatherData("Goa")
       searchCity()
    }


    // this is for function use for search  the city in the search  view
    private fun searchCity() {

        val searchview = binding.searchView2

        searchview.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {

                if (!query.isNullOrEmpty()) {
                    fetchWeatherData(query)
                    searchview.clearFocus()
                }

                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }
        })
    }



    // this was help for the fetch the weather data
    private fun fetchWeatherData(cityName: String) {
        val retrofit= Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .build().create(ApiInterface::class.java)
        val response = retrofit.getWeatherData(cityName,"1ba7b5f5b85318de85febec14c59fc4d","metric")
         response.enqueue(object : Callback<weatherapp>{
             override fun onResponse(
                 call: Call<weatherapp?>,
                 response: Response<weatherapp?>
             ) {
                 val responseBody = response.body()
                 if(response.isSuccessful&&responseBody!=null){


                     // here we make the variable

                     val temperature = responseBody.main.temp.toString()
                     val humidity = responseBody.main.humidity
                     val sunrise = responseBody.sys.sunrise.toLong()
                     val sunset = responseBody.sys.sunset.toLong()
                     val maxtemp = responseBody.main.temp_max+2
                     val mintemp = responseBody.main.temp_min-2
                     val windspeed = responseBody.wind.speed
                     val sealevel = responseBody.main.sea_level
                     val condn = responseBody.weather.firstOrNull()?.main?: " unknown"


                     // here  we bind the data

                     binding.maintemperature.text = "$temperature °C"
                     binding.wetherday.text = condn
                     binding.maxtemp.text ="Max temp : ${maxtemp.toInt()}°C"
                     binding.mintemp.text = "Min Temp : ${mintemp.toInt()} °C"
                     binding.humiditytext.text = "$humidity %"
                     binding.speed.text = "$windspeed m/s"

                     binding.textviewsea.text = "$sealevel hPa"
                     binding.day.text =dayName(System.currentTimeMillis())
                     binding.Date.text=date()
                     binding.textView3.text = "$cityName"
                     val timezone = responseBody.timezone

                     binding.condntext.text = condn

                     binding.sunrisetextview.text = time(sunrise, timezone)
                     binding.textviewsunset.text = time(sunset, timezone)
                     changeimage(condn)

                 }

             }

             private fun setWeatherIcon(condn: String){

                 when{

                     condn.contains("clear", true) -> {
                         binding.condnImage.setImageResource(R.drawable.sunny)
                     }

                     condn.contains(" clouds", true) -> {
                         binding.condnImage.setImageResource(R.drawable.cloud_black)
                     }

                     condn.contains("rain", true) -> {
                         binding.condnImage.setImageResource(R.drawable.rain)
                     }

                     condn.contains("snow", true) -> {
                         binding.condnImage.setImageResource(R.drawable.snow)
                     }

                     condn.contains("mist", true) || condn.contains("fog", true) -> {
                         binding.condnImage.setImageResource(R.drawable.conditions)
                     }

                     else -> {
                         binding.condnImage.setImageResource(R.drawable.sunny)
                     }
                 }
             }

                 //  for change the image and background of the app
             private fun changeimage(condn: String) {

                 when(condn){

                     "Clouds","overcast clouds" ->{
                         binding.root.setBackgroundResource(R.drawable.colud_background)
                         binding.lottieAnimationView.setAnimation(R.raw.cloud)
                     }

                     "Rain","Drizzle","Thunderstorm" ->{
                         binding.root.setBackgroundResource(R.drawable.rain_background)
                         binding.lottieAnimationView.setAnimation(R.raw.rain)
                     }

                     "Snow" ->{
                         binding.root.setBackgroundResource(R.drawable.img_3)
                         binding.lottieAnimationView.setAnimation(R.raw.snow)
                     }

                     "Clear" ->{
                         binding.root.setBackgroundResource(R.drawable.sunny_background)
                         binding.lottieAnimationView.setAnimation(R.raw.sun)
                     }

                     "Mist","Fog","Haze","Smoke" ->{
                         binding.root.setBackgroundResource(R.drawable.colud_background)
                         binding.lottieAnimationView.setAnimation(R.raw.cloud)
                     }

                     else ->{   ///  this is default condn
                         binding.root.setBackgroundResource(R.drawable.sunny_background)
                         binding.lottieAnimationView.setAnimation(R.raw.sun)
                     }
                 }

                 binding.lottieAnimationView.playAnimation()
             }

             // this is for use to denote the date
             private fun date():String  {
                 val sdf = SimpleDateFormat("dd MMMM yyyy",Locale.getDefault())
                 return sdf.format((java.util.Date()))

             }

             // this is make  to show the sunrise and sunset time
             private fun time(timestamp: Long, timezone: Int): String {
                 val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                 val tz = java.util.TimeZone.getTimeZone("GMT")
                 tz.rawOffset = timezone * 1000
                 sdf.timeZone = tz
                 return sdf.format(java.util.Date(timestamp * 1000))
             }
             override fun onFailure(call: Call<weatherapp?>, t: Throwable) {
                 Log.e("WeatherApp","API Error: ${t.message}")
             }

         })



    }

    // this is for the dayname
    fun dayName(timestamp :Long):String {
        val sdf = SimpleDateFormat("EEEE",Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }
}