package com.aurora03.productsandboxcrud.data.mapper

import com.aurora03.productsandboxcrud.data.model.ProductSandboxDTO
import com.aurora03.productsandboxcrud.data.model.SandboxResponseDTO
import com.aurora03.productsandboxcrud.domain.model.Sandbox
import javax.inject.Inject

class SandboxMapper @Inject constructor(){

    fun mapToDomainSandbox(dto: ProductSandboxDTO): Sandbox{
        return Sandbox(
            spaceId = dto.spaceId,
            slug = dto.slug,
            type = dto.type,
            expiresAt = dto.expiresAt,
            usage = dto.usage
        )
    }
}