package com.tesis.multimedia.ui.inicio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tesis.multimedia.R // Asumiendo recursos como R.drawable.ic_aprendizaje
import com.tesis.multimedia.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PantallaInicio(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val usuario = authViewModel.usuarioActual

    // Estado para animaciones dinámicas
    var showPanels by remember { mutableStateOf(false) }

    // Lanzar animación al cargar
    LaunchedEffect(Unit) {
        delay(500)
        showPanels = true
    }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE3F2FD), // Azul claro pastel
                            Color(0xFFF3E5F5) // Lila suave
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Título principal con animación
                AnimatedVisibility(
                    visible = showPanels,
                    enter = scaleIn(animationSpec = tween(600)) + slideInHorizontally(
                        initialOffsetX = { -it / 2 },
                        animationSpec = tween(600)
                    )
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .padding(bottom = 32.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Imagen temática
                            Image(
                                painter = painterResource(id = R.drawable.ic_aprendizaje), // Agrega un drawable temático
                                contentDescription = "Aprendizaje interactivo",
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "¡Hola, ${usuario?.nombre}!",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Explora juegos divertidos para aprender y crecer 🌟",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Paneles dinámicos en LazyRow
                AnimatedVisibility(
                    visible = showPanels,
                    enter = slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = tween(800)
                    )
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(panelItems) { item ->
                            PanelItem(
                                title = item.title,
                                description = item.description,
                                icon = item.icon,
                                color = item.color,
                                onClick = {
                                    when (item.route) {
                                        "juegos" -> navController.navigate("juegos")
                                        "progreso" -> navController.navigate("progreso")
                                        "configuracion" -> navController.navigate("configuracion")
                                    }
                                }
                            )
                        }
                    }
                }

                // Mensaje motivador como texto simple
                AnimatedVisibility(
                    visible = showPanels,
                    enter = slideInHorizontally(
                        initialOffsetX = { -it },
                        animationSpec = tween(1000)
                    )
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "¡Cada juego te ayuda a brillar más! ⭐",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Botón de cerrar sesión
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo(navController.graph.startDestinationId) {
                                inclusive = true
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Cerrar sesión",
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Cerrar Sesión",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

// Data class para los paneles
data class PanelItemData(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
    val route: String
)

// Lista de paneles dinámica
val panelItems = listOf(
    PanelItemData(
        title = "🎮 Juegos Divertidos",
        description = "Aprende jugando con sonidos e imágenes",
        icon = Icons.Default.Star,
        color = Color(0xFFFFEB3B), // Amarillo
        route = "juegos"
    ),
    PanelItemData(
        title = "📊 Mi Progreso",
        description = "Ve tus estrellas y avances",
        icon = Icons.Default.Star,
        color = Color(0xFF4CAF50), // Verde
        route = "progreso"
    ),
    PanelItemData(
        title = "⚙️ Configuración",
        description = "Ajusta sonidos y preferencias",
        icon = Icons.Default.Settings,
        color = Color(0xFF2196F3), // Azul
        route = "configuracion"
    )
)

@Composable
fun PanelItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .width(140.dp)
            .height(220.dp) // Alto para mostrar texto completo
            .scale(if (isPressed) 0.95f else 1f)
            .clickable(
                onClick = {
                    isPressed = true
                    onClick()
                    // Reset después de delay
                    kotlinx.coroutines.GlobalScope.launch {
                        delay(150)
                        isPressed = false
                    }
                }
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(8.dp)) // Margen superior para el ícono
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(48.dp),
                tint = color
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
    }
}