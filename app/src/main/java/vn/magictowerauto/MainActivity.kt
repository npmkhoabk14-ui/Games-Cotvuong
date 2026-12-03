package vn.magictowerauto

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var floor: EditText
    private lateinit var battleX: EditText
    private lateinit var battleY: EditText
    private lateinit var formationY: EditText
    private lateinit var delay: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = getSharedPreferences("config", MODE_PRIVATE)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 24)
        }
        fun label(s: String) { layout.addView(TextView(this).apply { text=s; textSize=14f; setPadding(0,12,0,4) }) }
        fun field(hint: String, value: String): EditText {
            val e = EditText(this).apply { this.hint=hint; setSingleLine(true); setText(value) }
            layout.addView(e); return e
        }
        layout.addView(TextView(this).apply {
            text="MAGIC TOWER AUTO"; textSize=23f; gravity=Gravity.CENTER_HORIZONTAL
        })
        status = TextView(this).apply { text="Trạng thái: chưa chạy"; textSize=16f; setPadding(0,18,0,8) }
        layout.addView(status)
        label("Tầng bắt đầu (ghi chú)")
        floor = field("Ví dụ: 1", p.getString("floor","1") ?: "1")
        label("Tọa độ nút Khiêu chiến (phần trăm màn hình 0–100)")
        battleX = field("X", p.getString("battleX","50") ?: "50")
        battleY = field("Y", p.getString("battleY","94") ?: "94")
        label("Tọa độ hàng 6 biểu tượng đội hình (Y %). X mặc định 33, 44, 56, 67, 78, 89")
        formationY = field("Y đội hình", p.getString("formationY","89") ?: "89")
        label("Thời gian chờ sau mỗi thao tác (ms)")
        delay = field("Ví dụ: 2500", p.getString("delay","2500") ?: "2500")

        val save = Button(this).apply { text="LƯU CẤU HÌNH" }
        save.setOnClickListener {
            p.edit().putString("floor",floor.text.toString())
                .putString("battleX",battleX.text.toString()).putString("battleY",battleY.text.toString())
                .putString("formationY",formationY.text.toString()).putString("delay",delay.text.toString()).apply()
            status.text="Đã lưu cấu hình."
        }
        layout.addView(save)
        val access = Button(this).apply { text="1. BẬT QUYỀN TRỢ NĂNG" }
        access.setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        layout.addView(access)
        val start = Button(this).apply { text="2. BẮT ĐẦU TỰ ĐỘNG" }
        start.setOnClickListener {
            p.edit().putBoolean("running",true).apply()
            status.text="Đã yêu cầu chạy. Mở game Tháp Phép Thuật."
        }
        layout.addView(start)
        val pause = Button(this).apply { text="TẠM DỪNG" }
        pause.setOnClickListener { p.edit().putBoolean("running",false).apply(); status.text="Đã tạm dừng." }
        layout.addView(pause)
        val stop = Button(this).apply { text="DỪNG VÀ XÓA VÒNG LẶP" }
        stop.setOnClickListener { p.edit().putBoolean("running",false).putBoolean("reset",true).apply(); status.text="Đã dừng." }
        layout.addView(stop)
        val note = TextView(this).apply {
            text="\nLưu ý: cần cấp quyền Trợ năng. Hãy hiệu chỉnh tọa độ trên đúng độ phân giải điện thoại trước khi chạy. Bản thử nghiệm chỉ thao tác khi nhận diện được trạng thái; không đọc hay sửa dữ liệu nội bộ game."
            textSize=12f
        }
        layout.addView(note)
        setContentView(ScrollView(this).apply { addView(layout) })
    }
}
