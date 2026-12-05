package com.wardaily.app.data.content

import com.wardaily.app.data.db.DhikrTask

/**
 * Daily tasks with their sources.
 *
 * Policy: [DhikrTask.isSunnahCount] is true ONLY when the count itself is reported in an authentic
 * hadith. All other counts are personal organisational targets and are labelled as such.
 * Hadith numbers follow the commonly cited numbering (Fath al-Bari for Bukhari, Abd al-Baqi for Muslim).
 * Please have the final wording reviewed by a qualified person before publishing.
 */
object DhikrCatalog {

    const val ID_MORNING_SAYYID = "morning_sayyid"
    const val ID_ALHAMDULILLAH = "alhamdulillah_100"
    const val ID_ISTIGHFAR = "istighfar_100"
    const val ID_SUBHANALLAH = "subhanallah_100"
    const val ID_EVENING_DUAS = "evening_duas"
    const val ID_EVENING_SAYYID = "evening_sayyid"

    const val SAYYID_AL_ISTIGHFAR =
        "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، " +
            "وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، " +
            "أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي، " +
            "فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ"

    private const val SAYYID_NOTE =
        "جاء في الحديث فضل من قالها في النهار موقنًا بها فمات من يومه قبل أن يمسي فهو من أهل الجنة، " +
            "وكذلك من قالها في الليل موقنًا بها فمات قبل أن يصبح. " +
            "والعدد (مرة واحدة) وارد في الحديث؛ أما اختيار الصباح والمساء وقتين للقراءة فتنظيم."

    val tasks: List<DhikrTask> = listOf(
        DhikrTask(
            id = ID_MORNING_SAYYID,
            orderIndex = 0,
            title = "سيد الاستغفار — الصباح",
            arabicText = SAYYID_AL_ISTIGHFAR,
            target = 1,
            countLabel = "مرة واحدة",
            isSunnahCount = true,
            source = "صحيح البخاري (٦٣٠٦)",
            note = SAYYID_NOTE
        ),
        DhikrTask(
            id = ID_ALHAMDULILLAH,
            orderIndex = 1,
            title = "الحمد لله",
            arabicText = "الْحَمْدُ لِلَّهِ",
            target = 100,
            countLabel = "١٠٠ مرة",
            isSunnahCount = false,
            source = "في فضل الحمد: صحيح مسلم (٢٢٣) «والحمد لله تملأ الميزان»",
            note = "فضل الحمد ثابت في الحديث، أما العدد (١٠٠) فهو هدف تنظيمي شخصي، " +
                "ولا يُنسب إلى النبي ﷺ على أنه عدد محدد لهذه الصيغة."
        ),
        DhikrTask(
            id = ID_ISTIGHFAR,
            orderIndex = 2,
            title = "أستغفر الله وأتوب إليه",
            arabicText = "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
            target = 100,
            countLabel = "١٠٠ مرة",
            isSunnahCount = false,
            source = "صحيح البخاري (٦٣٠٧)، صحيح مسلم (٢٧٠٢)",
            note = "ثبت أن النبي ﷺ كان يستغفر ويتوب إلى الله في اليوم أكثر من سبعين مرة (البخاري)، " +
                "وفي رواية لمسلم: «أتوب إلى الله في اليوم مائة مرة». " +
                "وتحديد ١٠٠ مرة بهذه الصيغة المخصوصة هدف تنظيمي شخصي."
        ),
        DhikrTask(
            id = ID_SUBHANALLAH,
            orderIndex = 3,
            title = "سبحان الله وبحمده",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            target = 100,
            countLabel = "١٠٠ مرة",
            isSunnahCount = true,
            source = "صحيح البخاري (٦٤٠٥)، صحيح مسلم (٢٦٩١)",
            note = "ورد: «من قال سبحان الله وبحمده في يوم مائة مرة حُطَّت خطاياه وإن كانت مثل زبد البحر»."
        ),
        DhikrTask(
            id = ID_EVENING_DUAS,
            orderIndex = 4,
            title = "أدعية الشكر والتوبة — المساء",
            arabicText =
                "اللَّهُمَّ مَا أَمْسَى بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، " +
                    "فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ\n\n" +
                    "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ\n\n" +
                    "﴿لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ﴾ [إبراهيم: ٧]\n\n" +
                    "﴿وَتُوبُوا إِلَى اللَّهِ جَمِيعًا أَيُّهَا الْمُؤْمِنُونَ لَعَلَّكُمْ تُفْلِحُونَ﴾ [النور: ٣١]",
            target = 1,
            countLabel = "٥ دقائق",
            isSunnahCount = false,
            source = "سنن أبي داود (٥٠٧٣) و(١٥١٦)، سنن الترمذي (٣٤٣٤)، وآيتان من القرآن الكريم",
            note = "مدة الخمس دقائق تنظيم شخصي، والأدعية المذكورة اقتراحات مأثورة وليست حدًّا ثابتًا؛ " +
                "ويمكنك الدعاء بما تيسر لك من الشكر والتوبة."
        ),
        DhikrTask(
            id = ID_EVENING_SAYYID,
            orderIndex = 5,
            title = "سيد الاستغفار — المساء",
            arabicText = SAYYID_AL_ISTIGHFAR,
            target = 1,
            countLabel = "مرة واحدة",
            isSunnahCount = true,
            source = "صحيح البخاري (٦٣٠٦)",
            note = SAYYID_NOTE
        )
    )
}
