package com.example.data.model

data class CountryPackage(
    val id: String,
    val nameArabic: String,
    val nameEnglish: String,
    val flagEmoji: String,
    val channelsCount: Int,
    val description: String,
    val isIncludedInPlan: Boolean = true,
    val topChannels: List<String>
)

object WorldPackagesData {
    val worldPackages = listOf(
        CountryPackage(
            id = "palestine",
            nameArabic = "باقة فلسطين (قنوات الوطن)",
            nameEnglish = "Palestine TV Package",
            flagEmoji = "🇵🇸",
            channelsCount = 42,
            description = "تلفزيون فلسطين، فلسطين مباشر، معاً الإخبارية، الفجر، النجاح، القدس اليوم، عودة.",
            topChannels = listOf("تلفزيون فلسطين HD", "فلسطين مباشر 4K", "معاً الإخبارية", "قناة الفجر HD")
        ),
        CountryPackage(
            id = "israel",
            nameArabic = "باقة القنوات العبرية (Israel TV)",
            nameEnglish = "Israel TV & Sports Package",
            flagEmoji = "🇮🇱",
            channelsCount = 68,
            description = "Kan 11, Channel 12, Channel 13, Channel 14, Sport 5 4K, Sport 1-4, Keshet, Reshet, YES & HOT.",
            topChannels = listOf("Kan 11 HD", "Channel 12 (Keshet)", "Channel 13 (Reshet)", "Sport 5 4K")
        ),
        CountryPackage(
            id = "news_global",
            nameArabic = "باقة الأخبار والبث الحي (News)",
            nameEnglish = "Global News 24/7 Package",
            flagEmoji = "🌍",
            channelsCount = 135,
            description = "الجزيرة 4K، العربية، الحدث، سكاي نيوز عربية، BBC Arabic، فرانس 24، CNN، روسيا اليوم RT.",
            topChannels = listOf("الجزيرة الإخبارية 4K", "العربية 4K", "سكاي نيوز عربية", "BBC Arabic")
        ),
        CountryPackage(
            id = "arabic_general",
            nameArabic = "باقة القنوات العربية الشاملة",
            nameEnglish = "General Arabic TV & MBC",
            flagEmoji = "🇸🇦",
            channelsCount = 480,
            description = "شبكة MBC بالكامل، قنوات روتانا، OSN، دبي، أبوظبي، LBC، MTV، التلفزيون الأردني.",
            topChannels = listOf("MBC 1 HD", "MBC مصر HD", "روتانا سينما HD", "دبي الأولى 4K")
        ),
        CountryPackage(
            id = "sports_bein",
            nameArabic = "باقة بي إن سبورتس والقنوات الرياضية",
            nameEnglish = "beIN SPORTS & Live Leagues",
            flagEmoji = "🏆",
            channelsCount = 180,
            description = "beIN SPORTS 1-10 4K، SSC Sports 1-5 السعودية، الكأس القطرية، أبوظبي الرياضية بريميوم.",
            topChannels = listOf("beIN SPORTS 1 4K", "beIN SPORTS 2 HD", "SSC 1 4K", "Alkass 1 Extra")
        ),
        CountryPackage(
            id = "egypt",
            nameArabic = "باقة جمهورية مصر العربية",
            nameEnglish = "Egypt Channels Package",
            flagEmoji = "🇪🇬",
            channelsCount = 95,
            description = "DMC، CBC، الحياة، المحور، أون تايم سبورتس 1-3، النهار، القناة الأولى المصرية.",
            topChannels = listOf("DMC HD", "ON Time Sports 1", "الحياة الحمراء", "CBC دراما")
        ),
        CountryPackage(
            id = "syria_lebanon",
            nameArabic = "باقة سوريا ولبنان (بلاد الشام)",
            nameEnglish = "Syria & Lebanon Channels",
            flagEmoji = "🇸🇾",
            channelsCount = 74,
            description = "تلفزيون لنا، سورية دراما، سما الفضائية، LBCI Lebanon، MTV اللبنانية، الجديد Al Jadeed.",
            topChannels = listOf("لنا السورية Lana HD", "سورية دراما", "LBCI Lebanon HD", "MTV Lebanon")
        ),
        CountryPackage(
            id = "gulf_countries",
            nameArabic = "باقة دول الخليج العربي",
            nameEnglish = "Gulf Cooperation Countries",
            flagEmoji = "🇦🇪",
            channelsCount = 120,
            description = "السعودية الأولى 4K، دبي، أبوظبي، قطر TV، الكويت الأولى، البحرين، تلفزيون عمان.",
            topChannels = listOf("السعودية 1 4K", "دبي الأولى HD", "قطر TV 4K", "الكويت الأولى")
        ),
        CountryPackage(
            id = "turkey",
            nameArabic = "باقة القنوات التركية (Turkey TV)",
            nameEnglish = "Turkish Channels & Drama",
            flagEmoji = "🇹🇷",
            channelsCount = 110,
            description = "TRT 1 4K، ATV Turkey، Kanal D، Star TV، Show TV، TV8، beIN Sports Turkey.",
            topChannels = listOf("TRT 1 4K", "ATV Turkey HD", "Kanal D HD", "Show TV HD")
        ),
        CountryPackage(
            id = "usa_uk",
            nameArabic = "باقة أمريكا وبريطانيا (USA & UK)",
            nameEnglish = "USA & UK Entertainment & Sports",
            flagEmoji = "🇺🇸",
            channelsCount = 340,
            description = "HBO 4K, Sky Sports UK, NBC, CBS, ABC, FOX, BBC One & Two, Discovery USA.",
            topChannels = listOf("HBO Max 4K", "Sky Sports Main Event 4K", "BBC One HD", "FOX Sports")
        ),
        CountryPackage(
            id = "europe",
            nameArabic = "باقة أوروبا (فرنسا، ألمانيا، إيطاليا، إسبانيا)",
            nameEnglish = "Europe All Countries Package",
            flagEmoji = "🇪🇺",
            channelsCount = 520,
            description = "Canal+ France, Movistar+ Spain, Sky Deutschland, Rai Italy, RTL Germany, TF1 France.",
            topChannels = listOf("Canal+ France 4K", "Movistar LaLiga", "Sky Sport DE", "Rai 1 HD")
        ),
        CountryPackage(
            id = "latin_america",
            nameArabic = "باقة أمريكا اللاتينية (البرازيل والأرجنتين)",
            nameEnglish = "Latin America TV",
            flagEmoji = "🇧🇷",
            channelsCount = 160,
            description = "Globo Brazil, TyC Sports, ESPN Latino, Telefe Argentina, Caracol Colombia.",
            topChannels = listOf("Globo HD", "TyC Sports Argentina", "ESPN Latino", "Telefe HD")
        ),
        CountryPackage(
            id = "asia_world",
            nameArabic = "باقة آسيا (الهند، كوريا، إيران، اليابان)",
            nameEnglish = "Asia & World Channels",
            flagEmoji = "🇮🇳",
            channelsCount = 210,
            description = "Zee TV India, Sony Max, Star Plus, KBS World Korea, NHK World Japan, IRIB Iran.",
            topChannels = listOf("Zee Cinema HD", "KBS World 4K", "Sony Entertainment", "NHK World")
        )
    )
}
