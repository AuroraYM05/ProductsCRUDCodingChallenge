package com.aurora03.productsandboxcrud.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SandboxResponseDTO(
    @Json(name = "data") val data: ProductSandboxDTO
)

@JsonClass(generateAdapter = true)
data class ProductSandboxDTO(
    @Json(name = "spaceId") val spaceId: String,
    @Json(name = "slug") val slug: String,
    @Json(name = "type") val type: String,
    @Json(name = "expiresAt") val expiresAt: String,
    @Json(name = "usage") val usage: String
)

