package com.santiagosoler.tallerclase5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.santiagosoler.tallerclase5.ui.theme.TallerClase5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkMode by rememberSaveable { mutableStateOf(systemDark) }

            TallerClase5Theme(
                darkTheme = isDarkMode,
                dynamicColor = false
            ) {
                PerfilScreen(
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = { isDarkMode = it }
                )
            }
        }
    }
}

/**
 * Saver personalizado para SnapshotStateList<String>:
 * Convierte la lista observable en un List<String> serializable en el Bundle al guardar,
 * y al restaurar reconstruye un SnapshotStateList<String> reactivo con toMutableStateList().
 */
private val HabilidadesListSaver = listSaver<SnapshotStateList<String>, String>(
    save = { stateList -> stateList.toList() },
    restore = { savedList -> savedList.toMutableStateList() }
)

private val PersonVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "Person",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 12f)
            curveTo(14.21f, 12f, 16f, 10.21f, 16f, 8f)
            curveTo(16f, 5.79f, 14.21f, 4f, 12f, 4f)
            curveTo(9.79f, 4f, 8f, 5.79f, 8f, 8f)
            curveTo(8f, 10.21f, 9.79f, 12f, 12f, 12f)
            close()
            moveTo(12f, 14f)
            curveTo(9.33f, 14f, 4f, 15.34f, 4f, 18f)
            verticalLineTo(20f)
            horizontalLineTo(20f)
            verticalLineTo(18f)
            curveTo(20f, 15.34f, 14.67f, 14f, 12f, 14f)
            close()
        }
    }.build()
}

private val CheckVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "Check",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(9f, 16.17f)
            lineTo(4.83f, 12f)
            lineTo(3.41f, 13.41f)
            lineTo(9f, 19f)
            lineTo(21f, 7f)
            lineTo(19.59f, 5.59f)
            close()
        }
    }.build()
}

private val HeartVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "Heart",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 21.35f)
            lineTo(10.55f, 20.03f)
            curveTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f)
            curveTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f)
            curveTo(9.24f, 3f, 10.91f, 3.81f, 12f, 5.09f)
            curveTo(13.09f, 3.81f, 14.76f, 3f, 16.5f, 3f)
            curveTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f)
            curveTo(22f, 12.28f, 18.6f, 15.36f, 13.45f, 20.04f)
            lineTo(12f, 21.35f)
            close()
        }
    }.build()
}

private val EditVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "Edit",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 17.25f)
            verticalLineTo(21f)
            horizontalLineTo(6.75f)
            lineTo(17.81f, 9.94f)
            lineTo(14.06f, 6.19f)
            lineTo(3f, 17.25f)
            close()
            moveTo(20.71f, 7.04f)
            curveTo(21.1f, 6.65f, 21.1f, 6.02f, 20.71f, 5.63f)
            lineTo(18.37f, 3.29f)
            curveTo(17.98f, 2.9f, 17.35f, 2.9f, 16.96f, 3.29f)
            lineTo(15.13f, 5.12f)
            lineTo(18.88f, 8.87f)
            lineTo(20.71f, 7.04f)
            close()
        }
    }.build()
}

private val CloseVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "Close",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 6.41f)
            lineTo(17.59f, 5f)
            lineTo(12f, 10.59f)
            lineTo(6.41f, 5f)
            lineTo(5f, 6.41f)
            lineTo(10.59f, 12f)
            lineTo(5f, 17.59f)
            lineTo(6.41f, 19f)
            lineTo(12f, 13.41f)
            lineTo(17.59f, 19f)
            lineTo(19f, 17.59f)
            lineTo(13.41f, 12f)
            close()
        }
    }.build()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PerfilScreen(
    isDarkMode: Boolean = false,
    onToggleDarkMode: (Boolean) -> Unit = {}
) {
    // 1. Estado "Seguir / Siguiendo" y contador de seguidores
    var isFollowing by rememberSaveable { mutableStateOf(false) }
    var seguidoresCount by rememberSaveable { mutableIntStateOf(128) }

    // 2. Estado "Me gusta" (toggle + contador)
    var isLiked by rememberSaveable { mutableStateOf(false) }
    var likesCount by rememberSaveable { mutableIntStateOf(42) }

    // 3. Habilidades dinámicas con mutableStateListOf + Saver personalizado
    val habilidades = rememberSaveable(saver = HabilidadesListSaver) {
        mutableStateListOf(
            "Kotlin",
            "Jetpack Compose",
            "Material 3",
            "Android SDK",
            "Git & GitHub",
            "Arquitectura MVVM"
        )
    }
    var nuevaHabilidad by rememberSaveable { mutableStateOf("") }

    // 4. Modo edición para nombre y biografía con validación
    var nombre by rememberSaveable { mutableStateOf("Santiago Soler") }
    var biografia by rememberSaveable {
        mutableStateOf(
            "Estudiante apasionado por el desarrollo móvil nativo en Android con Kotlin y Jetpack Compose. " +
                "Me enfoco en crear interfaces modernas, accesibles y reactivas siguiendo Material Design 3."
        )
    }
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var editNombre by rememberSaveable { mutableStateOf(nombre) }
    var editBiografia by rememberSaveable { mutableStateOf(biografia) }

    val nombreVacio = editNombre.isBlank()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mi Perfil",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isDarkMode) "Modo oscuro" else "Modo claro",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = onToggleDarkMode
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isLandscape = maxWidth > 600.dp

            if (!isLandscape) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CabeceraPerfil(
                        nombre = nombre,
                        isDarkMode = isDarkMode,
                        compact = false
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    BotonesAccionPerfil(
                        isFollowing = isFollowing,
                        isDarkMode = isDarkMode,
                        isLiked = isLiked,
                        likesCount = likesCount,
                        isEditing = isEditing,
                        onFollowClick = {
                            isFollowing = !isFollowing
                            if (isFollowing) seguidoresCount++ else seguidoresCount--
                        },
                        onLikeClick = {
                            isLiked = !isLiked
                            if (isLiked) likesCount++ else likesCount--
                        },
                        onEditClick = {
                            if (!isEditing) {
                                editNombre = nombre
                                editBiografia = biografia
                            }
                            isEditing = !isEditing
                        }
                    )

                    if (isEditing) {
                        Spacer(modifier = Modifier.height(14.dp))
                        FormularioEdicionPerfil(
                            editNombre = editNombre,
                            editBiografia = editBiografia,
                            nombreVacio = nombreVacio,
                            onNombreChange = { editNombre = it },
                            onBiografiaChange = { editBiografia = it },
                            onCancel = { isEditing = false },
                            onSave = {
                                if (!nombreVacio) {
                                    nombre = editNombre.trim()
                                    biografia = editBiografia.trim()
                                    isEditing = false
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    EstadisticasCard(seguidoresCount = seguidoresCount)

                    Spacer(modifier = Modifier.height(14.dp))

                    SobreMiCard(biografia = biografia)

                    Spacer(modifier = Modifier.height(14.dp))

                    HabilidadesCard(
                        habilidades = habilidades,
                        nuevaHabilidad = nuevaHabilidad,
                        onNuevaHabilidadChange = { nuevaHabilidad = it },
                        onAgregarHabilidad = {
                            val limpia = nuevaHabilidad.trim()
                            if (limpia.isNotEmpty() && !habilidades.contains(limpia)) {
                                habilidades.add(limpia)
                                nuevaHabilidad = ""
                            }
                        },
                        onEliminarHabilidad = { habilidad ->
                            habilidades.remove(habilidad)
                        }
                    )
                }
            } else {
                // Diseño adaptativo horizontal (Landscape) conservando todos los estados
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CabeceraPerfil(
                            nombre = nombre,
                            isDarkMode = isDarkMode,
                            compact = true
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BotonesAccionPerfil(
                            isFollowing = isFollowing,
                            isDarkMode = isDarkMode,
                            isLiked = isLiked,
                            likesCount = likesCount,
                            isEditing = isEditing,
                            onFollowClick = {
                                isFollowing = !isFollowing
                                if (isFollowing) seguidoresCount++ else seguidoresCount--
                            },
                            onLikeClick = {
                                isLiked = !isLiked
                                if (isLiked) likesCount++ else likesCount--
                            },
                            onEditClick = {
                                if (!isEditing) {
                                    editNombre = nombre
                                    editBiografia = biografia
                                }
                                isEditing = !isEditing
                            }
                        )
                        if (isEditing) {
                            Spacer(modifier = Modifier.height(10.dp))
                            FormularioEdicionPerfil(
                                editNombre = editNombre,
                                editBiografia = editBiografia,
                                nombreVacio = nombreVacio,
                                onNombreChange = { editNombre = it },
                                onBiografiaChange = { editBiografia = it },
                                onCancel = { isEditing = false },
                                onSave = {
                                    if (!nombreVacio) {
                                        nombre = editNombre.trim()
                                        biografia = editBiografia.trim()
                                        isEditing = false
                                    }
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        EstadisticasCard(seguidoresCount = seguidoresCount)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        SobreMiCard(biografia = biografia)
                        Spacer(modifier = Modifier.height(10.dp))
                        HabilidadesCard(
                            habilidades = habilidades,
                            nuevaHabilidad = nuevaHabilidad,
                            onNuevaHabilidadChange = { nuevaHabilidad = it },
                            onAgregarHabilidad = {
                                val limpia = nuevaHabilidad.trim()
                                if (limpia.isNotEmpty() && !habilidades.contains(limpia)) {
                                    habilidades.add(limpia)
                                    nuevaHabilidad = ""
                                }
                            },
                            onEliminarHabilidad = { habilidad ->
                                habilidades.remove(habilidad)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CabeceraPerfil(
    nombre: String,
    isDarkMode: Boolean,
    compact: Boolean
) {
    val badgeBg = if (isDarkMode) Color(0xFF1E3522) else Color(0xFFE8F5E9)
    val badgeDot = if (isDarkMode) Color(0xFF81C784) else Color(0xFF2E7D32)
    val badgeText = if (isDarkMode) Color(0xFFC8E6C9) else Color(0xFF1B5E20)

    if (!compact) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PersonVector,
                    contentDescription = "Avatar de perfil",
                    modifier = Modifier.size(50.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = nombre,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Ingeniería de Sistemas · Desarrollador Android",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = badgeBg,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(containerColor = badgeDot)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Disponible",
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeText,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PersonVector,
                    contentDescription = "Avatar de perfil",
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Ingeniería de Sistemas · Desarrollador Android",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Badge(containerColor = badgeDot)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Disponible",
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BotonesAccionPerfil(
    isFollowing: Boolean,
    isDarkMode: Boolean,
    isLiked: Boolean,
    likesCount: Int,
    isEditing: Boolean,
    onFollowClick: () -> Unit,
    onLikeClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val followContainerColor = when {
        isFollowing && isDarkMode -> Color(0xFF81C784)
        isFollowing -> Color(0xFF2E7D32)
        else -> MaterialTheme.colorScheme.primary
    }
    val followContentColor = when {
        isFollowing && isDarkMode -> Color(0xFF0A2E10)
        isFollowing -> Color.White
        else -> MaterialTheme.colorScheme.onPrimary
    }
    val likeActiveColor = if (isDarkMode) Color(0xFFFFB4AB) else Color(0xFFC62828)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onFollowClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = followContainerColor,
                    contentColor = followContentColor
                )
            ) {
                if (isFollowing) {
                    Icon(
                        imageVector = CheckVector,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(text = if (isFollowing) "Siguiendo" else "Seguir")
            }

            OutlinedButton(
                onClick = onLikeClick,
                modifier = Modifier.weight(1f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isLiked) likeActiveColor else MaterialTheme.colorScheme.outline
                )
            ) {
                Icon(
                    imageVector = HeartVector,
                    contentDescription = "Me gusta",
                    modifier = Modifier.size(17.dp),
                    tint = if (isLiked) likeActiveColor else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Me gusta ($likesCount)",
                    color = if (isLiked) likeActiveColor else MaterialTheme.colorScheme.primary
                )
            }
        }

        OutlinedButton(
            onClick = onEditClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isEditing) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    Color.Transparent
                }
            )
        ) {
            Icon(
                imageVector = EditVector,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = if (isEditing) "Editando perfil..." else "Editar perfil")
        }
    }
}

@Composable
private fun FormularioEdicionPerfil(
    editNombre: String,
    editBiografia: String,
    nombreVacio: Boolean,
    onNombreChange: (String) -> Unit,
    onBiografiaChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (nombreVacio) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Editar perfil",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = editNombre,
                onValueChange = onNombreChange,
                label = { Text("Nombre") },
                placeholder = { Text("Ingresa tu nombre") },
                isError = nombreVacio,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (nombreVacio) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "El nombre no puede estar vacío",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = editBiografia,
                onValueChange = onBiografiaChange,
                label = { Text("Biografía") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = onSave,
                    enabled = !nombreVacio,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Guardar")
                }
            }
        }
    }
}

@Composable
private fun EstadisticasCard(seguidoresCount: Int) {
    // Fila de estadísticas con 3 columnas iguales usando Modifier.weight(1f)
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EstadisticaColumna(
                valor = "14",
                etiqueta = "Proyectos",
                modifier = Modifier.weight(1f)
            )
            EstadisticaColumna(
                valor = seguidoresCount.toString(),
                etiqueta = "Seguidores",
                modifier = Modifier.weight(1f)
            )
            EstadisticaColumna(
                valor = "95",
                etiqueta = "Siguiendo",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SobreMiCard(biografia: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Sobre mí",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = biografia,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HabilidadesCard(
    habilidades: List<String>,
    nuevaHabilidad: String,
    onNuevaHabilidadChange: (String) -> Unit,
    onAgregarHabilidad: () -> Unit,
    onEliminarHabilidad: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Habilidades",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                habilidades.forEach { habilidad ->
                    AssistChip(
                        onClick = { onEliminarHabilidad(habilidad) },
                        label = { Text(text = habilidad) },
                        trailingIcon = {
                            Icon(
                                imageVector = CloseVector,
                                contentDescription = "Eliminar $habilidad",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onEliminarHabilidad(habilidad) }
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nuevaHabilidad,
                    onValueChange = onNuevaHabilidadChange,
                    placeholder = { Text("Nueva habilidad...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onAgregarHabilidad,
                    enabled = nuevaHabilidad.isNotBlank()
                ) {
                    Text("+ Agregar")
                }
            }
        }
    }
}

@Composable
fun EstadisticaColumna(
    valor: String,
    etiqueta: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = valor,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PerfilScreenPreview() {
    TallerClase5Theme(dynamicColor = false) {
        PerfilScreen()
    }
}
