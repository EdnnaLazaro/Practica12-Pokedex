package com.example.practica12.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CatchingPokemon
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.practica12.data.NamedResource
import com.example.practica12.data.PokemonDetailResponse
import java.util.Locale

private val PokedexRed = Color(0xFFE53935)
private val ScreenBackground = Color(0xFFF4F4F4)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokedexApp(vm: PokeViewModel) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val loading by vm.loading
    val error by vm.error
    val isHome = currentRoute == "types" || currentRoute == null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("POKÉDEX", fontWeight = FontWeight.Black, letterSpacing = 2.sp) },
                navigationIcon = {
                    if (!isHome) {
                        IconButton(onClick = {
                            if (!nav.popBackStack()) nav.navigate("types") {
                                popUpTo(nav.graph.startDestinationId) { inclusive = true }
                                launchSingleTop = true
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                        }
                    }
                },
                actions = {
                    if (isHome) {
                        IconButton(onClick = { vm.loadTypes() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Actualizar tipos", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PokedexRed,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(ScreenBackground)) {
            NavHost(navController = nav, startDestination = "types") {
                composable("types") {
                    TypesScreen(vm) { type ->
                        val id = type.url.resourceId()
                        vm.loadPokemonByType(id)
                        nav.navigate("pokemon/$id/${type.name}") { launchSingleTop = true }
                    }
                }
                composable(
                    "pokemon/{typeId}/{typeName}",
                    arguments = listOf(
                        navArgument("typeId") { type = NavType.StringType },
                        navArgument("typeName") { type = NavType.StringType }
                    )
                ) { entry ->
                    PokemonListScreen(vm, entry.arguments?.getString("typeName").orEmpty()) { item ->
                        val id = item.url.resourceId()
                        vm.loadPokemonDetail(id)
                        nav.navigate("detail/$id") { launchSingleTop = true }
                    }
                }
                composable(
                    "detail/{pokemonId}",
                    arguments = listOf(navArgument("pokemonId") { type = NavType.StringType })
                ) { entry ->
                    PokemonDetailScreen(vm, entry.arguments?.getString("pokemonId").orEmpty())
                }
            }

            if (loading) {
                LinearProgressIndicator(
                    Modifier.align(Alignment.TopCenter).fillMaxWidth(),
                    color = PokedexRed
                )
            }

            if (error != null) {
                Card(
                    Modifier.align(Alignment.BottomCenter).padding(16.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE0E0))
                ) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(error.orEmpty(), color = Color(0xFF9B1C1C), textAlign = TextAlign.Center)
                        Text(
                            "Cerrar",
                            Modifier.clickable { vm.clearError() }.padding(top = 10.dp),
                            color = Color(0xFF9B1C1C),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TypesScreen(vm: PokeViewModel, onClick: (NamedResource) -> Unit) {
    val types by vm.types
    val loading by vm.loading
    val error by vm.error
    var query by remember { mutableStateOf("") }
    val filtered = types.filter { it.name.contains(query.trim(), ignoreCase = true) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Explora la Pokédex", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Selecciona un tipo para descubrir sus Pokémon", color = Color.Gray)
        Spacer(Modifier.height(14.dp))
        SearchField(query, { query = it }, "Buscar tipo...")
        Spacer(Modifier.height(12.dp))

        when {
            loading && types.isEmpty() -> LoadingMessage("Cargando tipos...")
            error != null && types.isEmpty() -> EmptyState("No se pudieron cargar los tipos", "Comprueba tu conexión e inténtalo de nuevo") {
                vm.loadTypes()
            }
            filtered.isEmpty() -> EmptyState("No hay coincidencias", "Prueba con otro nombre") {}
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(filtered, key = { it.name }) { type ->
                    Card(
                        Modifier.fillMaxWidth().clickable { onClick(type) },
                        colors = CardDefaults.cardColors(containerColor = typeColor(type.name)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CatchingPokemon, null, tint = Color.White)
                            Text(type.name.uppercase(Locale.ROOT), Modifier.padding(start = 12.dp), color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Text("VER  ›", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonListScreen(vm: PokeViewModel, typeName: String, onClick: (NamedResource) -> Unit) {
    val pokemon by vm.pokemon
    val loading by vm.loading
    val error by vm.error
    var query by remember(typeName) { mutableStateOf("") }
    val filtered = pokemon.filter { it.name.contains(query.trim(), ignoreCase = true) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(typeName.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("${pokemon.size} Pokémon disponibles", color = Color.Gray)
        Spacer(Modifier.height(12.dp))
        SearchField(query, { query = it }, "Buscar Pokémon...")
        Spacer(Modifier.height(12.dp))

        when {
            loading && pokemon.isEmpty() -> LoadingMessage("Consultando PokeAPI...")
            error != null && pokemon.isEmpty() -> EmptyState("No se pudo cargar la lista", "Regresa e inténtalo de nuevo") {}
            filtered.isEmpty() -> EmptyState("No se encontraron Pokémon", "Cambia el texto de búsqueda") {}
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(filtered, key = { it.name }) { item ->
                    val id = item.url.resourceId()
                    Card(
                        Modifier.fillMaxWidth().clickable { onClick(item) },
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(Modifier.padding(10.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png",
                                contentDescription = item.name,
                                modifier = Modifier.size(68.dp)
                            )
                            Column(Modifier.padding(start = 12.dp)) {
                                Text("#${id.padStart(3, '0')}", color = Color.Gray, fontSize = 12.sp)
                                Text(item.name.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.weight(1f))
                            Text("DETALLE  ›", color = PokedexRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonDetailScreen(vm: PokeViewModel, id: String) {
    val pokemon by vm.selectedPokemon
    val loading by vm.loading
    val error by vm.error

    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
        when {
            pokemon != null && pokemon?.id.toString() == id -> PokemonCard(pokemon!!)
            loading -> LoadingMessage("Cargando ficha del Pokémon...")
            error != null -> EmptyState("No se pudo cargar el Pokémon", "Regresa a la lista e inténtalo de nuevo") {}
            else -> LoadingMessage("Preparando ficha...")
        }
    }
}

@Composable
private fun PokemonCard(p: PokemonDetailResponse) {
    val mainType = p.types.firstOrNull()?.type?.name ?: "normal"
    val accent = typeColor(mainType)

    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = accent),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        LazyColumn(
            Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(p.name.uppercase(Locale.ROOT), color = Color.White, fontWeight = FontWeight.Black, fontSize = 23.sp)
                    Text("HP ${p.stats.firstOrNull { it.stat.name == "hp" }?.baseStat ?: "--"}", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text("#${p.id.toString().padStart(3, '0')}", color = Color.White.copy(alpha = .85f))
                Surface(Modifier.fillMaxWidth().padding(vertical = 14.dp), shape = RoundedCornerShape(18.dp), color = Color.White) {
                    AsyncImage(
                        model = p.sprites.other?.officialArtwork?.frontDefault
                            ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${p.id}.png",
                        contentDescription = p.name,
                        modifier = Modifier.fillMaxWidth().height(220.dp).padding(12.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    p.types.forEach { type ->
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = .92f)) {
                            Text(type.type.name.uppercase(Locale.ROOT), Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = accent)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("ESTADÍSTICAS", color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
            }
            items(p.stats) { stat ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stat.stat.name.replace("-", " ").uppercase(Locale.ROOT), color = Color.White, fontSize = 12.sp)
                    Text(stat.baseStat.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            item {
                Spacer(Modifier.height(12.dp))
                Text("Altura: ${p.height / 10.0} m", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Peso: ${p.weight / 10.0} kg", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        tonalElevation = 1.dp
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray),
                decorationBox = { inner ->
                    if (value.isEmpty()) Text(placeholder, color = Color.Gray)
                    inner()
                }
            )
            Text("⌕", color = Color.Gray, fontSize = 22.sp)
        }
    }
}

@Composable
private fun LoadingMessage(message: String) {
    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = PokedexRed)
        Spacer(Modifier.height(12.dp))
        Text(message, color = Color.Gray)
    }
}

@Composable
private fun EmptyState(title: String, message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, color = Color.Gray, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        if (title.contains("cargar", ignoreCase = true) || title.contains("pudieron", ignoreCase = true)) {
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = PokedexRed)) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Reintentar")
            }
        }
    }
}

private fun String.resourceId() = trimEnd('/').substringAfterLast('/')

private fun typeColor(type: String): Color = when (type.lowercase(Locale.ROOT)) {
    "fire" -> Color(0xFFE66A3C); "water" -> Color(0xFF4D91D7); "grass" -> Color(0xFF62A85A)
    "electric" -> Color(0xFFE5B92F); "psychic" -> Color(0xFFC45A91); "ice" -> Color(0xFF65BFC3)
    "dragon" -> Color(0xFF6C55B7); "dark" -> Color(0xFF625A68); "fairy" -> Color(0xFFD98BB8)
    "fighting" -> Color(0xFFB84A42); "poison" -> Color(0xFF9454A8); "ground" -> Color(0xFFC49B53)
    "rock" -> Color(0xFF9B8B56); "bug" -> Color(0xFF91A83E); "ghost" -> Color(0xFF7064A8)
    "steel" -> Color(0xFF8A9AA8); "flying" -> Color(0xFF8C9ED6); else -> Color(0xFF858585)
}
