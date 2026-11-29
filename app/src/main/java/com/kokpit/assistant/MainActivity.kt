package com.kokpit.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BG = Color(0xFF030914)
private val PANEL = Color(0xFF0B1A2B)
private val BLUE = Color(0xFF19BFFF)
private val WHITE = Color(0xFFF4FAFF)
private val GREY = Color(0xFF9BB3C8)
private enum class Page { HOME, MUSIC, NAVIGATION, AI, WEATHER, HUD }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KokpitApp() }
    }
}

@Composable
fun KokpitApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var previous by remember { mutableStateOf(Page.HOME) }
    var notice by remember { mutableStateOf("Güvenli yolculuklar dilerim.") }

    fun go(next: Page) {
        if (next != page) previous = page
        page = next
    }

    MaterialTheme(colorScheme = darkColorScheme(background = BG, surface = PANEL, primary = BLUE)) {
        Column(Modifier.fillMaxSize().background(BG).padding(12.dp)) {
            Header()
            Spacer(Modifier.height(10.dp))
            when (page) {
                Page.HOME -> HomeScreen(
                    onMusic = { go(Page.MUSIC) },
                    onNavigation = { go(Page.NAVIGATION) },
                    onAI = { go(Page.AI) },
                    onWeather = { go(Page.WEATHER) },
                    onHud = { go(Page.HUD) },
                    notice = notice
                )
                Page.MUSIC -> DetailPage("MÜZİK", "Müzik kontrol alanı", "Müzik sağlayıcısı bağlantısı sonraki aşamada eklenecek.", Icons.Default.MusicNote)
                Page.NAVIGATION -> DetailPage("NAVİGASYON", "Hedefini söyle veya yaz", "Canlı harita ve rota sağlayıcısı sonraki aşamada eklenecek.", Icons.Default.Navigation)
                Page.AI -> DetailPage("YAPAY ZEKÂ ASİSTANI", "Sana nasıl yardımcı olabilirim?", "Türkçe sesli görüşme ve yapay zekâ bağlantısı sonraki aşamada eklenecek.", Icons.Default.AutoAwesome)
                Page.WEATHER -> DetailPage("HAVA DURUMU", "Hava durumu ayrıntıları", "Canlı hava durumu verisi henüz bağlı değil.", Icons.Default.Cloud)
                Page.HUD -> DetailPage("HUD MODU", "Ön cama yansıtma", "HUD/yansıtma uyumluluğu cihaz ve araç donanımına bağlıdır.", Icons.Default.ScreenshotMonitor)
            }
            Spacer(Modifier.height(10.dp))
            NavigationBar(page = page, onBack = {
                page = if (page == Page.HOME) Page.HOME else previous.takeIf { it != page } ?: Page.HOME
            }, onHome = { go(Page.HOME) }, onRecentInfo = { notice = "Son uygulamalar Android'in sistem gezinme alanından açılır." })
        }
    }
}

@Composable
private fun Header() {
    Row(Modifier.fillMaxWidth().background(PANEL, RoundedCornerShape(14.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.DirectionsCar, null, tint = BLUE, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text("KOKPİT", color = WHITE, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text("AKILLI ARAÇ ASİSTANI", color = GREY, fontSize = 9.sp, letterSpacing = 2.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("Bluetooth", color = GREY, fontSize = 10.sp)
            Text("Bağlantı bekleniyor", color = BLUE, fontSize = 11.sp)
        }
    }
}

@Composable
private fun HomeScreen(
    onMusic: () -> Unit, onNavigation: () -> Unit, onAI: () -> Unit,
    onWeather: () -> Unit, onHud: () -> Unit, notice: String
) {
    Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth().background(PANEL, RoundedCornerShape(16.dp)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Mic, null, tint = BLUE, modifier = Modifier.size(34.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Hoş geldin!", color = WHITE, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(notice, color = GREY, fontSize = 12.sp)
            }
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Tile("Navigasyon", "Hedefini söyle…", Icons.Default.Map, onNavigation, Modifier.weight(1f))
                Tile("Müzik", "Şarkılarını yönet", Icons.Default.MusicNote, onMusic, Modifier.weight(1f))
            }
            Column(Modifier.weight(1.35f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFF102943), RoundedCornerShape(18.dp)).padding(12.dp),
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Navigation, null, tint = BLUE, modifier = Modifier.size(42.dp))
                        Text("HARİTA ALANI", color = WHITE, fontWeight = FontWeight.Bold)
                        Text("Canlı navigasyon sonraki aşamada", color = GREY, fontSize = 10.sp)
                    }
                }
                Tile("HUD Modu", "Ön cama yansıt", Icons.Default.Fullscreen, onHud, Modifier.height(76.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Tile("Yapay Zekâ", "Sor, konuş, öğren…", Icons.Default.AutoAwesome, onAI, Modifier.weight(1f))
                Tile("Hava Durumu", "Detayları gör…", Icons.Default.Cloud, onWeather, Modifier.weight(1f))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Tile("112 ACİL", "Arama ekranını açma taslağı", Icons.Default.Call, {}, Modifier.weight(1.2f), danger = true)
            Tile("Araç Modu", "Megane 4 • 2016", Icons.Default.DirectionsCar, {}, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Tile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
                 onClick: () -> Unit, modifier: Modifier = Modifier, danger: Boolean = false) {
    Column(modifier.fillMaxWidth().background(if (danger) Color(0xFF571522) else PANEL, RoundedCornerShape(16.dp))
        .clickable { onClick() }.padding(12.dp), verticalArrangement = Arrangement.Center) {
        Icon(icon, null, tint = if (danger) Color(0xFFFF657A) else BLUE, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(5.dp))
        Text(title, color = WHITE, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(subtitle, color = GREY, fontSize = 10.sp)
    }
}

@Composable
private fun DetailPage(title: String, headline: String, description: String,
                       icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(Modifier.fillMaxWidth().weight(1f).background(PANEL, RoundedCornerShape(18.dp)).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, null, tint = BLUE, modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = BLUE, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(headline, color = WHITE, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = GREY, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        Text("⌂  ANA EKRANA DÖNMEK İÇİN ALTTAKİ EV TUŞUNA DOKUN",
            color = BLUE, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun NavigationBar(page: Page, onBack: () -> Unit, onHome: () -> Unit, onRecentInfo: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(PANEL, RoundedCornerShape(16.dp)).padding(6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        NavKey(Icons.Default.ArrowBack, "GERİ", onBack)
        NavKey(Icons.Default.Home, "ANA EKRAN", onHome, active = page == Page.HOME)
        NavKey(Icons.Default.Apps, "SON UYGULAMALAR", onRecentInfo)
    }
}

@Composable
private fun NavKey(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String,
                   onClick: () -> Unit, active: Boolean = false) {
    Column(Modifier.clickable { onClick() }.padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = if (active) BLUE else WHITE, modifier = Modifier.size(22.dp))
        Text(label, color = if (active) BLUE else GREY, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}
