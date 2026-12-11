# Contexto del proyecto — Calculadora de Nómina Colombiana

## Nivel del estudiante (clases vistas hasta ahora)

El curso ha cubierto, en orden, hasta la Clase 06:

1. **Clase 01 – Ecosistema Móvil y Setup**
2. **Clase 02 – Kotlin Fundamentals I**
3. **Clase 03 – Kotlin Fundamentals II**
4. **Clase 04 – UI Sistema de Vistas XML**
5. **Clase 05 – UI Moderna: Jetpack Compose I**
6. **Clase 06 – Navegación y Listas**

**Importante para OpenCode:** el código debe quedarse dentro de lo que un estudiante en este punto del curso conoce. Esto significa:
- Usar **Jetpack Compose** (no XML), consistente con la Clase 05.
- Kotlin básico/intermedio: variables, funciones, `data class`, `enum class`, `when`, null-safety (`?:`, `toDoubleOrNull()`), sin corutinas avanzadas, sin inyección de dependencias, sin arquitecturas MVVM complejas, sin librerías externas.
- Composables básicos: `Text`, `Button`, `TextField`/`OutlinedTextField`, `Switch`, `Image`, `Column`, `Row`, `Modifier`, `remember`, `mutableStateOf`, state hoisting.
- No usar `ViewModel`, `Navigation Compose`, `Room`, `Retrofit`, `Hilt`, ni nada no cubierto todavía. Si Navegación y Listas (Clase 06) introduce `LazyColumn`, se puede usar solo si aporta valor real (por ejemplo, para el desglose de resultados), pero no es obligatorio.
- El proyecto es de **una sola pantalla** (no requiere navegación entre pantallas).

## Objetivo del taller

Construir en Jetpack Compose una app llamada **Calculadora de Nómina** que:
- Recibe salario básico, horas extra diurnas y horas extra nocturnas.
- Tiene dos `Switch`: (1) horas extra en domingo/festivo, (2) transporte suministrado por la empresa.
- Calcula el salario neto colombiano con un modelo simplificado (sin retención en la fuente ni prestaciones sociales).
- Muestra un desglose completo de devengados y deducciones.
- Valida las entradas y nunca debe cerrarse inesperadamente (crash).
- Muestra una imagen distinta según el rango salarial del trabajador (como el `when` de Dice Roller).

## Requisitos técnicos obligatorios

- **Separación de lógica y UI**: toda la lógica de cálculo va en un archivo aparte, `NominaCalculator.kt`. Los composables NO calculan nada directamente.
- `data class ResultadoNomina` con: `valorHora`, `totalHorasExtra`, `auxilioTransporte`, `totalDevengado`, `aporteSalud`, `aportePension`, `fondoSolidaridad`, `totalDeducciones`, `salarioNeto`.
- `enum class RangoSalarial { RANGO_1, RANGO_2, RANGO_3 }`.
- Función `calcularNomina(salarioBasico, horasDiurnas, horasNocturnas, esDominical, transporteEmpresa): ResultadoNomina`.
- Función `clasificarRango(salarioBasico): RangoSalarial` implementada con `when`.
- Dos composables reutilizables **sin estado propio** (state hoisting):
  - `CampoNumerico(etiqueta, valor, onValueChange, keyboardOptions, modifier)`
  - `FilaInterruptor(etiqueta, valor, onCheckedChange, modifier)`
- Todos los textos en `res/values/strings.xml` (nada de strings hardcodeados en Kotlin).
- Formato de moneda: `NumberFormat.getCurrencyInstance(Locale("es", "CO"))`, sin decimales.
- Columna principal con `Modifier.verticalScroll(rememberScrollState())`.
- Al menos una función `@Preview`.
- Validaciones con `toDoubleOrNull()`, operador Elvis, y `isError` en los `TextField`.

## Constantes de negocio (2026)

| Constante | Valor |
|---|---|
| SMMLV 2026 | $1.750.905 |
| Auxilio de transporte 2026 | $249.095 |
| Horas ordinarias mensuales | 210 |
| Aporte salud (trabajador) | 4% |
| Aporte pensión (trabajador) | 4% |
| Fondo de Solidaridad Pensional | 1% (solo si IBC ≥ 4 SMMLV) |

## Reglas de cálculo (resumen)

```
valorHora = salarioBasico / 210

factorDiurnoHabil = 1.25      factorDiurnoDominical = 2.15
factorNocturnoHabil = 1.75    factorNocturnoDominical = 2.65

pagoExtrasDiurnas = horasDiurnas * valorHora * factorDiurno
pagoExtrasNocturnas = horasNocturnas * valorHora * factorNocturno
totalHorasExtra = pagoExtrasDiurnas + pagoExtrasNocturnas

ibc = salarioBasico + totalHorasExtra   // el auxilio NO entra al IBC

auxilioTransporte = 249095 si (salarioBasico <= 2*SMMLV) y (!transporteEmpresa), si no 0

totalDevengado = ibc + auxilioTransporte

aporteSalud = ibc * 0.04
aportePension = ibc * 0.04
fondoSolidaridad = ibc * 0.01 si ibc >= 4*SMMLV, si no 0
totalDeducciones = aporteSalud + aportePension + fondoSolidaridad

salarioNeto = totalDevengado - totalDeducciones
```

Rangos salariales:
- Rango 1: salario ≤ 2 SMMLV
- Rango 2: 2 SMMLV < salario < 4 SMMLV
- Rango 3: salario ≥ 4 SMMLV

## Validaciones obligatorias

| Situación | Mensaje |
|---|---|
| Salario vacío o no numérico | "Ingrese un salario válido" |
| Salario < SMMLV | "El salario no puede ser inferior al mínimo ($ 1.750.905)" |
| Horas extra negativas o no numéricas | "Las horas extra deben ser un número mayor o igual a cero" |
| Suma de horas extra > 48 | "El total de horas extra no puede superar 48 en el mes" |

## Casos de verificación (deben cuadrar exactamente, ±$1 por redondeo)

**Caso A** — salario 1.750.905, 10h diurnas, 4h nocturnas, no dominical, sin transporte empresa
→ valorHora 8.338 | extras 162.584 | auxilio 249.095 | devengado 2.162.584 | salud 76.540 | pensión 76.540 | FSP 0 | neto 2.009.505 | Rango 1

**Caso B** — salario 2.500.000, 6h diurnas, 2h nocturnas, dominical activado, sin transporte empresa
→ valorHora 11.905 | extras 216.667 | auxilio 249.095 | devengado 2.965.762 | salud 108.667 | pensión 108.667 | FSP 0 | neto 2.748.428 | Rango 1

**Caso C** — salario 3.000.000, 5h diurnas, 0h nocturnas, no dominical, transporte empresa activado
→ valorHora 14.286 | extras 89.286 | auxilio 0 | devengado 3.089.286 | salud 123.571 | pensión 123.571 | FSP 0 | neto 2.842.143 | Rango 1

**Caso D** — salario 8.000.000, sin horas extra, ambos switches apagados
→ valorHora 38.095 | extras 0 | auxilio 0 | devengado 8.000.000 | salud 320.000 | pensión 320.000 | FSP 80.000 | neto 7.280.000 | Rango 3

## Estructura de archivos sugerida

```
app/src/main/java/.../calculadoranomina/
    MainActivity.kt          -> pantalla principal + composables reutilizables + @Preview
    NominaCalculator.kt      -> constantes, ResultadoNomina, RangoSalarial, calcularNomina, clasificarRango
app/src/main/res/
    drawable/                -> imágenes de los 3 rangos
    values/strings.xml       -> todos los textos
```

## Entregables (además del código)

- README.md con nombre y código del estudiante, descripción breve, y capturas de los casos A-D + una validación del caso E.
- Carpeta `evidencias/` con capturas de los dos codelabs (Dice Roller y Tip Time), con el nombre del estudiante visible en pantalla.
- Fecha límite: 24 de septiembre de 2026, 10:00 p.m. hora Colombia.
