package cl.deepsource.horas.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.deepsource.horas.R

/** Marca compartida de DeepSource en Inicio, Login, Perfil y pantallas de flujo.
 * Se mantiene el tamaño iconSize de cada pantalla para no alterar su distribución.
 * El recurso original transparente también está disponible como deepsource_logo_original.
 */
@Composable
fun DsBrandHeader(
    modifier: Modifier = Modifier,
    iconSize: Dp = 38.dp,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.deepsource_logo_light),
            contentDescription = "Logotipo de DeepSource",
            modifier = Modifier.size(iconSize),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = "DEEP",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                letterSpacing = 0.sp,
            )
            Text(
                text = "SOURCE",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                letterSpacing = 0.sp,
            )
        }
    }
}
