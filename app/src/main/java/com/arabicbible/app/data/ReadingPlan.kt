package com.arabicbible.app.data

/**
 * Reading plans. A plan is just a list of days; each day names
 * one chapter to read. Progress is stored in Room ([ReadingProgress])
 * and the start date in DataStore, so a plan survives app restarts.
 *
 * The chapter lists are built from the loaded Bible data, so they
 * always match the bundled text — no hard-coded chapter counts.
 */
data class PlanDay(
    val day: Int,
    val bookId: Int,
    val chapter: Int,
    val bookNameAr: String
)

data class ReadingPlan(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val days: List<PlanDay>
) {
    val totalDays: Int get() = days.size
}

object ReadingPlans {

    fun all(data: BibleData): List<ReadingPlan> = listOf(
        plan365(data),
        plan90Nt(data),
        plan30PsalmsProverbs(data)
    )

    fun byId(data: BibleData, id: String): ReadingPlan =
        all(data).firstOrNull { it.id == id } ?: plan365(data)

    /** One year, whole Bible, canonical order: ~3–4 chapters a day. */
    fun plan365(data: BibleData): ReadingPlan {
        val allChapters = data.books.flatMap { book ->
            (1..book.chapterCount).map { ch ->
                Triple(book.id, ch, book.nameAr)
            }
        }
        return ReadingPlan(
            id = "plan_365",
            nameAr = "خطة سنة كاملة — العهدان",
            nameEn = "One-year plan — both Testaments",
            days = chunkIntoDays(allChapters, 365)
        )
    }

    /** 90 days, New Testament only (~3 chapters a day). */
    fun plan90Nt(data: BibleData): ReadingPlan {
        val nt = data.books.filter { it.testament == "NT" }.flatMap { book ->
            (1..book.chapterCount).map { ch -> Triple(book.id, ch, book.nameAr) }
        }
        return ReadingPlan(
            id = "plan_90_nt",
            nameAr = "٩٠ يومًا — العهد الجديد",
            nameEn = "90 days — New Testament",
            days = chunkIntoDays(nt, 90)
        )
    }

    /** 30 days, Psalms + Proverbs (~6 chapters a day). */
    fun plan30PsalmsProverbs(data: BibleData): ReadingPlan {
        val books = data.books.filter { it.code == "PSA" || it.code == "PRO" }
            .flatMap { book ->
                (1..book.chapterCount).map { ch -> Triple(book.id, ch, book.nameAr) }
            }
        return ReadingPlan(
            id = "plan_30_psalms",
            nameAr = "٣٠ يومًا — المزامير والأمثال",
            nameEn = "30 days — Psalms & Proverbs",
            days = chunkIntoDays(books, 30)
        )
    }

    /**
     * Split a chapter list into [days] groups as evenly as possible.
     * Each PlanDay is a single chapter; a calendar day may therefore
     * contain several PlanDay rows with the same day number — the UI
     * groups them by day.
     */
    private fun chunkIntoDays(
        chapters: List<Triple<Int, Int, String>>,
        days: Int
    ): List<PlanDay> {
        if (chapters.isEmpty()) return emptyList()
        val perDay = (chapters.size + days - 1) / days // ceil
        val out = ArrayList<PlanDay>(chapters.size)
        var day = 1
        var countInDay = 0
        for ((bookId, chapter, nameAr) in chapters) {
            out.add(PlanDay(day = day, bookId = bookId, chapter = chapter, bookNameAr = nameAr))
            countInDay++
            if (countInDay >= perDay && day < days) {
                day++
                countInDay = 0
            }
        }
        return out
    }
}
