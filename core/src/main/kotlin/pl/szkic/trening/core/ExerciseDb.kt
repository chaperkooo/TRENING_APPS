package pl.szkic.trening.core

/** Storage key and JSON export of the exercise database (the design's `szkic.cwiczenia.v1`). */
const val EXERCISE_DB_KEY = "szkic.cwiczenia.v1"

private fun String.json(): String = buildString {
    append('"')
    for (c in this@json) when (c) {
        '"' -> append("\\\"")
        '\\' -> append("\\\\")
        '\n' -> append("\\n")
        '\r' -> append("\\r")
        '\t' -> append("\\t")
        else -> if (c < ' ') append("\\u%04x".format(c.code)) else append(c)
    }
    append('"')
}

private fun List<String>.jsonArray() = joinToString(",", "[", "]") { it.json() }

fun exportExerciseDb(savedAtIso: String): String {
    val items = EXERCISES.values.joinToString(",", "[", "]") { ex ->
        val muscles = ex.activations.joinToString(",", "[", "]") { a ->
            val m = MUSCLES.getValue(a.muscle)
            """{"id":${a.muscle.json()},"nazwa":${m.name.json()},"lacina":${m.latin.json()},"zaangazowanie":${a.percent}}"""
        }
        val media = """{"img":${"res/drawable/ex_${ex.id}.png".json()},"vid":${"res/raw/anim_${ex.id}.mp4".json()},"xray":${"res/drawable/xray_${ex.id}.png".json()}}"""
        """{"id":${ex.id.json()},"name":${ex.name.json()},"sprzet":${ex.eqLabel.json()},"wymaga":${ex.requires.joinToString(",", "[", "]") { it.jsonArray() }},""" +
            """"tempo":${ex.tempo.json()},"technika":${ex.cues.jsonArray()},"miesnie":$muscles,"media":$media}"""
    }
    return """{"zapisano":${savedAtIso.json()},"cwiczenia":$items}"""
}
