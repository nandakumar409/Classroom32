package com.classroom32.app.integration.ai

/**
 * The offline build has no AI providers and no network code at all.
 * The onlineOptIn source set provides the real list.
 */
fun aiProviders(): List<AiProvider> = emptyList()
