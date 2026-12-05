package com.sasha.v57client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

private val navy=Color(0xFF17234A); private val gold=Color(0xFFFFC83D); private val blue=Color(0xFF278BE8)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
 window.decorView.systemUiVisibility=5894 or 1024 or 512
 setContent { ArenaApp() }
 }
}

@Composable fun ArenaApp(){
 var host by remember { mutableStateOf("") }; var port by remember { mutableStateOf("9339") }
 var status by remember { mutableStateOf("Укажи адрес своего сервера") }; var busy by remember { mutableStateOf(false) }
 var screen by remember { mutableStateOf("home") }
 MaterialTheme(colorScheme=darkColorScheme(primary=blue,background=navy)){
  Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF294B89),navy,Color(0xFF10172F)))).padding(22.dp)){
   Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(20.dp)){
    Column(Modifier.weight(1.1f).fillMaxHeight(),verticalArrangement=Arrangement.SpaceBetween){
     Column { Text("V57 ARENA",color=gold,fontSize=38.sp,fontWeight=FontWeight.Black); Text("PRIVATE SERVER CLIENT · ALPHA",color=Color.LightGray,fontSize=11.sp) }
     Column { Text("ГОТОВ К ИГРЕ?",color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Black); Text("Клиент для тестирования подключения к серверу",color=Color(0xFFCFD8F4)); Spacer(Modifier.height(16.dp)); Button(onClick={screen="connect"},colors=ButtonDefaults.buttonColors(containerColor=gold)){Text("ПОДКЛЮЧИТЬСЯ",color=navy,fontWeight=FontWeight.Black)} }
     Text("Alpha 0.1 · игровой протокол ещё не реализован",color=Color.LightGray,fontSize=10.sp)
    }
    Card(Modifier.weight(1f).fillMaxHeight(),shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Color(0xCC101A38))){
     Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
      Text(if(screen=="connect") "ПОДКЛЮЧЕНИЕ" else "ПАНЕЛЬ ИГРОКА",color=gold,fontSize=20.sp,fontWeight=FontWeight.Bold)
      if(screen=="connect"){
       Text("IP или домен сервера"); OutlinedTextField(host,{host=it},singleLine=true,placeholder={Text("game.example.com")},modifier=Modifier.fillMaxWidth())
       Text("TCP-порт"); OutlinedTextField(port,{port=it.filter(Char::isDigit).take(5)},singleLine=true,modifier=Modifier.fillMaxWidth())
       Button(enabled=!busy&&host.isNotBlank()&&port.isNotBlank(),onClick={busy=true;status="Проверяю TCP…"},modifier=Modifier.fillMaxWidth()){Text(if(busy)"ПРОВЕРКА…" else "ПРОВЕРИТЬ СЕРВЕР")}
       LaunchedEffect(busy){if(busy){status=withContext(Dispatchers.IO){try{Socket().use{it.connect(InetSocketAddress(host.trim(),port.toInt()),4000)};"TCP доступен. Это ещё не авторизация игры."}catch(e:Exception){"Ошибка соединения: ${e.message}"}};busy=false}}
       Text(status,color=Color.White)
       TextButton(onClick={screen="home"}){Text("НАЗАД")}
      }else{
       Text("Сервер: не настроен",color=Color.White); Text("Профиль: локальный тестовый",color=Color.LightGray)
       Text("Бой станет доступен после реализации протокола v57.",color=Color.White)
       Button(onClick={screen="connect"},modifier=Modifier.fillMaxWidth()){Text("НАСТРОИТЬ СЕРВЕР")}
      }
     }
    }
   }
  }
 }
}
