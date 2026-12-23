package com.example.karyawanku.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.ui.theme.KaryawankuTheme
import com.example.karyawanku.ui.theme.PrimaryBlue

// Logo aplikasi KaryawanKu
@Composable
fun KaryawanKuLogo(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White
) {
    Canvas(
        modifier = modifier
            .size(84.dp)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(22.dp)
            )
            .padding(20.dp)
    ) {
        val lebar = size.width
        val tinggi = size.height

        drawLine(
            color = PrimaryBlue,
            start = Offset(lebar * 0.15f, tinggi * 0.50f),
            end = Offset(lebar * 0.38f, tinggi * 0.73f),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawLine(
            color = PrimaryBlue,
            start = Offset(lebar * 0.38f, tinggi * 0.73f),
            end = Offset(lebar * 0.85f, tinggi * 0.26f),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

// Tampilan awal aplikasi
@Composable
fun SplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBlue)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        KaryawanKuLogo()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "KaryawanKu",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Memeriksa sesi...",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        LinearProgressIndicator(
            modifier = Modifier
                .width(76.dp)
                .height(3.dp),
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.4f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    KaryawankuTheme {
        SplashScreen()
    }
}