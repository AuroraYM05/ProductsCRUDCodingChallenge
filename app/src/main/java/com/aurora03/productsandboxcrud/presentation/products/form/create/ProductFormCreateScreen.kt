package com.aurora03.productsandboxcrud.presentation.products.form.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aurora03.productsandboxcrud.R
import com.aurora03.productsandboxcrud.presentation.products.form.ProductFormAction
import com.aurora03.productsandboxcrud.presentation.products.form.ProductFormEvent
import com.aurora03.productsandboxcrud.presentation.products.form.ProductFormState
import com.aurora03.productsandboxcrud.presentation.products.form.ProductFormViewModel
import com.aurora03.productsandboxcrud.presentation.products.form.components.ProductDropdownSelector
import com.aurora03.productsandboxcrud.ui.theme.Inter
import com.aurora03.productsandboxcrud.ui.theme.ProductSandboxCRUDTheme
import kotlinx.coroutines.flow.collectLatest


@Composable
fun ProductFormCreateScreen(
    onNavigateBack:() -> Unit, //Cuando el usuario cancela o regresa
    onProductCreated: () -> Unit, //Cuando se crea exitosamente el producto
    viewModel: ProductFormViewModel = hiltViewModel()
){
    val uiState by viewModel.uiFormState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collectLatest { event ->
            when(event){
                ProductFormEvent.ProductCreated -> {
                    onProductCreated()
                }

                ProductFormEvent.ProductUpdated -> Unit
            }
        }
    }
    ProductFormCreateContent (
        state = uiState,
        onAction = {action ->
            when(action){
                is ProductFormAction.NavigateBack -> onNavigateBack()
                else -> viewModel.onAction(action)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductFormCreateContent(
    state: ProductFormState,
    onAction: (ProductFormAction) -> Unit
){

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.txt_topbar_title),
                        fontSize = 20.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    ) },
                navigationIcon = {
                    IconButton(onClick = {
                        onAction(ProductFormAction.NavigateBack)
                    }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.back_img),
                            contentDescription =
                                stringResource(R.string.icon_back_description)
                        )

                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Button(
                    onClick = {
                        onAction(ProductFormAction.CreateProduct)
                    },
                    enabled = !state.isLoading &&
                            state.productName.isNotBlank() &&
                            state.productPrice.isNotBlank() &&
                            state.productStock.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(48.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.create),
                        contentDescription = stringResource(R.string.icon_create_description),
                        modifier = Modifier.size(25.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Crear producto")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .background(MaterialTheme.colorScheme.surface),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {

            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp))
                    .padding(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ){
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.box_open_filler),
                        contentDescription = stringResource(
                            R.string.icon_create_box_description),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(48.dp),
                        )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(44.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.text_product_info),
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = stringResource(R.string.text_info_message),
                            fontFamily = Inter,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
            }

            OutlinedTextField(
                value = state.productName,
                onValueChange = {value  ->
                    onAction(ProductFormAction.OnNameChange(value))},
                label = {
                    Text(stringResource(R.string.product_name_label))
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.box_filler),
                        contentDescription = stringResource(R.string.icon_name_description),
                        modifier = Modifier.size(25.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                placeholder = {
                    Text(stringResource(R.string.product_name_placeholder))
                },
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(1.dp))

            OutlinedTextField(
                value = state.productDescription,
                onValueChange = {value  ->
                    onAction(ProductFormAction.OnDescriptionChange(value))},
                label = {
                    Text(stringResource(R.string.product_description_label))
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.description_filler),
                        contentDescription = stringResource(R.string.icon_description_content),
                        modifier = Modifier.size(25.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                placeholder = {
                    Text(stringResource(R.string.product_description_placeholder))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3,
                minLines = 3
            )

            Spacer(modifier = Modifier.height(1.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {

                Column(
                    modifier = Modifier.weight(1f),

                ) {
                    Row{
                        Icon(
                            painter = painterResource(R.drawable.price_filler),
                            contentDescription = stringResource(R.string.icon_price_content),
                            modifier = Modifier.size(25.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = stringResource(R.string.txt_product_price),
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    OutlinedTextField(
                        value = state.productPrice,
                        onValueChange = {value  ->
                            onAction(ProductFormAction.OnPriceChange(value))},
                        placeholder = {
                            Text(stringResource(R.string.product_price_placeholder))
                        },
                        modifier = Modifier.fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                }
                ProductDropdownSelector(
                    label = stringResource(R.string.product_currency_label),
                    selectedOption = state.productCurrency,
                    options = listOf("MXN", "USD", "EUR"),
                    onOptionSelected = {value  ->
                        onAction(ProductFormAction.OnCurrencyChange(value))},
                    icon = R.drawable.currency_filler,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(1.dp))

            Column{
                Row {
                    Icon(
                        painter = painterResource(R.drawable.stock_filler),
                        contentDescription = stringResource(R.string.icon_description_content),
                        modifier = Modifier.size(25.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = stringResource(R.string.txt_product_stock),
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))

                OutlinedTextField(
                    value = state.productStock,
                    onValueChange = {value  ->
                        onAction(ProductFormAction.OnStockChange(value))},
                    placeholder = {
                        Text(stringResource(R.string.product_stock_placeholder))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 1,
                    minLines = 1
                )
            }

            Spacer(modifier = Modifier.height(1.dp))

            ProductDropdownSelector(
                label = stringResource(R.string.product_status_label),
                selectedOption = state.productStatus,
                options = listOf("ACTIVE", "INACTIVE"),
                onOptionSelected = {value  ->
                    onAction(ProductFormAction.OnStatusChange(value))},
                icon = R.drawable.active_icon,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, name = "Crear producto - Light")
@Composable
fun ProductFormCreateLightPreview() {
    ProductSandboxCRUDTheme(
        darkTheme = false,
        dynamicColor = false,
    ) {
        ProductFormCreateContent(
            state = ProductFormState(),
            onAction = {}
        )
    }
}

@Preview(showBackground = true, name = "Crear producto - Light")
@Composable
fun ProductFormCreateDarkPreview() {
    ProductSandboxCRUDTheme(
        darkTheme = true,
        dynamicColor = false
    ) {
        ProductFormCreateContent(
            state = ProductFormState(),
            onAction = {}
        )
    }
}