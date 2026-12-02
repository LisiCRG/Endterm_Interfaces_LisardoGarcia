package com.dam.showstream.ui

import android.content.Intent
import android.net.Uri
import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import com.dam.showstream.R
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import coil3.compose.AsyncImage
import com.dam.showstream.domain.Show
import kotlinx.coroutines.launch

@Composable
fun SplashScreen() {

    // Superficie con los colores del tema
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {

        // Contenedor centrado en la pantalla
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {

            // Elementos organizados verticalmente
            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // Logo definido como recurso XML
                Image(
                    painter = painterResource(
                        id = R.drawable.showstream_logo
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(112.dp)
                )

                // Nombre de la aplicación
                Text(
                    text = "ShowStream",
                    style =
                        MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Subtítulo
                Text(
                    text = "Descubre tu próxima serie",
                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun LoginScreen(state: LoginUiState, onLogin: (String, String) -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var emailError by rememberSaveable { mutableStateOf(false) }
    var passwordError by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.error) { state.error?.let { snackbar.showSnackbar(it) } }
    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { inset ->
        Column(
            Modifier.fillMaxSize().padding(inset).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Iniciar sesión", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = email, onValueChange = { email = it; emailError = false },
                label = { Text("Email") }, singleLine = true,
                isError = emailError, modifier = Modifier.fillMaxWidth()
            )
            if (emailError) Text("Introduce un email válido", color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password, onValueChange = { password = it; passwordError = false },
                label = { Text("Contraseña") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = passwordError, modifier = Modifier.fillMaxWidth()
            )
            if (passwordError) Text("Introduce una contraseña", color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(20.dp))
            Button(enabled = !state.loading, onClick = {
                emailError = !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                passwordError = password.isBlank()
                if (!emailError && !passwordError) onLogin(email, password)
            }, modifier = Modifier.fillMaxWidth()) { Text(if (state.loading) "Conectando..." else "Iniciar sesión") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    state: CatalogUiState,
    onRefresh: () -> Unit,
    onSelect: (Int) -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("ShowStream · Catálogo") },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White),
            actions = {
                TextButton(onClick = onRefresh, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("Actualizar") }
                TextButton(onClick = onLogout, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("Cerrar Sesion") }
            }
        )
    }) { inset ->
        Column(Modifier.fillMaxSize().padding(inset)) {
            // Si falla la API, pero tenemos series en Room,
// conservamos el catálogo e informamos al usuario.
            if (
                !state.loading &&
                state.error != null &&
                state.shows.isNotEmpty()
            ) {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {

                    Text(
                        text = "No se pudo actualizar. " +
                                "Mostrando datos guardados.",
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            if (state.loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            when {
                state.loading && state.shows.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Text("Cargando catálogo...")
                    }
                }
                state.shows.isEmpty() && state.error != null -> ErrorView(state.error, onRefresh)
                state.shows.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No hay series disponibles") }
                else -> CatalogListContent(shows = state.shows, onSelect = onSelect)
            }
        }
    }
}

@Composable
fun CatalogListContent(shows: List<Show>, onSelect: (Int) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items = shows, key = { it.id }) { show ->
            Card(Modifier.fillMaxWidth().clickable { onSelect(show.id) }) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    val source = show.imageMedium ?: show.imageOriginal
                    if (source != null) AsyncImage(
                        model = source, contentDescription = "Póster de la serie ${show.name}",
                        placeholder = painterResource(R.drawable.poster_placeholder),
                        error = painterResource(R.drawable.poster_placeholder),
                        modifier = Modifier.size(width = 72.dp, height = 94.dp)
                    ) else Image(painter = painterResource(R.drawable.poster_placeholder), contentDescription = "Imagen genérica de la serie ${show.name}", modifier = Modifier.size(width = 72.dp, height = 94.dp))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(show.name, fontWeight = FontWeight.Bold)
                        Text(show.genres.joinToString(", ").ifBlank { "Género no indicado" }, maxLines = 2)
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(24.dp).semantics { liveRegion = LiveRegionMode.Assertive },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("No se pudo cargar el catálogo", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(message)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry) { Text("Reintentar") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(state: DetailUiState, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val show = state.show
    Scaffold(topBar = {
        TopAppBar(title = { Text("Detalle de serie") },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White),
            navigationIcon = {
            TextButton(onClick = onBack, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("Volver") }
        })
    }) { inset ->
        if (state.loading) {
            Box(Modifier.fillMaxSize().padding(inset), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (show == null) {
            Box(Modifier.fillMaxSize().padding(inset), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Serie no encontrada")
                    Button(onClick = onBack) { Text("Regresar al catálogo") }
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(inset).verticalScroll(rememberScrollState()).padding(16.dp)) {
                val source = show.imageOriginal ?: show.imageMedium
                if (source != null) AsyncImage(
                    model = source,
                    contentDescription = "Póster de la serie ${show.name}",
                    placeholder = painterResource(R.drawable.poster_placeholder),
                    error = painterResource(R.drawable.poster_placeholder),
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                ) else Image(painter = painterResource(R.drawable.poster_placeholder), contentDescription = "Imagen genérica de la serie ${show.name}", modifier = Modifier.fillMaxWidth().height(150.dp))
                Spacer(Modifier.height(12.dp))
                Text(show.name, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                ShowField("Géneros", show.genres.joinToString(", ").takeIf { it.isNotBlank() })
                ShowField("Estreno", show.premiered)
                ShowField("Estado", show.status)
                ShowField("Idioma", show.language)
                ShowField("Valoración", show.average?.let { "$it / 10" })
                ShowField("Cadena", show.networkName)
                ShowField("Duración", show.runtime?.let { "$it minutos" })
                Spacer(Modifier.height(12.dp))
                Text("Sinopsis", style = MaterialTheme.typography.titleMedium)
                val summaryText = show.summary?.let { HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim() }
                Text(summaryText?.ifBlank { "Sinopsis no disponible" } ?: "Sinopsis no disponible")
                val official = show.officialSite?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                if (official != null) {
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(official))
                        if (intent.resolveActivity(ctx.packageManager) != null) ctx.startActivity(intent)
                    }) { Text("Más info (sitio oficial)") }
                }
            }
        }
    }
}

@Composable
private fun ShowField(name: String, value: String?) {
    Text("$name: ${value?.takeIf { it.isNotBlank() } ?: "No disponible"}")
    Spacer(Modifier.height(5.dp))
}
