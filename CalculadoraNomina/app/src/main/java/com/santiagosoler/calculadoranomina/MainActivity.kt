package com.santiagosoler.calculadoranomina

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import com.santiagosoler.calculadoranomina.ui.theme.CalculadoraNominaTheme
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculadoraNominaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PantallaPrincipal(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoNumerico(
    etiqueta: String,
    valor: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: Any,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = isError,
        modifier = modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilaInterruptor(
    etiqueta: String,
    valor: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = etiqueta, fontSize = 16.sp)
        Switch(checked = valor, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilaResultado(
    etiqueta: String,
    valor: String,
    esTotal: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = etiqueta,
            fontSize = 16.sp,
            fontWeight = if (esTotal) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = valor,
            fontSize = 16.sp,
            fontWeight = if (esTotal) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeccionResultado(
    titulo: String,
    filas: List<Pair<String, String>>,
    total: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        filas.forEach { (etiqueta, valor) ->
            FilaResultado(etiqueta = etiqueta, valor = valor)
        }
        FilaResultado(etiqueta = stringResource(R.string.fila_total), valor = total, esTotal = true)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloqueResultados(
    resultado: ResultadoNomina,
    formatoMoneda: NumberFormat,
    salarioBasico: Double,
    modifier: Modifier = Modifier
) {
    val rango = clasificarRango(salarioBasico)
    val imagenRes: Int
    val descripcionRes: Int
    when (rango) {
        RangoSalarial.RANGO_1 -> { imagenRes = R.drawable.rango_1; descripcionRes = R.string.rango_1_desc }
        RangoSalarial.RANGO_2 -> { imagenRes = R.drawable.rango_2; descripcionRes = R.string.rango_2_desc }
        RangoSalarial.RANGO_3 -> { imagenRes = R.drawable.rango_3; descripcionRes = R.string.rango_3_desc }
    }

    Column(modifier = modifier.fillMaxWidth().padding(top = 16.dp)) {
        SeccionResultado(
            titulo = stringResource(R.string.seccion_devengado),
            filas = listOf(
                stringResource(R.string.fila_valor_hora) to formatoMoneda.format(resultado.valorHora),
                stringResource(R.string.fila_salario_basico) to formatoMoneda.format(resultado.totalDevengado - resultado.totalHorasExtra - resultado.auxilioTransporte),
                stringResource(R.string.fila_horas_extra) to formatoMoneda.format(resultado.totalHorasExtra),
                stringResource(R.string.fila_auxilio_transporte) to formatoMoneda.format(resultado.auxilioTransporte)
            ),
            total = formatoMoneda.format(resultado.totalDevengado)
        )

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))

        SeccionResultado(
            titulo = stringResource(R.string.seccion_deducciones),
            filas = listOf(
                stringResource(R.string.fila_salud) to formatoMoneda.format(resultado.aporteSalud),
                stringResource(R.string.fila_pension) to formatoMoneda.format(resultado.aportePension),
                stringResource(R.string.fila_fondo_solidaridad) to formatoMoneda.format(resultado.fondoSolidaridad)
            ),
            total = formatoMoneda.format(resultado.totalDeducciones)
        )

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.seccion_resultado), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            FilaResultado(
                etiqueta = stringResource(R.string.fila_salario_neto),
                valor = formatoMoneda.format(resultado.salarioNeto),
                esTotal = true
            )
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))

        Image(
            painter = painterResource(id = imagenRes),
            contentDescription = stringResource(id = descripcionRes),
            modifier = Modifier.fillMaxWidth().height(120.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.Fit
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(modifier: Modifier = Modifier) {
    var salarioTexto by remember { mutableStateOf("") }
    var horasDiurnasTexto by remember { mutableStateOf("") }
    var horasNocturnasTexto by remember { mutableStateOf("") }
    var esDominical by remember { mutableStateOf(false) }
    var transporteEmpresa by remember { mutableStateOf(false) }
    var resultado by remember { mutableStateOf<ResultadoNomina?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var salarioError by remember { mutableStateOf(false) }
    var horasDiurnasError by remember { mutableStateOf(false) }
    var horasNocturnasError by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val formatoMoneda = remember { NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply { minimumFractionDigits = 0; maximumFractionDigits = 0 } }

    val keyboardOptionsNext = Unit
    val keyboardOptionsDone = Unit

    // String resources for error messages (must be read at composable level)
    val errorSalarioVacio = stringResource(R.string.error_salario_vacio)
    val errorSalarioMinimo = stringResource(R.string.error_salario_minimo)
    val errorHorasInvalidas = stringResource(R.string.error_horas_invalidas)
    val errorHorasMax = stringResource(R.string.error_horas_max)

    fun recalcular() {
        // Reset errors
        errorMsg = null
        salarioError = false
        horasDiurnasError = false
        horasNocturnasError = false

        // 1. Salario vacío o no convertible
        val salario = salarioTexto.toDoubleOrNull()
        if (salario == null) {
            errorMsg = errorSalarioVacio
            salarioError = true
            resultado = null
            return
        }

        // 2. Salario < SMMLV
        if (salario < SMMLV_2026) {
            errorMsg = errorSalarioMinimo
            salarioError = true
            resultado = null
            return
        }

        // 3. Horas diurnas/nocturnas negativas o no numéricas
        val horasDiurnas = horasDiurnasTexto.toDoubleOrNull()
        val horasNocturnas = horasNocturnasTexto.toDoubleOrNull()

        if (horasDiurnasTexto.isNotBlank() && (horasDiurnas == null || horasDiurnas < 0)) {
            errorMsg = errorHorasInvalidas
            horasDiurnasError = true
            resultado = null
            return
        }
        if (horasNocturnasTexto.isNotBlank() && (horasNocturnas == null || horasNocturnas < 0)) {
            errorMsg = errorHorasInvalidas
            horasNocturnasError = true
            resultado = null
            return
        }

        val hDiurnas = horasDiurnas ?: 0.0
        val hNocturnas = horasNocturnas ?: 0.0

        // 4. Suma de horas > 48
        if (hDiurnas + hNocturnas > 48) {
            errorMsg = errorHorasMax
            horasDiurnasError = true
            horasNocturnasError = true
            resultado = null
            return
        }

        // All valid - calculate
        resultado = calcularNomina(salario, hDiurnas, hNocturnas, esDominical, transporteEmpresa)
    }

    fun limpiar() {
        salarioTexto = ""
        horasDiurnasTexto = ""
        horasNocturnasTexto = ""
        esDominical = false
        transporteEmpresa = false
        resultado = null
        errorMsg = null
        salarioError = false
        horasDiurnasError = false
        horasNocturnasError = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.app_title), fontSize = 24.sp)

        CampoNumerico(
            etiqueta = stringResource(R.string.label_salario_basico),
            valor = salarioTexto,
            onValueChange = { salarioTexto = it },
            keyboardOptions = keyboardOptionsNext,
            isError = salarioError
        )

        CampoNumerico(
            etiqueta = stringResource(R.string.label_horas_diurnas),
            valor = horasDiurnasTexto,
            onValueChange = { horasDiurnasTexto = it },
            keyboardOptions = keyboardOptionsNext,
            isError = horasDiurnasError
        )

        CampoNumerico(
            etiqueta = stringResource(R.string.label_horas_nocturnas),
            valor = horasNocturnasTexto,
            onValueChange = { horasNocturnasTexto = it },
            keyboardOptions = keyboardOptionsDone,
            isError = horasNocturnasError
        )

        FilaInterruptor(
            etiqueta = stringResource(R.string.label_dominical),
            valor = esDominical,
            onCheckedChange = { esDominical = it; if (resultado != null) recalcular() }
        )

        FilaInterruptor(
            etiqueta = stringResource(R.string.label_transporte_empresa),
            valor = transporteEmpresa,
            onCheckedChange = { transporteEmpresa = it; if (resultado != null) recalcular() }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { recalcular() },
                modifier = Modifier.fillMaxWidth(0.5f)
            ) {
                Text(stringResource(R.string.btn_calcular), fontSize = 16.sp)
            }
            OutlinedButton(
                onClick = { limpiar() },
                modifier = Modifier.fillMaxWidth(0.5f)
            ) {
                Text(stringResource(R.string.btn_limpiar), fontSize = 16.sp)
            }
        }

        errorMsg?.let {
            Text(
                text = it,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        resultado?.let {
            val salario = salarioTexto.toDoubleOrNull() ?: 0.0
            BloqueResultados(resultado = it, formatoMoneda = formatoMoneda, salarioBasico = salario)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaPrincipalPreview() {
    CalculadoraNominaTheme {
        PantallaPrincipal()
    }
}