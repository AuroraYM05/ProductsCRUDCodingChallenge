package com.aurora03.productsandboxcrud.domain.usecase

import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.domain.model.Product
import com.aurora03.productsandboxcrud.domain.model.ProductUpdateRequest
import com.aurora03.productsandboxcrud.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UpdateProductUseCase @Inject constructor(
    private val repository: AppRepository
){
    operator fun invoke(id: String, request: ProductUpdateRequest): Flow<Resource<Product>> =
        repository.updateProduct(id, request)
}