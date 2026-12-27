package com.aurora03.productsandboxcrud.domain.repository

import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.domain.model.Product
import com.aurora03.productsandboxcrud.domain.model.ProductPage
import com.aurora03.productsandboxcrud.domain.model.ProductRequest
import com.aurora03.productsandboxcrud.domain.model.ProductUpdateRequest
import com.aurora03.productsandboxcrud.domain.model.Sandbox
import kotlinx.coroutines.flow.Flow

interface AppRepository {

    fun createSandbox(): Flow<Resource<Sandbox>>

    fun getSavedSandbox(): Flow<Sandbox?>

    //Creación del producto
    fun createProduct(
        request: ProductRequest
    ): Flow<Resource<Product>>

    fun updateProduct(
        id: String,
        request: ProductUpdateRequest
    ): Flow<Resource<Product>>

    fun deleteProduct(
        id: String
    ): Flow<Resource<Unit>>

    //Obtiene todos los productos
    fun getProducts(
        page: Int = 1,
        limit: Int = 10,
       // search: String? = null,
       // status: String? = null,
        //categoryId: String? = null,
       // sort: String? = null,
       // order: String? = null
    ): Flow<Resource<ProductPage>>

    //Obtiene un producto por el ID
    fun getProductById(id: String): Flow<Resource<Product>>

}