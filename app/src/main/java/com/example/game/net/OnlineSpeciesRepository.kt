package com.example.game.net

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

data class OnlineSpeciesInfo(
    val speciesId: String,
    val scientificName: String,
    val imageUrl: String?,
    val galleryUrls: List<String> = emptyList(),
    val observationsCount: Int = 0,
    val summaryTr: String?,
    val sourceLabel: String = "Wikipedia / iNaturalist",
    val isLoading: Boolean = false
)

data class LiveWeatherInfo(
    val tempC: Float,
    val weatherCode: String, // SUNNY, BREEZY, RAINY
    val labelTr: String,
    val humidityPercent: Int = 55,
    val windKmh: Float = 8f
)

data class DailyNatureCard(
    val title: String,
    val extract: String,
    val imageUrl: String?,
    val sourceUrl: String?
)

/**
 * Fetches authentic wildlife photography galleries, biological observation metrics, Turkish/English
 * Wikipedia summaries, real-world aquascape/bird/fish poster photography, daily nature cards,
 * and live weather from the internet.
 */
class OnlineSpeciesRepository(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cacheFile = File(context.filesDir, "species_wiki_cache_v2.json")
    private val aquascapeFile = File(context.filesDir, "online_aquascape_bg.jpg")
    private val birdPosterFile = File(context.filesDir, "online_bird_poster.jpg")
    private val fishPosterFile = File(context.filesDir, "online_fish_poster.jpg")

    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val _speciesInfoMap = MutableStateFlow<Map<String, OnlineSpeciesInfo>>(emptyMap())
    val speciesInfoMap: StateFlow<Map<String, OnlineSpeciesInfo>> = _speciesInfoMap.asStateFlow()

    private val _liveWeather = MutableStateFlow<LiveWeatherInfo?>(null)
    val liveWeather: StateFlow<LiveWeatherInfo?> = _liveWeather.asStateFlow()

    private val _dailyNatureCard = MutableStateFlow<DailyNatureCard?>(null)
    val dailyNatureCard: StateFlow<DailyNatureCard?> = _dailyNatureCard.asStateFlow()

    private val inFlight = mutableSetOf<String>()

    init {
        scope.launch {
            loadDiskCache()
            fetchOrLoadOnlineAquascapeBackdrop()
            fetchOrLoadOnlineBirdPoster()
            fetchOrLoadOnlineFishPoster()
            fetchLiveWeather()
            fetchDailyNatureCard()
        }
    }

    fun refreshOnlineShowcase() {
        scope.launch {
            fetchLiveWeather()
            fetchDailyNatureCard()
            fetchOrLoadOnlineFishPoster()
        }
    }

    fun requestSpeciesInfo(speciesId: String) {
        val existing = _speciesInfoMap.value[speciesId]
        if (existing != null && !existing.isLoading && !existing.imageUrl.isNullOrBlank() && existing.galleryUrls.isNotEmpty()) return
        synchronized(inFlight) {
            if (!inFlight.add(speciesId)) return
        }

        val query = speciesLookup[speciesId]
        if (query == null) {
            synchronized(inFlight) { inFlight.remove(speciesId) }
            return
        }

        _speciesInfoMap.update {
            it + (speciesId to OnlineSpeciesInfo(
                speciesId = speciesId,
                scientificName = query.scientificName,
                imageUrl = existing?.imageUrl,
                galleryUrls = existing?.galleryUrls.orEmpty(),
                observationsCount = existing?.observationsCount ?: 0,
                summaryTr = existing?.summaryTr,
                isLoading = true
            ))
        }

        scope.launch {
            try {
                val fetched = fetchFromInternet(speciesId, query)
                _speciesInfoMap.update { it + (speciesId to fetched) }
                saveDiskCache()
            } finally {
                synchronized(inFlight) { inFlight.remove(speciesId) }
            }
        }
    }

    fun prefetchDefaults(ids: List<String>) {
        // Prefetch active world creatures plus popular showcase species for catalog/album
        val combined = (ids + listOf("budgie", "cockatiel", "african_grey", "scarlet_macaw", "guppy", "betta", "neon_tetra", "discus", "koi"))
            .distinct()
        combined.forEach { requestSpeciesInfo(it) }
    }

    private fun fetchOrLoadOnlineAquascapeBackdrop() {
        try {
            if (aquascapeFile.exists() && aquascapeFile.length() > 4096L) {
                decodeScaledFile(aquascapeFile, 512)?.let {
                    pendingAquascapeBitmap.set(it)
                    return
                }
            }
            val wikiJson = getJson("https://en.wikipedia.org/api/rest_v1/page/summary/Aquascaping")
                ?: getJson("https://en.wikipedia.org/api/rest_v1/page/summary/Fishkeeping")
            val imgUrl = wikiJson?.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
                ?: wikiJson?.optJSONObject("originalimage")?.optString("source")?.takeIf { it.isNotBlank() }
                ?: return
            val req = Request.Builder()
                .url(imgUrl)
                .header("User-Agent", "KusVeAkvaDunyasi/1.2 (Android Pet Shop Sim)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return
                val bytes = resp.body?.bytes() ?: return
                if (bytes.size > 4096) {
                    aquascapeFile.writeBytes(bytes)
                    decodeScaledFile(aquascapeFile, 512)?.let {
                        pendingAquascapeBitmap.set(it)
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun fetchOrLoadOnlineBirdPoster() {
        try {
            if (birdPosterFile.exists() && birdPosterFile.length() > 4096L) {
                decodeScaledFile(birdPosterFile, 512)?.let {
                    pendingBirdPosterBitmap.set(it)
                    return
                }
            }
            val wikiJson = getJson("https://en.wikipedia.org/api/rest_v1/page/summary/Scarlet_macaw")
                ?: getJson("https://en.wikipedia.org/api/rest_v1/page/summary/Budgerigar")
            val imgUrl = wikiJson?.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
                ?: wikiJson?.optJSONObject("originalimage")?.optString("source")?.takeIf { it.isNotBlank() }
                ?: return
            val req = Request.Builder()
                .url(imgUrl)
                .header("User-Agent", "KusVeAkvaDunyasi/1.3 (Android Pet Shop Sim)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return
                val bytes = resp.body?.bytes() ?: return
                if (bytes.size > 4096) {
                    birdPosterFile.writeBytes(bytes)
                    decodeScaledFile(birdPosterFile, 512)?.let {
                        pendingBirdPosterBitmap.set(it)
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun fetchOrLoadOnlineFishPoster() {
        try {
            if (fishPosterFile.exists() && fishPosterFile.length() > 4096L) {
                decodeScaledFile(fishPosterFile, 512)?.let {
                    pendingFishPosterBitmap.set(it)
                    return
                }
            }
            val wikiJson = getJson("https://en.wikipedia.org/api/rest_v1/page/summary/Symphysodon")
                ?: getJson("https://en.wikipedia.org/api/rest_v1/page/summary/Coral_reef")
                ?: getJson("https://en.wikipedia.org/api/rest_v1/page/summary/Koi")
            val imgUrl = wikiJson?.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
                ?: wikiJson?.optJSONObject("originalimage")?.optString("source")?.takeIf { it.isNotBlank() }
                ?: return
            val req = Request.Builder()
                .url(imgUrl)
                .header("User-Agent", "KusVeAkvaDunyasi/1.4 (Android Pet Shop Sim)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return
                val bytes = resp.body?.bytes() ?: return
                if (bytes.size > 4096) {
                    fishPosterFile.writeBytes(bytes)
                    decodeScaledFile(fishPosterFile, 512)?.let {
                        pendingFishPosterBitmap.set(it)
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun fetchDailyNatureCard() {
        try {
            val featuredTitles = listOf(
                "Kızıl_makav", "Sultan_papağanı", "Muhabbet_kuşu", "Diskus_balığı",
                "Palyaço_balığı", "Koi", "Gould_ispinozu", "Gri_papağan"
            )
            val dayIdx = ((System.currentTimeMillis() / 86_400_000L) % featuredTitles.size).toInt()
            val title = featuredTitles[dayIdx]
            val trJson = getJson("https://tr.wikipedia.org/api/rest_v1/page/summary/${Uri.encode(title)}")
                ?: getJson("https://en.wikipedia.org/api/rest_v1/page/summary/Parrot")
                ?: return
            val extract = trJson.optString("extract").trim()
            if (extract.isBlank()) return
            val displayTitle = trJson.optString("title").ifBlank { title.replace("_", " ") }
            val img = trJson.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
                ?: trJson.optJSONObject("originalimage")?.optString("source")?.takeIf { it.isNotBlank() }
            val pageUrl = trJson.optJSONObject("content_urls")?.optJSONObject("mobile")?.optString("page")
            _dailyNatureCard.value = DailyNatureCard(
                title = displayTitle,
                extract = extract,
                imageUrl = img,
                sourceUrl = pageUrl
            )
        } catch (_: Exception) {
        }
    }

    private fun fetchLiveWeather() {
        try {
            val json = getJson("https://api.open-meteo.com/v1/forecast?latitude=41.0082&longitude=28.9784&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m")
                ?: return
            val cur = json.optJSONObject("current") ?: return
            val temp = cur.optDouble("temperature_2m", 21.0).toFloat()
            val humidity = cur.optInt("relative_humidity_2m", 58)
            val wmo = cur.optInt("weather_code", 0)
            val wind = cur.optDouble("wind_speed_10m", 6.0).toFloat()
            val (code, label) = when {
                wmo >= 51 -> "RAINY" to "Yağmurlu"
                wmo in 1..3 && wind >= 18f -> "BREEZY" to "Rüzgarlı"
                wmo in 1..3 -> "SUNNY" to "Parçalı Bulutlu"
                wind >= 20f -> "BREEZY" to "Esintili"
                else -> "SUNNY" to "Güneşli"
            }
            _liveWeather.value = LiveWeatherInfo(
                tempC = temp,
                weatherCode = code,
                labelTr = label,
                humidityPercent = humidity,
                windKmh = wind
            )
        } catch (_: Exception) {
        }
    }

    private fun decodeScaledFile(file: File, maxDim: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, opts)
        var sample = 1
        while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
            sample *= 2
        }
        val load = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(file.absolutePath, load)
    }

    private fun fetchFromInternet(speciesId: String, q: SpeciesQuery): OnlineSpeciesInfo {
        var imageUrl: String? = null
        val gallery = LinkedHashSet<String>()
        var observationsCount = 0
        var summaryTr: String? = null
        var sourceLabel = "Wikipedia"

        // 1. Turkish Wikipedia REST API for Turkish summary & hero image
        val trJson = getJson("https://tr.wikipedia.org/api/rest_v1/page/summary/${Uri.encode(q.trWikiTitle)}")
        if (trJson != null) {
            val extract = trJson.optString("extract").trim()
            if (extract.isNotEmpty()) {
                summaryTr = extract
            }
            val thumb = trJson.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
                ?: trJson.optJSONObject("originalimage")?.optString("source")?.takeIf { it.isNotBlank() }
            if (thumb != null) {
                imageUrl = thumb
                gallery.add(thumb)
                sourceLabel = "Vikipedi"
            }
        }

        // 2. English Wikipedia REST API fallback/enrichment
        val enJson = getJson("https://en.wikipedia.org/api/rest_v1/page/summary/${Uri.encode(q.enWikiTitle)}")
        if (enJson != null) {
            val thumb = enJson.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
                ?: enJson.optJSONObject("originalimage")?.optString("source")?.takeIf { it.isNotBlank() }
            if (thumb != null) {
                if (imageUrl == null) {
                    imageUrl = thumb
                    sourceLabel = "Wikipedia"
                }
                gallery.add(thumb)
            }
            if (summaryTr.isNullOrBlank()) {
                summaryTr = enJson.optString("extract").takeIf { it.isNotBlank() }
            }
        }

        // 3. iNaturalist Taxa API for multi-photo gallery & real observation statistics
        val inatJson = getJson("https://api.inaturalist.org/v1/taxa?q=${Uri.encode(q.scientificName)}&per_page=1")
        val first = inatJson?.optJSONArray("results")?.optJSONObject(0)
        if (first != null) {
            observationsCount = first.optInt("observations_count", 0)
            val defPhoto = first.optJSONObject("default_photo")?.optString("medium_url")?.takeIf { it.isNotBlank() }
            if (defPhoto != null) {
                if (imageUrl == null) {
                    imageUrl = defPhoto
                    sourceLabel = "iNaturalist"
                }
                gallery.add(defPhoto)
            }
            val photosArr = first.optJSONArray("taxon_photos")
            if (photosArr != null) {
                for (i in 0 until photosArr.length().coerceAtMost(5)) {
                    val url = photosArr.optJSONObject(i)
                        ?.optJSONObject("photo")
                        ?.optString("medium_url")
                        ?.takeIf { it.isNotBlank() }
                    if (url != null) {
                        gallery.add(url)
                        if (gallery.size >= 4) break
                    }
                }
            }
        }

        return OnlineSpeciesInfo(
            speciesId = speciesId,
            scientificName = q.scientificName,
            imageUrl = imageUrl,
            galleryUrls = gallery.toList(),
            observationsCount = observationsCount,
            summaryTr = summaryTr,
            sourceLabel = sourceLabel,
            isLoading = false
        )
    }

    private fun getJson(url: String): JSONObject? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "KusVeAkvaDunyasi/1.2 (Android Pet Shop Sim)")
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                JSONObject(body)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun loadDiskCache() {
        try {
            if (!cacheFile.exists()) return
            val root = JSONObject(cacheFile.readText())
            val map = mutableMapOf<String, OnlineSpeciesInfo>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val obj = root.optJSONObject(id) ?: continue
                val gArr = obj.optJSONArray("galleryUrls")
                val gallery = mutableListOf<String>()
                if (gArr != null) {
                    for (i in 0 until gArr.length()) {
                        val u = gArr.optString(i)
                        if (u.isNotBlank()) gallery.add(u)
                    }
                }
                map[id] = OnlineSpeciesInfo(
                    speciesId = id,
                    scientificName = obj.optString("scientificName"),
                    imageUrl = obj.optString("imageUrl").takeIf { it.isNotBlank() },
                    galleryUrls = gallery,
                    observationsCount = obj.optInt("observationsCount", 0),
                    summaryTr = obj.optString("summaryTr").takeIf { it.isNotBlank() },
                    sourceLabel = obj.optString("sourceLabel", "Vikipedi"),
                    isLoading = false
                )
            }
            if (map.isNotEmpty()) {
                _speciesInfoMap.value = map
            }
        } catch (_: Exception) {
        }
    }

    private fun saveDiskCache() {
        try {
            val root = JSONObject()
            for ((id, info) in _speciesInfoMap.value) {
                if (info.isLoading) continue
                val gArr = JSONArray()
                info.galleryUrls.forEach { gArr.put(it) }
                val obj = JSONObject().apply {
                    put("scientificName", info.scientificName)
                    put("imageUrl", info.imageUrl ?: "")
                    put("galleryUrls", gArr)
                    put("observationsCount", info.observationsCount)
                    put("summaryTr", info.summaryTr ?: "")
                    put("sourceLabel", info.sourceLabel)
                }
                root.put(id, obj)
            }
            cacheFile.writeText(root.toString())
        } catch (_: Exception) {
        }
    }

    private data class SpeciesQuery(
        val scientificName: String,
        val trWikiTitle: String,
        val enWikiTitle: String
    )

    companion object {
        val pendingAquascapeBitmap = AtomicReference<Bitmap?>(null)
        val pendingBirdPosterBitmap = AtomicReference<Bitmap?>(null)
        val pendingFishPosterBitmap = AtomicReference<Bitmap?>(null)

        private val speciesLookup = mapOf(
            // 24 Birds
            "budgie" to SpeciesQuery("Melopsittacus undulatus", "Muhabbet_kuşu", "Budgerigar"),
            "canary" to SpeciesQuery("Serinus canaria domestica", "Kanarya", "Domestic_canary"),
            "zebra_finch" to SpeciesQuery("Taeniopygia guttata", "Zebra_ispinozu", "Zebra_finch"),
            "diamond_dove" to SpeciesQuery("Geopelia cuneata", "Elmas_kumru", "Diamond_dove"),
            "gouldian" to SpeciesQuery("Chloebia gouldiae", "Gould_ispinozu", "Gouldian_finch"),
            "lovebird" to SpeciesQuery("Agapornis roseicollis", "Cennet_papağanı", "Lovebird"),
            "cockatiel" to SpeciesQuery("Nymphicus hollandicus", "Sultan_papağanı", "Cockatiel"),
            "canary_gloster" to SpeciesQuery("Serinus canaria domestica", "Kanarya", "Gloster_canary"),
            "dove" to SpeciesQuery("Streptopelia risoria", "Kumru", "Barbary_dove"),
            "quail" to SpeciesQuery("Synoicus chinensis", "Çin_bıldırcını", "King_quail"),
            "sun_conure" to SpeciesQuery("Aratinga solstitialis", "Güneş_konuru", "Sun_conure"),
            "monk_parakeet" to SpeciesQuery("Myiopsitta monachus", "Keşiş_papağanı", "Monk_parakeet"),
            "rosella" to SpeciesQuery("Platycercus eximius", "Doğu_rosellası", "Eastern_rosella"),
            "lorikeet" to SpeciesQuery("Trichoglossus moluccanus", "Gökkuşağı_lorisi", "Rainbow_lorikeet"),
            "goldfinch" to SpeciesQuery("Carduelis carduelis", "Saka_kuşu", "European_goldfinch"),
            "nightingale" to SpeciesQuery("Luscinia megarhynchos", "Bülbül", "Common_nightingale"),
            "senegal_parrot" to SpeciesQuery("Poicephalus senegalus", "Senegal_papağanı", "Senegal_parrot"),
            "african_grey" to SpeciesQuery("Psittacus erithacus", "Gri_papağan", "Grey_parrot"),
            "blue_finch" to SpeciesQuery("Passerina cyanea", "İndigo_kiraz_kuşu", "Indigo_bunting"),
            "cockatoo" to SpeciesQuery("Cacatua galerita", "Kakadugiller", "Sulphur-crested_cockatoo"),
            "eclectus" to SpeciesQuery("Eclectus roratus", "Eclectus_papağanı", "Eclectus_parrot"),
            "umbrella_cockatoo" to SpeciesQuery("Cacatua alba", "Beyaz_kakadu", "White_cockatoo"),
            "scarlet_macaw" to SpeciesQuery("Ara macao", "Kızıl_makav", "Scarlet_macaw"),
            "hyacinth_macaw" to SpeciesQuery("Anodorhynchus hyacinthinus", "Sümbül_ara", "Hyacinth_macaw"),

            // 32 Fish & Aquatic Invertebrates
            "guppy" to SpeciesQuery("Poecilia reticulata", "Lepistes", "Guppy"),
            "platy" to SpeciesQuery("Xiphophorus maculatus", "Plati", "Southern_platyfish"),
            "betta" to SpeciesQuery("Betta splendens", "Beta_(balık)", "Siamese_fighting_fish"),
            "neon_tetra" to SpeciesQuery("Paracheirodon innesi", "Neon_tetra", "Neon_tetra"),
            "nerite_snail" to SpeciesQuery("Vittina natalensis", "Salyangoz", "Vittina_natalensis"),
            "mystery_snail" to SpeciesQuery("Pomacea bridgesii", "Elma_salyangozu", "Pomacea_bridgesii"),
            "goldfish_common" to SpeciesQuery("Carassius auratus", "Japon_balığı", "Goldfish"),
            "molly" to SpeciesQuery("Poecilia sphenops", "Moli_balığı", "Poecilia_sphenops"),
            "swordtail" to SpeciesQuery("Xiphophorus hellerii", "Kılıçkuyruk", "Green_swordtail"),
            "harlequin_rasbora" to SpeciesQuery("Trigonostigma heteromorpha", "Harlequin_rasbora", "Harlequin_rasbora"),
            "tiger_barb" to SpeciesQuery("Puntigrus tetrazona", "Kaplan_barb", "Tiger_barb"),
            "corydoras" to SpeciesQuery("Corydoras pygmaeus", "Çöpçü_balığı", "Pygmy_corydoras"),
            "bristlenose" to SpeciesQuery("Ancistrus", "Vatoz_balığı", "Ancistrus"),
            "cherry_shrimp" to SpeciesQuery("Neocaridina davidi", "Kiraz_karidesi", "Neocaridina_davidi"),
            "cardinal_tetra" to SpeciesQuery("Paracheirodon axelrodi", "Kardinal_tetra", "Cardinal_tetra"),
            "amano_shrimp" to SpeciesQuery("Caridina multidentata", "Karides", "Caridina_multidentata"),
            "kuhli" to SpeciesQuery("Pangio kuhlii", "Kuhli", "Kuhli_loach"),
            "pearl_gourami" to SpeciesQuery("Trichopodus leerii", "İnci_gurami", "Pearl_gourami"),
            "goldfish_oranda" to SpeciesQuery("Carassius auratus", "Oranda", "Oranda"),
            "koi" to SpeciesQuery("Cyprinus rubrofuscus", "Koi", "Koi"),
            "goldfish_telescope" to SpeciesQuery("Carassius auratus", "Japon_balığı", "Telescope_goldfish"),
            "angelfish" to SpeciesQuery("Pterophyllum scalare", "Melek_balığı", "Pterophyllum_scalare"),
            "boesemani_rainbow" to SpeciesQuery("Melanotaenia boesemani", "Boesemani_gökkuşağı_balığı", "Boeseman's_rainbowfish"),
            "blue_crayfish" to SpeciesQuery("Procambarus alleni", "Kerevit", "Procambarus_alleni"),
            "ram_cichlid" to SpeciesQuery("Mikrogeophagus ramirezi", "Ram_cichlid", "Ram_cichlid"),
            "malawi_cichlid" to SpeciesQuery("Labidochromis caeruleus", "Sarı_prenses", "Labidochromis_caeruleus"),
            "clownfish" to SpeciesQuery("Amphiprion ocellaris", "Palyaço_balığı", "Ocellaris_clownfish"),
            "discus" to SpeciesQuery("Symphysodon", "Diskus_balığı", "Symphysodon"),
            "axolotl" to SpeciesQuery("Ambystoma mexicanum", "Aksolotl", "Axolotl"),
            "oscar" to SpeciesQuery("Astronotus ocellatus", "Astronot_balığı", "Oscar_(fish)"),
            "flowerhorn" to SpeciesQuery("Amphilophus trimaculatus", "Flowerhorn_cichlid", "Flowerhorn_cichlid"),
            "arowana" to SpeciesQuery("Osteoglossum bicirrhosum", "Arowana", "Silver_arowana")
        )
    }
}
