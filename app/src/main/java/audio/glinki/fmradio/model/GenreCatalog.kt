package audio.glinki.fmradio.model

/**
 * Maps UI genres to a union of Radio Browser tags, plus a few name/homepage rules
 * (SomaFM). A station may belong to more than one genre; [primary] picks the
 * most specific label for the now-playing line.
 */
object GenreCatalog {

    /** Specific → general, used to label a station that matches several genres. */
    val displayPriority: List<Genre> = listOf(
        Genre.Ambient,
        Genre.Metal,
        Genre.Classical,
        Genre.Jazz,
        Genre.Hiphop,
        Genre.Reggae,
        Genre.Latin,
        Genre.Blues,
        Genre.Soul,
        Genre.Country,
        Genre.Folk,
        Genre.World,
        Genre.Electronic,
        Genre.Rock,
        Genre.Pop,
        Genre.News,
        Genre.Talk,
    )

    fun tagsOf(genre: Genre): List<String> = when (genre) {
        Genre.All, Genre.Fav -> emptyList()
        Genre.Jazz -> listOf(
            "jazz", "smooth jazz", "swing", "bebop", "big band", "acid jazz",
            "vocal jazz", "contemporary jazz", "latin jazz", "nu jazz", "jazz fusion",
            "fusion", "smooth",
        )
        Genre.Pop -> listOf(
            "pop", "pop music", "hits", "top 40", "top40", "adult contemporary",
            "hot adult contemporary", "indie pop", "dance pop", "latin pop",
            "k-pop", "kpop", "j-pop", "jpop", "synthpop", "electropop",
            "charts", "contemporary hits", "música pop", "top hits", "pop rock",
        )
        Genre.Rock -> listOf(
            "rock", "classic rock", "alternative", "alternative rock", "indie rock",
            "hard rock", "pop rock", "punk", "punk rock", "soft rock",
            "progressive rock", "grunge", "indie", "blues rock", "album rock",
            "yacht rock", "alternative / indie",
        )
        Genre.Electronic -> listOf(
            "electronic", "electronica", "ambient", "idm", "techno", "house",
            "trance", "dnb", "drum and bass", "dubstep", "downtempo", "chillout",
            "chill", "lounge", "edm", "electro", "synthwave", "darkwave",
            "breakbeat", "garage", "minimal", "deep house", "psytrance", "goa",
            "glitch", "industrial", "electronic dance music", "eurodance",
            "tech house", "hardstyle", "vaporwave", "jungle", "trip hop",
            "trip-hop", "synthpop", "new wave", "uk synthpop", "electropop",
            "progressive house", "acid house", "hardcore", "experimental electronic",
            "chillout+lounge", "lounge music", "ambient and relaxation music",
            "club", "space", "drone",
        )
        Genre.Ambient -> listOf(
            "ambient", "ambient and relaxation music", "drone", "downtempo",
            "chillout", "chill", "lounge", "space", "atmospheric", "sleep",
            "lounge music", "chillout+lounge",
        )
        Genre.Classical -> listOf(
            "classical", "classical music", "opera", "symphony", "baroque",
            "chamber", "orchestral", "piano", "contemporary classical",
            "chamber music", "orchestra",
        )
        Genre.Hiphop -> listOf(
            "hiphop", "hip-hop", "hip hop", "rap", "trap", "boom bap",
        )
        Genre.Metal -> listOf(
            "metal", "heavy metal", "death metal", "black metal", "doom metal",
            "power metal", "thrash", "thrash metal", "metalcore",
            "progressive metal", "sludge", "stoner rock",
        )
        Genre.Folk -> listOf(
            "folk", "folk music", "indie folk", "alt-folk", "singer-songwriter",
            "celtic", "traditional folk",
        )
        Genre.World -> listOf(
            "world", "world music", "world beats", "african music", "afrobeats",
            "arabic", "international", "ethnic", "bollywood", "afro",
            "desi-influenced asian",
        )
        Genre.Reggae -> listOf(
            "reggae", "ska", "dancehall", "rocksteady", "roots reggae", "dub",
            "reggaeton",
        )
        Genre.Latin -> listOf(
            "latin", "latino", "salsa", "cumbia", "bachata", "latin music",
            "musica latina", "latin pop", "tropical", "merengue", "tango",
            "bossa nova", "samba", "vallenato", "reggaeton", "banda",
            "regional mexican", "norteño", "grupera",
        )
        Genre.Blues -> listOf(
            "blues", "blues rock", "delta blues", "chicago blues",
        )
        Genre.Soul -> listOf(
            "soul", "funk", "rnb", "r&b", "motown", "disco",
            "rhythm and blues", "neo soul", "groove",
        )
        Genre.Country -> listOf(
            "country", "country music", "classic country", "americana",
            "bluegrass", "alt-country",
        )
        Genre.News -> listOf(
            "news", "local news", "news talk", "npr", "information", "noticias",
            "sports news", "public radio", "noticias en español",
        )
        Genre.Talk -> listOf(
            "talk", "talk radio", "talk & speech", "news talk", "public radio",
            "npr", "sports", "sport", "local talk", "radio hablada",
            "old time radio",
        )
    }

    /** Extra name searches that catch stations whose tags are incomplete. */
    fun extraNameQueries(genre: Genre): List<String> = when (genre) {
        Genre.Electronic, Genre.Ambient, Genre.Jazz, Genre.Rock, Genre.Metal,
        Genre.Pop, Genre.Folk, Genre.Country, Genre.Reggae, Genre.Soul,
        Genre.Hiphop, Genre.World -> listOf("somafm", "soma fm")
        else -> emptyList()
    }

    fun isSomaFm(station: Station): Boolean {
        val home = station.homepage.lowercase()
        val name = station.name.lowercase().trim()
        if (home.contains("somafm.com")) return true
        if (name.startsWith("somafm") || name.startsWith("soma fm")) return true
        return false
    }

    fun tagSet(station: Station): Set<String> =
        station.tags.split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()

    fun matches(station: Station, genre: Genre): Boolean {
        if (genre == Genre.All) return true
        if (genre == Genre.Fav) return false
        val tags = tagSet(station)
        val wanted = tagsOf(genre).map { it.lowercase() }.toSet()
        if (tags.any { it in wanted }) return true
        somaNameHint(station)?.let { if (it == genre) return true }
        return somaFallback(station, genre, tags)
    }

    /** When a SomaFM channel has empty or tiny tags, the channel name still tells the genre. */
    fun somaNameHint(station: Station): Genre? {
        if (!isSomaFm(station)) return null
        val n = station.name.lowercase()
        return when {
            "reggae" in n -> Genre.Reggae
            "metal" in n -> Genre.Metal
            "folk" in n -> Genre.Folk
            "soul" in n && "groove salad" !in n -> Genre.Soul
            "boot liquor" in n -> Genre.Country
            "indie pop" in n -> Genre.Pop
            "left coast" in n -> Genre.Rock
            "suburbs of goa" in n || "goa" in n -> Genre.World
            "secret agent" in n || "sonic universe" in n -> Genre.Jazz
            "fluid" in n -> Genre.Hiphop
            "drone" in n || "groove salad" in n || "deep space" in n || "mission control" in n -> Genre.Ambient
            "dub step" in n || "dubstep" in n || "cliqhop" in n || "cliq hop" in n -> Genre.Electronic
            else -> null
        }
    }

    /**
     * SomaFM channels sometimes carry only a tiny tag ("idm", "vaporwave").
     * If no other genre clearly owns the channel, it still belongs in Electronic.
     * Metal Detector, Boot Liquor, Folk Forward and so on stay in their own genres.
     */
    private fun somaFallback(station: Station, genre: Genre, tags: Set<String>): Boolean {
        if (!isSomaFm(station)) return false
        if (genre != Genre.Electronic) return false
        somaNameHint(station)?.let {
            if (it != Genre.Electronic && it != Genre.Ambient) return false
        }
        val specific = displayPriority.filter {
            it != Genre.Electronic && it != Genre.Ambient && it != Genre.All && it != Genre.Fav
        }
        val ownedElsewhere = specific.any { g ->
            val set = tagsOf(g).map { t -> t.lowercase() }.toSet()
            tags.any { it in set }
        }
        return !ownedElsewhere
    }

    fun matchingGenres(station: Station): List<Genre> =
        displayPriority.filter { matches(station, it) }

    fun primary(station: Station): Genre {
        val hits = matchingGenres(station)
        if (hits.isNotEmpty()) return hits.first()
        somaNameHint(station)?.let { return it }
        if (isSomaFm(station)) return Genre.Electronic
        return Genre.All
    }
}

object StationMerge {
    fun mergeByUuid(batches: List<List<Station>>, order: String = "votes"): List<Station> {
        val map = LinkedHashMap<String, Station>()
        for (batch in batches) {
            for (station in batch) {
                if (station.uuid.isEmpty()) continue
                val prev = map[station.uuid]
                if (prev == null || station.votes > prev.votes) {
                    map[station.uuid] = station
                }
            }
        }
        val all = map.values.toList()
        return when (order) {
            "name" -> all.sortedBy { it.name.lowercase() }
            "bitrate" -> all.sortedByDescending { it.bitrate }
            else -> all.sortedByDescending { it.votes }
        }
    }
}

object RandomQuery {
    /** No tag or country: a true global draw. lastcheckok prefers recently healthy streams. */
    const val PATH = "/json/stations/search?hidebroken=true&lastcheckok=1&order=random&limit=20"

    fun ignoresFilters(tag: String, countryCode: String, nameQuery: String): Boolean =
        tag.isBlank() && countryCode.isBlank() && nameQuery.isBlank()
}
