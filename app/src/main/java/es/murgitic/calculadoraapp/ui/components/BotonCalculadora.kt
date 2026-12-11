package es.murgitic.calculadoraapp.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import es.murgitic.calculadoraapp.ui.preview.PreviewApp
import es.murgitic.calculadoraapp.ui.theme.Dimens

/**
 * Familias de botones del teclado.
 *
 * El tipo no cambia el comportamiento, solo el color. Separar el significado
 * del estilo permite cambiar la paleta en un único sitio y deja la interfaz
 * preparada para que los colores salgan siempre de [MaterialTheme].
 */
enum class TipoBoton {
    /** Dígitos y separador decimal. */
    NUMERO,

    /** Operaciones aritméticas. */
    OPERACION,

    /** Acciones que no son números ni operaciones (`C`, `=`). */
    ACCION
}

/**
 * Botón reutilizable del teclado.
 *
 * Recibe el texto, su familia de color y la acción que debe ejecutar. No sabe
 * qué significa el botón: la pantalla decide si `=` calcula o `C` reinicia.
 * Todos los colores salen de [MaterialTheme], por lo que el botón se adapta al
 * tema claro y oscuro sin código adicional.
 *
 * @param texto Etiqueta visible del botón.
 * @param tipo Familia de color a la que pertenece.
 * @param onClick Acción que se ejecuta al pulsarlo.
 * @param modifier Modificador para tamaño y peso. Permite que el teclado
 *   reparta el ancho entre columnas.
 */
@Composable
fun BotonCalculadora(
    texto: String,
    tipo: TipoBoton,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = when (tipo) {
        TipoBoton.NUMERO -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        TipoBoton.OPERACION -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
        TipoBoton.ACCION -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    }
    Button(
        onClick = onClick,
        modifier = modifier
            .height(Dimens.alturaBoton)
            .testTag("tecla_$texto"),
        shape = MaterialTheme.shapes.medium,
        colors = colores,
        contentPadding = PaddingValues(Dimens.espacioPequeno)
    ) {
        Text(text = texto, style = MaterialTheme.typography.titleLarge, maxLines = 1)
    }
}

/**
 * Previsualización de los tres tipos de botón en tema claro.
 */
@Preview(showBackground = true, name = "BotonesLight", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun BotonesLightPreview() {
    PreviewApp { EjemploBotones() }
}

/**
 * Previsualización de los tres tipos de botón en tema oscuro.
 */
@Preview(showBackground = true, name = "BotonesDark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun BotonesDarkPreview() {
    PreviewApp { EjemploBotones() }
}

@Composable
private fun EjemploBotones() {
    Column {
        BotonCalculadora("7", TipoBoton.NUMERO, onClick = {})
        BotonCalculadora("÷", TipoBoton.OPERACION, onClick = {})
        BotonCalculadora("=", TipoBoton.ACCION, onClick = {})
    }
}
