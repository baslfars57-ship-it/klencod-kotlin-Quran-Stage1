import java.net.URL
import java.net.HttpURLConnection

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.max.quran"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.max.quran"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

val ayahCounts = listOf(7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,89,59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,12,30,52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,30,20,15,21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,5,6)
val generateQuranData = tasks.register("generateQuranData") {
    outputs.dir(layout.buildDirectory.dir("generated/quranAssets"))
    doLast {
        val targetDir = layout.buildDirectory.dir("generated/quranAssets").get().asFile
        targetDir.mkdirs()
        val target = File(targetDir, "quran.json")
        val manual = rootProject.file("quran-data/quran.json")
        val cache = rootProject.file(".quran-cache/quran.json")
        val input = if (manual.exists() && manual.length() > 500_000) manual else if (cache.exists() && cache.length() > 500_000) cache else null
        var text = input?.readText()
        if (text == null) {
            val url = "https://api.alquran.cloud/v1/quran/quran-uthmani"
            try {
                val conn = java.net.URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 30000; conn.readTimeout = 120000; conn.setRequestProperty("User-Agent", "QuranAndroidBuild/1.0")
                if (conn.responseCode != 200) throw GradleException("HTTP ${conn.responseCode}")
                text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                rootProject.file(".quran-cache").mkdirs(); cache.writeText(text!!)
                conn.disconnect()
            } catch (e: Exception) { throw GradleException("تعذر تحميل نص القرآن. ضع مصدر JSON في quran-data/quran.json ثم أعد البناء. ${e.message}") }
        }
        val root = groovy.json.JsonSlurper().parseText(text!!) as Map<*, *>
        val data = root["data"] as? Map<*, *> ?: throw GradleException("شكل المصدر غير معروف (data)")
        val surahs = data["surahs"] as? List<*> ?: throw GradleException("surahs مفقودة")
        if (surahs.size != 114) throw GradleException("عدد السور غير صحيح")
        val versesOut = mutableListOf<Map<String, Any>>()
        var total = 0
        surahs.forEachIndexed { si, item ->
            val s = item as Map<*, *>
            val number = (s["number"] as Number).toInt()
            val ayahs = s["ayahs"] as List<*>
            if (number != si + 1 || ayahs.size != ayahCounts[si]) throw GradleException("بيانات السورة ${si+1} غير مطابقة")
            ayahs.forEachIndexed { ai, a ->
                val v = a as Map<*, *>
                val textAyah = (v["text"] as? String)?.trim() ?: throw GradleException("نص مفقود")
                if ((v["numberInSurah"] as Number).toInt() != ai + 1 || textAyah.isBlank() || textAyah.contains('<') || textAyah.contains('>')) throw GradleException("فحص الآية ${number}:${ai+1} فشل")
                versesOut.add(mapOf("s" to number, "a" to ai + 1, "t" to textAyah)); total++
            }
        }
        if (total != 6236) throw GradleException("إجمالي الآيات غير صحيح: $total")
        val first = (versesOut.first()["t"] as String).replace("\\s+".toRegex(), "")
        if (!first.contains("بسم الله الرحمن الرحيم".replace(" ", ""))) throw GradleException("فحص بداية الفاتحة فشل")
        target.writeText(groovy.json.JsonOutput.toJson(versesOut), Charsets.UTF_8)
        println("Validated Quran: 114 surahs / 6236 verses")
    }
}
android.sourceSets.getByName("main").assets.srcDir(layout.buildDirectory.dir("generated/quranAssets"))
tasks.named("preBuild") { dependsOn(generateQuranData) }

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.compose.ui:ui:1.7.2")
    implementation("androidx.compose.ui:ui-tooling-preview:1.7.2")
    implementation("androidx.compose.material3:material3:1.3.0")
    implementation("androidx.compose.material:material-icons-extended:1.7.2")
    implementation("androidx.navigation:navigation-compose:2.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
}