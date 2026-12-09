package com.lox.admin.util

import kotlinx.serialization.json.Json

// This file provides the Json instance for Kotlinx Serialization
// Used in build.gradle.kts for compose compiler options

object JsonSerializersModule {
    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        allowStructuredMapKeys = true
        useArrayPolymorphism = true
        classDiscriminator = "type"
    }
}