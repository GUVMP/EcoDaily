package com.example.ecodaily.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.tooling.preview.Preview
import com.example.ecodaily.ui.theme.EcoColors
import kotlinx.coroutines.flow.map

@Composable
fun LoginScreen(viewModel: AuthViewModel) {
    LoginContent(onLogin = { viewModel.login(it) })
}

@Composable
fun LoginContent(onLogin: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(EcoColors.GreenDeep, EcoColors.GreenPrimary, EcoColors.GreenMid)))) {
        Box(Modifier.size(300.dp).offset((-80).dp, (-60).dp).clip(CircleShape).background(EcoColors.GreenLight.copy(alpha = 0.18f)))
        Box(Modifier.size(220.dp).align(Alignment.BottomEnd).offset(60.dp, 60.dp).clip(CircleShape).background(EcoColors.GreenDeep.copy(alpha = 0.35f)))

        Column(modifier = Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(modifier = Modifier.size(80.dp).clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomEnd = 32.dp)).background(EcoColors.White.copy(alpha = 0.18f)).border(1.5.dp, EcoColors.White.copy(0.35f), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomEnd = 32.dp)), contentAlignment = Alignment.Center) { Text("🌿", fontSize = 40.sp) }
            Spacer(Modifier.height(10.dp))
            Text("EcoDaily", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = EcoColors.White)
            Text("Cada hábito cuenta.\nEl planeta también.", fontSize = 13.sp, color = EcoColors.TextSubOnGreen, textAlign = TextAlign.Center)

            Spacer(Modifier.height(36.dp))

            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = EcoColors.White), elevation = CardDefaults.cardElevation(12.dp)) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Iniciar sesión", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = EcoColors.TextPrimary)
                    OutlinedTextField(value = email, onValueChange = { email = it; errorMessage = null }, label = { Text("Correo electrónico") }, leadingIcon = { Icon(Icons.Filled.Email, null, tint = EcoColors.GreenPrimary) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it; errorMessage = null }, label = { Text("Contraseña") }, leadingIcon = { Icon(Icons.Filled.Lock, null, tint = EcoColors.GreenPrimary) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                    AnimatedVisibility(visible = errorMessage != null) { Text(errorMessage ?: "", color = EcoColors.ErrorRed, fontSize = 12.sp, fontWeight = FontWeight.Medium) }

                    Button(
                        onClick = {
                            if(email.isBlank() || !email.contains("@")) errorMessage = "Ingresa un correo electrónico válido"
                            else if (password.length < 4) errorMessage = "La contraseña debe ser mayor a 4 caracteres"
                            else { errorMessage = null; onLogin(email) }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = EcoColors.GreenPrimary)
                    ) { Text("Iniciar Sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun DashboardScreenUI(viewModel: DashboardViewModel = viewModel()) {
    val retos by viewModel.retos.collectAsState()
    val totalPoints by viewModel.totalPoints.collectAsState()
    val userName by viewModel.userName.collectAsState()
    DashboardContent(retos, totalPoints, userName, onToggleReto = { id, check -> viewModel.toggleReto(id, check) })
}

@Composable
fun DashboardContent(retos: List<Reto>, totalPoints: Int, userName: String, onToggleReto: (Int, Boolean) -> Unit) {
    val completados = retos.count { it.completado }
    val progress = if (retos.isNotEmpty()) completados / retos.size.toFloat() else 0f

    LazyColumn(modifier = Modifier.fillMaxSize().background(EcoColors.SkyClear), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth().padding(16.dp).shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = EcoColors.GreenPrimary.copy(alpha = 0.25f)), shape = RoundedCornerShape(24.dp)) {
                Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(EcoColors.GreenDeep, EcoColors.GreenPrimary, EcoColors.GreenMid))).padding(20.dp)) {
                    Box(Modifier.size(180.dp).offset(200.dp, (-40).dp).clip(CircleShape).background(EcoColors.GreenLight.copy(0.15f)))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.WbSunny, null, tint = EcoColors.GoldLight, modifier = Modifier.size(14.dp))
                                Text(" Buenos días", fontSize = 12.sp, color = EcoColors.TextSubOnGreen)
                            }
                            Text("¡Hola,\n$userName!", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = EcoColors.TextOnGreen, lineHeight = 26.sp)
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.clip(RoundedCornerShape(12.dp)).background(EcoColors.White.copy(0.12f)).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Bolt, null, tint = EcoColors.GoldAccent, modifier = Modifier.size(16.dp))
                                Text(" $totalPoints EcoPoints", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = EcoColors.GoldLight)
                            }
                        }
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(90.dp)) {
                            CircularProgressIndicator(progress = { 1f }, modifier = Modifier.size(90.dp), color = EcoColors.White.copy(0.15f), strokeWidth = 8.dp)
                            CircularProgressIndicator(progress = { progress }, modifier = Modifier.size(90.dp), color = EcoColors.GoldAccent, strokeWidth = 8.dp, strokeCap = StrokeCap.Round)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${(progress * 100).toInt()}%", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = EcoColors.White)
                                Text("hoy", fontSize = 10.sp, color = EcoColors.TextSubOnGreen)
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Retos de hoy", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EcoColors.TextPrimary)
                    Text("$completados de ${retos.size} completados", fontSize = 12.sp, color = EcoColors.TextSecondary)
                }
            }
        }
        itemsIndexed(retos) { _, reto ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).border(if(reto.completado) 1.5.dp else 1.dp, if(reto.completado) EcoColors.CompletedBorder else EcoColors.Divider, RoundedCornerShape(16.dp)).clickable { onToggleReto(reto.id, !reto.completado) },
                shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if(reto.completado) EcoColors.CompletedBg else EcoColors.White)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(if (reto.completado) EcoColors.GreenSurface else reto.categoria.color.copy(0.12f)), contentAlignment = Alignment.Center) {
                        Icon(reto.categoria.icon, null, tint = if (reto.completado) EcoColors.GreenPrimary else reto.categoria.color)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(reto.titulo, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textDecoration = if(reto.completado) TextDecoration.LineThrough else null)
                        Text(reto.descripcion, fontSize = 12.sp, color = EcoColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("+${reto.puntos} pts", color = EcoColors.GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Checkbox(checked = reto.completado, onCheckedChange = { onToggleReto(reto.id, it) }, colors = CheckboxDefaults.colors(checkedColor = EcoColors.GreenPrimary))
                }
            }
        }
    }
}

@Composable
fun ComunidadScreenUI(viewModel: ComunidadViewModel = viewModel()) {
    val ranking by viewModel.ranking.collectAsState()
    ComunidadContent(ranking)
}

@Composable
fun ComunidadContent(ranking: List<RankingEntry>) {
    Column(modifier = Modifier.fillMaxSize().background(EcoColors.SkyClear)) {
        Box(modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(EcoColors.GreenPrimary, EcoColors.GreenLight))).padding(20.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("🌍 Comunidad Verde", color = EcoColors.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                val yo = ranking.find { it.esUsuarioActual }
                if (yo != null) {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = EcoColors.White)) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp).background(EcoColors.GoldLight, CircleShape)) { Text("#${ranking.indexOf(yo) + 1}", fontWeight = FontWeight.Black, fontSize = 18.sp) }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Tu posición actual", color = EcoColors.TextSecondary, fontSize = 12.sp)
                                Text("${yo.ecoPoints} EcoPoints", color = EcoColors.GreenPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(ranking) { index, user ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = if (user.esUsuarioActual) EcoColors.GreenSurface else EcoColors.White),
                    border = if (user.esUsuarioActual) BorderStroke(1.5.dp, EcoColors.GreenLight) else null
                ) {
                    Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}", fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp).background(if (user.esUsuarioActual) EcoColors.GreenLight else Color.LightGray, CircleShape)) { Icon(Icons.Filled.Person, null, tint = EcoColors.White) }
                        Spacer(Modifier.width(12.dp))
                        Text(user.nombre, fontWeight = if (user.esUsuarioActual) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f))
                        Text("${user.ecoPoints} pts", fontWeight = FontWeight.Bold, color = if(user.esUsuarioActual) EcoColors.GreenPrimary else EcoColors.TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun ImpactoScreenUI() {
    val ctx = LocalContext.current
    val totalWater by remember { ctx.dataStore.data.map { it[PrefKeys.TOTAL_WATER] ?: 0 } }.collectAsState(initial = 0)
    val totalCo2 by remember { ctx.dataStore.data.map { it[PrefKeys.TOTAL_CO2] ?: 0 } }.collectAsState(initial = 0)
    val totalWaste by remember { ctx.dataStore.data.map { it[PrefKeys.TOTAL_WASTE] ?: 0 } }.collectAsState(initial = 0)
    ImpactoContent(totalWater, totalCo2, totalWaste)
}

@Composable
fun ImpactoContent(totalWater: Int, totalCo2: Int, totalWaste: Int) {
    Column(modifier = Modifier.fillMaxSize().background(EcoColors.SkyClear)) {
        Box(modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(EcoColors.GreenPrimary, EcoColors.GreenLight))).padding(24.dp)) {
            Text("🌱 Tu Impacto Ambiental", color = EcoColors.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { ImpactCardReal("💧", "Agua ahorrada", totalWater, "Litros", (totalWater / 150f).coerceAtMost(1f), "Meta: 150 L") }
            item { ImpactCardReal("💨", "CO₂ evitado", totalCo2, "Kg", (totalCo2 / 20f).coerceAtMost(1f), "Meta: 20 Kg") }
            item { ImpactCardReal("♻️", "Residuos", totalWaste, "Kg", (totalWaste / 10f).coerceAtMost(1f), "Meta: 10 Kg") }
        }
    }
}

@Composable
fun ImpactCardReal(emoji: String, label: String, value: Int, unit: String, progress: Float, goalLabel: String) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = EcoColors.White)) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 30.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(label, color = EcoColors.TextSecondary, fontSize = 13.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$value", fontWeight = FontWeight.Black, fontSize = 28.sp)
                        Text(" $unit", color = EcoColors.TextSecondary, fontSize = 14.sp)
                    }
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
                    CircularProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxSize(), color = EcoColors.GreenPrimary, trackColor = EcoColors.GreenSurface, strokeWidth = 5.dp)
                    Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(goalLabel, color = EcoColors.TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 4.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = EcoColors.GreenPrimary, trackColor = EcoColors.GreenSurface)
        }
    }
}

@Composable
fun PerfilScreenUI(authViewModel: AuthViewModel) {
    val ctx = LocalContext.current
    val totalPoints by remember { ctx.dataStore.data.map { it[PrefKeys.TOTAL_POINTS] ?: 0 } }.collectAsState(initial = 0)
    val userName by remember { ctx.dataStore.data.map { it[PrefKeys.USERNAME] ?: "" } }.collectAsState(initial = "")
    PerfilContent(totalPoints, userName, onLogout = { authViewModel.logout() })
}

@Composable
fun PerfilContent(totalPoints: Int, userName: String, onLogout: () -> Unit) {
    val achievements = listOf(
        Achievement(Icons.Filled.Recycling, "Maestro", "Reciclaste 10 Kg", totalPoints >= 80),
        Achievement(Icons.Filled.WaterDrop, "Guardián", "Ahorraste 1,000 L", totalPoints >= 100),
        Achievement(Icons.Filled.EnergySavingsLeaf, "Energía", "0 huella", totalPoints >= 200),
        Achievement(Icons.Filled.EmojiNature, "Explorador", "30 hábitos", totalPoints >= 500)
    )

    Column(modifier = Modifier.fillMaxSize().background(EcoColors.SkyClear)) {
        Box(modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(EcoColors.GreenPrimary, EcoColors.GreenLight))).padding(28.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp).background(EcoColors.GreenSurface, CircleShape)) { Icon(Icons.Filled.Person, null, tint = EcoColors.GreenPrimary, modifier = Modifier.size(50.dp)) }
                Spacer(Modifier.height(12.dp))
                Text(userName, color = EcoColors.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$totalPoints", color = EcoColors.White, fontWeight = FontWeight.Black, fontSize = 20.sp); Text("EcoPoints", color = EcoColors.White.copy(0.8f)) }
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = onLogout, colors = ButtonDefaults.buttonColors(containerColor = EcoColors.White, contentColor = EcoColors.ErrorRed)) { Text("Cerrar Sesión") }
            }
        }
        LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(achievements) { a ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if (a.unlocked) EcoColors.White else Color(0xFFEEEEEE)), modifier = Modifier.alpha(if(a.unlocked) 1f else 0.5f)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(14.dp).fillMaxWidth()) {
                        Icon(a.icon, null, tint = if(a.unlocked) EcoColors.GreenPrimary else Color.Gray, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(a.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// PREVIEWS
// ─────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    MaterialTheme { LoginContent(onLogin = {}) }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    val mockRetos = listOf(
        Reto(1, "Ducha corta", "Reduce el agua", 100, RetoCategory.AGUA, false)
    )
    MaterialTheme {
        DashboardContent(mockRetos, 1500, "Usuario Pro") { _, _ -> }
    }
}

@Preview(showBackground = true)
@Composable
fun ComunidadPreview() {
    val mockRanking = listOf(
        RankingEntry("1", "Ana", 3000, "🥇"),
        RankingEntry("me", "Tú", 2500, "🥈", true)
    )
    MaterialTheme { ComunidadContent(mockRanking) }
}

@Preview(showBackground = true)
@Composable
fun ImpactoPreview() {
    MaterialTheme { ImpactoContent(120, 15, 8) }
}

@Preview(showBackground = true)
@Composable
fun PerfilPreview() {
    MaterialTheme { PerfilContent(250, "Eco Guerrero", {}) }
}