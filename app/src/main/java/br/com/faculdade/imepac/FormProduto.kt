package br.com.faculdade.imepac

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore

class FormProduto : AppCompatActivity() {

    private lateinit var editNome: EditText
    private lateinit var editPreco: EditText
    private lateinit var editCategoria: EditText
    private lateinit var btnSalvar: Button
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_produto)
        supportActionBar?.hide()

        iniciarComponentes()

        btnSalvar.setOnClickListener { view ->
            val nome = editNome.text.toString().trim()
            val preco = editPreco.text.toString().trim()
            val categoria = editCategoria.text.toString().trim()

            if (nome.isEmpty() || preco.isEmpty() || categoria.isEmpty()) {
                Snackbar.make(view, "Preencha todos os campos", Snackbar.LENGTH_SHORT).show()
            } else {
                salvarProduto(nome, preco, categoria, view)
            }
        }
    }

    private fun iniciarComponentes() {
        editNome = findViewById(R.id.editNomeProduto)
        editPreco = findViewById(R.id.editPrecoProduto)
        editCategoria = findViewById(R.id.editCategoria)
        btnSalvar = findViewById(R.id.btnSalvarProduto)
    }

    private fun salvarProduto(nome: String, preco: String, categoria: String, view: android.view.View) {
        val produto = hashMapOf(
            "nome" to nome,
            "preco" to preco.toDoubleOrNull(),
            "categoria" to categoria
        )

        db.collection("produtos")
            .add(produto)
            .addOnSuccessListener {
                Snackbar.make(view, "Produto salvo com sucesso!", Snackbar.LENGTH_SHORT).show()
                limparCampos()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao salvar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun limparCampos() {
        editNome.setText("")
        editPreco.setText("")
        editCategoria.setText("")
    }
}