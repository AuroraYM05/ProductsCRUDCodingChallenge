    package com.aurora03.productsandboxcrud.presentation.products.form.edit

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
    import androidx.compose.material3.Surface
    import androidx.compose.material3.Text
    import androidx.compose.material3.TopAppBar
    import androidx.compose.material3.TopAppBarDefaults
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.getValue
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

    @Composable
    fun ProductFormEditScreen(
        productId: String,
        onNavigateBack: () -> Unit,
        onProductUpdated:() -> Unit,
        viewModel: ProductFormViewModel = hiltViewModel()
    ){
        val uiState by viewModel.uiFormState.collectAsStateWithLifecycle()

        // Solicita al ViewModel cargar el producto seleccionado.
        LaunchedEffect(productId) {
            viewModel.onAction(
                ProductFormAction.LoadProductForEdit(productId)
            )
        }
        LaunchedEffect(viewModel) {
            viewModel.uiEvent.collect { event ->
                when (event) {
                    ProductFormEvent.ProductUpdated -> {
                        onProductUpdated()
                    }
                    else -> Unit
                }
            }
        }

        ProductFormEditContent(
            state = uiState,
            onAction = viewModel::onAction,
            onCancelClick = onNavigateBack
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun ProductFormEditContent(
        state: ProductFormState,
        onAction: (ProductFormAction) -> Unit,
        onCancelClick: () -> Unit
    ){

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.txt_topbar_edit),
                            fontSize = 20.sp,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        ) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background),
                    navigationIcon = {
                        IconButton(onClick = onCancelClick
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.back_img),
                                contentDescription =
                                    stringResource(R.string.icon_edit_back)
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
                            state.productId?.let { productId ->
                                onAction(ProductFormAction.UpdateProduct(productId))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .height(48.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.update),
                            contentDescription = stringResource(R.string.status_product),
                            modifier = Modifier.size(25.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text("Actualizar producto")
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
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
                            contentDescription = stringResource(R.string.icon_box_onEdit),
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
                            text = stringResource(R.string.txt_title_info),
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = stringResource(R.string.txt_info_onEdit),
                            fontFamily = Inter,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                OutlinedTextField(
                    value = state.productName,
                    onValueChange = {
                        onAction(ProductFormAction.OnNameChange(it))
                    },
                    label = {
                        Text(stringResource(R.string.label_product_name))
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.box_filler),
                            contentDescription = stringResource(
                                R.string.icon_description_product_name),
                            modifier = Modifier.size(25.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    placeholder = {
                        Text(stringResource(R.string.txt_name_placeholder))
                    },
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(1.dp))

                OutlinedTextField(
                    value = state.productDescription,
                    onValueChange = {},
                    readOnly = true,
                    label = {
                        Text(stringResource(R.string.txt_description))
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.description_filler),
                            contentDescription = stringResource(
                                R.string.icon_description_product
                            ),
                            modifier = Modifier.size(25.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    placeholder = {
                        Text(stringResource(R.string.txt_description_placeholder))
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
                                contentDescription = stringResource(
                                    R.string.price_contentdescription),
                                modifier = Modifier.size(25.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = stringResource(R.string.txt_price),
                                fontFamily = Inter,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        OutlinedTextField(
                            value = state.productPrice,
                            onValueChange = { },
                            readOnly = true,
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
                        options = listOf(state.productCurrency),
                        onOptionSelected = {},
                        icon = R.drawable.currency_filler,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(1.dp))

                Column{
                    Row {
                        Icon(
                            painter = painterResource(R.drawable.stock_filler),
                            contentDescription = stringResource(R.string.icon_stock_content),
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
                        onValueChange = {
                            onAction(ProductFormAction.OnStockChange(it))
                        },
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
                    options = listOf(state.productStatus),
                    onOptionSelected = { },
                    icon = R.drawable.active_icon,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    @Preview(showBackground = true, name = "Editar producto - Light")
    @Composable
    fun ProductFormEditLightPreview() {
        ProductSandboxCRUDTheme(
            darkTheme = false,
            dynamicColor = false
        ) {
            ProductFormEditContent(
                state = ProductFormState(),
                onAction = {},
                onCancelClick = {},
            )
        }
    }

    @Preview(showBackground = true, name = "Editar producto - Dark")
    @Composable
    fun ProductFormEditDarkPreview() {
        ProductSandboxCRUDTheme(
            darkTheme = true,
            dynamicColor = false
        ) {
            ProductFormEditContent(
                state = ProductFormState(),
                onAction = {},
                onCancelClick = {})
        }
    }