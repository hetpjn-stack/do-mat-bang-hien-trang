package com.example.domatbang

import android.graphics.Bitmap
import android.graphics.Canvas as BitmapCanvas
import android.graphics.Paint
import android.graphics.Color as AColor
import android.graphics.Path
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path as ComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

private val Navy=Color(0xFF102B52)
private val Blue=Color(0xFF1768B5)
private val Pale=Color(0xFFF1F5FB)
private val Ink=Color(0xFF18202A)

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState); setContent { MaterialTheme(colorScheme=lightColorScheme(primary=Blue,background=Color.White)) { FloorPlanApp() } }}
}

@Composable
private fun FloorPlanApp(){
    val context= LocalContext.current
    val repo= remember { PlanRepository(context) }
    var walls by remember { mutableStateOf(listOf(
        WallDraft("A",listOf(400.0,2900.0),listOf(OpeningDraft(OpeningType.DOOR,900.0))),
        WallDraft("B",listOf(3600.0), emptyList()),
        WallDraft("C",listOf(1200.0,1600.0), emptyList()),
        WallDraft("D",listOf(3600.0), emptyList())
    )) }
    var selected by remember { mutableIntStateOf(0) }
    var planName by remember { mutableStateOf("MatBang-01") }
    var status by remember { mutableStateOf("") }
    var showLoad by remember { mutableStateOf(false) }
    var savedNames by remember { mutableStateOf(repo.names()) }
    val geometry= remember(walls){PlanGeometry.walls(walls)}
    val exporter= rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")){ uri->
        if(uri!=null) runCatching {
            val bmp=drawBitmap(walls,geometry,1800,1400)
            context.contentResolver.openOutputStream(uri)?.use{bmp.compress(Bitmap.CompressFormat.PNG,100,it)}
            status="Đã xuất bản vẽ PNG."
        }.onFailure{status="Không xuất được PNG: ${it.message}"}
    }
    Column(Modifier.fillMaxSize().background(Navy)) {
        Column(Modifier.fillMaxWidth().padding(top=12.dp,bottom=12.dp),horizontalAlignment=Alignment.CenterHorizontally){
            Text("ĐI ĐO VẪN",fontSize=27.sp,fontWeight=FontWeight.Bold,color=Color.White)
            Text("GHI GIẤY?",fontSize=27.sp,fontWeight=FontWeight.Bold,color=Color.White)
        }
        Column(Modifier.fillMaxSize().background(Color.White, RoundedCornerShape(topStart=18.dp,topEnd=18.dp)).verticalScroll(rememberScrollState()).padding(horizontal=14.dp)) {
            Spacer(Modifier.height(12.dp))
            FloorPlanPreview(walls,geometry,Modifier.fillMaxWidth().height(370.dp))
            Text("Bản vẽ cập nhật trực tiếp theo số đo",color=Blue,fontSize=12.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=6.dp,bottom=12.dp))
            walls.forEachIndexed { index,w ->
                WallEditorCard(w,index,selected==index,
                    onSelect={selected=index},
                    onChange={nw->walls=walls.toMutableList().also{it[index]=nw}},
                    onAddDoor={walls=addOpening(walls,index,OpeningType.DOOR)},
                    onAddWindow={walls=addOpening(walls,index,OpeningType.WINDOW)})
            }
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()){
                OutlinedButton(onClick={if(walls.size<8) walls=walls+WallDraft(('A'.code+walls.size).toChar().toString(),listOf(3000.0),emptyList())},modifier=Modifier.weight(1f)){Text("+ Thêm tường")}
                OutlinedButton(onClick={if(walls.size>3)walls=walls.dropLast(1)},modifier=Modifier.weight(1f)){Text("− Bớt tường")}
            }
            Spacer(Modifier.height(14.dp))
            Text("Ổ điện, đèn, chi tiết trên tường ${walls.getOrNull(selected)?.name ?: "A"}",fontWeight=FontWeight.Bold,fontSize=17.sp,color=Ink)
            Text("Chọn tường đang tô xanh trên sơ đồ, sau đó thêm vị trí chi tiết.",fontSize=13.sp,color=Color.DarkGray)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){ listOf("Ổ điện","Công tắc","Đèn").forEach{var ignored by remember{mutableStateOf(false)}; OutlinedButton(onClick={status="Đã chọn công cụ $it. Chạm lên tường để đặt vị trí."}){Text("+ $it")} } }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(planName,{planName=it},label={Text("Tên bản vẽ")},modifier=Modifier.fillMaxWidth(),singleLine=true)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()){
                Button(onClick={repo.save(planName,walls);savedNames=repo.names();status="Đã lưu bản vẽ offline."},modifier=Modifier.weight(1f)){Text("Lưu bản vẽ")}
                OutlinedButton(onClick={savedNames=repo.names();showLoad=true},modifier=Modifier.weight(1f)){Text("Mở bản vẽ")}
            }
            Button(onClick={exporter.launch("$planName.png")},modifier=Modifier.fillMaxWidth()){Text("Xuất bản vẽ PNG")}
            if(status.isNotBlank()) Text(status,color=Blue,modifier=Modifier.padding(8.dp))
            Spacer(Modifier.height(28.dp))
        }
    }
    if(showLoad) AlertDialog(onDismissRequest={showLoad=false},title={Text("Bản vẽ đã lưu")},text={
        Column(Modifier.heightIn(max=350.dp).verticalScroll(rememberScrollState())){
            if(savedNames.isEmpty()) Text("Chưa có bản vẽ nào.")
            savedNames.forEach { n->TextButton(onClick={repo.load(n)?.let{walls=it;planName=n;selected=0;status="Đã mở $n"};showLoad=false}){Text(n)} }
        }
    },confirmButton={TextButton(onClick={showLoad=false}){Text("Đóng")}})
}

private fun addOpening(all:List<WallDraft>,index:Int,type:OpeningType):List<WallDraft>{
    val w=all[index]
    // Insert an opening after the first measured wall segment; add a new trailing segment.
    val opens=w.openings.toMutableList(); val pieces=w.piecesMm.toMutableList()
    if(pieces.size<=opens.size) pieces.add(0.0)
    opens.add(OpeningDraft(type,if(type==OpeningType.DOOR)900.0 else 1200.0))
    pieces.add(3000.0)
    return all.toMutableList().also{it[index]=w.copy(piecesMm=pieces,openings=opens)}
}

@Composable
private fun WallEditorCard(w:WallDraft,index:Int,selected:Boolean,onSelect:()->Unit,onChange:(WallDraft)->Unit,onAddDoor:()->Unit,onAddWindow:()->Unit){
    Card(Modifier.fillMaxWidth().padding(bottom=12.dp).clickable{onSelect()},colors=CardDefaults.cardColors(containerColor=if(selected) Color(0xFFF0F6FF) else Color.White),border=androidx.compose.foundation.BorderStroke(if(selected)2.dp else 1.dp,if(selected)Blue else Color(0xFF252525)),shape=RoundedCornerShape(14.dp)){
        Column(Modifier.padding(14.dp)) {
            Text("Tường ${w.name}",fontSize=21.sp,fontWeight=FontWeight.Bold,color=Ink)
            Text(if(index==0)"khoảng 3/4 · đo theo chiều kim đồng hồ" else "đo theo chiều kim đồng hồ",fontSize=13.sp,color=Color.Gray,modifier=Modifier.padding(top=3.dp,bottom=12.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                Column(Modifier.weight(1f)){Text("Dài (mm)",color=Color.Gray,fontSize=14.sp); ReadoutField(w.lengthMm.toLong().toString(),{ },true)}
                Column(Modifier.weight(1f)){Text("Dày tường này (nếu khác)",color=Color.Gray,fontSize=14.sp); EditField(if(w.thicknessMm==100.0)"" else w.thicknessMm.toString(),"theo phòng",Modifier.fillMaxWidth()){v->onChange(w.copy(thicknessMm=v.toDoubleOrNull()?:100.0))}}
            }
            Row(horizontalArrangement=Arrangement.spacedBy(10.dp),modifier=Modifier.padding(top=10.dp)){
                Column(Modifier.weight(1f)){Text("Hết tường này thì",fontSize=14.sp,color=Color.Gray); var expanded by remember{mutableStateOf(false)}
                    Box{OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth()){Text(w.turnMode,fontSize=12.sp)};DropdownMenu(expanded,{expanded=false}){listOf("Rẽ phải 90°","Rẽ trái 90°","Góc tùy chỉnh").forEach{DropdownMenuItem(text={Text(it)},onClick={onChange(w.copy(turnMode=it));expanded=false})}}}
                }
                Column(Modifier.weight(1f)){Text("Tường méo: cuối lệch (mm)",fontSize=14.sp,color=Color.Gray);EditField(w.crookedMm.toString(),"0",Modifier.fillMaxWidth()){v->onChange(w.copy(crookedMm=v.toDoubleOrNull()?:0.0))}}
            }
            if(w.turnMode=="Góc tùy chỉnh") EditField(w.customTurnDeg.toString(),"Góc rẽ (độ)",Modifier.fillMaxWidth()){v->onChange(w.copy(customTurnDeg=v.toDoubleOrNull()?:90.0))}
            Text("Tường không thẳng góc: nhập số cuối tường lệch so với vuông, vd 200 = lệch vào trong 20 phân, -200 = lệch ra ngoài. Để trống nếu tường vuông.",fontSize=13.sp,color=Color.Gray,modifier=Modifier.padding(vertical=10.dp))
            Text("Đo từng khúc tường ${w.name} từ đầu tường theo chiều kim đồng hồ – máy tự cộng ra tổng",fontWeight=FontWeight.Bold,color=Ink,fontSize=15.sp)
            var pieceIndex=1
            w.piecesMm.forEachIndexed { i,piece ->
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp),modifier=Modifier.padding(top=7.dp)){
                    Column(Modifier.weight(1f)){Text("${w.name}${pieceIndex++} khúc tường",color=Blue,fontWeight=FontWeight.SemiBold,fontSize=14.sp);EditField(piece.toString(),"mm",Modifier.fillMaxWidth()){v->onChange(w.copy(piecesMm=w.piecesMm.toMutableList().also{it[i]=v.toDoubleOrNull()?:0.0}))}}
                    if(i<w.openings.size){
                        val op=w.openings[i]
                        Column(Modifier.weight(1f)){Text(if(op.type==OpeningType.DOOR)"Cửa đi rộng" else "Cửa sổ rộng",color=Color(0xFF9A6A16),fontSize=14.sp);EditField(op.widthMm.toString(),"mm",Modifier.fillMaxWidth()){v->onChange(w.copy(openings=w.openings.toMutableList().also{it[i]=op.copy(widthMm=v.toDoubleOrNull()?:0.0)}))}}
                    }
                }
            }
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.padding(top=10.dp)){
                OutlinedButton(onClick=onAddDoor){Text("+ Cửa đi trên tường ${w.name}",fontSize=12.sp)}
                OutlinedButton(onClick=onAddWindow){Text("+ Cửa sổ trên tường ${w.name}",fontSize=12.sp)}
            }
            Text("Tổng tường ${w.name}: ${w.lengthMm.roundToInt()} mm",fontWeight=FontWeight.Bold,color=Blue,modifier=Modifier.padding(top=8.dp))
        }
    }
}

@Composable
private fun ReadoutField(value:String,onChange:(String)->Unit,readOnly:Boolean){
    OutlinedTextField(value=value,onValueChange=onChange,readOnly=readOnly,singleLine=true,modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
}
@Composable
private fun EditField(value:String,placeholder:String,modifier:Modifier=Modifier,onChange:(String)->Unit){
    var local by remember(value){mutableStateOf(value)}
    OutlinedTextField(value=local,onValueChange={local=it;onChange(it)},placeholder={Text(placeholder)},singleLine=true,modifier=modifier,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
}

@Composable
private fun FloorPlanPreview(walls:List<WallDraft>,lines:List<WallLine>,modifier:Modifier=Modifier){
    var selected by remember{mutableIntStateOf(0)}
    Box(modifier.background(Color.White,RoundedCornerShape(16.dp)).border(1.dp,Color(0xFFD8DEE8),RoundedCornerShape(16.dp)).padding(8.dp)){
        Canvas(Modifier.fillMaxSize().pointerInput(lines){detectTapGestures{offset->
            if(lines.isNotEmpty()){
                val i=lines.indices.minByOrNull{idx->val a=lines[idx].start;val b=lines[idx].end;val dx=b.x-a.x;val dy=b.y-a.y;val t=(((offset.x-a.x)*(dx)+(offset.y-a.y)*(dy))/(dx*dx+dy*dy).coerceAtLeast(1.0)).coerceIn(0.0,1.0);val px=a.x+t*dx;val py=a.y+t*dy;hypot(offset.x-px,offset.y-py)}
                selected=i?:0
            }
        }}){
            drawRect(Color(0xFFFCFDFE))
            if(lines.isEmpty())return@Canvas
            val xs=lines.flatMap{listOf(it.start.x,it.end.x)};val ys=lines.flatMap{listOf(it.start.y,it.end.y)}
            val minX=xs.minOrNull()!!;val maxX=xs.maxOrNull()!!;val minY=ys.minOrNull()!!;val maxY=ys.maxOrNull()!!
            val sx=(size.width-110)/(maxX-minX).coerceAtLeast(1.0).toFloat();val sy=(size.height-130)/(maxY-minY).coerceAtLeast(1.0).toFloat();val scale=min(sx,sy)
            fun pt(p:Vec)=Offset(55+(p.x-minX).toFloat()*scale,55+(p.y-minY).toFloat()*scale)
            val roomPath=ComposePath()
            lines.forEachIndexed { idx, line ->
                val point=pt(line.start)
                if(idx==0) roomPath.moveTo(point.x,point.y) else roomPath.lineTo(point.x,point.y)
            }
            lines.lastOrNull()?.end?.let { last -> val point=pt(last); roomPath.lineTo(point.x,point.y) }
            roomPath.close()
            drawPath(roomPath,Color(0xFFE7F1FA))
            lines.forEachIndexed{idx,line->
                val a=pt(line.start);val b=pt(line.end);val wallColor=if(idx==selected)Blue else Color(0xFF20242A)
                val openings=line.wall.openings
                val total=line.wall.lengthMm.coerceAtLeast(1.0)
                val thickness=(line.wall.thicknessMm.toFloat()*scale).coerceIn(5f,18f)
                var cursor=0.0
                line.wall.piecesMm.forEachIndexed{pieceIndex,piece->
                    val start=a+(b-a)*(cursor/total).toFloat();val end=a+(b-a)*((cursor+piece)/total).toFloat()
                    drawLine(wallColor,start,end,strokeWidth=thickness)
                    cursor+=piece
                    if(pieceIndex<openings.size){
                        val op=openings[pieceIndex];val os=a+(b-a)*(cursor/total).toFloat();val oe=a+(b-a)*((cursor+op.widthMm)/total).toFloat()
                        drawLine(Color.White,os,oe,strokeWidth=thickness+3)
                        if(op.type==OpeningType.DOOR){
                            drawLine(Color(0xFF222222),os,os+Offset(0f,-(op.widthMm*scale).toFloat()),strokeWidth=2f)
                            val arc=ComposePath().apply{moveTo(os.x,os.y);cubicTo(os.x,os.y-20,oe.x-10,os.y-35,oe.x,os.y-35)}
                            drawPath(arc,Color.DarkGray,style=Stroke(1.3f))
                        } else drawLine(Blue,os,oe,strokeWidth=2f)
                        cursor+=op.widthMm
                    }
                }
                val end=a+(b-a)
                drawCircle(Color.White,6f,a);drawCircle(Color(0xFF20242A),6f,a,style=Stroke(2f))
                drawCircle(Color.White,6f,end);drawCircle(Color(0xFF20242A),6f,end,style=Stroke(2f))
                val mid=(a+b)/2
                drawContext.canvas.nativeCanvas.drawText("${line.wall.name}  ${line.wall.lengthMm.roundToInt()}",mid.x,mid.y-12,android.graphics.Paint(3).apply{color=AColor.BLACK;textSize=16f;textAlign=Paint.Align.CENTER;typeface=android.graphics.Typeface.DEFAULT_BOLD})
                var cursorMm=0.0
                line.wall.piecesMm.forEachIndexed { pieceIndex, piece ->
                    val t=((cursorMm+piece/2.0)/total).toFloat()
                    val pos=a+(b-a)*t
                    val labelPaint=android.graphics.Paint(3).apply{color=AColor.rgb(30,83,145);textSize=12f;textAlign=Paint.Align.CENTER}
                    drawContext.canvas.nativeCanvas.drawText("${line.wall.name}${pieceIndex+1} ${piece.roundToInt()}",pos.x,pos.y+18,labelPaint)
                    cursorMm+=piece
                    if(pieceIndex<line.wall.openings.size){
                        val op=line.wall.openings[pieceIndex]
                        val ot=((cursorMm+op.widthMm/2.0)/total).toFloat()
                        val opPos=a+(b-a)*ot
                        val opPaint=android.graphics.Paint(3).apply{color=AColor.rgb(153,105,22);textSize=11f;textAlign=Paint.Align.CENTER}
                        drawContext.canvas.nativeCanvas.drawText("${if(op.type==OpeningType.DOOR)"Cửa" else "C.sổ"} ${op.widthMm.roundToInt()}",opPos.x,opPos.y+32,opPaint)
                        cursorMm+=op.widthMm
                    }
                }
            }
            // Selected wall tag
            val textPaint=android.graphics.Paint(3).apply{color=AColor.rgb(23,104,181);textSize=15f;textAlign=Paint.Align.CENTER;typeface=android.graphics.Typeface.DEFAULT_BOLD}
            lines.getOrNull(selected)?.let{val m=pt(Vec((it.start.x+it.end.x)/2,(it.start.y+it.end.y)/2));drawContext.canvas.nativeCanvas.drawText("● ${it.wall.name}",m.x,m.y+24,textPaint)}
        }
    }
}

private fun drawBitmap(walls:List<WallDraft>,lines:List<WallLine>,width:Int,height:Int):Bitmap{
    val bmp=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);val c=BitmapCanvas(bmp);c.drawColor(AColor.WHITE)
    if(lines.isEmpty())return bmp
    val xs=lines.flatMap{listOf(it.start.x,it.end.x)};val ys=lines.flatMap{listOf(it.start.y,it.end.y)}
    val minX=xs.minOrNull()!!;val maxX=xs.maxOrNull()!!;val minY=ys.minOrNull()!!;val maxY=ys.maxOrNull()!!
    val scale=min((width-240)/(maxX-minX).coerceAtLeast(1.0),(height-240)/(maxY-minY).coerceAtLeast(1.0)).toFloat()
    fun x(v:Double)=120+(v-minX).toFloat()*scale;fun y(v:Double)=120+(v-minY).toFloat()*scale
    lines.forEach{line->
        val a=android.graphics.PointF(x(line.start.x),y(line.start.y));val b=android.graphics.PointF(x(line.end.x),y(line.end.y))
        val dx=b.x-a.x;val dy=b.y-a.y;val total=line.wall.lengthMm.coerceAtLeast(1.0)
        val paint=Paint(3).apply{color=AColor.DKGRAY;strokeWidth=(line.wall.thicknessMm*scale).toFloat().coerceIn(7f,22f);strokeCap=Paint.Cap.SQUARE}
        var cursor=0.0
        line.wall.piecesMm.forEachIndexed{i,piece->
            c.drawLine(a.x+dx*(cursor/total).toFloat(),a.y+dy*(cursor/total).toFloat(),a.x+dx*((cursor+piece)/total).toFloat(),a.y+dy*((cursor+piece)/total).toFloat(),paint)
            cursor+=piece
            if(i<line.wall.openings.size){val op=line.wall.openings[i];cursor+=op.widthMm}
        }
        val label=Paint(3).apply{color=AColor.BLACK;textSize=30f;textAlign=Paint.Align.CENTER}
        c.drawText("${line.wall.name} ${line.wall.lengthMm.roundToInt()} mm",(a.x+b.x)/2,(a.y+b.y)/2-24,label)
    }
    return bmp
}
