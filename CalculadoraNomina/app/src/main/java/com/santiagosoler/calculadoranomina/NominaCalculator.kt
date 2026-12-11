package com.santiagosoler.calculadoranomina

// SMMLV 2026: Decreto 1616 de 2024
const val SMMLV_2026 = 1_750_905.0

// Auxilio de transporte 2026: Decreto 1616 de 2024
const val AUXILIO_TRANSPORTE_2026 = 249_095.0

// Horas ordinarias mensuales: Art. 161 CST
const val HORAS_ORDINARIAS_MES = 210

// Aporte salud trabajador: Ley 100 de 1993, Art. 206
const val PORCENTAJE_SALUD = 0.04

// Aporte pensión trabajador: Ley 100 de 1993, Art. 206
const val PORCENTAJE_PENSION = 0.04

// Fondo de Solidaridad Pensional: Ley 100 de 1993, Art. 210
const val PORCENTAJE_FSP = 0.01

enum class RangoSalarial {
    RANGO_1, RANGO_2, RANGO_3
}

data class ResultadoNomina(
    val valorHora: Double,
    val totalHorasExtra: Double,
    val auxilioTransporte: Double,
    val totalDevengado: Double,
    val aporteSalud: Double,
    val aportePension: Double,
    val fondoSolidaridad: Double,
    val totalDeducciones: Double,
    val salarioNeto: Double
)

fun calcularNomina(
    salarioBasico: Double,
    horasDiurnas: Double,
    horasNocturnas: Double,
    esDominical: Boolean,
    transporteEmpresa: Boolean
): ResultadoNomina {
    val valorHora = salarioBasico / HORAS_ORDINARIAS_MES

    val factorDiurno = if (esDominical) 2.15 else 1.25
    val factorNocturno = if (esDominical) 2.65 else 1.75

    val pagoExtrasDiurnas = horasDiurnas * valorHora * factorDiurno
    val pagoExtrasNocturnas = horasNocturnas * valorHora * factorNocturno
    val totalHorasExtra = pagoExtrasDiurnas + pagoExtrasNocturnas

    val ibc = salarioBasico + totalHorasExtra

    val auxilioTransporte = if (salarioBasico <= 2 * SMMLV_2026 && !transporteEmpresa) {
        AUXILIO_TRANSPORTE_2026
    } else {
        0.0
    }

    val totalDevengado = ibc + auxilioTransporte

    val aporteSalud = ibc * PORCENTAJE_SALUD
    val aportePension = ibc * PORCENTAJE_PENSION
    val fondoSolidaridad = if (ibc >= 4 * SMMLV_2026) ibc * PORCENTAJE_FSP else 0.0
    val totalDeducciones = aporteSalud + aportePension + fondoSolidaridad

    val salarioNeto = totalDevengado - totalDeducciones

    return ResultadoNomina(
        valorHora = valorHora,
        totalHorasExtra = totalHorasExtra,
        auxilioTransporte = auxilioTransporte,
        totalDevengado = totalDevengado,
        aporteSalud = aporteSalud,
        aportePension = aportePension,
        fondoSolidaridad = fondoSolidaridad,
        totalDeducciones = totalDeducciones,
        salarioNeto = salarioNeto
    )
}

fun clasificarRango(salarioBasico: Double): RangoSalarial = when {
    salarioBasico <= 2 * SMMLV_2026 -> RangoSalarial.RANGO_1
    salarioBasico < 4 * SMMLV_2026 -> RangoSalarial.RANGO_2
    else -> RangoSalarial.RANGO_3
}