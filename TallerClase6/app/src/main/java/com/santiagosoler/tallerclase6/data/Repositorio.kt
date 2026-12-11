package com.santiagosoler.tallerclase6.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterDrama
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Sailing
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.WbSunny
import com.santiagosoler.tallerclase6.model.DestinoColombia

object Repositorio {

    val destinos: List<DestinoColombia> = listOf(
        DestinoColombia(
            id = 1,
            nombre = "Valle de Cocora",
            categoria = "Andes y Café",
            descripcion = "Paisaje nublado famoso por sus imponentes palmas de cera del Quindío, el árbol nacional de Colombia, rodeado de montañas verdes en la cordillera Central.",
            datoExtra = "Sus palmas de cera pueden superar los 60 metros de altura y vivir más de 200 años, siendo las palmas más altas del planeta.",
            ubicacion = "Salento, Quindío",
            icono = Icons.Filled.Park
        ),
        DestinoColombia(
            id = 2,
            nombre = "Parque Nacional Natural Tayrona",
            categoria = "Caribe y Playas",
            descripcion = "Reserva natural donde la selva húmeda de la Sierra Nevada de Santa Marta se encuentra con playas cristalinas y enormes piedras graníticas.",
            datoExtra = "Resguarda vestigios arqueológicos del pueblo Tayrona y playas emblemáticas como Cabo San Juan del Guía y Playa Cristal.",
            ubicacion = "Santa Marta, Magdalena",
            icono = Icons.Filled.BeachAccess
        ),
        DestinoColombia(
            id = 3,
            nombre = "Caño Cristales",
            categoria = "Naturaleza y Ríos",
            descripcion = "Conocido como el río de los cinco colores, sus aguas transparentes dejan ver plantas acuáticas endémicas que tiñen el cauce de tonos rojos, amarillos y verdes.",
            datoExtra = "El color carmesí proviene de la planta acuática Macarenia clavigera, visible especialmente entre junio y noviembre.",
            ubicacion = "La Macarena, Meta",
            icono = Icons.Filled.Water
        ),
        DestinoColombia(
            id = 4,
            nombre = "Villa de Leyva",
            categoria = "Patrimonio Colonial",
            descripcion = "Pueblo patrimonial de arquitectura colonial intacta, calles empedradas, fachadas blancas y museos paleontológicos rodeados de colinas semiáridas.",
            datoExtra = "Su Plaza Mayor, con 14.000 metros cuadrados empedrados, es una de las plazas coloniales más grandes de toda América.",
            ubicacion = "Provincia de Ricaurte, Boyacá",
            icono = Icons.Filled.AccountBalance
        ),
        DestinoColombia(
            id = 5,
            nombre = "Ciudad Perdida (Teyuna)",
            categoria = "Arqueología y Selva",
            descripcion = "Antiguo centro urbano indígena enclavado en lo profundo de la Sierra Nevada, compuesto por más de 160 terrazas circulares de piedra conectadas por caminos ancestrales.",
            datoExtra = "Fue construida alrededor del año 800 d. C., cerca de 650 años antes que Machu Picchu en Perú.",
            ubicacion = "Sierra Nevada, Magdalena",
            icono = Icons.Filled.Terrain
        ),
        DestinoColombia(
            id = 6,
            nombre = "Santuario de Las Lajas",
            categoria = "Patrimonio Colonial",
            descripcion = "Basílica de estilo neogótico edificada directamente sobre el profundo cañón del río Guáitara mediante un monumental puente de piedra de dos arcos.",
            datoExtra = "Su torre principal se eleva a 100 metros desde el fondo del cañón y el diario The Telegraph la destacó entre los templos más bellos del mundo.",
            ubicacion = "Ipiales, Nariño",
            icono = Icons.Filled.Church
        ),
        DestinoColombia(
            id = 7,
            nombre = "Desierto de la Tatacoa",
            categoria = "Naturaleza y Ríos",
            descripcion = "Bosque seco tropical erosionado en laberintos rojizos (El Cuzco) y grises (Los Hoyos), reconocido internacionalmente por sus cielos despejados para astronomía.",
            datoExtra = "Cuenta con certificación Starlight por su baja contaminación lumínica y permite observar constelaciones de ambos hemisferios.",
            ubicacion = "Villavieja, Huila",
            icono = Icons.Filled.WbSunny
        ),
        DestinoColombia(
            id = 8,
            nombre = "Isla de Providencia",
            categoria = "Caribe y Playas",
            descripcion = "Isla caribeña de cultura raizal rodeada por un mar de siete tonalidades turquesa, manglares protegidos y senderos hacia la cima de El Pico.",
            datoExtra = "Forma parte de la Reserva de Biosfera Seaflower y alberga la tercera barrera coralina más extensa del mundo.",
            ubicacion = "Archipiélago de San Andrés y Providencia",
            icono = Icons.Filled.Sailing
        ),
        DestinoColombia(
            id = 9,
            nombre = "Piedra del Peñol y Guatapé",
            categoria = "Andes y Café",
            descripcion = "Monolito gigante de cuarzo, feldespato y mica con vistas panorámicas de 360 grados sobre un laberinto de islas verdes y el colorido pueblo de los zócalos.",
            datoExtra = "Para alcanzar su mirador superior a 220 metros de altura es necesario subir exactamente 740 escalones empotrados en una grieta natural.",
            ubicacion = "Guatapé, Antioquia",
            icono = Icons.Filled.Landscape
        ),
        DestinoColombia(
            id = 10,
            nombre = "Barichara",
            categoria = "Patrimonio Colonial",
            descripcion = "Pueblo construido en piedra amarilla labrada a mano y tapia pisada, con miradores espectaculares sobre el cañón del río Suárez y caminos reales hacia Guane.",
            datoExtra = "Su Camino Real empedrado fue declarado Monumento Nacional y restaurado en el siglo XIX por el ingeniero alemán Geo von Lengerke.",
            ubicacion = "Provincia de Guanentá, Santander",
            icono = Icons.Filled.LocationCity
        ),
        DestinoColombia(
            id = 11,
            nombre = "Cerros de Mavecure",
            categoria = "Arqueología y Selva",
            descripcion = "Conjunto de tres tepuyes monolíticos (Mavecure, Mono y Pajarito) que emergen de la selva amazónica a orillas del río Inírida sobre el escudo Guayanés.",
            datoExtra = "Sus rocas precámbricas tienen más de 1.800 millones de años, convirtiéndolas en algunas de las formaciones geológicas más antiguas de la Tierra.",
            ubicacion = "Inírida, Guainía",
            icono = Icons.Filled.Forest
        ),
        DestinoColombia(
            id = 12,
            nombre = "Páramo de Chingaza",
            categoria = "Naturaleza y Ríos",
            descripcion = "Ecosistema de alta montaña tapizado de frailejones, lagunas glaciares sagradas para el pueblo Muisca y hogar del oso andino de anteojos y el venado cola blanca.",
            datoExtra = "Sus humedales y frailejones capturan el agua de la niebla y abastecen cerca del 80 % del agua potable que consume Bogotá.",
            ubicacion = "Cordillera Oriental, Cundinamarca",
            icono = Icons.Filled.FilterDrama
        ),
        DestinoColombia(
            id = 13,
            nombre = "Salento y Fincas Cafeteras",
            categoria = "Andes y Café",
            descripcion = "Cuna tradicional del Paisaje Cultural Cafetero con balcones multicolores, calle Real artesanal y haciendas donde se cultiva café arábigo suave de montaña.",
            datoExtra = "El Paisaje Cultural Cafetero fue declarado Patrimonio Mundial por la UNESCO en 2011 por su tradición centenaria de cultivo en ladera.",
            ubicacion = "Salento, Quindío",
            icono = Icons.Filled.LocalCafe
        ),
        DestinoColombia(
            id = 14,
            nombre = "Cabo de la Vela",
            categoria = "Caribe y Playas",
            descripcion = "Territorio ancestral Wayúu donde las dunas anaranjadas del desierto guajiro se funden directamente con las aguas ventosas del mar Caribe.",
            datoExtra = "En la lengua wayuunaiki se conoce como Jepirra, lugar sagrado hacia donde viajan los espíritus de los ancestros Wayúu.",
            ubicacion = "Uribia, La Guajira",
            icono = Icons.Filled.Explore
        )
    )

    fun buscarPorId(id: Int): DestinoColombia? {
        return destinos.find { it.id == id }
    }
}
