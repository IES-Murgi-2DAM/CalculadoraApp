package es.murgitic.calculadoraapp.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Medidas compartidas por la interfaz.
 *
 * Centralizar los tamaños evita números mágicos repartidos por los componentes
 * y permite ajustar la separación o la altura táctil en un único sitio.
 *
 * Una altura de 56 dp es un tamaño cómodo para pulsar con el dedo y supera el
 * mínimo táctil recomendado de 48 dp.
 */
object Dimens {
    /** Separación corta entre botones y elementos relacionados (8 dp). */
    val espacioPequeno = 8.dp

    /** Separación estándar entre bloques (16 dp). */
    val espacioMediano = 16.dp

    /** Separación amplia entre el display y el teclado (24 dp). */
    val espacioGrande = 24.dp

    /** Altura de cada tecla para que sea cómoda de pulsar (56 dp). */
    val alturaBoton = 56.dp
}
