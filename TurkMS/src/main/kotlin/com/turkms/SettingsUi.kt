package com.turkms

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.text.InputType
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

private fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

fun showSettingsDialog(context: Context) {
    val layout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(context.dp(20), context.dp(8), context.dp(20), context.dp(8))
    }

    val info = TextView(context).apply {
        text = "Enter your TMDB v3 API key. Leave it empty to use the built-in demo key. " +
            "A personal key is recommended: themoviedb.org/settings/api"
        textSize = 12f
        setTextColor(Color.GRAY)
        setPadding(0, 0, 0, context.dp(12))
    }
    layout.addView(info)

    val keyInput = EditText(context).apply {
        hint = "TMDB API Key (v3)"
        setSingleLine()
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        setText(TurkMSSettings.tmdbApiKey)
    }
    layout.addView(keyInput)

    val sourcesTitle = TextView(context).apply {
        text = "Sources"
        textSize = 15f
        setPadding(0, context.dp(16), 0, context.dp(4))
    }
    layout.addView(sourcesTitle)

    val canli = CheckBox(context).apply {
        text = "CanlıDizi14 (canlidizi14.net)"
        isChecked = TurkMSSettings.sourceCanliDizi14
    }
    val ddizi = CheckBox(context).apply {
        text = "Ddizi (ddizi.tel)"
        isChecked = TurkMSSettings.sourceDdizi
    }
    val now = CheckBox(context).apply {
        text = "Diziizle (diziizle.now / diziizle.you)"
        isChecked = TurkMSSettings.sourceDiziIzleNow
    }
    val tr = CheckBox(context).apply {
        text = "Trdiziizle (trdiziizle.tv)"
        isChecked = TurkMSSettings.sourceTrDiziIzle
    }
    val youtube = CheckBox(context).apply {
        text = "YouTube (movie search)"
        isChecked = TurkMSSettings.sourceYoutube
    }
    val dizimoly = CheckBox(context).apply {
        text = "DiziMoly (dizimoly.click)"
        isChecked = TurkMSSettings.sourceDizimoly
    }
    val diziabi = CheckBox(context).apply {
        text = "DiziAbi (diziabi.net)"
        isChecked = TurkMSSettings.sourceDiziabi
    }
    val tvdiziler = CheckBox(context).apply {
        text = "TvDiziler (tvdiziler.tv)"
        isChecked = TurkMSSettings.sourceTvDiziler
    }
    val dizibox = CheckBox(context).apply {
        text = "Dizibox (dizibox.live, series)"
        isChecked = TurkMSSettings.sourceDizibox
    }
    val yabancidizi = CheckBox(context).apply {
        text = "Yabancı Dizi (yabancidizi.news, series)"
        isChecked = TurkMSSettings.sourceYabancidizi
    }
    val jetfilmizle = CheckBox(context).apply {
        text = "JetFilmizle (jetfilmizle.app, movies)"
        isChecked = TurkMSSettings.sourceJetFilmizle
    }
    val nowtv = CheckBox(context).apply {
        text = "NOW TV (nowtv.com.tr, series)"
        isChecked = TurkMSSettings.sourceNowTv
    }
    val kanald = CheckBox(context).apply {
        text = "Kanal D (kanald.com.tr, series)"
        isChecked = TurkMSSettings.sourceKanalD
    }
    val atv = CheckBox(context).apply {
        text = "atv (atv.com.tr, series)"
        isChecked = TurkMSSettings.sourceAtv
    }
    val showtv = CheckBox(context).apply {
        text = "Show TV (showtv.com.tr, series)"
        isChecked = TurkMSSettings.sourceShowTv
    }
    val trt1 = CheckBox(context).apply {
        text = "TRT 1 (trt1.com.tr, series)"
        isChecked = TurkMSSettings.sourceTrt1
    }
    val startv = CheckBox(context).apply {
        text = "Star TV (startv.com.tr, series)"
        isChecked = TurkMSSettings.sourceStartv
    }
    val izle7 = CheckBox(context).apply {
        text = "izle7 (izle7.com, series)"
        isChecked = TurkMSSettings.sourceIzle7
    }
    val turkish123 = CheckBox(context).apply {
        text = "Turkish123 (turkish123.com, series)"
        isChecked = TurkMSSettings.sourceTurkish123
    }
    val dailymotion = CheckBox(context).apply {
        text = "Dailymotion (movie search)"
        isChecked = TurkMSSettings.sourceDailymotion
    }
    layout.addView(canli)
    layout.addView(ddizi)
    layout.addView(now)
    layout.addView(tr)
    layout.addView(youtube)
    layout.addView(dizimoly)
    layout.addView(diziabi)
    layout.addView(tvdiziler)
    layout.addView(dizibox)
    layout.addView(yabancidizi)
    layout.addView(jetfilmizle)
    layout.addView(nowtv)
    layout.addView(kanald)
    layout.addView(atv)
    layout.addView(showtv)
    layout.addView(trt1)
    layout.addView(startv)
    layout.addView(izle7)
    layout.addView(turkish123)
    layout.addView(dailymotion)

    val subtitles = CheckBox(context).apply {
        text = "Arabic subtitles (optional)"
        isChecked = TurkMSSettings.arabicSubtitles
    }
    layout.addView(subtitles)

    val wyzieInput = EditText(context).apply {
        hint = "Wyzie Subs API key (optional)"
        setSingleLine()
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        setText(TurkMSSettings.wyzieApiKey)
    }
    layout.addView(wyzieInput)

    val wyzieHint = TextView(context).apply {
        text = "A free Wyzie Subs key (store.wyzie.io/redeem) queries all of its " +
            "Arabic sources. SubtitleCat and SubF2M work without a key; SubDL and " +
            "SubSource need the free keys below. Keys are stored only on this device."
        textSize = 11f
        setTextColor(Color.GRAY)
        setPadding(0, 0, 0, context.dp(8))
    }
    layout.addView(wyzieHint)

    val subdlInput = EditText(context).apply {
        hint = "SubDL API key (optional)"
        setSingleLine()
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        setText(TurkMSSettings.subdlApiKey)
    }
    layout.addView(subdlInput)

    val subsourceInput = EditText(context).apply {
        hint = "SubSource API key (optional)"
        setSingleLine()
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        setText(TurkMSSettings.subsourceApiKey)
    }
    layout.addView(subsourceInput)

    val providerHint = TextView(context).apply {
        text = "SubDL: subdl.com/panel/api  |  SubSource: subsource.net account " +
            "→ API. Both providers also handle ZIP-packed subtitles locally."
        textSize = 11f
        setTextColor(Color.GRAY)
        setPadding(0, 0, 0, context.dp(8))
    }
    layout.addView(providerHint)

    val yearsTitle = TextView(context).apply {
        text = "Catalog years"
        textSize = 15f
        setPadding(0, context.dp(16), 0, context.dp(4))
    }
    layout.addView(yearsTitle)

    val yearsHint = TextView(context).apply {
        text = "Choose the year shown in the movie and series rows. " +
            "“All years” keeps the complete Turkish catalog. The New and Top " +
            "rows use the same year."
        textSize = 11f
        setTextColor(Color.GRAY)
        setPadding(0, 0, 0, context.dp(6))
    }
    layout.addView(yearsHint)

    val yearValues = TurkMSSettings.catalogYears()
    val yearLabels = yearValues.map { TurkMSSettings.catalogYearLabel(it) }
    val movieYearSpinner = Spinner(context).apply {
        adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, yearLabels)
        setSelection(yearValues.indexOf(TurkMSSettings.movieYear).coerceAtLeast(0))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    layout.addView(TextView(context).apply {
        text = "Movies"
        textSize = 13f
        setPadding(0, context.dp(4), 0, 0)
    })
    layout.addView(movieYearSpinner)

    val seriesYearSpinner = Spinner(context).apply {
        adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, yearLabels)
        setSelection(yearValues.indexOf(TurkMSSettings.seriesYear).coerceAtLeast(0))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    layout.addView(TextView(context).apply {
        text = "Series"
        textSize = 13f
        setPadding(0, context.dp(8), 0, 0)
    })
    layout.addView(seriesYearSpinner)

    val qualityTitle = TextView(context).apply {
        text = "Preferred quality"
        textSize = 15f
        setPadding(0, context.dp(16), 0, context.dp(4))
    }
    layout.addView(qualityTitle)

    val qualities = listOf(1080, 720, 2160)
    val qualityLabels = listOf("1080p (recommended)", "720p", "4K / 2160p")
    val spinner = Spinner(context).apply {
        adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, qualityLabels)
        setSelection(qualities.indexOf(TurkMSSettings.preferredQuality).coerceAtLeast(0))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    layout.addView(spinner)

    val note = TextView(context).apply {
        text = "Note: TurkMS does not host any content. All videos are fetched from third-party sites. " +
            "If a source stops working, disable it in the settings."
        textSize = 11f
        setTextColor(Color.GRAY)
        setPadding(0, context.dp(14), 0, 0)
    }
    layout.addView(note)

    val scroll = ScrollView(context).apply { addView(layout) }

    val dialog = AlertDialog.Builder(context)
        .setTitle("TurkMS Settings")
        .setView(scroll)
        .setPositiveButton("Save", null)
        .setNegativeButton("Cancel", null)
        .create()

    dialog.setOnShowListener {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val quality = qualities[spinner.selectedItemPosition.coerceIn(qualities.indices)]
            TurkMSSettings.save(
                context = context,
                tmdbKey = keyInput.text.toString(),
                canli = canli.isChecked,
                ddizi = ddizi.isChecked,
                now = now.isChecked,
                tr = tr.isChecked,
                youtube = youtube.isChecked,
                dizimoly = dizimoly.isChecked,
                diziabi = diziabi.isChecked,
                tvdiziler = tvdiziler.isChecked,
                dizibox = dizibox.isChecked,
                yabancidizi = yabancidizi.isChecked,
                jetfilmizle = jetfilmizle.isChecked,
                nowtv = nowtv.isChecked,
                kanald = kanald.isChecked,
                atv = atv.isChecked,
                showtv = showtv.isChecked,
                trt1 = trt1.isChecked,
                startv = startv.isChecked,
                izle7 = izle7.isChecked,
                dailymotion = dailymotion.isChecked,
                turkish123 = turkish123.isChecked,
                quality = quality,
                timeout = TurkMSSettings.requestTimeout,
                subtitles = subtitles.isChecked,
                wyzieKey = wyzieInput.text.toString(),
                subdlKey = subdlInput.text.toString(),
                subsourceKey = subsourceInput.text.toString(),
                movieYear = yearValues[
                    movieYearSpinner.selectedItemPosition.coerceIn(yearValues.indices)
                ],
                seriesYear = yearValues[
                    seriesYearSpinner.selectedItemPosition.coerceIn(yearValues.indices)
                ],
            )
            Toast.makeText(context, "TurkMS settings saved", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
    }
    dialog.show()
}
