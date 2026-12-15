package com.aurora03.productsandboxcrud.data.mapper

import com.aurora03.productsandboxcrud.data.model.CategoryDTO
import com.aurora03.productsandboxcrud.data.model.PaginationDto
import com.aurora03.productsandboxcrud.data.model.ProductDTO
import com.aurora03.productsandboxcrud.data.model.ProductRequestDTO
import com.aurora03.productsandboxcrud.data.model.ProductResponseDTO
import com.aurora03.productsandboxcrud.data.model.ProductUpdateRequestDTO
import com.aurora03.productsandboxcrud.domain.model.Category
import com.aurora03.productsandboxcrud.domain.model.Pagination
import com.aurora03.productsandboxcrud.domain.model.Product
import com.aurora03.productsandboxcrud.domain.model.ProductPage
import com.aurora03.productsandboxcrud.domain.model.ProductRequest
import com.aurora03.productsandboxcrud.domain.model.ProductUpdateRequest
import javax.inject.Inject

class ProductMapper @Inject constructor() {
    fun mapToDomain(dto: ProductDTO): Product{
        return Product(
            id = dto.id,
            spaceId = dto.spaceId,
            ownerId = dto.ownerId,
            name = dto.name,
            description = dto.description,
            price = dto.price,
            currency = dto.currency,
            stock = dto.stock,
            status = dto.status,
            categoryId = dto.categoryId,
            images = dto.images,
            version = dto.version,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt,
            category = mapToDomainCategory(dto.category)
        )
    }

    private fun mapToDomainCategory(dto: CategoryDTO?): Category? {
        return dto?.let {
            Category(
                id = it.id,
                name = it.name,
                slug = it.slug
            )
        }
    }

    fun mapToDomainPagination(dto: PaginationDto): Pagination {
        return Pagination(
            page = dto.page,
            limit = dto.limit,
            total = dto.total,
            totalPages = dto.totalPages
        )
    }

    fun mapToPage(dto: ProductResponseDTO): ProductPage {
        return ProductPage(
            products = dto.data.map { productDto ->
                mapToDomain(productDto)
            },
            pagination = mapToDomainPagination(dto.meta))
    }

    fun mapToDataProductRequest(data: ProductRequest): ProductRequestDTO{
       return ProductRequestDTO(
           name = data.name,
           description = data.description,
           price = data.price,
           currency = data.currency,
           stock = data.stock,
           status = data.status
       )
    }

    fun mapToDataProductUpdateRequest(data: ProductUpdateRequest): ProductUpdateRequestDTO{
        return ProductUpdateRequestDTO(
            name = data.name,
            stock = data.stock,
            version = data.version
        )
    }
}