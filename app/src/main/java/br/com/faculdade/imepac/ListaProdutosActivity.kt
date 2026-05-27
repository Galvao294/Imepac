package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ListaProdutosActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProdutoAdapter
    private val listaProdutos = mutableListOf<Produto>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_produtos)
        supportActionBar?.hide()

        recyclerView = findViewById(R.id.recyclerViewProdutos)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Inicialização do adapter corrigida (removida duplicidade)
        adapter = ProdutoAdapter(listaProdutos) { produto ->
            val intent = Intent(this@ListaProdutosActivity, DetalhesProdutoActivity::class.java)
            intent.putExtra("PRODUTO_ID", produto.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        listarProdutos()
    }

    private fun listarProdutos() {
        db.collection("produtos")
            .get()
            .addOnSuccessListener { result ->
                listaProdutos.clear()
                for (document in result) {
                    val produto = document.toObject(Produto::class.java)
                    if (produto != null) {
                        produto.id = document.id
                        listaProdutos.add(produto)
                    }
                }
                // O uso de notifyDataSetChanged é adequado aqui para recarregar a lista completa vinda do banco
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Erro ao buscar produtos: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }
}