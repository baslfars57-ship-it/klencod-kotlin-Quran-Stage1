package com.max.quran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.LocalContext
import android.content.Context

class MainActivity:ComponentActivity(){ override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);QuranData.load(this);setContent{QuranUI()}} }

@Composable fun QuranUI(){
 val context= LocalContext.current
 val prefs=context.getSharedPreferences("quran",Context.MODE_PRIVATE)
 var dark by remember { mutableStateOf(prefs.getBoolean("dark",false)) }
 var screen by remember{mutableStateOf("home")}; var selected by remember{mutableIntStateOf(prefs.getInt("lastSurah",1))}; var lastAyah by remember{mutableIntStateOf(prefs.getInt("lastAyah",1))}
 var query by remember{mutableStateOf("")}; val bookmarks= remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("bookmarks", emptySet())?:emptySet()) } }
 val bg=if(dark) Color(0xFF101411) else Color(0xFFF6F7F2); val card=if(dark)Color(0xFF1D2520) else Color.White; val ink=if(dark)Color(0xFFE7EEE8) else Color(0xFF17231A); val green=Color(0xFF397B53)
 MaterialTheme(colorScheme=if(dark)darkColorScheme(primary=green,background=bg,surface=card) else lightColorScheme(primary=green,background=bg,surface=card)) {
  Scaffold(containerColor=bg,bottomBar={NavigationBar(containerColor=card){NavigationBarItem(screen=="home",{screen="home"},icon={Icon(Icons.Default.MenuBook,null)},label={Text("السور")});NavigationBarItem(screen=="marks",{screen="marks"},icon={Icon(Icons.Default.Bookmark,null)},label={Text("العلامات")});NavigationBarItem(screen=="settings",{screen="settings"},icon={Icon(Icons.Default.Settings,null)},label={Text("الإعدادات")})}}){pad->
   Column(Modifier.fillMaxSize().padding(pad)){
    Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically){Text("القرآن الكريم",Modifier.weight(1f),fontSize=23.sp,fontWeight=FontWeight.Bold,color=ink);IconButton(onClick={dark=!dark;prefs.edit().putBoolean("dark",dark).apply()}){Icon(if(dark)Icons.Default.LightMode else Icons.Default.DarkMode,null,tint=ink)}}
    when(screen){"home"->{ if(query.isNotEmpty()){}; Text("اقرأ بتأنٍ وطمأنينة",Modifier.padding(horizontal=18.dp),color=ink); Card(Modifier.fillMaxWidth().padding(14.dp).clickable{screen="reader";selected=prefs.getInt("lastSurah",1);lastAyah=prefs.getInt("lastAyah",1)},colors=CardDefaults.cardColors(containerColor=green),shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(18.dp)){Text("متابعة القراءة",color=Color.White,fontWeight=FontWeight.Bold,fontSize=18.sp);Text("${QuranData.names[selected-1]} • الآية $lastAyah",color=Color.White)}}
      OutlinedTextField(query,{query=it},Modifier.fillMaxWidth().padding(horizontal=14.dp),placeholder={Text("ابحث عن سورة")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true)
      LazyColumn{items((1..114).filter{QuranData.names[it-1].contains(query,true)}){s->Card(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=4.dp).clickable{selected=s;lastAyah=1;screen="reader"},colors=CardDefaults.cardColors(containerColor=card),shape=RoundedCornerShape(16.dp)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Text("$s",color=green,fontWeight=FontWeight.Bold,modifier=Modifier.width(38.dp));Column(Modifier.weight(1f)){Text(QuranData.names[s-1],fontSize=18.sp,color=ink,fontWeight=FontWeight.SemiBold);Text("${QuranData.bySurah(s).size} آية",fontSize=12.sp,color=ink.copy(alpha=.65f))};Text("❯",color=green)}}} }
     }
     "reader"->{val list=QuranData.bySurah(selected); Row(Modifier.fillMaxWidth().padding(horizontal=14.dp),verticalAlignment=Alignment.CenterVertically){IconButton(onClick={screen="home"}){Icon(Icons.Default.ArrowBack,null,tint=ink)};Text(QuranData.names[selected-1],Modifier.weight(1f),fontSize=20.sp,color=ink,fontWeight=FontWeight.Bold);IconButton(onClick={selected=(selected%114)+1;lastAyah=1}){Icon(Icons.Default.SkipNext,null,tint=green)}}; LazyColumn{items(list){v->val key="${v.surah}:${v.number}";Card(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=5.dp),colors=CardDefaults.cardColors(containerColor=card),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(16.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text("${v.number}",color=green,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));IconButton(onClick={if(bookmarks.contains(key))bookmarks.remove(key)else bookmarks.add(key);prefs.edit().putStringSet("bookmarks",bookmarks.toSet()).apply()}){Icon(if(bookmarks.contains(key))Icons.Default.Bookmark else Icons.Default.BookmarkBorder,null,tint=green)}};Text(v.text,Modifier.fillMaxWidth().clickable{lastAyah=v.number;prefs.edit().putInt("lastSurah",selected).putInt("lastAyah",lastAyah).apply()}.padding(vertical=8.dp),fontSize=25.sp,lineHeight=44.sp,color=ink,textAlign=TextAlign.Right);Text("اضغط على الآية لحفظ موضع القراءة",fontSize=11.sp,color=ink.copy(alpha=.5f))}}} } }
     "marks"->{Text("الآيات المحفوظة",Modifier.padding(16.dp),fontSize=20.sp,color=ink,fontWeight=FontWeight.Bold);LazyColumn{items(bookmarks.toList()){key->val parts=key.split(":");val s=parts[0].toInt();val a=parts[1].toInt();val verse=QuranData.bySurah(s).getOrNull(a-1);if(verse!=null)Card(Modifier.fillMaxWidth().padding(10.dp).clickable{selected=s;lastAyah=a;screen="reader"},colors=CardDefaults.cardColors(containerColor=card)){Column(Modifier.padding(15.dp)){Text("${QuranData.names[s-1]} — آية $a",color=green);Text(verse.text,Modifier.fillMaxWidth(),textAlign=TextAlign.Right,fontSize=22.sp,color=ink)}}}} }
     "settings"->{Column(Modifier.padding(18.dp)){Text("الإعدادات",fontSize=22.sp,color=ink,fontWeight=FontWeight.Bold);Spacer(Modifier.height(20.dp));Row(verticalAlignment=Alignment.CenterVertically){Text("الوضع الليلي",Modifier.weight(1f),color=ink);Switch(dark,{dark=it;prefs.edit().putBoolean("dark",it).apply()})};Spacer(Modifier.height(24.dp));Text("القرآن — المرحلة الأولى",color=ink);Text("قراءة القرآن، حفظ موضع القراءة والعلامات المرجعية. يعمل دون اتصال بعد التثبيت.",color=ink.copy(alpha=.7f))} }
    }
   }
  }
 }
}