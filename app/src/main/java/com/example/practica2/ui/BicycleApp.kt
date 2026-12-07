package com.example.practica2.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.practica2.BicycleDraft
import com.example.practica2.data.Bicycle
import com.example.practica2.data.BicycleStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val palette = lightColorScheme(
    primary = Color(0xFF8B282F), onPrimary = Color.White,
    primaryContainer = Color(0xFFF9DBD9), onPrimaryContainer = Color(0xFF461217),
    background = Color(0xFFFFF9F6), surface = Color(0xFFFFF9F6),
    surfaceVariant = Color(0xFFF4E8E3), onSurfaceVariant = Color(0xFF51413D)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BicycleApp(store: BicycleStore) {
    val scope = rememberCoroutineScope()
    val snackbars = remember { SnackbarHostState() }
    var bicycles by remember { mutableStateOf<List<Bicycle>>(emptyList()) }
    var busy by remember { mutableStateOf(true) }
    var loaded by remember { mutableStateOf(false) }
    var editId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editing = bicycles.firstOrNull { it.id == editId }
    val deleting = bicycles.firstOrNull { it.id == deleteId }

    suspend fun load() {
        busy = true
        try {
            bicycles = withContext(Dispatchers.IO) { store.list() }
            loaded = true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loaded = false
        } finally {
            busy = false
        }
    }

    fun mutate(success: String, close: () -> Unit, change: () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            val message = try {
                withContext(Dispatchers.IO) { change() }
                close()
                load()
                success
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                "No se pudo completar la operación. Inténtalo de nuevo."
            } finally {
                busy = false
            }
            snackbars.currentSnackbarData?.dismiss()
            snackbars.showSnackbar(message)
        }
    }

    LaunchedEffect(store) { load() }
    BackHandler(editId != null) { if (!busy) editId = null }

    MaterialTheme(colorScheme = palette) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (editId == null) "Inventario de bicicletas" else if (editId == 0L) "Nueva bicicleta" else "Editar bicicleta") },
                    navigationIcon = {
                        if (editId != null) TextButton(enabled = !busy, onClick = { editId = null }) { Text("Volver") }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbars) }
        ) { padding ->
            val content = Modifier.padding(padding).fillMaxSize()
            when {
                !loaded && busy -> LinearProgressIndicator(Modifier.padding(padding).fillMaxWidth())
                !loaded -> Column(content.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("No se pudieron consultar las bicicletas.")
                    Button(onClick = { scope.launch { load() } }) { Text("Reintentar") }
                }
                editId != null -> {
                    val id = editId ?: 0L
                    key(id) {
                        BicycleForm(content, editing, busy) { draft ->
                            mutate(if (id == 0L) "Bicicleta guardada" else "Cambios guardados", { editId = null }) {
                                store.save(draft.toBicycle(id))
                            }
                        }
                    }
                }
                else -> BicycleList(content, bicycles, busy, { editId = 0L }, { editId = it }, { deleteId = it })
            }
        }

        if (deleting != null) {
            AlertDialog(
                onDismissRequest = { if (!busy) deleteId = null },
                title = { Text("¿Eliminar esta bicicleta?") },
                text = { Text("Se eliminará ${deleting.name} del inventario.") },
                dismissButton = { TextButton(enabled = !busy, onClick = { deleteId = null }) { Text("Cancelar") } },
                confirmButton = {
                    TextButton(enabled = !busy, onClick = {
                        mutate("Bicicleta eliminada", { deleteId = null }) { store.delete(deleting.id) }
                    }) { Text("Confirmar eliminación") }
                }
            )
        }
    }
}

@Composable
private fun BicycleList(
    modifier: Modifier, bicycles: List<Bicycle>, busy: Boolean,
    onAdd: () -> Unit, onEdit: (Long) -> Unit, onDelete: (Long) -> Unit
) {
    LazyColumn(
        modifier = modifier, contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Bicicletas en inventario", style = MaterialTheme.typography.headlineMedium)
            Text(if (bicycles.size == 1) "1 registro en el dispositivo" else "${bicycles.size} registros en el dispositivo")
            Spacer(Modifier.height(14.dp))
            Button(onClick = onAdd, enabled = !busy) { Text("Nueva bicicleta") }
        }
        if (bicycles.isEmpty()) item {
            Text("Agrega una bicicleta con su precio y existencias.")
        }
        items(bicycles, key = Bicycle::id) { place ->
            Card {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(place.name, style = MaterialTheme.typography.titleLarge)
                    Text("Precio ${String.format(java.util.Locale.US, "%,.2f", place.price)} MXN")
                    Text("Existencias ${place.stock}")
                    if (place.note.isNotBlank()) Text(place.note)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(enabled = !busy, onClick = { onEdit(place.id) }) { Text("Editar") }
                        TextButton(enabled = !busy, onClick = { onDelete(place.id) }) { Text("Eliminar") }
                    }
                }
            }
        }
    }
}

@Composable
private fun BicycleForm(modifier: Modifier, place: Bicycle?, busy: Boolean, onSave: (BicycleDraft) -> Unit) {
    var name by rememberSaveable { mutableStateOf(place?.name.orEmpty()) }
    var price by rememberSaveable { mutableStateOf(place?.price?.toString().orEmpty()) }
    var stock by rememberSaveable { mutableStateOf(place?.stock?.toString().orEmpty()) }
    var note by rememberSaveable { mutableStateOf(place?.note.orEmpty()) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val draft = BicycleDraft(name, price, stock, note)
    val errors = if (submitted) draft.errors() else emptyMap()
    val focus = LocalFocusManager.current

    Column(
        modifier.imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Modelo, precio y existencias obligatorios.")
        BicycleField("Modelo", name, { name = it }, errors["name"])
        BicycleField("Precio en MXN", price, { price = it }, errors["price"], KeyboardType.Decimal)
        BicycleField("Existencias", stock, { stock = it }, errors["stock"], KeyboardType.Number)
        BicycleField("Nota opcional", note, { note = it }, errors["note"], multiline = true)
        Button(enabled = !busy, onClick = {
            submitted = true
            focus.clearFocus()
            if (draft.errors().isEmpty()) onSave(draft)
        }) { Text(if (place == null) "Guardar bicicleta" else "Guardar cambios") }
    }
}

@Composable
private fun BicycleField(
    label: String, value: String, onChange: (String) -> Unit, error: String?,
    keyboard: KeyboardType = KeyboardType.Text, multiline: Boolean = false
) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), singleLine = !multiline,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        isError = error != null, supportingText = error?.let { { Text(it) } }
    )
}
