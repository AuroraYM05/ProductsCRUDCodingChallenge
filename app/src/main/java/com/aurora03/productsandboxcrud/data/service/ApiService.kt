package com.aurora03.productsandboxcrud.data.service

import com.aurora03.productsandboxcrud.data.model.ProductDetailResponseDto
import com.aurora03.productsandboxcrud.data.model.ProductRequestDTO
import com.aurora03.productsandboxcrud.data.model.ProductResponseDTO
import com.aurora03.productsandboxcrud.data.model.ProductUpdateRequestDTO
import com.aurora03.productsandboxcrud.data.model.SandboxResponseDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    /**  Crea un sandbox **/
    @POST("public/sandboxes")
    suspend fun postSandbox(): Response<SandboxResponseDTO>

    /** Crea un producto**/
    @POST("public/products")
    suspend fun createProduct(
        @Header("x-space-id") spaceId: String,
        @Body request: ProductRequestDTO
    ): Response<ProductDetailResponseDto>

    /** Obtiene tiene todos los productos **/
    @GET("public/products")
    suspend fun getProducts(
        @Header("x-space-id") spaceId: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("sort") sort: String?,
        @Query("order") order: String?,
        @Query("search") search: String?,
        @Query("status") status: String?
    ): Response<ProductResponseDTO>

    /** Obtiene un producto por su ID **/
    @GET("public/products/{id}")
    suspend fun getProductById(
        @Header("x-space-id") spaceId: String,
        @Path("id") id: String
    ): Response<ProductDetailResponseDto>

    /** Actualiza un producto **/
    @PATCH("public/products/{id}")
    suspend fun updateProduct(
        @Header("x-space-id") spaceId: String,
        @Path("id") id: String,
        @Body request: ProductUpdateRequestDTO
    ): Response<ProductDetailResponseDto>

    /** Elimina un producto **/
    @DELETE("public/products/{id}")
    suspend fun deleteProduct(
        @Header("x-space-id") spaceId: String,
        @Path("id") id: String
    ): Response<Unit>
}