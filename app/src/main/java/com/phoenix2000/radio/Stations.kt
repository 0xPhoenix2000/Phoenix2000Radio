package com.phoenix2000.radio

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Station(val id: String, val name: String, val url: String)

/** Stations enregistrées dans les préférences de l'appareil (JSON). */
class StationRepository(context: Context) {
    private val prefs = context.getSharedPreferences("phoenix2000_stations", Context.MODE_PRIVATE)
    private val _stations = MutableStateFlow(load())
    val stations: StateFlow<List<Station>> = _stations

    var lastStationId: String?
        get() = prefs.getString("last_station", null)
        set(value) { prefs.edit().putString("last_station", value).apply() }

    private fun load(): List<Station> {
        val arr = try { JSONArray(prefs.getString("list", "[]")) } catch (e: Exception) { JSONArray() }
        return (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Station(o.getString("id"), o.getString("name"), o.getString("url"))
        }
    }

    private fun save(list: List<Station>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("id", it.id).put("name", it.name).put("url", it.url)) }
        prefs.edit().putString("list", arr.toString()).apply()
        _stations.value = list
    }

    fun upsert(station: Station) {
        val list = _stations.value.toMutableList()
        val i = list.indexOfFirst { it.id == station.id }
        if (i >= 0) list[i] = station else list.add(station)
        save(list)
    }

    fun delete(id: String) = save(_stations.value.filterNot { it.id == id })
}

/**
 * Beaucoup de radios donnent un lien .m3u ou .pls (une playlist) au lieu du flux direct.
 * On télécharge la playlist et on prend la première adresse http(s) qu'elle contient.
 * Les liens HLS (.m3u8) et les flux directs (.mp3, .aac, …) sont laissés tels quels.
 */
object StreamResolver {
    suspend fun resolve(url: String): String = withContext(Dispatchers.IO) {
        val path = url.substringBefore('?').lowercase()
        if (!(path.endsWith(".m3u") || path.endsWith(".pls"))) return@withContext url
        try {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.instanceFollowRedirects = true
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            text.lineSequence()
                .map { it.trim() }
                .map { if (it.startsWith("File", ignoreCase = true) && it.contains('=')) it.substringAfter('=').trim() else it }
                .firstOrNull { it.startsWith("http://", true) || it.startsWith("https://", true) }
                ?: url
        } catch (e: Exception) {
            url
        }
    }
}
