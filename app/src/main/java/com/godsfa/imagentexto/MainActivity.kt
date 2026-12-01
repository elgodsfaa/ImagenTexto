package com.godsfa.imagentexto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.godsfa.imagentexto.ui.theme.ImagenTextoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppImagenTexto()
        }
    }
}
@Composable
fun AppImagenTexto() {
    val ColorSaver = Saver<Color, Int>(
        save = {it.toArgb()}
        , restore = {Color(it)}
    )
    val OffsetSaver = listSaver<Offset, Float> (
        save = { listOf(it.x, it.y) },
        restore = { Offset(it[0], it[1]) }
    )
    //var colorFondo by remember {mutableStateOf( Color.Red)}
    var colorFondo by rememberSaveable(stateSaver = ColorSaver) {mutableStateOf( Color.Red)}
    //var posicionTexto by remember{ mutableStateOf(Offset(0f,0f)) }
    var posicionTexto by rememberSaveable(stateSaver = OffsetSaver) { mutableStateOf(Offset(0f,0f)) }
    var anchoPantalla by remember{ mutableStateOf(0f)}
    var altoPantalla by remember{ mutableStateOf(0f)}
    var anchoTexto by remember{ mutableStateOf(0f)}
    var altoTexto by remember{ mutableStateOf(0f)}

    Box(modifier = Modifier
        .fillMaxSize()
        .padding(30.dp)
        .background(colorFondo)
        .onGloballyPositioned { coordinates ->
            anchoPantalla = coordinates.size.width.toFloat()
            altoPantalla = coordinates.size.height.toFloat()


        }
    ) {
        Button(
            onClick = {colorFondo = colorAleatorio()}
            ,modifier = Modifier.align(Alignment.TopEnd)
        ) {

            Text(text = "Cambiar Color Fondo"
                 ,color = Color.Red

            )
        }
        /*Image(
            painter = painterResource(id = R.drawable.gta6)
            ,contentDescription = "Imagen De Gta"
            ,modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize()
        )*/
        imagenInteractiva()
        //Offset : clase que represeta el desplazamiento bidimensional (x, y) Float
        //pointerInput: funcion de extension  de modifier que detecta eventos o gestos del usuario
        //Usuario, por ejemplo clicks, arrastres...
        //DetectDragGestures: funcion de extension de pointerInput (change: estado actual)
        //dragAmount: cantidad de desplazamiento o arrastre

        Text(text = "El mejor juego del año"
            , color = Color.Green
            , fontSize = 20.sp
            ,textAlign = TextAlign.Center
            , modifier = Modifier
                .offset{
                    IntOffset(posicionTexto.x.toInt(), posicionTexto.y.toInt())
                }

                .onGloballyPositioned { coordinates ->
                    anchoTexto = coordinates.size.width.toFloat()
                    altoTexto = coordinates.size.height.toFloat()
                    //centramos el elemento texto
                    if (posicionTexto == Offset(0f, 0f)) {
                        posicionTexto =

                            Offset(anchoPantalla - anchoTexto / 2, (altoPantalla - altoTexto) / 2)
                    }
                }
                .pointerInput(Unit){
                    detectDragGestures { change, dragAmount ->
                        change.consume()//para que no se activen otros eventos
                        posicionTexto = Offset(
                            posicionTexto.x + dragAmount.x,
                            posicionTexto.y + dragAmount.y
                        )
                    }
                }

        )
    }
}

@Composable
fun imagenInteractiva() {
    //creamos variable para la escala de la imagen (1f es la escala normal)
    var escala by remember { mutableStateOf(1f) }
    //creamos variable para la posicion de la imagen
    var posicion by remember { mutableStateOf(Offset.Zero) }
    //para habilitar gestoa tactiles usamos la funcion detectTransformGestures
    var rotacion by remember { mutableStateOf(0f) }
    Box(modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit){
        detectTransformGestures { _, desplazamiento, zoom, rotacionAngulo ->
            escala *= zoom //aplicar el zoom actualizando la escla
            posicion += desplazamiento //aplicar el desplazamiento actualizando la posicion
            rotacion += rotacionAngulo //no la usamos
            }
        }
        , contentAlignment = Alignment.Center)
    {
        Image(
            painter = painterResource(id = R.drawable.gta6)
            ,contentDescription = "Imagen De Gta"
            ,modifier = Modifier
                .graphicsLayer(
                    scaleX = escala.coerceIn(0.5f, 4f), //establecer limites de escala de la x
                    scaleY = escala.coerceIn(0.5f, 3f),//establecer limites de escala de la y
                    translationX = posicion.x, //desplazamiento en x
                    translationY = posicion.y, //desplazamiento en y
                    rotationZ = rotacion //rotacion de la imagen sobre eje z
                )
        )

    }
}
@Composable

@Preview
fun  ImagenTextoPreview(){
    AppImagenTexto()

}


fun colorAleatorio():Color{
    val rojo = kotlin.random.Random.nextFloat()
    val verde = kotlin.random.Random.nextFloat()
    val azul = kotlin.random.Random.nextFloat()
    //val rojo = (0..255).random()
    return Color(rojo, verde, azul)
}

