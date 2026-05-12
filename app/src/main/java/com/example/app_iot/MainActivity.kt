package com.example.app_iot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.app_iot.ui.theme.APP_IOTTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            APP_IOTTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DashboardScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// Data class representing API Response from Cloud
data class DriverStatus(
    val status: String = "AWAKE", // "AWAKE", "DROWSY", "SLEEPING"
    val lastUpdate: String = "Vừa xong",
    val imageUrl: String = "https://images.unsplash.com/photo-1549317661-bd32c8ce0be2?auto=format&fit=crop&q=80&w=800",
    val alertCount: Int = 0
)
@Preview
@Composable
fun DashboardScreen(modifier: Modifier = Modifier) {
    // Trong thực tế, bạn sẽ dùng ViewModel và Retrofit + Coroutines để fetch data mỗi X giây
    var driverStatus by remember { mutableStateOf(DriverStatus()) }

    // Dummy loop giả lập polling data từ Cloud (vd: gọi API lấy status mới nhất)
    LaunchedEffect(Unit) {
        // Ví dụ: while(true) { delay(2000); api.getDriverStatus() }
        while (true) {
            delay(4000)
            val randomStatus = listOf("AWAKE", "DROWSY", "SLEEPING").random()
            driverStatus = driverStatus.copy(
                status = randomStatus,
                alertCount = if (randomStatus != "AWAKE") driverStatus.alertCount + 1 else driverStatus.alertCount
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Hệ thống Bám sát Tài xế",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1976D2),
            modifier = Modifier.padding(bottom = 24.dp, top = 16.dp)
        )

        // 1. Trạng thái Tài xế
        StatusCard(status = driverStatus.status)

        Spacer(modifier = Modifier.height(24.dp))

        // 2. Camera Feed từ Cloud
        CameraFeedCard(imageUrl = driverStatus.imageUrl)

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Thống kê
        StatsCard(alertCount = driverStatus.alertCount, lastUpdate = driverStatus.lastUpdate)
    }
}

@Composable
fun StatusCard(status: String) {
    val (backgroundColor, textColor, statusText) = when (status) {
        "AWAKE" -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Tỉnh Táo")
        "DROWSY" -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Cảnh Báo: Buồn Ngủ")
        "SLEEPING" -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "NGUY HIỂM: NGỦ GỤC!")
        else -> Triple(Color(0xFFE0E0E0), Color.DarkGray, "Mất kết nối")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = statusText,
                color = textColor,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun CameraFeedCard(imageUrl: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Driver Camera Feed",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            // Text Ghi nhận Camera
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Red.copy(alpha = 0.85f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "▶ LIVE CLOUD FRAME",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StatsCard(alertCount: Int, lastUpdate: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(text = "Thống Kê Chuyến Đi", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF424242))
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Số lần cảnh báo:", fontSize = 16.sp, color = Color.Gray)
                Text(text = "$alertCount lần", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Cập nhật cuối:", fontSize = 16.sp, color = Color.Gray)
                Text(text = lastUpdate, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}