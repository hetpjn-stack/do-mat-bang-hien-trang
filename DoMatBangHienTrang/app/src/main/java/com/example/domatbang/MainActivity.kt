package com.example.domatbang

import android.graphics.Bitmap
import android.graphics.Canvas as NativeCanvas
import android.graphics.Paint
import android.graphics.Color as NativeColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { FloorPlanScreen() } }
    }
}

@Composable
private fun FloorPlanScreen() {
    val context = LocalContext.current
    val store = remember { PlanStore(context) }
    var walls by remember { mutableStateOf(listOf(
        WallInput("A",4000.0,100.0,90.0,0.0),
        WallInput("B",3000.0,100.0,90.0,0.0),
        WallInput("C",4000.0,100.0,90.0,0.0),
        WallInput("D",3000.0,100.0,90.0,0.0)
    )) }
    var openings by remember { mutableStateOf(listOf<Opening>()) }
    var selectedWall by remember { mutableStateOf("A") }
    var from by remember { mutableStateOf("500") }
    var width by remember { mutableStateOf("900") }
    var openingLabel by remember { mutableStateOf("Cửa đi") }
    var message by remember { mutableStateOf("") }
    var planName by remember { mutableStateOf("MatBang-01") }
    var geometries by remember { mutableStateOf<List<WallGeometry>>(emptyList()) }
    var error by remember { mutableStateOf("") }

    fun recalc() { try { geometries = FloorPlanEngine.build(walls, openings); error = "" } catch (e: Exception) { error = e.message ?: "Dữ liệu không hợp lệ" } }
    LaunchedEffect(walls, openings) { recalc() }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) runCatching {
            val bitmap = renderPlanBitmap(geometries, 1600, 1200)
            context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
            message = "Đã xuất PNG."
        }.onFailure { message = "Lỗi xuất PNG: ${it.message}" }
    }

    Column(Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState())) {
        Text("ĐO MẶT BẰNG HIỆN TRẠNG", fontSize=22.sp, color=MaterialTheme.colorScheme.primary)
        Text("Nhập tường theo chiều kim đồng hồ • Đơn vị mm", fontSize=13.sp)
        Spacer(Modifier.height(12.dp))
        Text("1. Thông số tường", style=MaterialTheme.typography.titleMedium)
        walls.forEachIndexed { index, wall ->
            Card(Modifier.fillMaxWidth().padding(vertical=4.dp)) {
                Column(Modifier.padding(10.dp)) {
                    Text("Tường ${wall.name}", style=MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        NumberField("Dài", wall.lengthMm.toString(), Modifier.weight(1f)) { v -> walls=walls.toMutableList().also { it[index]=wall.copy(lengthMm=v) } }
                        NumberField("Dày", wall.thicknessMm.toString(), Modifier.weight(1f)) { v -> walls=walls.toMutableList().also { it[index]=wall.copy(thicknessMm=v) } }
                    }
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        NumberField("Góc rẽ °", wall.turnDeg.toString(), Modifier.weight(1f)) { v -> walls=walls.toMutableList().also { it[index]=wall.copy(turnDeg=v) } }
                        NumberField("Lệch cuối +/-", wall.endOffsetMm.toString(), Modifier.weight(1f)) { v -> walls=walls.toMutableList().also { it[index]=wall.copy(endOffsetMm=v) } }
                    }
                }
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Button(onClick={ if(walls.size<12) walls=walls+WallInput(('A'.code+walls.size).toChar().toString(),3000.0,100.0) }) { Text("+ Thêm tường") }
            OutlinedButton(onClick={ if(walls.size>3) walls=walls.dropLast(1) }) { Text("Bớt tường") }
        }
        Divider(Modifier.padding(vertical=12.dp))
        Text("2. Cửa đi / cửa sổ", style=MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            var expanded by remember { mutableStateOf(false) }
            Box(Modifier.weight(1f)) {
                OutlinedButton(onClick={expanded=true}, modifier=Modifier.fillMaxWidth()) { Text("Tường $selectedWall") }
                DropdownMenu(expanded, onDismissRequest={expanded=false}) { walls.forEach { DropdownMenuItem(text={Text("Tường ${it.name}")},onClick={selectedWall=it.name;expanded=false}) } }
            }
            var kind by remember { mutableStateOf(OpeningKind.DOOR) }
            Box(Modifier.weight(1f)) {
                var kindMenu by remember { mutableStateOf(false) }
                OutlinedButton(onClick={kindMenu=true},modifier=Modifier.fillMaxWidth()) { Text(if(kind==OpeningKind.DOOR) "Cửa đi" else "Cửa sổ") }
                DropdownMenu(kindMenu,onDismissRequest={kindMenu=false}) {
                    DropdownMenuItem(text={Text("Cửa đi")},onClick={kind=OpeningKind.DOOR;openingLabel="Cửa đi";kindMenu=false})
                    DropdownMenuItem(text={Text("Cửa sổ")},onClick={kind=OpeningKind.WINDOW;openingLabel="Cửa sổ";kindMenu=false})
                }
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            NumberField("Từ đầu tường",from,Modifier.weight(1f)){from=it.toString()}
            NumberField("Rộng ô mở",width,Modifier.weight(1f)){width=it.toString()}
        }
        Button(onClick={
            val f=from.toDoubleOrNull(); val w=width.toDoubleOrNull(); val wall=walls.firstOrNull{it.name==selectedWall}
            if(f!=null && w!=null && wall!=null && f>=0 && w>0 && f+w<=wall.lengthMm+wall.endOffsetMm) {
                val kind=if(openingLabel=="Cửa sổ") OpeningKind.WINDOW else OpeningKind.DOOR
                openings= openings + Opening(selectedWall,f,w,if(kind==OpeningKind.DOOR)"D${openings.size+1}" else "W${openings.size+1}",kind)
            } else error="Vị trí/rộng ô mở không hợp lệ hoặc vượt chiều dài tường."
        }) { Text("＋ Thêm ô cửa") }
        openings.forEach { o ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                Text("${o.label} • ${o.wallName} • ${o.fromStartMm} + ${o.widthMm} mm")
                TextButton(onClick={openings=openings-o}) { Text("Xóa") }
            }
        }
        Divider(Modifier.padding(vertical=12.dp))
        Text("3. Bản vẽ 2D", style=MaterialTheme.typography.titleMedium)
        if(error.isNotBlank()) Text(error,color=MaterialTheme.colorScheme.error)
        PlanCanvas(geometries, Modifier.fillMaxWidth().height(330.dp))
        Text("Các đoạn tường được tự chia A1/A2… theo vị trí ô cửa. Kích thước tổng và từng đoạn hiển thị trên bản vẽ.",fontSize=12.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(planName,{planName=it},label={Text("Tên bản vẽ")},modifier=Modifier.weight(1f),singleLine=true)
            Button(onClick={store.save(planName,walls,openings);message="Đã lưu offline: $planName"}) { Text("Lưu") }
        }
        Button(onClick={exportLauncher.launch("MatBang.png")},modifier=Modifier.fillMaxWidth()) { Text("Xuất bản vẽ PNG") }
        if(message.isNotBlank()) Text(message,color=MaterialTheme.colorScheme.primary)
        Text("Lưu trữ cục bộ trên thiết bị; không cần Internet.",fontSize=12.sp)
    }
}

@Composable
private fun NumberField(label:String,value:String,modifier:Modifier=Modifier,onValue:(Double)->Unit) {
    OutlinedTextField(value=value,label={Text(label)},modifier=modifier,singleLine=true,
        keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),
        onValueChange={ it.replace(',','.').toDoubleOrNull()?.let(onValue) })
}

@Composable
private fun PlanCanvas(geometries:List<WallGeometry>,modifier:Modifier=Modifier) {
    Canvas(modifier) {
        drawRect(Color(0xFFF8F8F8))
        if(geometries.isEmpty()) return@Canvas
        val xs=geometries.flatMap{listOf(it.start.x,it.end.x)}
        val ys=geometries.flatMap{listOf(it.start.y,it.end.y)}
        val minX=(xs.minOrNull()?:0.0)-500; val maxX=(xs.maxOrNull()?:1.0)+500
        val minY=(ys.minOrNull()?:0.0)-500; val maxY=(ys.maxOrNull()?:1.0)+500
        val scale=min(size.width/(maxX-minX).toFloat(),size.height/(maxY-minY).toFloat())*.78f
        fun pt(p:PointMm)=Offset(size.width/2+(p.x-((minX+maxX)/2)).toFloat()*scale,size.height/2+(p.y-((minY+maxY)/2)).toFloat()*scale)
        val paint=android.graphics.Paint().apply { color=NativeColor.DKGRAY; textSize=26f; textAlign=android.graphics.Paint.Align.CENTER; isAntiAlias=true }
        geometries.forEach { g ->
            val a=pt(g.start); val b=pt(g.end)
            drawLine(Color(0xFF263238),a,b,strokeWidth=max(5f,g.thickness.toFloat()*scale))
            val mid=Offset((a.x+b.x)/2,(a.y+b.y)/2)
            drawContext.canvas.nativeCanvas.drawText("${g.name}: ${g.length.roundToInt()} mm",mid.x,mid.y-12,paint)
            var cumulative=0.0
            g.segments.forEach { seg ->
                val t=(seg.startMm+seg.lengthMm/2)/g.length
                val pos=Offset(a.x+(b.x-a.x)*t.toFloat(),a.y+(b.y-a.y)*t.toFloat())
                val p=android.graphics.Paint(paint).apply { textSize=20f; color=if(seg.opening) NativeColor.BLUE else NativeColor.DKGRAY }
                drawContext.canvas.nativeCanvas.drawText("${seg.label} ${seg.lengthMm.roundToInt()}",pos.x,pos.y+22,p)
            }
        }
    }
}

private fun renderPlanBitmap(gs:List<WallGeometry>,w:Int,h:Int):Bitmap {
    val bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
    val c=NativeCanvas(bmp); c.drawColor(NativeColor.WHITE)
    if(gs.isEmpty()) return bmp
    val xs=gs.flatMap{listOf(it.start.x,it.end.x)}; val ys=gs.flatMap{listOf(it.start.y,it.end.y)}
    val minX=xs.minOrNull()!!; val maxX=xs.maxOrNull()!!; val minY=ys.minOrNull()!!; val maxY=ys.maxOrNull()!!
    val sx=(w-240)/(maxX-minX).coerceAtLeast(1.0); val sy=(h-240)/(maxY-minY).coerceAtLeast(1.0); val s=min(sx,sy).toFloat()
    fun x(v:Double)=120+(v-minX).toFloat()*s
    fun y(v:Double)=120+(v-minY).toFloat()*s
    val line=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=NativeColor.DKGRAY; strokeWidth=9f; style=Paint.Style.STROKE }
    val text=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=NativeColor.BLACK; textSize=26f; textAlign=Paint.Align.CENTER }
    gs.forEach { g ->
        c.drawLine(x(g.start.x),y(g.start.y),x(g.end.x),y(g.end.y),line)
        val mx=(x(g.start.x)+x(g.end.x))/2; val my=(y(g.start.y)+y(g.end.y))/2
        c.drawText("${g.name} ${g.length.roundToInt()} mm",mx,my-20,text)
        g.segments.forEach { seg ->
            val t=((seg.startMm+seg.lengthMm/2)/g.length).toFloat()
            val px=x(g.start.x)+(x(g.end.x)-x(g.start.x))*t
            val py=y(g.start.y)+(y(g.end.y)-y(g.start.y))*t
            c.drawText("${seg.label} ${seg.lengthMm.roundToInt()}",px,py+28,text)
        }
    }
    return bmp
}
