package com.aurora03.productsandboxcrud.presentation.products.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import com.aurora03.productsandboxcrud.R
import com.aurora03.productsandboxcrud.domain.model.Category
import com.aurora03.productsandboxcrud.domain.model.Product
import com.aurora03.productsandboxcrud.ui.theme.Inter
import com.aurora03.productsandboxcrud.ui.theme.ProductSandboxCRUDTheme


@Composable
fun ProductLisItem(
    product: Product,
    onClick: () -> Unit
){
    val originalPrice = product.price
    /**
     * Indica que se aplica un formato.
     * .2: Indica las dos cifras de decimal
     * f: Indica que el valor es numero decimal
     * .format(): funcion que recibe y aplica el formato anterior
     */
    val decimalPrice = "%.2f".format(originalPrice/100.0)

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                RoundedCornerShape(16.dp)
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        MaterialTheme.colorScheme.surfaceContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inventory2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )

                    Text(
                        text = "Sin imagen",
                        fontFamily = Inter,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = product.name,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${decimalPrice}",
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp
                    )
                    Text(
                        text = product.currency,
                        fontFamily = Inter,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = product.description,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    if (product.status == "ACTIVE") {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = 5.dp
                                )
                        ) {
                            Icon(
                                painterResource(R.drawable.active_check),
                                contentDescription = "Calificación",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = product.status,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 11.sp,
                            )
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(
                                    horizontal = 14.dp,
                                    vertical = 5.dp
                                )
                        ) {
                            Icon(painterResource(R.drawable.inactive_xmack),
                                contentDescription = "Calificación",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = product.status,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 12.sp,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(
                                horizontal = 8.dp,
                                vertical = 5.dp
                            )
                    ) {
                        Icon(
                            painterResource(R.drawable.category),
                            contentDescription = "Calificación",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )

                        Text(
                            text = product.category?.name ?: "Sin categoria",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Icon(
                painterResource(R.drawable.chevron_right),
                contentDescription = "Ver detalles",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )

        }
    }
}
@Preview(showBackground = true)
@Composable
fun ProductListItemDarkPreview(){
    ProductSandboxCRUDTheme (darkTheme = true) {
        ProductLisItem(
            product = Product(
                id = "d0000000-0000-4000-8000-000000000108",
                spaceId = "d0000000-0000-4000-8000-000000000000",
                ownerId = null,
                name = "Soporte ajustable para laptop",
                description = "Soporte de aluminio plegable con 6 niveles de altura.",
                price = 34900,
                currency = "MXN",
                stock = 20,
                status = "ACTIVE",
                categoryId = "d0000000-0000-4000-8000-00000000000c",
                images = emptyList(),
                version = 1,
                createdAt = "2026-11-24T17:53:05.720Z",
                updatedAt = "2026-11-29T23:14:00.436Z",
                category = Category(
                    "d0000000-0000-4000-8000-00000000000c",
                    "Accesorios", "Accesorios"
                )
            ), onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProductListItemLightPreviewInactive(){
    ProductSandboxCRUDTheme (darkTheme = true) {
        ProductLisItem(
            product = Product(
                id = "d0000000-0000-4000-8000-000000000108",
                spaceId = "d0000000-0000-4000-8000-000000000000",
                ownerId = null,
                name = "Soporte ajustable para laptop",
                description = "Soporte de aluminio plegable con 6 niveles de altura.",
                price = 34900,
                currency = "MXN",
                stock = 20,
                status = "INACTIVE",
                categoryId = "d0000000-0000-4000-8000-00000000000c",
                images = emptyList(),
                version = 1,
                createdAt = "2026-11-24T17:53:05.720Z",
                updatedAt = "2026-11-29T23:14:00.436Z",
                category = Category("d0000000-0000-4000-8000-00000000000c",
                    "Accesorios", "Accesorios")
            ), onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProductListItemLightPreview(){
    ProductSandboxCRUDTheme (darkTheme = false) {
        ProductLisItem(
            product = Product(
                id = "d0000000-0000-4000-8000-000000000108",
                spaceId = "d0000000-0000-4000-8000-000000000000",
                ownerId = null,
                name = "Soporte ajustable para laptop",
                description = "Soporte de aluminio plegable con 6 niveles de altura.",
                price = 34900,
                currency = "MXN",
                stock = 20,
                status = "INACTIVE",
                categoryId = "d0000000-0000-4000-8000-00000000000c",
                images = emptyList(),
                version = 1,
                createdAt = "2026-11-24T17:53:05.720Z",
                updatedAt = "2026-11-29T23:14:00.436Z",
                category = Category("d0000000-0000-4000-8000-00000000000c",
                    "Accesorios", "Accesorios")
            ), onClick = {}
        )
    }
}
@Preview(showBackground = true)
@Composable
fun ProductListItemDarkPreviewActive(){
    ProductSandboxCRUDTheme (darkTheme = false) {
        ProductLisItem(
            product = Product(
                id = "d0000000-0000-4000-8000-000000000108",
                spaceId = "d0000000-0000-4000-8000-000000000000",
                ownerId = null,
                name = "Soporte ajustable para laptop",
                description = "Soporte de aluminio plegable con 6 niveles de altura.",
                price = 34900,
                currency = "MXN",
                stock = 20,
                status = "ACTIVE",
                categoryId = "d0000000-0000-4000-8000-00000000000c",
                images = emptyList(),
                version = 1,
                createdAt = "2026-11-24T17:53:05.720Z",
                updatedAt = "2026-11-29T23:14:00.436Z",
                category = Category(
                    "d0000000-0000-4000-8000-00000000000c",
                    "Accesorios", "Accesorios"
                )
            ), onClick = {}
        )
    }
}

