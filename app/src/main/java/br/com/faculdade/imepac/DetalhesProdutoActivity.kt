package br.com.faculdade.imepac

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore

class DetalhesProdutoActivity : AppCompatActivity() {

    private lateinit var editNome: EditText
    private lateinit var editPreco: EditText
    private lateinit var editCategoria: EditText
    private lateinit var btnUpdate: Button
    private lateinit var produtoId: String
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_produto)
        supportActionBar?.hide()

        // Recebe o ID do produto vindo da ListaProdutosActivity
        produtoId = intent.getStringExtra("PRODUTO_ID") ?: ""

        iniciarComponentes()
        carregarDadosProduto()

        btnUpdate.setOnClickListener { view ->
            val nome = editNome.text.toString().trim()
            val precoStr = editPreco.text.toString().trim()
            val categoria = editCategoria.text.toString().trim()

            if (nome.isEmpty() || precoStr.isEmpty() || categoria.isEmpty()) {
                Snackbar.make(view, "Preencha todos os campos", Snackbar.LENGTH_SHORT).show()
            } else {
                val preco = precoStr.toDoubleOrNull() ?: 0.0
                atualizarProduto(nome, preco, categoria, view)
            }
        }
    }

    private fun iniciarComponentes() {
        editNome = findViewById(R.id.editDetNome)
        editPreco = findViewById(R.id.editDetPreco)
        editCategoria = findViewById(R.id.editDetCategoria)
        btnUpdate = findViewById(R.id.btnUpdateProduto)
    }

    private fun carregarDadosProduto() {
        if (produtoId.isNotEmpty()) {
            // BUSCA DE REGISTRO ÚNICO
            db.collection("produtos").document(produtoId)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        editNome.setText(document.getString("nome"))
                        editPreco.setText(document.get("preco").toString())
                        editCategoria.setText(document.getString("categoria"))
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Erro ao carregar produto", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun atualizarProduto(nome: String, preco: Double, categoria: String, view: View) {
        val dados = hashMapOf(
            "nome" to nome,
            "preco" to preco,
            "categoria" to categoria
        )

        // OPERAÇÃO DE UPDATE
        db.collection("produtos").document(produtoId)
            .update(dados as Map<String, Any>)
            .addOnSuccessListener {
                Snackbar.make(view, "Produto atualizado com sucesso!", Snackbar.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao atualizar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}