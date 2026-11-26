package com.example.rutalogcliente.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.rutalogcliente.ui.theme.AzulRuta
import com.example.rutalogcliente.ui.theme.FuenteGuia
import com.example.rutalogcliente.ui.theme.RojoRuta

/** Forma de etiqueta de envío: rectángulo redondeado con dos muescas a los lados, a la altura del corte. */
private class FormaEtiqueta(private val corte: Float, private val radio: Float, private val muesca: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val base = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(radio))) }
        if (corte <= 0f) return Outline.Generic(base)
        val muescas = Path().apply {
            addOval(Rect(-muesca, corte - muesca, muesca, corte + muesca))
            addOval(Rect(size.width - muesca, corte - muesca, size.width + muesca, corte + muesca))
        }
        return Outline.Generic(Path.combine(PathOperation.Difference, base, muescas))
    }
}

/**
 * La guía como una etiqueta de envío de papel: franja con la marca, número de guía, ruta, línea de corte
 * perforada y el QR que escanea el courier. Siempre en blanco, como el papel, también en modo oscuro.
 */
@Composable
fun EtiquetaEnvio(numeroGuia: String, ruta: String, detalle: String?, modifier: Modifier = Modifier) {
    var corte by remember { mutableFloatStateOf(0f) }
    val densidad = LocalDensity.current
    val forma = remember(corte, densidad) {
        with(densidad) { FormaEtiqueta(corte = corte, radio = 18.dp.toPx(), muesca = 12.dp.toPx()) }
    }
    val tinta = Color(0xFF191C1E)
    val gris = Color(0xFF5F6670)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            .background(Color.White)
            .border(1.dp, Color(0xFFDDE3EA), forma)
    ) {
        Column(modifier = Modifier.onGloballyPositioned { corte = it.size.height.toFloat() }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RojoRuta)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "RUTALOG PERÚ",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                Text("GUÍA DE ENVÍO", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelMedium)
            }
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text("N° de guía", color = gris, style = MaterialTheme.typography.labelMedium)
                Text(
                    numeroGuia,
                    color = AzulRuta,
                    fontFamily = FuenteGuia,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(ruta, color = tinta, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                detalle?.let { Text(it, color = gris, style = MaterialTheme.typography.bodySmall) }
            }
        }
        // Línea de corte perforada, entre las dos muescas.
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .padding(horizontal = 18.dp)
        ) {
            drawLine(
                color = Color(0xFFB8C0CA),
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            QrGuia(numeroGuia = numeroGuia, tamano = 170.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Pega esta guía en el paquete o muestra el QR al courier: lo escanea al recogerlo.",
                color = gris,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}
