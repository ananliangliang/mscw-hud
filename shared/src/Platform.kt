package io.github.ananliangliang.mscwhud

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
