package com.acfan.md3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

private val Purple = Color(0xFF6750A4)
private val Teal = Color(0xFF006874)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AcFanTheme { AcFanApp() } }
    }
}

@Composable
private fun AcFanTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, secondary = Teal, surface = Color(0xFFFFFBFE)), content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AcFanApp() {
    val api = remember { AcFanApi() }
    var tab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var payload by remember { mutableStateOf<JsonObject?>(null) }
    val scope = rememberCoroutineScope()

    fun load(path: String, params: Map<String, String> = emptyMap()) {
        loading = true; error = null
        api.get(path, params) { result ->
            scope.launch {
                loading = false
                result.onSuccess { payload = it }.onFailure { error = it.message ?: "请求失败" }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AcFan", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { load("search/hot/list") }) { Icon(Icons.Default.Refresh, "刷新") }
                    IconButton(onClick = { }) { Icon(Icons.Default.AccountCircle, "账号") }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf("首页" to Icons.Default.Home, "发现" to Icons.Default.Explore, "我的" to Icons.Default.Person).forEachIndexed { i, item ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i; if (i == 0) load("search/hot/list") }, icon = { Icon(item.second, item.first) }, label = { Text(item.first) })
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { load("search/hot/list") }, icon = { Icon(Icons.Default.Search, null) }, text = { Text("探索") })
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)) {
            item {
                Text("今天想看什么？", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (search.isNotBlank()) {
                            IconButton(onClick = { load("search/keyWord", mapOf("keyword" to search)) }) {
                                Icon(Icons.Default.ArrowForward, null)
                            }
                        }
                    },
                    placeholder = { Text("搜索视频、漫画或作者") }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { load("search/hot/list") }, label = { Text("热搜") }, leadingIcon = { Icon(Icons.Default.Whatshot, null) })
                    AssistChip(onClick = { load("video/list") }, label = { Text("视频") }, leadingIcon = { Icon(Icons.Default.PlayCircle, null) })
                    AssistChip(onClick = { load("community/dynamic/list") }, label = { Text("社区") }, leadingIcon = { Icon(Icons.Default.Forum, null) })
                }
            }
            if (loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            error?.let { msg -> item { Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) { Text(msg, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onErrorContainer) } } }
            payload?.let { data -> item { ResultCard(data) } }
            items(listOf("推荐内容", "热门视频", "漫画精选", "社区动态")) { title -> FeatureCard(title, onClick = { load(if (title.contains("视频")) "video/list" else if (title.contains("漫画")) "comics/other/classList" else if (title.contains("社区")) "community/dynamic/list" else "search/hot/list") }) }
        }
    }
}

@Composable
private fun FeatureCard(title: String, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.elevatedCardElevation(3.dp)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) { Icon(Icons.Default.AutoAwesome, null, Modifier.padding(12.dp), tint = MaterialTheme.colorScheme.primary) }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold); Text("点击加载公开接口内容", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Icon(Icons.Default.ChevronRight, null)
        }
    }
}

@Composable
private fun ResultCard(json: JsonObject) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(16.dp)) {
            Text("接口响应", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(json.get("msg")?.asString ?: "success", color = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(json.get("data")?.toString()?.take(800) ?: "暂无数据", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}
