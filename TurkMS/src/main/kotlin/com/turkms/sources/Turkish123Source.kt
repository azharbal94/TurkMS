package com.turkms.sources

import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.ExtractorLinkType
import com.turkms.SiteDetails
import com.turkms.SiteEpisode
import com.turkms.SiteResult
import com.turkms.SiteSource
import com.turkms.TurkMSCache
import com.turkms.absoluteUrl
import com.turkms.emitLink
import com.turkms.extractWithBuiltins
import com.turkms.fetchDocument
import com.turkms.fetchText
import com.turkms.firstImage
import com.turkms.titleScore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import org.jsoup.nodes.Document

/**
 * Turkish123 (turkish123.com) - Turkish series. The site is branded around
 * English subtitles, so every label is reduced to the Turkish title: English
 * translations in brackets such as "Susuz Yaz (Dry Summer)" and the
 * "English Subtitles" wording are removed.
 *
 * `/series-list/` is the complete archive. Each series page lists its episodes
 * in `a.episodi` links, and each episode page points to VidMoly servers whose
 * embed exposes a direct HLS ladder.
 */
class Turkish123Source : SiteSource() {
    override val key = "turkish123"
    override val name = "Turkish123"
    override val mainUrl = "https://ahs.turkish123.com"
    override val supportsMovies = false

    override suspend fun search(query: String): List<SiteResult> {
        if (query.isBlank()) return emptyList()
        return loadArchive().asSequence()
            .map { it to titleScore(it.name, query) }
            .filter { it.second >= 40 }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(30)
            .toList()
    }

    override suspend fun latest(page: Int): List<SiteResult> {
        if (page < 1) return emptyList()
        return loadArchive().drop((page - 1) * PAGE_SIZE).take(PAGE_SIZE)
    }

    private suspend fun loadArchive(): List<SiteResult> {
        return TurkMSCache.getOrPut(ARCHIVE_KEY) {
            val document = withTimeoutOrNull(25_000) { fetchDocument("$mainUrl/series-list/") }
            val items = document?.let { parseCards(it) }.orEmpty()
            if (items.isEmpty()) null else items
        }.orEmpty()
    }

    private fun parseCards(document: Document): List<SiteResult> {
        val results = mutableListOf<SiteResult>()
        for (card in document.select("div.ml-item")) {
            val link = card.selectFirst("a[href]") ?: continue
            val href = absoluteUrl(mainUrl, link.attr("href"))
            if (href.isBlank()) continue
            val slug = runCatching { java.net.URI(href).path }.getOrNull().orEmpty().trim('/')
            if (slug.isBlank() || slug.contains('/') || slug in NON_SERIES_SLUGS) continue

            val raw = card.selectFirst("h2")?.text()
                ?: link.attr("oldtitle").ifBlank { card.selectFirst("img")?.attr("alt").orEmpty() }
            val title = cleanTitle(raw)
            if (title.isBlank()) continue

            val poster = card.selectFirst("img")?.firstImage()
                ?.takeIf { it.isNotBlank() }
                ?.let { absoluteUrl(mainUrl, it) }
            results.add(SiteResult(title, href, TvType.TvSeries, poster = poster))
        }
        return results.distinctBy { it.url }
    }

    override suspend fun details(url: String): SiteDetails? {
        val document = fetchDocument(url) ?: return null
        val rawTitle = document.metaContent("og:title")
            ?: document.firstText("h1")
            ?: return null
        val name = cleanTitle(rawTitle).takeIf { it.isNotBlank() } ?: return null

        val poster = document.metaContent("og:image")?.let { absoluteUrl(mainUrl, it) }
        val plot = document.metaContent("og:description", "description")
            ?.let { cleanText(it) }
            ?.takeIf { it.isNotBlank() }

        return SiteDetails(
            name = name,
            url = url,
            type = TvType.TvSeries,
            poster = poster,
            plot = plot,
            episodes = parseEpisodes(document),
        )
    }

    private fun parseEpisodes(document: Document): List<SiteEpisode> {
        // The first server block lists every episode. Other "Opston" blocks
        // repeat the same links, so they are skipped by URL.
        val anchors = document.select("div.tvseason a.episodi[href]")
            .ifEmpty { document.select("a.episodi[href]") }
        val seen = mutableSetOf<String>()
        val result = mutableListOf<SiteEpisode>()
        for (anchor in anchors) {
            val href = absoluteUrl(mainUrl, anchor.attr("href"))
            if (href.isBlank() || !seen.add(href)) continue
            val match = EPISODE_URL.find(href) ?: continue
            val season = match.groupValues[1].toIntOrNull() ?: 1
            val number = match.groupValues[2].toIntOrNull() ?: continue
            result.add(
                SiteEpisode(
                    name = "Episode $number",
                    url = href,
                    season = season,
                    episode = number,
                )
            )
        }
        return result.sortedWith(compareBy({ it.season ?: 1 }, { it.episode ?: 0 }))
    }

    override suspend fun loadLinks(
        url: String,
        callback: suspend (ExtractorLink) -> Unit,
    ): Boolean {
        val document = fetchDocument(url) ?: return false
        val ids = Regex("""vidmoly\.me/dl/([A-Za-z0-9]+)""")
            .findAll(document.outerHtml())
            .map { it.groupValues[1] }
            .distinct()
            .take(MAX_SERVERS)
            .toList()
        if (ids.isEmpty()) return false

        // Every VidMoly embed is resolved at the same time; the first stream
        // to answer is emitted without waiting for the slower servers.
        val streams = coroutineScope {
            ids.map { id ->
                async { withTimeoutOrNull(12_000) { vidmolyStream(id, url) } }
            }.awaitAll()
        }

        var emitted = false
        for (stream in streams.filterNotNull().distinct()) {
            emitLink(
                source = name,
                label = "Auto (HLS)",
                url = stream,
                type = ExtractorLinkType.M3U8,
                referer = "https://vidmoly.biz/",
                callback = callback,
            )
            emitted = true
        }
        if (!emitted) {
            emitted = extractWithBuiltins("https://vidmoly.biz/embed-${ids.first()}.html", url, callback)
        }
        return emitted
    }

    /** Reads the HLS master playlist from a VidMoly embed page. */
    private suspend fun vidmolyStream(id: String, referer: String): String? {
        val html = fetchText("https://vidmoly.biz/embed-$id.html", referer = referer) ?: return null
        return Regex("""(https://[^\s"'<>]+\.m3u8[^\s"'<>]*)""")
            .find(html)?.groupValues?.getOrNull(1)
            ?.replace("\\/", "/")
    }

    /**
     * Removes English translations and subtitle wording. A bracket is only
     * removed when it contains letters and no digits, so season markers such
     * as "(2)" are kept.
     */
    private fun cleanTitle(raw: String): String = cleanText(raw)
        .replace(Regex("""\s*\|.*$"""), "")
        .trim()

    /** Strips English translations, subtitle wording and check-mark decoration. */
    private fun cleanText(raw: String): String = raw
        .replace("✔️", "")
        .replace("✔", "")
        .replace(Regex("(?i)\\(?\\s*with\\s+english\\s+subtitles?\\s*\\)?"), "")
        .replace(Regex("(?i)\\(?\\s*english\\s+subtitles?\\s*\\)?"), "")
        .replace(Regex("""\((?=[^()]*[A-Za-z])(?![^()]*[ğüşıöçĞÜŞİÖÇ\d])[^()]+\)"""), "")
        .replace(Regex("\\s+"), " ")
        .trim()

    private companion object {
        const val ARCHIVE_KEY = "turkish123:archive"
        const val PAGE_SIZE = 60
        const val MAX_SERVERS = 3

        val EPISODE_URL = Regex("""-(?:season-(\d+)-)?episode-(\d+)/?$""")
        val NON_SERIES_SLUGS = setOf(
            "home", "series-list", "episodes-list", "calendar", "contact",
            "wp-json", "genre", "year", "page", "category", "tag", "feed",
        )
    }
}
