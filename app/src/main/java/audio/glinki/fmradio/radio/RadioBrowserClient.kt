package audio.glinki.fmradio.radio

import audio.glinki.fmradio.model.CountryCount
import audio.glinki.fmradio.model.Station
import audio.glinki.fmradio.model.Genre
import audio.glinki.fmradio.model.GenreCatalog
import audio.glinki.fmradio.model.StationMerge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetAddress
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.random.Random

const val RADIO_USER_AGENT = "glinki-audio-FM-Radio/1.0"

class RadioBrowserClient(
    private val countryNames: Map<String, String> = emptyMap(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("User-Agent", RADIO_USER_AGENT)
                .header("Accept", "application/json")
                .build()
            chain.proceed(req)
        }
        .build()

    @Volatile
    private var bases: List<String> = FALLBACK.toList()

    @Volatile
    var currentBase: String = FALLBACK.first()
        private set

    suspend fun ensureServers() = withContext(Dispatchers.IO) {
        if (discovered) return@withContext
        val found = linkedSetOf<String>()
        // Official docs: query /json/servers on a known host, plus DNS of all.api.
        for (probe in listOf("https://all.api.radio-browser.info") + FALLBACK) {
            val body = getRaw(probe, "/json/servers") ?: continue
            parseServers(body).forEach { found.add(it) }
            if (found.isNotEmpty()) break
        }
        if (found.isEmpty()) {
            runCatching {
                InetAddress.getAllByName("all.api.radio-browser.info").forEach { addr ->
                    val host = addr.canonicalHostName
                    if (host.contains("radio-browser.info", ignoreCase = true) && host != addr.hostAddress) {
                        found.add("https://$host")
                    }
                }
            }
        }
        if (found.isEmpty()) found.addAll(FALLBACK)
        bases = found.toList().shuffled(Random.Default)
        currentBase = bases.first()
        discovered = true
    }

    private var discovered = false

    private data class SearchCacheKey(
        val genreId: String,
        val countryCode: String,
        val nameQuery: String,
        val order: String,
    )
    private val searchCache = LinkedHashMap<SearchCacheKey, Pair<Long, List<Station>>>()
    private val searchCacheLock = Mutex()
    private val searchSemaphore = Semaphore(6)

    suspend fun search(
        tag: String = "",
        countryCode: String = "",
        nameQuery: String = "",
        order: String = "votes",
        limit: Int = 200,
    ): List<Station> = withContext(Dispatchers.IO) {
        searchRaw(
            tag = tag,
            countryCode = countryCode,
            nameQuery = nameQuery,
            order = order,
            limit = limit,
        )
    }

    suspend fun searchGenre(
        genre: Genre,
        countryCode: String = "",
        nameQuery: String = "",
        order: String = "votes",
        limit: Int = 250,
    ): List<Station> = withContext(Dispatchers.IO) {
        if (genre == Genre.All || genre == Genre.Fav) {
            return@withContext searchRaw(
                tag = "",
                countryCode = countryCode,
                nameQuery = nameQuery,
                order = order,
                limit = limit,
            )
        }
        val key = SearchCacheKey(genre.id, countryCode, nameQuery.trim().lowercase(), order)
        val now = System.currentTimeMillis()
        searchCacheLock.withLock {
            val hit = searchCache[key]
            if (hit != null && now - hit.first < CACHE_TTL_MS) return@withContext hit.second.take(limit)
        }
        ensureServers()
        val tags = GenreCatalog.tagsOf(genre)
        val extras = GenreCatalog.extraNameQueries(genre)
        val batches = coroutineScope {
            val jobs = tags.map { tag ->
                async {
                    searchSemaphore.withPermit {
                        searchRaw(
                            tag = tag,
                            countryCode = countryCode,
                            nameQuery = "",
                            order = order,
                            limit = PER_TAG_LIMIT,
                            tagExact = true,
                        )
                    }
                }
            } + extras.map { name ->
                async {
                    searchSemaphore.withPermit {
                        searchRaw(
                            tag = "",
                            countryCode = countryCode,
                            nameQuery = name,
                            order = order,
                            limit = 80,
                            tagExact = false,
                        )
                    }
                }
            }
            jobs.awaitAll()
        }
        var merged = StationMerge.mergeByUuid(batches, order)
        merged = merged.filter { GenreCatalog.matches(it, genre) }
        val q = nameQuery.trim()
        if (q.isNotEmpty()) {
            val needle = q.lowercase()
            merged = merged.filter { s ->
                s.name.lowercase().contains(needle) || s.tags.lowercase().contains(needle)
            }
        }
        searchCacheLock.withLock {
            searchCache[key] = now to merged
            if (searchCache.size > 24) {
                val oldest = searchCache.keys.first()
                searchCache.remove(oldest)
            }
        }
        merged.take(limit)
    }

    /**
     * Global random draw: no genre, no country, no search query.
     * Prefers streams Radio Browser last confirmed working.
     */
    suspend fun randomStation(): Station? = withContext(Dispatchers.IO) {
        ensureServers()
        val body = getJson(audio.glinki.fmradio.model.RandomQuery.PATH)
        val list = body?.let { parseStations(it) }.orEmpty()
            .filter { it.url.isNotBlank() }
        if (list.isNotEmpty()) return@withContext list.random()
        // Fallback without lastcheckok, still global and random.
        val fallback = searchRaw(order = "random", limit = 20, reverse = false)
            .filter { it.url.isNotBlank() }
        fallback.randomOrNull()
    }

    private suspend fun searchRaw(
        tag: String = "",
        countryCode: String = "",
        nameQuery: String = "",
        order: String = "votes",
        limit: Int = 200,
        tagExact: Boolean = false,
        reverse: Boolean = true,
    ): List<Station> {
        ensureServers()
        val q = StringBuilder("/json/stations/search?hidebroken=true&limit=$limit")
        val ord = order.ifBlank { "votes" }
        q.append("&order=").append(enc(ord))
        if (ord != "random" && reverse) q.append("&reverse=true")
        if (tag.isNotBlank()) {
            q.append("&tag=").append(enc(tag))
            if (tagExact) q.append("&tagExact=true")
        }
        if (countryCode.isNotBlank()) q.append("&countrycode=").append(enc(countryCode))
        if (nameQuery.isNotBlank()) q.append("&name=").append(enc(nameQuery))
        val body = getJson(q.toString()) ?: return emptyList()
        return parseStations(body)
    }

    suspend fun countries(): List<CountryCount> = withContext(Dispatchers.IO) {
        ensureServers()
        val body = getJson("/json/countrycodes?order=stationcount&reverse=true&hidebroken=true&limit=250")
            ?: return@withContext emptyList()
        parseCountries(body, countryNames)
    }

    suspend fun resolveUrl(uuid: String): String? = withContext(Dispatchers.IO) {
        ensureServers()
        val body = getJson("/json/url/" + enc(uuid)) ?: return@withContext null
        parseResolvedUrl(body)
    }

    private fun getJson(path: String): String? {
        val tryBases = listOf(currentBase) + bases.filter { it != currentBase }
        for (base in tryBases) {
            val body = getRaw(base, path) ?: continue
            currentBase = base
            return body
        }
        return null
    }

    private fun getRaw(base: String, path: String): String? {
        val url = base.trimEnd('/') + path
        val req = Request.Builder().url(url).get().build()
        return runCatching {
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            }
        }.getOrNull()
    }

    companion object {
        const val CACHE_TTL_MS = 15 * 60 * 1000L
        const val PER_TAG_LIMIT = 120

        val FALLBACK = listOf(
            "https://de1.api.radio-browser.info",
            "https://nl1.api.radio-browser.info",
            "https://at1.api.radio-browser.info",
            "https://de2.api.radio-browser.info",
            "https://fi1.api.radio-browser.info",
        )

        fun parseStations(body: String): List<Station> {
            val root = runCatching { Json.parseToJsonElement(body).jsonArray }.getOrNull() ?: return emptyList()
            return root.mapNotNull { el ->
                val o = el as? JsonObject ?: return@mapNotNull null
                val uuid = o.str("stationuuid")
                val name = o.str("name").trim()
                if (uuid.isEmpty() || name.isEmpty()) return@mapNotNull null
                val resolved = o.str("url_resolved").ifEmpty { o.str("url") }
                Station(
                    uuid = uuid,
                    name = name,
                    country = o.str("country"),
                    countryCode = o.str("countrycode").uppercase(),
                    tags = o.str("tags"),
                    codec = o.str("codec"),
                    favicon = o.str("favicon"),
                    url = resolved,
                    bitrate = o.int("bitrate"),
                    hls = o.int("hls"),
                    votes = o.int("votes"),
                    homepage = o.str("homepage"),
                )
            }
        }

        fun parseCountries(body: String, names: Map<String, String> = emptyMap()): List<CountryCount> {
            val root = runCatching { Json.parseToJsonElement(body).jsonArray }.getOrNull() ?: return emptyList()
            return root.mapNotNull { el ->
                val o = el as? JsonObject ?: return@mapNotNull null
                val code = o.str("name").uppercase()
                if (code.length != 2) return@mapNotNull null
                val count = o.int("stationcount")
                CountryCount(code = code, name = names[code] ?: code, count = count)
            }
        }

        fun parseResolvedUrl(body: String): String? {
            val o = runCatching { Json.parseToJsonElement(body).jsonObject }.getOrNull() ?: return null
            return o.str("url").ifEmpty { null }
        }

        fun parseServers(body: String): List<String> {
            val root = runCatching { Json.parseToJsonElement(body).jsonArray }.getOrNull() ?: return emptyList()
            return root.mapNotNull { el ->
                val o = el as? JsonObject ?: return@mapNotNull null
                var name = o.str("name")
                if (name.isEmpty()) return@mapNotNull null
                if (name.startsWith("http://")) name = "https://" + name.removePrefix("http://")
                if (!name.startsWith("https://")) name = "https://$name"
                name.trimEnd('/')
            }
        }

        private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8")

        private fun JsonObject.str(key: String): String =
            this[key]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()

        private fun JsonObject.int(key: String): Int =
            this[key]?.jsonPrimitive?.intOrNull ?: this[key]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
    }
}
