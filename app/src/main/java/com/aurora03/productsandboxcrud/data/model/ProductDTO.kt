package com.aurora03.productsandboxcrud.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ProductResponseDTO(
    @Json(name = "data") val data: List<ProductDTO>,
    @Json(name = "meta") val meta: PaginationDto
)

@JsonClass(generateAdapter = true)
data class ProductDTO(
    @Json(name = "id") val id: String,
    @Json(name = "spaceId") val spaceId: String,
    @Json(name = "ownerId") val ownerId: String?,
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String,
    @Json(name = "price") val price: Int,
    @Json(name = "currency") val currency: String,
    @Json(name = "stock") val stock: Int,
    @Json(name = "status") val status: String,
    @Json(name = "categoryId") val categoryId: String?,
    @Json(name = "images") val images : List<String>,
    @Json(name = "version") val version : Int,
    @Json(name = "createdAt") val createdAt: String,
    @Json(name = "updatedAt") val updatedAt: String,
    @Json(name = "category") val category: CategoryDTO?
)

@JsonClass(generateAdapter = true)
data class ProductDetailResponseDto(
    @Json(name = "data") val data: ProductDTO
)

@JsonClass(generateAdapter = true)
data class CategoryDTO(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "slug") val slug: String
)

@JsonClass(generateAdapter = true)
data class PaginationDto(
    @Json(name = "page") val page: Int,
    @Json(name = "limit") val limit: Int,
    @Json(name = "total") val total: Int,
    @Json(name = "totalPages") val totalPages: Int
)

//Modelo para enviar informacion de creacion de un producto
@JsonClass(generateAdapter = true)
data class ProductRequestDTO(
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String,
    @Json(name = "price") val price: Int,
    @Json(name = "currency") val currency: String,
    @Json(name = "stock") val stock: Int,
    @Json(name = "status") val status: String
)

//Modelo para enviar información de actualizacion de un producto
@JsonClass(generateAdapter = true)
data class ProductUpdateRequestDTO(
    @Json(name = "name") val name: String,
    @Json(name = "stock") val stock: Int,
    @Json(name = "version") val version: Int
)