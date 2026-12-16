package com.vakitkontrol.app.i18n

/** Uygulama içi dil tablosu (Uygurca / Türkçe). Sistem dilinden bağımsızdır. */
class Str(val lang: String) {
    private val m: Map<String, String> = if (lang == "tr") TR else UG
    operator fun get(key: String): String = m[key] ?: key

    val rtl: Boolean get() = lang != "tr"
    val months: List<String> get() = if (lang == "tr") TR_MONTHS else UG_MONTHS
    /** Pazartesi'den başlar */
    val wd: List<String> get() = if (lang == "tr") TR_WD else UG_WD
    val tabs: List<String> get() = if (lang == "tr") TR_TABS else UG_TABS
    val defaultTypes: List<String> get() = if (lang == "tr") TR_TYPES else UG_TYPES

    companion object {
        private val UG_MONTHS = listOf("يانۋار", "فېۋرال", "مارت", "ئاپرېل", "ماي", "ئىيۇن", "ئىيۇل", "ئاۋغۇست", "سېنتەبىر", "ئۆكتەبىر", "نويابىر", "دېكابىر")
        private val TR_MONTHS = listOf("Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran", "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık")
        private val UG_WD = listOf("دۈ", "سە", "چا", "پە", "جۈ", "شە", "يە")
        private val TR_WD = listOf("Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pz")
        private val UG_TABS = listOf("بۈگۈن", "جەدۋەل", "ئۆرۈك", "پىلان", "ستاتىستىكا")
        private val TR_TABS = listOf("Bugün", "Program", "Odak", "Plan", "İstatistik")
        private val UG_TYPES = listOf("ئىش", "ئوقۇش", "ئۇخلاش", "چېنىقىش", "دەم ئېلىش")
        private val TR_TYPES = listOf("İş", "Okuma", "Uyku", "Spor", "Dinlenme")

        private val UG: Map<String, String> = mapOf(
            "app" to "ۋاقىت كونترول", "h" to "سائەت", "m" to "مىن", "streak" to "ئۈزلۈكسىز كۈن",
            "start" to "باشلا", "pause" to "توختا", "resume" to "داۋاملاشتۇر", "stop" to "ئاخىرلاشتۇر",
            "add" to "قوش", "save" to "ساقلا", "del" to "ئۆچۈر", "cancel" to "بېكار قىل", "close" to "تامام",
            "name" to "ئاتى", "color" to "رەڭ", "note" to "ئىزاھات", "type" to "تۈر", "date" to "چېسلا", "time" to "ۋاقىت",
            "from" to "باشلىنىش", "to" to "ئاخىرلىشىش", "title" to "تېمىسى",
            "newType" to "يېڭى تۈر", "editType" to "تۈرنى تەھرىرلە", "delTypeWarn" to "بۇ تۈرنىڭ بارلىق خاتىرىسىمۇ ئۆچىدۇ.",
            "running" to "ھازىر ئىشلىنىۋاتىدۇ", "paused" to "توختاپ تۇرىدۇ", "noteHint" to "بۇ پائالىيەت ھەققىدە...",
            "today" to "بۈگۈن", "total" to "جەمئىي", "logs" to "بۈگۈنكى خاتىرە",
            "noLogs" to "بۈگۈن تېخى خاتىرە يوق. بىر تۈرنى بېسىپ باشلاڭ.", "manual" to "قولدا خاتىرە قوش",
            "editLog" to "خاتىرىنى تەھرىرلە", "chooseType" to "پائالىيەت تۈرىنى تاللاڭ",
            "badTime" to "ۋاقىت توغرا ئەمەس", "example" to "بۇ مىسال ۋاقىت بۆلەكلىرى. ئۆزىڭىزنىڭكىنى قوشۇپ بۇلارنى ئۆچۈرۈڭ.",
            "exTag" to "مىسال",
            "focus" to "مەركەزلىشىش", "short" to "قىسقا دەم", "long" to "ئۇزۇن دەم", "focusMin" to "مەركەزلىشىش",
            "shortMin" to "قىسقا دەم", "longMin" to "ئۇزۇن دەم", "reset" to "قايتا قۇر", "skip" to "ئاتلا",
            "sessions" to "بۈگۈنكى ئۆرۈك", "logTo" to "مەركەزلىشىشنى مۇنۇ تۈرگە خاتىرىلە",
            "pomoDone" to "مەركەزلىشىش تامام! دەم ئېلىڭ.", "breakDone" to "دەم ئېلىش تامام. باشلايلى!",
            "plan" to "پىلان", "newPlan" to "يېڭى پىلان", "remind" to "ۋاقتىدا ئەسكەرت", "noPlans" to "بۇ كۈنگە پىلان يوق",
            "overdue" to "ۋاقتى ئۆتكەن", "remindTitle" to "ئەسكەرتىش",
            "goals" to "نىشانلار", "newGoal" to "يېڭى نىشان", "daily" to "كۈندىلىك", "weekly" to "ھەپتىلىك",
            "goalMin" to "نىشان (مىنۇت)", "allTypes" to "بارلىق تۈر", "noGoals" to "تېخى نىشان يوق",
            "countdown" to "تەتۈر ساناق", "newCd" to "يېڭى تەتۈر ساناق", "daysLeft" to "كۈن قالدى", "daysAgo" to "كۈن بولدى",
            "isToday" to "بۈگۈن", "noCd" to "تېخى تەتۈر ساناق يوق",
            "reports" to "ھېسابات", "d7" to "7 كۈن", "d30" to "30 كۈن", "avg" to "كۈنىگە ئوتتۇرچە", "active" to "ئاكتىپ كۈن",
            "byType" to "تۈر بويىچە", "csv" to "CSV چىقار", "noData" to "بۇ مەزگىلدە سانلىق مەلۇمات يوق", "saved" to "ساقلاندى",
            "sched" to "كۈندىلىك جەدۋەل", "newSlot" to "يېڭى ۋاقىت بۆلىكى", "slotTitle" to "نېمە ئىش قىلىدۇ",
            "alarmOn" to "ۋاقتى كەلگەندە ئاگاھلاندۇر", "daysL" to "قايسى كۈنلەردە", "everyDay" to "ھەر كۈنى",
            "nowL" to "ھازىر", "nextL" to "كېيىنكى", "noSlots" to "تېخى ۋاقىت بۆلىكى يوق. مەسىلەن: 08:00–10:00 كىتاب ئوقۇش.",
            "nothingNow" to "بۈگۈن ئۈچۈن بەلگىلەنگەن ئىش يوق", "snooze" to "5 مىنۇت كېچىكتۈر", "dismiss" to "ياپ",
            "startNow" to "ھازىر باشلا", "alarmTitle" to "ۋاقتى كەلدى!",
            "settings" to "تەڭشەك", "language" to "تىل", "theme" to "تېما", "themeSystem" to "سىستېما", "themeLight" to "يورۇق",
            "themeDark" to "قاراڭغۇ", "amoled" to "ساپ قارا (AMOLED)", "accent" to "ئاساسىي رەڭ", "hue" to "رەڭ تۈسى",
            "font" to "خەت نۇسخىسى", "fontSize" to "خەت چوڭلۇقى", "fontSys" to "سىستېما خېتى", "fontSample" to "ۋاقىت كونترول · 08:00–10:00",
            "sat" to "تويۇنۇش", "backup" to "زاپاسلاش", "exportBackup" to "زاپاس ساقلا", "importBackup" to "زاپاستىن ئەسلىگە كەلتۈر",
            "backupOk" to "تامام", "backupFail" to "ئىشقا ئاشمىدى",
            "privacy" to "بارلىق سانلىق مەلۇمات پەقەت ئۆز ئۈسكۈنىڭىزدە ساقلىنىدۇ. ئىنتېرنېت كېرەك ئەمەس.",
            "permNotif" to "ئاگاھلاندۇرۇش چىقىرىش ئۈچۈن ئۇقتۇرۇش رۇخسىتى كېرەك", "permExact" to "ۋاقتىدا ئاگاھلاندۇرۇش ئۈچۈن «ئاگاھلاندۇرغۇچ ۋە ئەسكەرتىش» رۇخسىتى كېرەك",
            "allow" to "رۇخسەت بەر", "chAlarm" to "ئاگاھلاندۇرۇش", "chRemind" to "ئەسكەرتىش",
            "matrix" to "ئەيزېنخاۋېر مەتىرىكسى", "calendar" to "تەقۋىم", "newTask" to "يېڭى ۋەزىپە",
            "taskTitle" to "ۋەزىپە نامى", "important" to "مۇھىم", "hasDue" to "ئاخىرقى مۇددىتى بار", "due" to "ئاخىرقى مۇددەت",
            "q1" to "دەرھال قىل", "q1h" to "مۇھىم + جىددى",
            "q2" to "پىلانلاپ قىل", "q2h" to "مۇھىم، جىددى ئەمەس",
            "q3" to "تېز بىر تەرەپ قىل ياكى تاپشۇر", "q3h" to "جىددى، مۇھىم ئەمەس",
            "q4" to "كېيىنگە قالدۇر ياكى ئۆچۈر", "q4h" to "مۇھىم ئەمەس، جىددى ئەمەس",
            "autoSort" to "ۋەزىپىلەر مۇھىملىقى ۋە ئاخىرقى مۇددىتىگە قاراپ ئاپتوماتىك تۈرلىنىدۇ. مۇددىتى يېقىنلاشسا «پىلانلاپ قىل»دىن «دەرھال قىل»غا ئۆزى ئۆتىدۇ.",
            "urgentWithin" to "جىددى دەپ ھېسابلاش (كۈن ئىچىدە)", "noTasks" to "بۇ تۈردە ۋەزىپە يوق",
            "doneTasks" to "تاماملانغان", "dueTomorrow" to "ئەتە", "noDue" to "مۇددەت يوق",
            "autoQ" to "ئاپتوماتىك تۈر", "taskDue" to "ۋەزىپە مۇددىتى", "taskRemind" to "مۇددەتتە ئەسكەرت",
            "preview" to "ئالدىن كۆرۈش",
        )

        private val TR: Map<String, String> = mapOf(
            "app" to "Vakit kontrol", "h" to "sa", "m" to "dk", "streak" to "gün üst üste",
            "start" to "Başlat", "pause" to "Duraklat", "resume" to "Devam et", "stop" to "Bitir",
            "add" to "Ekle", "save" to "Kaydet", "del" to "Sil", "cancel" to "Vazgeç", "close" to "Tamam",
            "name" to "Ad", "color" to "Renk", "note" to "Not", "type" to "Tür", "date" to "Tarih", "time" to "Saat",
            "from" to "Başlangıç", "to" to "Bitiş", "title" to "Başlık",
            "newType" to "Yeni tür", "editType" to "Türü düzenle", "delTypeWarn" to "Bu türün tüm kayıtları da silinir.",
            "running" to "Şu an çalışıyor", "paused" to "Duraklatıldı", "noteHint" to "Bu etkinlik hakkında...",
            "today" to "Bugün", "total" to "Toplam", "logs" to "Bugünün kayıtları",
            "noLogs" to "Bugün henüz kayıt yok. Başlamak için bir türe dokun.", "manual" to "Elle kayıt ekle",
            "editLog" to "Kaydı düzenle", "chooseType" to "Bir etkinlik türü seç",
            "badTime" to "Saat geçerli değil", "example" to "Bunlar örnek zaman dilimleri. Kendininkileri ekleyip bunları sil.",
            "exTag" to "örnek",
            "focus" to "Odak", "short" to "Kısa mola", "long" to "Uzun mola", "focusMin" to "Odak",
            "shortMin" to "Kısa mola", "longMin" to "Uzun mola", "reset" to "Sıfırla", "skip" to "Atla",
            "sessions" to "Bugünkü odak", "logTo" to "Odak süresini şu türe kaydet",
            "pomoDone" to "Odak bitti! Mola ver.", "breakDone" to "Mola bitti. Başlayalım!",
            "plan" to "Plan", "newPlan" to "Yeni plan", "remind" to "Zamanı gelince hatırlat", "noPlans" to "Bu gün için plan yok",
            "overdue" to "Geciken", "remindTitle" to "Hatırlatma",
            "goals" to "Hedefler", "newGoal" to "Yeni hedef", "daily" to "Günlük", "weekly" to "Haftalık",
            "goalMin" to "Hedef (dk)", "allTypes" to "Tüm türler", "noGoals" to "Henüz hedef yok",
            "countdown" to "Geri sayım", "newCd" to "Yeni geri sayım", "daysLeft" to "gün kaldı", "daysAgo" to "gün geçti",
            "isToday" to "Bugün", "noCd" to "Henüz geri sayım yok",
            "reports" to "Rapor", "d7" to "7 gün", "d30" to "30 gün", "avg" to "Günlük ortalama", "active" to "Aktif gün",
            "byType" to "Türe göre", "csv" to "CSV dışa aktar", "noData" to "Bu dönemde veri yok", "saved" to "Kaydedildi",
            "sched" to "Günlük program", "newSlot" to "Yeni zaman dilimi", "slotTitle" to "Ne yapılacak",
            "alarmOn" to "Saati gelince alarm çal", "daysL" to "Hangi günler", "everyDay" to "Her gün",
            "nowL" to "Şu an", "nextL" to "Sıradaki", "noSlots" to "Henüz zaman dilimi yok. Örnek: 08:00–10:00 kitap okuma.",
            "nothingNow" to "Bugün için planlı iş yok", "snooze" to "5 dk ertele", "dismiss" to "Kapat",
            "startNow" to "Şimdi başla", "alarmTitle" to "Zamanı geldi!",
            "settings" to "Ayarlar", "language" to "Dil", "theme" to "Tema", "themeSystem" to "Sistem", "themeLight" to "Açık",
            "themeDark" to "Koyu", "amoled" to "Saf siyah (AMOLED)", "accent" to "Vurgu rengi", "hue" to "Renk tonu",
            "font" to "Yazı tipi", "fontSize" to "Yazı boyutu", "fontSys" to "Sistem yazı tipi", "fontSample" to "Vakit Kontrol · 08:00–10:00",
            "sat" to "Doygunluk", "backup" to "Yedekleme", "exportBackup" to "Yedek kaydet", "importBackup" to "Yedekten geri yükle",
            "backupOk" to "Tamam", "backupFail" to "Başarısız oldu",
            "privacy" to "Tüm veriler yalnızca bu cihazda saklanır. İnternet gerekmez.",
            "permNotif" to "Alarm gösterebilmek için bildirim izni gerekli", "permExact" to "Tam zamanında alarm için \"Alarmlar ve hatırlatıcılar\" izni gerekli",
            "allow" to "İzin ver", "chAlarm" to "Alarmlar", "chRemind" to "Hatırlatmalar",
            "matrix" to "Eisenhower Matrisi", "calendar" to "Takvim", "newTask" to "Yeni görev",
            "taskTitle" to "Görev adı", "important" to "Önemli", "hasDue" to "Son tarihi var", "due" to "Son tarih",
            "q1" to "Hemen yap", "q1h" to "Önemli + acil",
            "q2" to "Planla", "q2h" to "Önemli, acil değil",
            "q3" to "Hızla bitir ya da devret", "q3h" to "Acil, önemli değil",
            "q4" to "Sonraya bırak ya da sil", "q4h" to "Ne önemli ne acil",
            "autoSort" to "Görevler önem işaretine ve son tarihe göre kendiliğinden kutulara ayrılır. Son tarih yaklaştıkça görev \"Planla\" kutusundan \"Hemen yap\" kutusuna kendisi geçer.",
            "urgentWithin" to "Acil sayılma eşiği (gün)", "noTasks" to "Bu kutuda görev yok",
            "doneTasks" to "Tamamlananlar", "dueTomorrow" to "Yarın", "noDue" to "Son tarih yok",
            "autoQ" to "Otomatik kutu", "taskDue" to "Görev son tarihi", "taskRemind" to "Son tarihte hatırlat",
            "preview" to "Önizleme",
        )
    }
}
