package my.project.ui.screen

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import my.project.data.model.Category
import my.project.ui.IconMapper
import my.project.ui.viewmodel.AddTransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    viewModel: AddTransactionViewModel,
    onNavigateBack: () -> Unit
) {
    val needsCategories by viewModel.needsCategories.collectAsState()
    val wantsCategories by viewModel.wantsCategories.collectAsState()
    val isLoadingCategories by viewModel.isLoadingCategories.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val showCategorySheet by viewModel.showCategorySheet.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onToastShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Transaksi Baru") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->

        if (showCategorySheet) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.closeCategorySheet() }
            ) {
                CategorySheetContent(
                    needsCategories = needsCategories,
                    wantsCategories = wantsCategories,
                    onCategorySelected = { viewModel.selectCategory(it) }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = viewModel.amount,
                onValueChange = viewModel::onAmountChange,
                label = { Text("Jumlah (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = viewModel.transactionType == "expense",
                    onClick = { viewModel.transactionType = "expense" },
                    label = { Text("Pengeluaran") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    selected = viewModel.transactionType == "income",
                    onClick = { viewModel.transactionType = "income" },
                    label = { Text("Pemasukan") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (viewModel.transactionType == "expense") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isLoadingCategories) {
                            viewModel.openCategorySheet()
                        }
                ) {
                    OutlinedTextField(
                        value = viewModel.selectedCategory?.name ?: "Pilih Kategori",
                        onValueChange = {},
                        label = { Text("Kategori") },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        leadingIcon = {
                            viewModel.selectedCategory?.icon?.let {
                                Icon(IconMapper.getIcon(it), contentDescription = null)
                            } ?: Icon(IconMapper.getIcon("label"), contentDescription = null)
                        },
                        trailingIcon = {
                            if (isLoadingCategories) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                        }
                    )
                }

                // Munculkan TextField tambahan jika user memilih kategori "Lainnya"
                if (viewModel.selectedCategory?.name == "Lainnya") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = viewModel.manualCategoryName,
                        onValueChange = { viewModel.manualCategoryName = it },
                        label = { Text("Nama Kategori (Lainnya)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = viewModel.note,
                onValueChange = { viewModel.note = it },
                label = { Text("Catatan (Opsional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.saveTransaction(onSuccess = onNavigateBack) },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Text("Simpan Transaksi")
            }
        }
    }
}

@Composable
fun CategorySheetContent(
    needsCategories: List<Category>,
    wantsCategories: List<Category>,
    onCategorySelected: (Category) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp).navigationBarsPadding()) {
        Text(
            text = "Pilih Kategori",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text("Kebutuhan (Needs)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        CategoryGrid(categories = needsCategories, onCategorySelected = onCategorySelected)

        Spacer(modifier = Modifier.height(24.dp))

        Text("Keinginan (Wants)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        CategoryGrid(categories = wantsCategories, onCategorySelected = onCategorySelected)

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun CategoryGrid(categories: List<Category>, onCategorySelected: (Category) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 110.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(categories) { category ->
            CategoryGridItem(category = category, onClick = { onCategorySelected(category) })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryGridItem(category: Category, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .height(56.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = IconMapper.getIcon(category.icon ?: "label"),
                contentDescription = category.name,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = category.name,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Start,
                maxLines = 2,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
