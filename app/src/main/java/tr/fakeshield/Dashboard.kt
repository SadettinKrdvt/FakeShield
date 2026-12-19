package tr.fakeshield

import android.app.Activity
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*

abstract class Dashboard : Activity() {
    val night = Color.rgb(10,19,32)
    val panel = Color.rgb(23,38,55)
    val sea = Color.rgb(94,235,197)
    val white = Color.rgb(243,249,255)
    val muted = Color.rgb(175,197,218)
    val amber = Color.rgb(255,199,101)
    val red = Color.rgb(255,137,130)
    fun dp(n:Int) = (n * resources.displayMetrics.density).toInt()
    fun rounded(color:Int, radius:Int = 18) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
    fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    fun LinearLayout.label(s:String, size:Int = 15, color:Int = muted, bold:Boolean = false) =
        TextView(this@Dashboard).also {
            it.text = s
            it.textSize = size.toFloat()
            it.setTextColor(color)
            if (bold) it.setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            it.setLineSpacing(dp(3).toFloat(),1f)
            it.setPadding(0,dp(4),0,dp(5))
            addView(it)
        }
    fun LinearLayout.card(content:LinearLayout.()->Unit) {
        val box = column().apply {
            background = rounded(panel)
            setPadding(dp(16),dp(14),dp(16),dp(14))
            content()
        }
        addView(box, LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(12) })
    }
    fun LinearLayout.row(content:LinearLayout.()->Unit) {
        addView(LinearLayout(this@Dashboard).apply { content() },-1,-2)
    }
    fun LinearLayout.button(s:String, active:Boolean = false, click:()->Unit) {
        val b = Button(this@Dashboard).apply {
            text=s
            isAllCaps=false
            textSize=14f
            minWidth=0
            minimumWidth=0
            minHeight=dp(48)
            setPadding(dp(4),dp(6),dp(4),dp(6))
            setTextColor(if(active) night else white)
            background=rounded(if(active) sea else Color.rgb(38,58,79),13)
            setOnClickListener { click() }
        }
        val horizontal = orientation == LinearLayout.HORIZONTAL
        addView(b, LinearLayout.LayoutParams(if(horizontal) 0 else -1,-2,if(horizontal) 1f else 0f).apply {
            topMargin=dp(8)
            if(horizontal) setMargins(dp(2),dp(8),dp(2),0)
        })
    }
    fun LinearLayout.meter(score:Int, color:Int) {
        addView(object : View(this@Dashboard) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(canvas: Canvas) {
                paint.color = Color.rgb(51,72,94)
                val h = height.toFloat()
                canvas.drawRoundRect(0f,0f,width.toFloat(),h,h/2,h/2,paint)
                paint.color = color
                canvas.drawRoundRect(0f,0f,width*score/100f,h,h/2,h/2,paint)
            }
        }, LinearLayout.LayoutParams(-1,dp(10)).apply { setMargins(0,dp(10),0,dp(12)) })
    }
}
