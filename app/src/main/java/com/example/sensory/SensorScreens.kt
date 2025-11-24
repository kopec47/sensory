package com.example.sensory.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.PI

object SensorScreens {

    @Composable
    fun MainScreen(navController: NavHostController) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "wyprobuj akcelerometr",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Button(
                onClick = { navController.navigate("accelerometer") },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5366A9)),
                modifier = Modifier.width(180.dp).height(40.dp)
            ) {
                Text("Akcelerometr", color = Color.White)
            }
            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "wyprobuj kompas",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Button(
                onClick = { navController.navigate("compass") },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5366A9)),
                modifier = Modifier.width(180.dp).height(40.dp)
            ) {
                Text("Kompas", color = Color.White)
            }
            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "wyprobuj czujnik swiatla",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Button(
                onClick = { navController.navigate("light") },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5366A9)),
                modifier = Modifier.width(180.dp).height(40.dp)
            ) {
                Text("Czujnik światła", color = Color.White)
            }
        }
    }

    @Composable
    fun AccelerometerScreen(navController: NavHostController) {
        val context = LocalContext.current
        val sensorManager =
            remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
        val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
        var values by remember { mutableStateOf(listOf(0f, 0f, 0f)) }

        DisposableEffect(Unit) {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    event?.let { values = it.values.toList() }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_NORMAL
            )
            onDispose { sensorManager.unregisterListener(listener) }
        }

        Box(
            modifier = Modifier.fillMaxSize().padding(32.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Odczyty akcelerometru",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF313348)
                )
                Spacer(Modifier.height(32.dp))
                Canvas(
                    modifier = Modifier.size(140.dp).padding(12.dp)
                ) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val tiltX = values[0].coerceIn(-5f, 5f)
                    val tiltY = values[1].coerceIn(-5f, 5f)
                    val depth = size.minDimension / 2 * 0.7f

                    val dx = tiltX * 8
                    val dy = -tiltY * 8

                    // Cień pod platformą
                    drawOval(
                        color = Color(0xFF2C3E50),
                        topLeft = Offset(center.x - depth + dx, center.y + depth * 0.8f + dy),
                        size = androidx.compose.ui.geometry.Size(depth * 2, depth * 0.3f)
                    )

                    // Platforma 3D
                    drawRoundRect(
                        color = Color(0xFF2980B9),
                        topLeft = Offset(center.x - depth + dx, center.y - depth + dy),
                        size = androidx.compose.ui.geometry.Size(depth * 2, depth * 1.1f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
                    )

                    // Kropka na środku platformy
                    drawCircle(
                        color = Color(0xFFFDFEFE),
                        radius = 18.dp.toPx(),
                        center = Offset(center.x + dx, center.y + dy)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "X: %.2f".format(values[0]),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5366A9)
                )
                Text(
                    "Y: %.2f".format(values[1]),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5366A9)
                )
                Text(
                    "Z: %.2f".format(values[2]),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5366A9)
                )
            }
            FloatingActionButton(
                onClick = { navController.popBackStack("main", false) },
                containerColor = Color(0xFF5366A9),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
            ) {
                Icon(
                    Icons.Filled.Home,
                    contentDescription = "Powrót do ekranu głównego",
                    tint = Color.White
                )
            }
        }
    }

    @Composable
    fun CompassScreen(navController: NavHostController) {
        val context = LocalContext.current
        val sensorManager =
            remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
        val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
        val magnetometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) }
        var accValues by remember { mutableStateOf(FloatArray(3)) }
        var magValues by remember { mutableStateOf(FloatArray(3)) }
        var azimuth by remember { mutableStateOf(0f) }

        DisposableEffect(Unit) {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    event?.let {
                        when (it.sensor.type) {
                            Sensor.TYPE_ACCELEROMETER -> accValues = it.values.clone()
                            Sensor.TYPE_MAGNETIC_FIELD -> magValues = it.values.clone()
                        }
                        val rotationMatrix = FloatArray(9)
                        val orientation = FloatArray(3)
                        if (SensorManager.getRotationMatrix(
                                rotationMatrix,
                                null,
                                accValues,
                                magValues
                            )
                        ) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            if (azimuth < 0) azimuth += 360f
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_NORMAL
            )
            sensorManager.registerListener(
                listener,
                magnetometer,
                SensorManager.SENSOR_DELAY_NORMAL
            )
            onDispose {
                sensorManager.unregisterListener(listener, accelerometer)
                sensorManager.unregisterListener(listener, magnetometer)
            }
        }

        Box(
            modifier = Modifier.fillMaxSize().padding(32.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Kompas",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF313348)
                )
                Spacer(Modifier.height(32.dp))
                Canvas(modifier = Modifier.size(200.dp)) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.minDimension / 2 * 0.85f

                    // Okrąg kompasu
                    drawCircle(
                        Color(0xFF5366A9),
                        radius,
                        center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
                    )
                    // Kierunki świata
                    val directions = listOf("N", "E", "S", "W")
                    directions.forEachIndexed { idx, dir ->
                        val angle = Math.toRadians((idx * 90.0) - 90.0)
                        val dx = center.x + (radius - 22.dp.toPx()) * Math.cos(angle)
                        val dy = center.y + (radius - 22.dp.toPx()) * Math.sin(angle)
                        drawContext.canvas.nativeCanvas.apply {
                            drawText(
                                dir,
                                dx.toFloat(),
                                dy.toFloat() + 12,
                                android.graphics.Paint().apply {
                                    textSize = 32.dp.toPx()
                                    color =
                                        if (dir == "N") android.graphics.Color.RED else android.graphics.Color.DKGRAY
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    isFakeBoldText = true
                                }
                            )
                        }
                    }
                    // Obrót igły
                    rotate(-azimuth, pivot = center) {
                        // Igła północna (czerwona)
                        drawLine(
                            Color.Red,
                            start = center,
                            end = Offset(center.x, center.y - radius + 10.dp.toPx()),
                            strokeWidth = 8.dp.toPx()
                        )
                        // Igła południowa (szara)
                        drawLine(
                            Color.DarkGray,
                            start = center,
                            end = Offset(center.x, center.y + radius - 10.dp.toPx()),
                            strokeWidth = 8.dp.toPx()
                        )
                        // Środek kompasu
                        drawCircle(Color.White, 15.dp.toPx(), center)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Kierunek: %.0f°".format(azimuth),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5366A9)
                )
            }
            FloatingActionButton(
                onClick = { navController.popBackStack("main", false) },
                containerColor = Color(0xFF5366A9),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
            ) {
                Icon(
                    Icons.Filled.Home,
                    contentDescription = "Powrót do ekranu głównego",
                    tint = Color.White
                )
            }
        }
    }


    @Composable
    fun LightSensorScreen(navController: NavHostController) {
        val context = LocalContext.current
        val sensorManager =
            remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
        val light = remember { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }
        var value by remember { mutableStateOf(0f) }

        DisposableEffect(Unit) {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    event?.let { value = it.values[0] }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(listener, light, SensorManager.SENSOR_DELAY_NORMAL)
            onDispose { sensorManager.unregisterListener(listener) }
        }

        val brightness = (1 - (value / 1000f)).coerceIn(0.1f, 1f)
        val sunSize = (value / 8f).coerceIn(32f, 160f) // im więcej lux, tym większe słońce
        val sunColor = Color(1f, 0.85f, brightness) // cieplejszy kolor przy mocnym świetle

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .background(Color(brightness, brightness, brightness))
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Odczyt czujnika światła",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF313348)
                )
                Spacer(Modifier.height(16.dp))
                // Animowane słońce
                Canvas(modifier = Modifier.size(sunSize.dp)) {
                    val center = Offset(size.width / 2, size.height / 2)
                    drawCircle(sunColor, size.minDimension / 2, center)
                    val rays = 10
                    val rayLength = size.minDimension / 2 + 24
                    for (i in 0 until rays) {
                        val angle = (i * 360f / rays).toDouble()
                        val x = center.x + Math.cos(Math.toRadians(angle)) * rayLength
                        val y = center.y + Math.sin(Math.toRadians(angle)) * rayLength
                        drawLine(
                            color = sunColor,
                            start = center,
                            end = Offset(x.toFloat(), y.toFloat()),
                            strokeWidth = 6f
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Lux: %.1f".format(value),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5366A9)
                )
                Spacer(Modifier.height(8.dp))
            }
            FloatingActionButton(
                onClick = { navController.popBackStack("main", false) },
                containerColor = Color(0xFF5366A9),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
            ) {
                Icon(
                    Icons.Filled.Home,
                    contentDescription = "Powrót do ekranu głównego",
                    tint = Color.White
                )
            }
        }
    }
}