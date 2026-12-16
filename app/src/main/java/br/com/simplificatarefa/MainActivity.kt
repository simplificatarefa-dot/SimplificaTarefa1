package br.com.simplificatarefa

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private val azul = Color.rgb(25, 105, 210)
    private val fundo = Color.rgb(242, 245, 249)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 50, 40, 30)
            setBackgroundColor(fundo)
        }

        val titulo = TextView(this).apply {
            text = "Simplifica Tarefa"
            textSize = 27f
            setTextColor(azul)
            setTypeface(null, Typeface.BOLD)
        }

        layout.addView(titulo)

        val subtitulo = TextView(this).apply {
            text = "Manuais e procedimentos em um só lugar"
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(0, 15, 0, 35)
        }

        layout.addView(subtitulo)

        val busca = EditText(this).apply {
            hint = "Buscar código, título ou assunto"
            textSize = 15f
            setSingleLine(true)
            setPadding(20, 15, 20, 15)
            setBackgroundColor(Color.WHITE)
        }

        layout.addView(busca)

        val categorias = listOf(
            "Distribuição",
            "Subestações",
            "Linhas de transmissão",
            "Favoritos"
        )

        categorias.forEach { nome ->
            val botao = Button(this).apply {
                text = nome
                textSize = 16f
                setTextColor(azul)
                setBackgroundColor(Color.WHITE)
                setOnClickListener {
                    Toast.makeText(
                        this@MainActivity,
                        nome,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            val parametros = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            parametros.topMargin = 18
            layout.addView(botao, parametros)
        }

        val rolagem = ScrollView(this)
        rolagem.addView(layout)

        setContentView(rolagem)
    }
}
