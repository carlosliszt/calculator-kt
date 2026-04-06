package com.github.carlosliszt.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var displayView: TextView
    private lateinit var textExpressionView: TextView
    private var primeiroNumero: Double = 0.0
    private var segundoNumero: Double = 0.0
    private var operador: Char = ' '
    private var temOperadorPendente: Boolean = false
    private var temErro: Boolean = false
    private var expressaoAtual: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        displayView = findViewById(R.id.display)
        textExpressionView = findViewById(R.id.textExpression)
        atualizarDisplay()

        configurarBotoesNumeros()
        configurarBotoesOperadores()
        configurarBotoesEspeciais()
    }

    private fun configurarBotoesNumeros() {
        val idsNumeros = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        var i = 0
        while (i < idsNumeros.size) {
            val id = idsNumeros[i]
            val numero = i
            findViewById<Button>(id).setOnClickListener {
                adicionarNumero(numero)
            }
            i++
        }
    }

    private fun configurarBotoesOperadores() {
        findViewById<Button>(R.id.btnSoma).setOnClickListener { selecionarOperador('+') }
        findViewById<Button>(R.id.btnSubtracao).setOnClickListener { selecionarOperador('-') }
        findViewById<Button>(R.id.btnMultiplicacao).setOnClickListener { selecionarOperador('*') }
        findViewById<Button>(R.id.btnDivisao).setOnClickListener { selecionarOperador('/') }
        findViewById<Button>(R.id.btnIgual).setOnClickListener { calcularResultado() }
        findViewById<Button>(R.id.btnModulo).setOnClickListener { selecionarOperador('%') }
    }

    private fun configurarBotoesEspeciais() {
        findViewById<Button>(R.id.btnLimpar).setOnClickListener { limpar() }
        findViewById<Button>(R.id.btnBackspace).setOnClickListener { backspace() }
        findViewById<Button>(R.id.btnPonto).setOnClickListener { adicionarPonto() }
        findViewById<Button>(R.id.btnToggleSign).setOnClickListener { alterarSinal() }
    }

    private fun adicionarNumero(numero: Int) {
        if (temErro) {
            limpar()
        }

        val displayAtual = displayView.text.toString()

        var novoDisplay: String
        if (displayAtual == "0") {
            novoDisplay = numero.toString()
        } else {
            novoDisplay = displayAtual + numero
        }

        displayView.text = novoDisplay
        ajustarTamanhoDaFonte(novoDisplay)
        atualizarExpressao()
    }

    private fun selecionarOperador(op: Char) {
        if (temErro) {
            return
        }

        val displayAtual = displayView.text.toString()

        if (temOperadorPendente && displayAtual != "0") {
            calcularResultado()
        }

        primeiroNumero = displayAtual.toDoubleOrNull() ?: 0.0
        operador = op
        temOperadorPendente = true
        displayView.text = "0"
        atualizarExpressao()
    }

    private fun calcularResultado() {
        if (!temOperadorPendente) {
            return
        }

        val displayAtual = displayView.text.toString()
        segundoNumero = displayAtual.toDoubleOrNull() ?: 0.0

        var resultado = 0.0

        if (operador == '+') {
            resultado = primeiroNumero + segundoNumero
        } else if (operador == '-') {
            resultado = primeiroNumero - segundoNumero
        } else if (operador == '*') {
            resultado = primeiroNumero * segundoNumero
        } else if (operador == '/') {
            if (segundoNumero == 0.0) {
                mostrarErro()
                return
            }
            resultado = primeiroNumero / segundoNumero
        } else if (operador == '%') {
            resultado = primeiroNumero % segundoNumero
        }

        expressaoAtual = "${formatarNumero(primeiroNumero)}${obterSimboloOperador(operador)}${formatarNumero(segundoNumero)}="

        primeiroNumero = resultado
        temOperadorPendente = false
        mostrarResultado(resultado)
        atualizarExpressao()
    }

    private fun mostrarResultado(valor: Double) {
        val texto: String = if (valor % 1.0 == 0.0) {
            valor.toLong().toString()
        } else {
            String.format(Locale.US, "%.7f", valor)
        }
        displayView.text = texto
        ajustarTamanhoDaFonte(texto)
    }

    private fun ajustarTamanhoDaFonte(texto: String) {
        val tamanhoPadrao = 64f
        val tamanhoReduzido = 48f
        val tamanhoMuitoReduzido = 36f

        displayView.textSize = when {
            texto.length > 15 -> tamanhoMuitoReduzido
            texto.length > 10 -> tamanhoReduzido
            else -> tamanhoPadrao
        }
    }

    private fun mostrarErro() {
        temErro = true
        displayView.text = getString(R.string.error_division_zero)
    }

    private fun atualizarDisplay() {
        displayView.text = "0"
        atualizarExpressao()
    }

    private fun atualizarExpressao() {
        val expr = when {
            temOperadorPendente && displayView.text.toString() != "0" ->
                "${formatarNumero(primeiroNumero)} ${obterSimboloOperador(operador)} ${displayView.text}"
            temOperadorPendente ->
                "${formatarNumero(primeiroNumero)} ${obterSimboloOperador(operador)}"
            expressaoAtual.isNotEmpty() -> expressaoAtual
            else -> ""
        }
        textExpressionView.text = expr
    }

    private fun obterSimboloOperador(op: Char): String {
        return when (op) {
            '+' -> "+"
            '-' -> "−"
            '*' -> "×"
            '/' -> "÷"
            '%' -> "%"
            else -> ""
        }
    }

    private fun formatarNumero(valor: Double): String {
        return if (valor % 1.0 == 0.0) {
            valor.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", valor)
        }
    }

    private fun backspace() {
        if (temErro) return

        val displayAtual = displayView.text.toString()
        if (displayAtual.length > 1) {
            displayView.text = displayAtual.substring(0, displayAtual.length - 1)
        } else if (displayAtual != "0") {
            displayView.text = "0"
        }
        atualizarExpressao()
    }

    private fun adicionarPonto() {
        if (temErro) return

        val displayAtual = displayView.text.toString()
        if (!displayAtual.contains(".")) {
            displayView.text = displayAtual + "."
            atualizarExpressao()
        }
    }

    private fun alterarSinal() {
        if (temErro) return

        val displayAtual = displayView.text.toString()
        val valor = displayAtual.toDoubleOrNull() ?: 0.0

        if (valor != 0.0) {
            val novoValor = -valor
            displayView.text = formatarNumero(novoValor)
            atualizarExpressao()
        }
    }

    private fun limpar() {
        primeiroNumero = 0.0
        segundoNumero = 0.0
        operador = ' '
        temOperadorPendente = false
        temErro = false
        expressaoAtual = ""
        atualizarDisplay()
    }
}