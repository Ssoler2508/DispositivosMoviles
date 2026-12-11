package com.santiagosoler.tallerclase6

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.santiagosoler.tallerclase6.data.Repositorio
import com.santiagosoler.tallerclase6.navigation.AppNavigation
import com.santiagosoler.tallerclase6.ui.theme.TallerClase6Theme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w380dp-h820dp-xxhdpi")
class Taller5CapturasYVerificacionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Composable
    private fun PhoneDeviceFrame(content: @Composable () -> Unit) {
        TallerClase6Theme(darkTheme = false, dynamicColor = false) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // Barra de estado superior estilo Android
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "5:48",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Wifi,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.SignalCellular4Bar,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.BatteryFull,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    content()
                }

                // Barra inferior de gestos de Android
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(132.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f))
                    )
                }
            }
        }
    }

    private fun AndroidComposeTestRule<ActivityScenarioRule<ComponentActivity>, ComponentActivity>.guardarCaptura(
        nombreArchivo: String
    ) {
        waitForIdle()
        val decorView = activity.window.decorView
        val bitmap = Bitmap.createBitmap(
            decorView.width.coerceAtLeast(1),
            decorView.height.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        decorView.draw(canvas)

        val projectRoot = if (File("../capturas").exists() || File("../settings.gradle.kts").exists()) {
            File("..")
        } else {
            File(".")
        }
        val dir = File(projectRoot, "capturas").apply { mkdirs() }
        val outFile = File(dir, nombreArchivo)
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        assertTrue("La captura $nombreArchivo debe existir", outFile.exists() && outFile.length() > 1000)
    }

    @Test
    fun verificacionCompletaListaBusquedaYDetalle() {
        assertTrue("Debe haber al menos 12 elementos", Repositorio.destinos.size >= 12)

        composeRule.setContent {
            PhoneDeviceFrame {
                AppNavigation()
            }
        }
        composeRule.waitForIdle()

        // Lista principal con evidencia de 14 elementos (>= 12)
        composeRule.onNodeWithText("Mostrando 14 de 14 elementos").assertIsDisplayed()
        composeRule.onNodeWithText("Valle de Cocora").assertIsDisplayed()

        // Búsqueda activa insensible a mayúsculas/minúsculas por categoría ("caribe")
        composeRule.onNode(hasSetTextAction()).performTextInput("caribe")
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Limpiar búsqueda").assertIsDisplayed()
        composeRule.onNodeWithText("Mostrando 3 de 14 elementos").assertIsDisplayed()
        composeRule.onNodeWithText("Parque Nacional Natural Tayrona").assertIsDisplayed()

        // Limpiar con botón "X" y probar estado vacío
        composeRule.onNodeWithContentDescription("Limpiar búsqueda").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Mostrando 14 de 14 elementos").assertIsDisplayed()

        // Estado vacío cuando no hay coincidencias
        composeRule.onNode(hasSetTextAction()).performTextInput("Atlántida")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("No se encontraron resultados para 'Atlántida'").assertIsDisplayed()

        // Limpiar para volver a la lista completa
        composeRule.onNodeWithContentDescription("Limpiar búsqueda").performClick()
        composeRule.waitForIdle()

        // Navegación normal (1 solo toque) a DetalleScreen
        composeRule.onNodeWithText("Valle de Cocora").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Descripción del destino").assertIsDisplayed()
        composeRule.onNodeWithText("Dato extra").assertIsDisplayed()

        // Regresar a la lista con la flecha de volver
        composeRule.onNodeWithContentDescription("Volver a la lista").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Mostrando 14 de 14 elementos").assertIsDisplayed()
    }

    @Test
    fun paso6_verificarCorreccionConLaunchSingleTop() {
        composeRule.setContent {
            PhoneDeviceFrame {
                AppNavigation()
            }
        }
        composeRule.waitForIdle()

        // 06: Repetir exactamente los mismos 3 toques muy rápidos en ráfaga con launchSingleTop = true
        val tarjetaValleDeCocora = hasText("Valle de Cocora") and hasClickAction()
        composeRule.mainClock.autoAdvance = false
        repeat(3) {
            composeRule.onAllNodes(tarjetaValleDeCocora)[0].performSemanticsAction(SemanticsActions.OnClick)
        }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()

        // Con launchSingleTop = true, el tope no se duplica: solo existe 1 instancia sobre "lista"
        composeRule.onNodeWithText("Back Stack: instancia única sobre lista").assertIsDisplayed()
        composeRule.guardarCaptura("06_con_singletop.png")

        // Confirmar que 1 SOLO toque de "Atrás" regresa inmediatamente a ListaScreen
        composeRule.onNodeWithContentDescription("Volver a la lista").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Mostrando 14 de 14 elementos").assertIsDisplayed()
    }
}
