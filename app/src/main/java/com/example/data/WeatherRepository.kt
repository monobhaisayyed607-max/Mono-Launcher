package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.CityResult
import com.example.model.HourlyForecastPoint
import com.example.model.WeatherConditionKind
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Parsed live forecast payload returned from Open-Meteo. */
data class LiveWeatherPayload(
  val temperatureC: Int,
  val lowTempC: Int?,
  val highTempC: Int?,
  val conditionLabel: String,
  val conditionKind: WeatherConditionKind,
  val isDay: Boolean,
  val precipitationPercent: Int,
  val humidityPercent: Int,
  val windSpeedKmh: Int,
  val sunriseText: String,
  val sunsetText: String,
  val updatedTimeText: String,
  val hourlyItems: List<HourlyForecastPoint> = emptyList(),
)

/** Resolved device city + coordinates when coarse location permission is granted. */
data class ResolvedLocation(
  val cityName: String,
  val latitude: Double,
  val longitude: Double,
)

/**
 * Fetches real live weather forecasts and city geocoding from Open-Meteo (zero API key required),
 * with English-only condition labels and safe device-location resolution.
 */
class WeatherRepository(private val context: Context) {

  suspend fun fetchCurrentWeather(
    latitude: Double,
    longitude: Double,
  ): Result<LiveWeatherPayload> =
    withContext(Dispatchers.IO) {
      runCatching {
        val urlString =
          "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,relative_humidity_2m,precipitation,weather_code,wind_speed_10m,is_day" +
            "&daily=sunrise,sunset,precipitation_probability_max,temperature_2m_min,temperature_2m_max" +
            "&hourly=temperature_2m,weather_code,is_day" +
            "&timezone=auto&forecast_days=2"
        val json = httpGetJson(urlString)
        val current = json.getJSONObject("current")
        val daily = json.optJSONObject("daily")
        val hourly = json.optJSONObject("hourly")

        val tempC = current.optDouble("temperature_2m", 0.0).roundToInt()
        val humidity = current.optDouble("relative_humidity_2m", 0.0).roundToInt().coerceIn(0, 100)
        val wind = current.optDouble("wind_speed_10m", 0.0).roundToInt().coerceAtLeast(0)
        val code = current.optInt("weather_code", 0)
        val isDay = current.optInt("is_day", 1) == 1
        val currentPrecipMm = current.optDouble("precipitation", 0.0)
        val currentIsoTime = current.optString("time").orEmpty()

        val lowTempC =
          daily?.optJSONArray("temperature_2m_min")?.let { arr ->
            if (arr.length() > 0 && !arr.isNull(0)) arr.optDouble(0).roundToInt() else null
          }
        val highTempC =
          daily?.optJSONArray("temperature_2m_max")?.let { arr ->
            if (arr.length() > 0 && !arr.isNull(0)) arr.optDouble(0).roundToInt() else null
          }

        val precipProb =
          daily?.optJSONArray("precipitation_probability_max")?.optInt(0, -1) ?: -1
        val effectivePrecipPercent =
          when {
            precipProb in 0..100 -> precipProb
            currentPrecipMm > 0.0 -> (currentPrecipMm * 40).roundToInt().coerceIn(20, 100)
            else -> 0
          }

        val sunriseIso = daily?.optJSONArray("sunrise")?.optString(0).orEmpty()
        val sunsetIso = daily?.optJSONArray("sunset")?.optString(0).orEmpty()
        val (label, kind) = mapWmoCode(code, isDay)
        val updatedTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
        val hourlyItems = parseHourlyForecast(hourly, currentIsoTime)

        LiveWeatherPayload(
          temperatureC = tempC,
          lowTempC = lowTempC,
          highTempC = highTempC,
          conditionLabel = label,
          conditionKind = kind,
          isDay = isDay,
          precipitationPercent = effectivePrecipPercent,
          humidityPercent = humidity,
          windSpeedKmh = wind,
          sunriseText = formatIsoClock(sunriseIso),
          sunsetText = formatIsoClock(sunsetIso),
          updatedTimeText = updatedTime,
          hourlyItems = hourlyItems,
        )
      }
    }

  private fun parseHourlyForecast(
    hourly: JSONObject?,
    currentIsoTime: String,
  ): List<HourlyForecastPoint> {
    if (hourly == null) return emptyList()
    val times = hourly.optJSONArray("time") ?: return emptyList()
    val temps = hourly.optJSONArray("temperature_2m") ?: return emptyList()
    val codes = hourly.optJSONArray("weather_code") ?: return emptyList()
    val isDays = hourly.optJSONArray("is_day")
    if (times.length() == 0) return emptyList()

    val currentHourPrefix = currentIsoTime.take(13) // "YYYY-MM-DDTHH"
    var startIndex = 0
    if (currentHourPrefix.length == 13) {
      for (i in 0 until times.length()) {
        if (times.optString(i).startsWith(currentHourPrefix)) {
          startIndex = i
          break
        }
      }
    }

    return buildList {
      for (offset in 0 until 6) {
        val idx = startIndex + offset
        if (idx >= times.length()) break
        val iso = times.optString(idx)
        val label = if (offset == 0) "Now" else formatIsoHourShort(iso)
        val t = if (!temps.isNull(idx)) temps.optDouble(idx).roundToInt() else 0
        val wmo = codes.optInt(idx, 0)
        val dayFlag = isDays?.optInt(idx, 1) != 0
        val (_, kind) = mapWmoCode(wmo, dayFlag)
        add(
          HourlyForecastPoint(
            hourLabel = label,
            tempC = t,
            weatherCode = wmo,
            isDay = dayFlag,
            conditionKind = kind,
          ),
        )
      }
    }
  }

  private fun formatIsoHourShort(iso: String): String =
    runCatching {
      val timePart = iso.substringAfter('T', iso).take(5)
      val parser = SimpleDateFormat("HH:mm", Locale.ENGLISH)
      val parsed = parser.parse(timePart) ?: return timePart
      SimpleDateFormat("ha", Locale.ENGLISH).format(parsed)
    }.getOrDefault(iso.substringAfter('T', "").take(2))

  suspend fun searchCities(query: String): List<CityResult> =
    withContext(Dispatchers.IO) {
      val trimmed = query.trim()
      if (trimmed.length < 2) return@withContext emptyList()
      runCatching {
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val urlString =
          "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=6&language=en&format=json"
        val json = httpGetJson(urlString)
        val results = json.optJSONArray("results") ?: return@runCatching emptyList()
        buildList {
          for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            val name = item.optString("name").trim()
            if (name.isEmpty()) continue
            add(
              CityResult(
                name = name,
                region = item.optString("admin1").trim(),
                country = item.optString("country").trim(),
                latitude = item.optDouble("latitude", 0.0),
                longitude = item.optDouble("longitude", 0.0),
              ),
            )
          }
        }
      }.getOrDefault(emptyList())
    }

  fun hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED

  @SuppressLint("MissingPermission")
  suspend fun resolveLastKnownCity(): ResolvedLocation? =
    withContext(Dispatchers.IO) {
      if (!hasLocationPermission()) return@withContext null
      val lm = context.getSystemService(LocationManager::class.java) ?: return@withContext null
      val providers =
        listOf(
          LocationManager.GPS_PROVIDER,
          LocationManager.NETWORK_PROVIDER,
          LocationManager.PASSIVE_PROVIDER,
        )
      val best: Location? =
        providers
          .mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
          }
          .maxByOrNull { it.time }

      val loc = best ?: return@withContext null
      val city = reverseGeocodeCity(loc.latitude, loc.longitude) ?: "Current Location"
      ResolvedLocation(
        cityName = city,
        latitude = loc.latitude,
        longitude = loc.longitude,
      )
    }

  @Suppress("DEPRECATION")
  private fun reverseGeocodeCity(lat: Double, lon: Double): String? {
    return runCatching {
      if (!Geocoder.isPresent()) return null
      val geocoder = Geocoder(context, Locale.ENGLISH)
      val addresses =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          // Safe blocking lookup on Dispatchers.IO via legacy API fallback to avoid callback latch stalls.
          geocoder.getFromLocation(lat, lon, 1)
        } else {
          geocoder.getFromLocation(lat, lon, 1)
        }
      val addr = addresses?.firstOrNull() ?: return null
      addr.locality?.takeIf { it.isNotBlank() }
        ?: addr.subAdminArea?.takeIf { it.isNotBlank() }
        ?: addr.adminArea?.takeIf { it.isNotBlank() }
    }.getOrNull()
  }

  private fun httpGetJson(urlString: String): JSONObject {
    val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
      requestMethod = "GET"
      connectTimeout = 8_000
      readTimeout = 8_000
      setRequestProperty("Accept", "application/json")
      setRequestProperty("User-Agent", "MonoMobileLauncher/1.0")
    }
    return try {
      val code = connection.responseCode
      if (code !in 200..299) {
        error("Weather HTTP $code")
      }
      val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
      JSONObject(body)
    } finally {
      connection.disconnect()
    }
  }

  private fun formatIsoClock(iso: String): String {
    if (iso.isBlank()) return "--:--"
    return runCatching {
      val timePart = iso.substringAfter('T', iso)
      val parser = SimpleDateFormat("HH:mm", Locale.ENGLISH)
      val parsed = parser.parse(timePart.take(5)) ?: return timePart
      SimpleDateFormat("h:mm a", Locale.ENGLISH).format(parsed)
    }.getOrDefault(iso.substringAfter('T', "--:--").take(5))
  }

  private fun mapWmoCode(code: Int, isDay: Boolean): Pair<String, WeatherConditionKind> =
    when (code) {
      0 -> (if (isDay) "Clear Sky" else "Clear Night") to WeatherConditionKind.CLEAR
      1 -> (if (isDay) "Mostly Clear" else "Mostly Clear") to WeatherConditionKind.CLEAR
      2 -> "Partly Cloudy" to WeatherConditionKind.PARTLY_CLOUDY
      3 -> "Overcast" to WeatherConditionKind.CLOUDY
      45, 48 -> "Foggy" to WeatherConditionKind.FOG
      51, 53, 55, 56, 57 -> "Light Drizzle" to WeatherConditionKind.RAIN
      61, 63, 66 -> "Light Rain" to WeatherConditionKind.RAIN
      65, 67, 80, 81, 82 -> "Heavy Rain" to WeatherConditionKind.RAIN
      71, 73, 75, 77, 85, 86 -> "Snow Showers" to WeatherConditionKind.SNOW
      95, 96, 99 -> "Thunderstorm" to WeatherConditionKind.STORM
      else -> "Partly Cloudy" to WeatherConditionKind.PARTLY_CLOUDY
    }
}
