package com.aurora03.productsandboxcrud.domain.model


data class Sandbox(
    val spaceId: String,
    val slug: String,
    val type: String,
    val expiresAt: String,
    val usage: String
)