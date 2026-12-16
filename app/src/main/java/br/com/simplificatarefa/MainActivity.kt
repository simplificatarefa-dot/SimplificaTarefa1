
package br.com.simplificatarefa

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("SimplificaTarefa", MODE_PRIVATE)
    }

    private var pdfUri: Uri? = null
    private var descriptor: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null
    private var paginaAtual = 1
    private var imagemPdf: ImageView? = null
    private var textoPagina: TextView? = null

    private val tarefas = mutableListOf<Pair<String, Int>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val salvo = prefs.getString("pdf_uri", null)
        if (salvo != null) {
            pdfUri = Uri.parse(salvo)
        }

        carregarTarefas()
        mostrarInicio()
    }

    private fun mostrarInicio() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 35, 30, 30)
        }

        layout.addView(TextView(this).apply {
            text = "Simplifica Tarefa"
            textSize = 27f
            setTextColor(android.graphics.Color.rgb(25, 105, 210))
        })

        layout.addView(TextView(this).apply {
            text = "Escolha um manual PDF e cadastre o índice das tarefas."
            textSize = 15f
            setPadding(0, 15, 0, 20)
        })

        val escolher = Button(this).apply {
            text = "Selecionar PDF do celular"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/pdf"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(intent, 100)
            }
        }
        layout.addView(escolher)

        layout.addView(TextView(this).apply {
            text = if (pdfUri == null) {
                "Nenhum PDF selecionado"
            } else {
                "PDF selecionado. Você já pode cadastrar tarefas."
            }
            textSize = 14f
            setPadding(0, 15, 0, 15)
        })

        val nome = EditText(this).apply {
            hint = "Nome da tarefa (ex.: Instalar Medidor)"
            textSize = 15f
        }
        layout.addView(nome)

        val pagina = EditText(this).apply {
            hint = "Número da página do PDF"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        layout.addView(pagina)

        layout.addView(Button(this).apply {
            text = "Cadastrar tarefa"
            setOnClickListener {
                val titulo = nome.text.toString().trim()
                val numero = pagina.text.toString().toIntOrNull()

                if (pdfUri == null) {
                    aviso("Selecione um PDF primeiro.")
                } else if (titulo.isEmpty() || numero == null || numero < 1) {
                    aviso("Informe o nome e uma página válida.")
                } else {
                    tarefas.add(titulo to numero)
                    salvarTarefas()
                    nome.text.clear()
                    pagina.text.clear()
                    mostrarInicio()
                    aviso("Tarefa cadastrada!")
                }
            }
        })

        layout.addView(TextView(this).apply {
            text = "ÍNDICE DE TAREFAS"
            textSize = 19f
            setPadding(0, 25, 0, 10)
        })

        tarefas.forEach { tarefa ->
            layout.addView(Button(this).apply {
                text = "${tarefa.first} — página ${tarefa.second}"
                setOnClickListener {
                    abrirPagina(tarefa.second)
                }
            })
        }

        val rolagem = ScrollView(this)
        rolagem.addView(layout)
        setContentView(rolagem)
    }

    private fun carregarTarefas() {
        tarefas.clear()
        val dados = prefs.getString("tarefas", "[]") ?: "[]"
        val array = JSONArray(dados)

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            tarefas.add(
                item.getString("nome") to item.getInt("pagina")
            )
        }
    }

    private fun salvarTarefas() {
        val array = JSONArray()
        tarefas.forEach {
            val item = JSONObject()
            item.put("nome", it.first)
            item.put("pagina", it.second)
            array.put(item)
        }
        prefs.edit().putString("tarefas", array.toString()).apply()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return

            try {
                val flags = data.flags and
                    (Intent.FLAG_GRANT_READ_URI_PERMISSION or
                     Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

                contentResolver.takePersistableUriPermission(uri, flags)

                pdfUri = uri
                prefs.edit().putString("pdf_uri", uri.toString()).apply()
                mostrarInicio()
                aviso("PDF selecionado com sucesso!")
            } catch (e: Exception) {
                aviso("Não foi possível guardar o acesso ao PDF.")
            }
        }
    }

    private fun abrirPagina(numero: Int) {
        try {
            fecharPdf()

            val uri = pdfUri ?: return
            descriptor = contentResolver.openFileDescriptor(uri, "r")
                ?: throw Exception("Não foi possível abrir o arquivo.")

            renderer = PdfRenderer(descriptor!!)
            val total = renderer!!.pageCount

            if (numero > total) {
                aviso("Esse PDF tem apenas $total páginas.")
                fecharPdf()
                return
            }

            paginaAtual = numero
            mostrarLeitor()
            renderizarPagina()

        } catch (e: Exception) {
            aviso("Erro ao abrir PDF: ${e.message}")
            fecharPdf()
        }
    }

    private fun mostrarLeitor() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
        }

        layout.addView(Button(this).apply {
            text = "Voltar ao índice"
            setOnClickListener {
                fecharPdf()
                mostrarInicio()
            }
        })

        textoPagina = TextView(this).apply {
            textSize = 17f
            setPadding(5, 10, 5, 10)
        }
        layout.addView(textoPagina)

        val navegacao = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        navegacao.addView(Button(this).apply {
            text = "Página anterior"
            setOnClickListener {
                if (paginaAtual > 1) {
                    paginaAtual--
                    renderizarPagina()
                }
            }
        }, LinearLayout.LayoutParams(0, -2, 1f))

        navegacao.addView(Button(this).apply {
            text = "Próxima página"
            setOnClickListener {
                if (paginaAtual < (renderer?.pageCount ?: 1)) {
                    paginaAtual++
                    renderizarPagina()
                }
            }
        }, LinearLayout.LayoutParams(0, -2, 1f))

        layout.addView(navegacao)

        imagemPdf = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val rolagem = ScrollView(this)
        rolagem.addView(imagemPdf)
        layout.addView(
            rolagem,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(layout)
    }

    private fun renderizarPagina() {
        val pdf = renderer ?: return
        val pagina = pdf.openPage(paginaAtual - 1)

        val largura = resources.displayMetrics.widthPixels - 40
        val altura = (largura.toFloat() *
            pagina.height / pagina.width).toInt().coerceAtLeast(1)

        val bitmap = Bitmap.createBitmap(
            largura,
            altura,
            Bitmap.Config.ARGB_8888
        )

        pagina.render(
            bitmap,
            null,
            null,
            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
        )

        imagemPdf?.setImageBitmap(bitmap)
        textoPagina?.text =
            "Página $paginaAtual de ${pdf.pageCount}"

        pagina.close()
    }

    private fun fecharPdf() {
        renderer?.close()
        renderer = null
        descriptor?.close()
        descriptor = null
    }

    private fun aviso(mensagem: String) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        fecharPdf()
        super.onDestroy()
    }
}
