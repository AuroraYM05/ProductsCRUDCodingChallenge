package com.aurora03.productsandboxcrud.domain.usecase

import android.R
import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.domain.model.ProductPage
import com.aurora03.productsandboxcrud.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: AppRepository
){
    operator fun invoke(
        page: Int = 1,
        limit: Int = 10,
        search: String? = null,
        status: String? = null,
        sort: String? = null,
        order: String? = null
    ): Flow<Resource<ProductPage>> = repository.getProducts(
        page = page,
        limit = limit,
        search = search,
        status = status,
        sort = sort,
        order = order
    )
}