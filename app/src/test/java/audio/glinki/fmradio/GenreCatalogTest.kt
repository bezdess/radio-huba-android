package audio.glinki.fmradio

import audio.glinki.fmradio.model.Genre
import audio.glinki.fmradio.model.GenreCatalog
import audio.glinki.fmradio.model.RandomQuery
import audio.glinki.fmradio.model.Station
import audio.glinki.fmradio.model.StationMerge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GenreCatalogTest {

    private fun station(
        name: String,
        tags: String,
        homepage: String = "",
        uuid: String = name,
        votes: Int = 0,
        country: String = "United States",
        countryCode: String = "US",
    ) = Station(
        uuid = uuid,
        name = name,
        country = country,
        countryCode = countryCode,
        tags = tags,
        url = "https://example.com/stream",
        votes = votes,
        homepage = homepage,
    )

    @Test
    fun electronicCoversAmbientIdmTechnoHouseAndChillout() {
        val tags = listOf("ambient", "idm", "techno", "house", "trance", "drum and bass",
            "dubstep", "chillout", "synthwave", "deep house", "goa")
        for (tag in tags) {
            assertTrue("$tag should be Electronic", GenreCatalog.matches(station("X", tag), Genre.Electronic))
        }
        assertTrue(GenreCatalog.tagsOf(Genre.Electronic).size >= 25)
    }

    @Test
    fun somafmGrooveSaladIsAmbientAndElectronic() {
        val s = station(
            "SomaFM Groove Salad (128k MP3)",
            "ambient,chillout,downtempo,groove,lounge,sleep",
            "https://somafm.com/groovesalad/",
        )
        assertTrue(GenreCatalog.isSomaFm(s))
        assertTrue(GenreCatalog.matches(s, Genre.Electronic))
        assertTrue(GenreCatalog.matches(s, Genre.Ambient))
        assertEquals(Genre.Ambient, GenreCatalog.primary(s))
    }

    @Test
    fun somafmCliqHopFallsBackToElectronic() {
        val s = station("SomaFM CliqHop IDM (128k MP3)", "idm", "https://somafm.com/cliqhop/")
        assertTrue(GenreCatalog.matches(s, Genre.Electronic))
        assertEquals(Genre.Electronic, GenreCatalog.primary(s))
    }

    @Test
    fun somafmMetalDetectorIsMetalNotDumpedIntoElectronic() {
        val s = station(
            "SomaFM Metal Detector (128k AAC)",
            "black metal,doom metal,post-punk,progressive rock,sludge,stoner rock,trash",
            "https://somafm.com/metal/",
        )
        assertTrue(GenreCatalog.matches(s, Genre.Metal))
        assertEquals(Genre.Metal, GenreCatalog.primary(s))
        assertFalse(GenreCatalog.matches(s, Genre.Electronic))
    }

    @Test
    fun somafmBootLiquorIsCountry() {
        val s = station("SomaFM Boot Liquor (320k MP3)", "americana,country", "https://somafm.com/bootliquor/")
        assertTrue(GenreCatalog.matches(s, Genre.Country))
        assertEquals(Genre.Country, GenreCatalog.primary(s))
        assertFalse(GenreCatalog.matches(s, Genre.Electronic))
    }

    @Test
    fun somafmNameHintRecoversEmptyTags() {
        val s = station("SomaFM Heavyweight Reggae (128k MP3)", "", "https://somafm.com/reggae/")
        assertTrue(GenreCatalog.matches(s, Genre.Reggae))
        assertEquals(Genre.Reggae, GenreCatalog.primary(s))
        assertFalse(GenreCatalog.matches(s, Genre.Electronic))
    }

    @Test
    fun bbcSomaliIsNotSomaFm() {
        val s = station("BBC Somali Radio", "news,somali,talk", "https://www.bbc.com/somali/bbc_somali_radio/livera")
        assertFalse(GenreCatalog.isSomaFm(s))
        assertFalse(GenreCatalog.matches(s, Genre.Electronic))
        assertTrue(GenreCatalog.matches(s, Genre.News))
        assertTrue(GenreCatalog.matches(s, Genre.Talk))
    }

    @Test
    fun everyBrowsableGenreHasATagUnion() {
        val skip = setOf(Genre.All, Genre.Fav)
        for (g in Genre.entries) {
            if (g in skip) continue
            assertTrue("${g.id} should list tags", GenreCatalog.tagsOf(g).isNotEmpty())
        }
    }
}

class StationMergeTest {
    private fun s(uuid: String, name: String, votes: Int) = Station(
        uuid = uuid, name = name, url = "https://x", votes = votes,
    )

    @Test
    fun mergeDedupesByUuidAndKeepsHigherVotes() {
        val a = listOf(s("u1", "A", 10), s("u2", "B", 5))
        val b = listOf(s("u1", "A-copy", 40), s("u3", "C", 7))
        val merged = StationMerge.mergeByUuid(listOf(a, b), "votes")
        assertEquals(listOf("u1", "u3", "u2"), merged.map { it.uuid })
        assertEquals("A-copy", merged.first().name)
        assertEquals(40, merged.first().votes)
    }

    @Test
    fun mergeCanSortByName() {
        val merged = StationMerge.mergeByUuid(
            listOf(listOf(s("2", "Zed", 1), s("1", "Amy", 9))),
            "name",
        )
        assertEquals(listOf("Amy", "Zed"), merged.map { it.name })
    }
}

class RandomQueryTest {
    @Test
    fun randomPathHasNoGenreOrCountryFilter() {
        val path = RandomQuery.PATH
        assertTrue(path.contains("order=random"))
        assertTrue(path.contains("hidebroken=true"))
        assertTrue(path.contains("lastcheckok=1"))
        assertFalse(path.contains("tag="))
        assertFalse(path.contains("countrycode="))
        assertTrue(RandomQuery.ignoresFilters("", "", ""))
        assertFalse(RandomQuery.ignoresFilters("jazz", "", ""))
        assertFalse(RandomQuery.ignoresFilters("", "US", ""))
    }
}
