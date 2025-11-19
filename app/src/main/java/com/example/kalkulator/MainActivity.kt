package com.example.kalkulator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private lateinit var tvHistory: TextView
    private var expression = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // 🔥 INISIALISASI WAJIB (kalo tidak = force close)
        tvResult = findViewById(R.id.tvResult)
        tvHistory = findViewById(R.id.tvHistory)

        // DAFTAR TOMBOL ANGKA & OPERASI
        val buttons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
            R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7,
            R.id.btn8, R.id.btn9, R.id.btnDot,
            R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply,
            R.id.btnDivide
        )

        buttons.forEach { id ->
            val btn = findViewById<Button>(id)
            btn.setOnClickListener {
                expression += btn.text
                tvResult.text = expression
            }
        }

        // 🔥 PERCENT
        findViewById<Button>(R.id.btnPercent).setOnClickListener {
            if (expression.isNotEmpty()) {
                val value = eval(expression)
                val percent = value / 100
                tvHistory.text = "$expression %"
                tvResult.text = percent.toString()
                expression = percent.toString()
            }
        }

        // 🔥 BACKSPACE
        findViewById<Button>(R.id.btnBackspace).setOnClickListener {
            if (expression.isNotEmpty()) {
                expression = expression.dropLast(1)
                tvResult.text = expression.ifEmpty { "0" }
            }
        }

        // 🔥 CLEAR
        findViewById<Button>(R.id.btnClear).setOnClickListener {
            expression = ""
            tvResult.text = "0"
            tvHistory.text = ""
        }

        // 🔥 EQUAL
        findViewById<Button>(R.id.btnEqual).setOnClickListener {
            try {
                val result = eval(expression)
                tvHistory.text = expression
                tvResult.text = result.toString()
                expression = result.toString()
            } catch (e: Exception) {
                tvResult.text = "Error"
            }
        }
    }

    // ============================
    //      PARSER MATEMATIKA
    // ============================

    private fun eval(expr: String): Double {
        val replaced = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")

        return calculate(replaced)
    }

    private fun calculate(s: String): Double {
        return object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < s.length) s[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < s.length) throw RuntimeException("Unexpected: ${s[pos]}")
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    x = when {
                        eat('+'.code) -> x + parseTerm()
                        eat('-'.code) -> x - parseTerm()
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    x = when {
                        eat('*'.code) -> x * parseFactor()
                        eat('/'.code) -> x / parseFactor()
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return +parseFactor()
                if (eat('-'.code)) return -parseFactor()

                var x: Double
                val startPos = pos

                if (eat('('.code)) {
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch in '0'.code..'9'.code || ch == '.'.code) {
                    while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
                    x = s.substring(startPos, pos).toDouble()
                } else {
                    throw RuntimeException("Unexpected: ${s[pos]}")
                }

                return x
            }

        }.parse()
    }
}
