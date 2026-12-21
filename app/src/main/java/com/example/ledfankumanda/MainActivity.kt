package com.example.ledfankumanda

import android.content.Context
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var irManager: ConsumerIrManager? = null
    private val frequency = 38000 // Standart 38 kHz

    // Standart pervaneli LED / RGB IR HEX kodlar覺 (NEC protokol羹)
    private val CODE_ON          = 0x00F7C03FL
    private val CODE_OFF         = 0x00F740BFL
    private val CODE_BRIGHT_UP   = 0x00F700FFL
    private val CODE_BRIGHT_DOWN = 0x00F7807FL
    private val CODE_WHITE       = 0x00F7E01FL
    private val CODE_WARM        = 0x00F720DFL
    private val CODE_MODE        = 0x00F7D02FL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        irManager = getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

        if (irManager?.hasIrEmitter() == true) {
            tvStatus.text = "IR Verici Haz覺r (38 kHz)"
            tvStatus.setTextColor(0xFF4CAF50.toInt())
        } else {
            tvStatus.text = "Uyar覺: Cihazda dahili IR verici bulunamad覺!"
            tvStatus.setTextColor(0xFFEF5350.toInt())
        }

        findViewById<Button>(R.id.btnOn).setOnClickListener { sendNecCode(CODE_ON, "A�") }
        findViewById<Button>(R.id.btnOff).setOnClickListener { sendNecCode(CODE_OFF, "KAPAT") }
        findViewById<Button>(R.id.btnBrightUp).setOnClickListener { sendNecCode(CODE_BRIGHT_UP, "Parlakl覺k +") }
        findViewById<Button>(R.id.btnBrightDown).setOnClickListener { sendNecCode(CODE_BRIGHT_DOWN, "Parlakl覺k -") }
        findViewById<Button>(R.id.btnWhite).setOnClickListener { sendNecCode(CODE_WHITE, "Beyaz") }
        findViewById<Button>(R.id.btnWarm).setOnClickListener { sendNecCode(CODE_WARM, "Sar覺") }
        findViewById<Button>(R.id.btnMode).setOnClickListener { sendNecCode(CODE_MODE, "Mod") }
    }

    // 32-bit NEC HEX kodunu mikrosaniye (pulse) dizisine 癟evirip g繹nderir
    private fun sendNecCode(code: Long, label: String) {
        if (irManager?.hasIrEmitter() != true) {
            Toast.makeText(this, "K覺z覺l繹tesi verici yok!", Toast.LENGTH_SHORT).show()
            return
        }

        val pattern = mutableListOf<Int>()
        // NEC ba�lang覺癟 sinyali (Header)
        pattern.add(9000)
        pattern.add(4500)

        // 32 bit veri
        for (i in 31 downTo 0) {
            val bit = (code shr i) and 1L
            pattern.add(560)
            if (bit == 1L) {
                pattern.add(1690)
            } else {
                pattern.add(560)
            }
        }

        // Biti� darbesi (Stop bit)
        pattern.add(560)

        irManager?.transmit(frequency, pattern.toIntArray())
        Toast.makeText(this, "$label sinyali g繹nderildi", Toast.LENGTH_SHORT).show()
    }
}
