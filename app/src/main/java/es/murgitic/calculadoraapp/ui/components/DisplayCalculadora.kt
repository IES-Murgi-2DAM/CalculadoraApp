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
import es.murgitic.calculadoraapp.ui.screens.CalculadoraEstado
import es.murgitic.calculadoraapp.ui.screens.ErrorCalculadora
import es.murgitic.calculadoraapp.ui.screens.Operacion
import es.murgitic.calculadoraapp.ui.theme.Dimens

@Composable
fun DisplayCalculadora(estado: CalculadoraEstado, modifier: Modifier = Modifier) {
    val texto = when (estado.error) {
        ErrorCalculadora.DIVISION_POR_CERO -> stringResource(R.string.error_division_cero)
        ErrorCalculadora.RESULTADO_NO_REPRESENTABLE -> stringResource(R.string.error_resultado)
        null -> estado.display
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(modifier = Modifier.padding(Dimens.espacioMediano)) {
            Text(
                text = estado.operacion?.let { "${estado.primerOperando} ${it.simbolo}" } ?: " ",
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
                style = if (estado.error == null) MaterialTheme.typography.displaySmall else MaterialTheme.typography.titleLarge,
                color = if (estado.error == null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                textAlign = TextAlign.End,
                maxLines = 2,
                softWrap = true
            )
        }
    }
}

@Preview(showBackground = true, name = "DisplayLight", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun DisplayLightPreview() {
    PreviewApp {
        DisplayCalculadora(CalculadoraEstado(display = "25.5", primerOperando = "12", operacion = Operacion.SUMA))
    }
}

@Preview(showBackground = true, name = "DisplayDarkError", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DisplayDarkPreview() {
    PreviewApp {
        DisplayCalculadora(CalculadoraEstado(error = ErrorCalculadora.DIVISION_POR_CERO))
    }
}
