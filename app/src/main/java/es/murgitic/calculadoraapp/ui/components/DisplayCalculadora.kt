package es.murgitic.calculadoraapp.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import es.murgitic.calculadoraapp.R
import es.murgitic.calculadoraapp.ui.preview.PreviewApp
import es.murgitic.calculadoraapp.ui.screens.ErrorCalculadora
import es.murgitic.calculadoraapp.ui.screens.Operacion
import es.murgitic.calculadoraapp.ui.theme.Dimens

/**
 * Zona donde se lee la operación y el resultado.
 *
 * Es un componente **sin estado**: no guarda nada, solo pinta lo que recibe.
 * Recibe los cuatro datos que necesita y ningún objeto de estado completo; así
 * queda claro qué información usa y se puede probar o previsualizar con
 * cualquier combinación.
 *
 * La línea superior muestra la operación pendiente (`12 +`) y la principal el
 * número o el mensaje de error. El `testTag("display")` permite localizar el
 * texto desde las pruebas de interfaz sin depender del texto visible.
 *
 * @param display Número que se está escribiendo o resultado calculado.
 * @param primerOperando Primer número de la operación pendiente, si existe.
 * @param operacion Operación pendiente, si existe.
 * @param error Error que debe sustituir al número, o `null`.
 * @param modifier Modificador que aplica quien usa el componente (tamaño,
 *   pesos, separación...). Se aplica a la `Surface` exterior.
 */
@Composable
fun DisplayCalculadora(
    display: String,
    primerOperando: String?,
    operacion: Operacion?,
    error: ErrorCalculadora?,
    modifier: Modifier = Modifier
) {
    val texto = when (error) {
        ErrorCalculadora.DIVISION_POR_CERO -> stringResource(R.string.error_division_cero)
        ErrorCalculadora.RESULTADO_NO_REPRESENTABLE -> stringResource(R.string.error_resultado)
        null -> display
    }
    val expresion = if (operacion != null && primerOperando != null) {
        "$primerOperando ${operacion.simbolo}"
    } else {
        " "
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(modifier = Modifier.padding(Dimens.espacioMediano)) {
            Text(
                text = expresion,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End
            )
            Text(
                text = texto,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("display"),
                style = if (error == null) MaterialTheme.typography.displaySmall else MaterialTheme.typography.titleLarge,
                color = if (error == null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                textAlign = TextAlign.End,
                maxLines = 2,
                softWrap = true
            )
        }
    }
}

/**
 * Previsualización del display en tema claro con una operación pendiente.
 */
@Preview(showBackground = true, name = "DisplayLight", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun DisplayLightPreview() {
    PreviewApp {
        DisplayCalculadora(
            display = "25.5",
            primerOperando = "12",
            operacion = Operacion.SUMA,
            error = null
        )
    }
}

/**
 * Previsualización del display en tema oscuro mostrando el error de división
 * entre cero, para comprobar el color de error del tema.
 */
@Preview(showBackground = true, name = "DisplayDarkError", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DisplayDarkPreview() {
    PreviewApp {
        DisplayCalculadora(
            display = "0",
            primerOperando = null,
            operacion = null,
            error = ErrorCalculadora.DIVISION_POR_CERO
        )
    }
}
