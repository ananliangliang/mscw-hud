package io.github.ananliangliang.mscwhud.data

internal data class HudValue(val text: String, val fraction: Float, val detail: String? = null)

internal data class HudCharacter(
    val name: String? = null,
    val level: String? = null,
    val job: String? = null,
) {
    fun withFallback(previous: HudCharacter): HudCharacter {
        if (name != null && previous.name != null && name != previous.name) return this
        return HudCharacter(name ?: previous.name, level ?: previous.level, job ?: previous.job)
    }
}

internal data class HudLocation(val road: String?, val title: String)

internal data class HudReadings(
    val hp: HudValue? = null,
    val mp: HudValue? = null,
    val exp: HudValue? = null,
    val character: HudCharacter = HudCharacter(),
    val location: HudLocation? = null,
) {
    fun withFallback(previous: HudReadings) =
        HudReadings(
            hp = hp ?: previous.hp,
            mp = mp ?: previous.mp,
            exp = exp ?: previous.exp,
            character = character.withFallback(previous.character),
            location = location ?: previous.location,
        )
}
