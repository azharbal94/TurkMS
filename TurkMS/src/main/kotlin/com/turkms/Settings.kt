package com.turkms

import android.content.Context
import android.content.SharedPreferences

/**
 * Small SharedPreferences wrapper. Everything is kept in the "turkms" preference file so
 * settings survive plugin reloads and app restarts.
 */
object TurkMSSettings {
    private const val PREFS = "turkms"
    private const val KEY_TMDB = "tmdb_api_key"
    private const val KEY_CANLI = "source_canlidizi14"
    private const val KEY_DDIZI = "source_ddizi"
    private const val KEY_NOW = "source_diziizlenow"
    private const val KEY_TR = "source_trdiziizle"
    private const val KEY_YT = "source_youtube"
    private const val KEY_DIZIMOLY = "source_dizimoly"
    private const val KEY_DIZIABI = "source_diziabi"
    private const val KEY_TVDIZILER = "source_tvdiziler"
    private const val KEY_DIZIBOX = "source_dizibox"
    private const val KEY_YABANCIDIZI = "source_yabancidizi"
    private const val KEY_JETFILMIZLE = "source_jetfilmizle"
    private const val KEY_NOWTV = "source_nowtv"
    private const val KEY_KANALD = "source_kanald"
    private const val KEY_ATV = "source_atv"
    private const val KEY_SHOWTV = "source_showtv"
    private const val KEY_TRT1 = "source_trt1"
    private const val KEY_STARTV = "source_startv"
    private const val KEY_IZLE7 = "source_izle7"
    private const val KEY_DAILYMOTION = "source_dailymotion"
    private const val KEY_TURKISH123 = "source_turkish123"
    private const val KEY_QUALITY = "preferred_quality"
    private const val KEY_TIMEOUT = "request_timeout"
    private const val KEY_ARABIC_SUBS = "arabic_subtitles"
    private const val KEY_WYZIE = "wyzie_api_key"
    private const val KEY_SUBDL = "subdl_api_key"
    private const val KEY_SUBSOURCE = "subsource_api_key"
    private const val KEY_MOVIE_YEAR = "movie_catalog_year"
    private const val KEY_SERIES_YEAR = "series_catalog_year"

    /** Public demo key. A personal TMDB v3 key can be entered in the plugin settings. */
    const val FALLBACK_TMDB_KEY = "4e44d9029b1270a757cddc766a1bcb63"

    var tmdbApiKey: String = ""
    var sourceCanliDizi14: Boolean = true
    var sourceDdizi: Boolean = true
    var sourceDiziIzleNow: Boolean = true
    var sourceTrDiziIzle: Boolean = true
    var sourceYoutube: Boolean = true
    var sourceDizimoly: Boolean = true
    var sourceDiziabi: Boolean = true
    var sourceTvDiziler: Boolean = true
    var sourceDizibox: Boolean = true
    var sourceYabancidizi: Boolean = true
    var sourceJetFilmizle: Boolean = true
    var sourceNowTv: Boolean = true
    var sourceKanalD: Boolean = true
    var sourceAtv: Boolean = true
    var sourceShowTv: Boolean = true
    var sourceTrt1: Boolean = true
    var sourceStartv: Boolean = true
    var sourceIzle7: Boolean = true
    var sourceDailymotion: Boolean = true
    var sourceTurkish123: Boolean = true
    var preferredQuality: Int = 1080
    var requestTimeout: Long = 20L
    var arabicSubtitles: Boolean = true
    var wyzieApiKey: String = ""
    var subdlApiKey: String = ""
    var subsourceApiKey: String = ""
    /** 0 means "all years"; any other value limits the relevant catalog rows. */
    var movieYear: Int = 0
    var seriesYear: Int = 0

    private var prefs: SharedPreferences? = null

    fun load(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        tmdbApiKey = p.getString(KEY_TMDB, "") ?: ""
        sourceCanliDizi14 = p.getBoolean(KEY_CANLI, true)
        sourceDdizi = p.getBoolean(KEY_DDIZI, true)
        sourceDiziIzleNow = p.getBoolean(KEY_NOW, true)
        sourceTrDiziIzle = p.getBoolean(KEY_TR, true)
        sourceYoutube = p.getBoolean(KEY_YT, true)
        sourceDizimoly = p.getBoolean(KEY_DIZIMOLY, true)
        sourceDiziabi = p.getBoolean(KEY_DIZIABI, true)
        sourceTvDiziler = p.getBoolean(KEY_TVDIZILER, true)
        sourceDizibox = p.getBoolean(KEY_DIZIBOX, true)
        sourceYabancidizi = p.getBoolean(KEY_YABANCIDIZI, true)
        sourceJetFilmizle = p.getBoolean(KEY_JETFILMIZLE, true)
        sourceNowTv = p.getBoolean(KEY_NOWTV, true)
        sourceKanalD = p.getBoolean(KEY_KANALD, true)
        sourceAtv = p.getBoolean(KEY_ATV, true)
        sourceShowTv = p.getBoolean(KEY_SHOWTV, true)
        sourceTrt1 = p.getBoolean(KEY_TRT1, true)
        sourceStartv = p.getBoolean(KEY_STARTV, true)
        sourceIzle7 = p.getBoolean(KEY_IZLE7, true)
        sourceDailymotion = p.getBoolean(KEY_DAILYMOTION, true)
        sourceTurkish123 = p.getBoolean(KEY_TURKISH123, true)
        preferredQuality = p.getInt(KEY_QUALITY, 1080)
        requestTimeout = p.getLong(KEY_TIMEOUT, 20L)
        arabicSubtitles = p.getBoolean(KEY_ARABIC_SUBS, true)
        wyzieApiKey = p.getString(KEY_WYZIE, "") ?: ""
        subdlApiKey = p.getString(KEY_SUBDL, "") ?: ""
        subsourceApiKey = p.getString(KEY_SUBSOURCE, "") ?: ""
        movieYear = p.getInt(KEY_MOVIE_YEAR, 0)
        seriesYear = p.getInt(KEY_SERIES_YEAR, 0)
    }

    fun save(
        context: Context,
        tmdbKey: String,
        canli: Boolean,
        ddizi: Boolean,
        now: Boolean,
        tr: Boolean,
        youtube: Boolean,
        dizimoly: Boolean = true,
        diziabi: Boolean = true,
        tvdiziler: Boolean = true,
        dizibox: Boolean = true,
        yabancidizi: Boolean = true,
        jetfilmizle: Boolean = true,
        nowtv: Boolean = true,
        kanald: Boolean = true,
        atv: Boolean = true,
        showtv: Boolean = true,
        trt1: Boolean = true,
        startv: Boolean = true,
        izle7: Boolean = true,
        dailymotion: Boolean = true,
        turkish123: Boolean = true,
        quality: Int,
        timeout: Long,
        subtitles: Boolean,
        wyzieKey: String,
        subdlKey: String = "",
        subsourceKey: String = "",
        movieYear: Int = 0,
        seriesYear: Int = 0,
    ) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit()
            .putString(KEY_TMDB, tmdbKey.trim())
            .putBoolean(KEY_CANLI, canli)
            .putBoolean(KEY_DDIZI, ddizi)
            .putBoolean(KEY_NOW, now)
            .putBoolean(KEY_TR, tr)
            .putBoolean(KEY_YT, youtube)
            .putBoolean(KEY_DIZIMOLY, dizimoly)
            .putBoolean(KEY_DIZIABI, diziabi)
            .putBoolean(KEY_TVDIZILER, tvdiziler)
            .putBoolean(KEY_DIZIBOX, dizibox)
            .putBoolean(KEY_YABANCIDIZI, yabancidizi)
            .putBoolean(KEY_JETFILMIZLE, jetfilmizle)
            .putBoolean(KEY_NOWTV, nowtv)
            .putBoolean(KEY_KANALD, kanald)
            .putBoolean(KEY_ATV, atv)
            .putBoolean(KEY_SHOWTV, showtv)
            .putBoolean(KEY_TRT1, trt1)
            .putBoolean(KEY_STARTV, startv)
            .putBoolean(KEY_IZLE7, izle7)
            .putBoolean(KEY_DAILYMOTION, dailymotion)
            .putBoolean(KEY_TURKISH123, turkish123)
            .putInt(KEY_QUALITY, quality)
            .putLong(KEY_TIMEOUT, timeout)
            .putBoolean(KEY_ARABIC_SUBS, subtitles)
            .putString(KEY_WYZIE, wyzieKey.trim())
            .putString(KEY_SUBDL, subdlKey.trim())
            .putString(KEY_SUBSOURCE, subsourceKey.trim())
            .putInt(KEY_MOVIE_YEAR, movieYear)
            .putInt(KEY_SERIES_YEAR, seriesYear)
            .apply()
        prefs = p
        tmdbApiKey = tmdbKey.trim()
        sourceCanliDizi14 = canli
        sourceDdizi = ddizi
        sourceDiziIzleNow = now
        sourceTrDiziIzle = tr
        sourceYoutube = youtube
        sourceDizimoly = dizimoly
        sourceDiziabi = diziabi
        sourceTvDiziler = tvdiziler
        sourceDizibox = dizibox
        sourceYabancidizi = yabancidizi
        sourceJetFilmizle = jetfilmizle
        sourceNowTv = nowtv
        sourceKanalD = kanald
        sourceAtv = atv
        sourceShowTv = showtv
        sourceTrt1 = trt1
        sourceStartv = startv
        sourceIzle7 = izle7
        sourceDailymotion = dailymotion
        sourceTurkish123 = turkish123
        preferredQuality = quality
        requestTimeout = timeout
        arabicSubtitles = subtitles
        wyzieApiKey = wyzieKey.trim()
        subdlApiKey = subdlKey.trim()
        subsourceApiKey = subsourceKey.trim()
        this.movieYear = movieYear
        this.seriesYear = seriesYear
    }

    /** Catalog year choices, newest first. 0 means "all years". */
    fun catalogYears(): List<Int> {
        val current = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return listOf(0) + (current downTo 1950).toList()
    }

    fun catalogYearLabel(year: Int): String =
        if (year <= 0) "All years" else year.toString()

    fun effectiveTmdbKey(): String = tmdbApiKey.ifBlank { FALLBACK_TMDB_KEY }
}
