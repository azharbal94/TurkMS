package com.turkms.sources

import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.ExtractorLinkType
import com.turkms.SiteDetails
import com.turkms.SiteEpisode
import com.turkms.SiteResult
import com.turkms.SiteSource
import com.turkms.absoluteUrl
import com.turkms.cleanPlayerUrl
import com.turkms.emitLink
import com.turkms.encode
import com.turkms.extractWithBuiltins
import com.turkms.extractYoutubeWithFallback
import com.turkms.fetchDocument
import com.turkms.fetchText
import com.turkms.findPlayerIframe
import com.turkms.firstImage
import com.turkms.parseEpisodeNumber
import com.turkms.parseJwSources
import com.turkms.parseSeasonNumber
import com.turkms.parseYear
import com.turkms.titleScore
import com.turkms.youtubeId
import kotlinx.coroutines.withTimeoutOrNull

class TrDiziIzleSource : SiteSource() {
    override val key = "trdiziizle"
    override val name = "Trdiziizle"
    override val mainUrl = "https://www.trdiziizle.tv"

    override suspend fun search(query: String): List<SiteResult> {
        if (query.isBlank()) return emptyList()
        // Exact and near-exact titles are answered from the cached archive, so
        // the common case skips the site search round trip entirely.
        val local = archiveCache?.second.orEmpty()
            .filter { titleScore(it.name, query) >= 85 }
        if (local.isNotEmpty()) return local.take(30)

        val document = fetchDocument("$mainUrl/?s=${encode(query)}") ?: return emptyList()
        return parseCards(document)
    }

    override suspend fun latest(page: Int): List<SiteResult> {
        if (page < 1) return emptyList()
        // The site now uses the /tr2/ theme. Its complete series list is on
        // /dizi-arsivi-01/ (one large page, no numbered archive). Cache it and
        // paginate locally so every series is reachable through load-more.
        val all = loadArchive()
        if (all.isEmpty()) return emptyList()
        val pageSize = 90
        return all.drop((page - 1) * pageSize).take(pageSize)
    }

    @Volatile
    private var archiveCache: Pair<Long, List<SiteResult>>? = null

    private suspend fun loadArchive(): List<SiteResult> {
        val now = System.currentTimeMillis()
        archiveCache?.let { (time, items) ->
            if (now - time < ARCHIVE_TTL_MS) return items
        }
        val document = withTimeoutOrNull(25_000) {
            fetchDocument("$mainUrl/dizi-arsivi-01/")
        } ?: withTimeoutOrNull(15_000) { fetchDocument("$mainUrl/") }
            ?: return emptyList()
        val items = parseCards(document)
        if (items.isNotEmpty()) archiveCache = now to items
        return items
    }

    private fun parseCards(document: org.jsoup.nodes.Document): List<SiteResult> {
        val results = mutableListOf<SiteResult>()

        // New /tr2/ home and category cards.
        for (item in document.select("div#list-series-main")) {
            val link = item.selectFirst("div.cat-title-main a[href]") ?: continue
            val href = absoluteUrl(mainUrl, link.attr("href"))
            if (href.isBlank()) continue
            val title = link.text().replace(Regex("\\s+"), " ").trim()
            if (title.isBlank()) continue
            val poster = item.selectFirst("div.cat-img-main img")?.firstImage()
                ?.let { absoluteUrl(mainUrl, it) }
            val yearText = item.selectFirst("div.cat-title-main")?.text() ?: item.text()
            results.add(
                SiteResult(
                    name = title,
                    url = href,
                    type = if (href.contains("/film")) TvType.Movie else TvType.TvSeries,
                    year = parseYear(yearText),
                    poster = poster,
                )
            )
        }

        // Archive and search pages still use the old single-item layout.
        for (item in document.select("div.single-item")) {
            val link = item.selectFirst("div.cat-title a[href], div.categorytitle a[href]")
                ?: continue
            val href = absoluteUrl(mainUrl, link.attr("href"))
            if (href.isBlank()) continue
            val title = link.text().ifBlank {
                item.selectFirst("div.cat-img img")?.attr("alt") ?: ""
            }.replace(Regex("\\s+"), " ").trim()
            if (title.isBlank()) continue
            val poster = item.selectFirst("div.cat-img img")?.firstImage()
                ?.let { absoluteUrl(mainUrl, it) }
            results.add(
                SiteResult(
                    name = title,
                    url = href,
                    type = if (href.contains("/film")) TvType.Movie else TvType.TvSeries,
                    year = parseYear(item.text()),
                    poster = poster,
                )
            )
        }
        return results.distinctBy { it.url }
    }

    override suspend fun details(url: String): SiteDetails? {
        val document = fetchDocument(url) ?: return null
        val episodes = parseEpisodes(document)
        val isSeries = url.contains("/diziler/") || episodes.isNotEmpty()

        val title = document.selectFirst("h1")?.text()
            ?.substringBefore("|")
            ?.replace(Regex("(?i)\\s+son\\s+b[oö]l[uü]m\\s+izle.*$"), "")
            ?.replace(Regex("(?i)\\s+izle\\s*$"), "")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: document.title().substringBefore("|").trim()

        val poster = document.selectFirst("div.category_image img")?.firstImage()
            ?.let { absoluteUrl(mainUrl, it) }
            ?: document.selectFirst("meta[property=og:image]")?.attr("content")

        val plot = document.selectFirst("meta[name=description]")?.attr("content")
            ?: document.selectFirst("meta[property=og:description]")?.attr("content")

        val tags = mutableListOf<String>()
        val actors = mutableListOf<String>()
        for (span in document.select("#icerikcat2 span.dizimeta")) {
            val label = span.text()
            val value = span.nextSibling()?.toString()?.trim()
                ?.substringBefore("<br")?.trim()
            if (value.isNullOrBlank()) continue
            when {
                label.startsWith("Oyuncular", true) -> value.split(",")
                    .map { it.trim() }.filter { it.isNotBlank() }.forEach { actors.add(it) }
                label.startsWith("Tür", true) -> value.split(",")
                    .map { it.trim() }.filter { it.isNotBlank() }.forEach { tags.add(it) }
            }
        }
        val metaText = document.selectFirst("#icerikcat2")?.text() ?: ""

        return SiteDetails(
            name = title,
            url = url,
            type = if (isSeries) TvType.TvSeries else TvType.Movie,
            poster = poster,
            plot = plot,
            year = parseYear(metaText),
            tags = tags,
            actors = actors,
            episodes = episodes,
        )
    }

    private fun parseEpisodes(document: org.jsoup.nodes.Document): List<SiteEpisode> {
        val anchors = document.select(
            "#scrollbar-container div.bolumust a[href], div.container div.bolumust a[href]"
        )
        val seen = mutableSetOf<String>()
        val result = mutableListOf<SiteEpisode>()
        for (anchor in anchors) {
            // The theme adds a "wpfp" add-to-favorites anchor before the real
            // episode link. Only the episode link contains div.baslik.
            val labelElement = anchor.selectFirst("div.baslik") ?: continue
            val href = absoluteUrl(mainUrl, anchor.attr("href"))
            if (href.isBlank() || !seen.add(href)) continue
            val name = labelElement.text().replace(Regex("\\s+"), " ").trim()
            if (name.isBlank()) continue
            result.add(
                SiteEpisode(
                    name = name,
                    url = href,
                    season = parseSeasonNumber(name) ?: 1,
                    episode = parseEpisodeNumber(name),
                )
            )
        }

        // Newer theme variants dropped the `div.bolumust` wrapper. Recover the
        // episode links from the page so the provider never shows an empty list.
        if (result.isEmpty()) {
            for (anchor in document.select("a[href]")) {
                val href = absoluteUrl(mainUrl, anchor.attr("href"))
                if (href.isBlank() || !seen.add(href)) continue
                val path = href.substringAfter("://").substringAfter("/")
                if (!Regex("(?i)-bolum").containsMatchIn(path)) continue
                if (path.startsWith("diziler/") || path.contains("tum-bolum")) continue
                val label = anchor.text().replace(Regex("\\s+"), " ").trim()
                if (label.isBlank() || !Regex("(?i)bol[uü]m").containsMatchIn(label)) continue
                result.add(
                    SiteEpisode(
                        name = label,
                        url = href,
                        season = parseSeasonNumber(label) ?: 1,
                        episode = parseEpisodeNumber(label) ?: parseEpisodeNumber(href),
                    )
                )
            }
        }
        return result
    }

    override suspend fun loadLinks(
        url: String,
        callback: suspend (ExtractorLink) -> Unit,
    ): Boolean {
        val document = fetchDocument(url) ?: return false
        val iframe = findPlayerIframe(document) ?: return false
        val playerUrl = absoluteUrl(mainUrl, iframe)

        // Newer episodes are no longer served by the JW player. The iframe now
        // points at /player/telif/index.php?id=<youtube-url>, a tiny wrapper
        // whose only player is the YouTube upload itself (a "telif" mirror).
        // Handing that wrapper to the built-in extractors yields nothing, so
        // read the YouTube id before trying the old JW path.
        val inlineYoutube = youtubeId(playerUrl)
        if (inlineYoutube != null) {
            return extractYoutubeWithFallback(inlineYoutube, url, callback)
        }
        if (playerUrl.contains("/player/telif/")) {
            val wrapper = fetchText(playerUrl, url)
            val wrapped = wrapper?.let {
                Regex("""youtube\.com/(?:watch\?v=|embed/)([A-Za-z0-9_-]{6,})""")
                    .find(it)?.groupValues?.getOrNull(1)
                    ?: Regex("""youtu\.be/([A-Za-z0-9_-]{6,})""")
                        .find(it)?.groupValues?.getOrNull(1)
            }
            if (wrapped != null) {
                return extractYoutubeWithFallback(wrapped, url, callback)
            }
        }

        if (playerUrl.contains("/player/oynat/")) {
            val html = fetchText(playerUrl, url)
            if (html != null) {
                val sources = parseJwSources(html)
                if (sources.isNotEmpty()) {
                    for ((rawFile, label, type) in sources) {
                        val file = cleanPlayerUrl(rawFile)
                        val isGoogle = file.contains("googlevideo.com")
                        emitLink(
                            source = name,
                            label = label,
                            url = absoluteUrl(playerUrl, file),
                            type = if (type.contains("hls") || file.contains(".m3u8")) {
                                ExtractorLinkType.M3U8
                            } else {
                                ExtractorLinkType.VIDEO
                            },
                            // googlevideo URLs are signed and do not need the
                            // site Referer; sending it can trigger a 403.
                            referer = if (isGoogle) "https://www.youtube.com/" else playerUrl,
                            callback = callback,
                        )
                    }
                    return true
                }
            }
        }
        return extractWithBuiltins(playerUrl, url, callback)
    }

    private companion object {
        const val ARCHIVE_TTL_MS = 10 * 60 * 1000L
    }
}
