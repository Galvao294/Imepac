package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TelaPrincipal : AppCompatActivity() {

    private lateinit var mailUser: TextView
    private lateinit var usuarioUser: TextView
    private lateinit var bt_sair: Button
    private lateinit var btnIrCadastro: Button
    private lateinit var btnIrLista: Button
    private lateinit var btnIrPerfil: Button
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tela_principal)

        supportActionBar?.hide()

        db = FirebaseFirestore.getInstance()
        iniciarComponentes()

        // Configuração do botão Sair
        bt_sair.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, FormLogin::class.java)
            startActivity(intent)
            finish()
        }

        btnIrCadastro.setOnClickListener {
            startActivity(Intent(this, FormProduto::class.java))
        }

        btnIrLista.setOnClickListener {
            startActivity(Intent(this, ListaProdutosActivity::class.java))
        }

        btnIrPerfil.setOnClickListener {
            startActivity(Intent(this, TelaPerfil::class.java))
        }

        // Ajuste de barras do sistema (Edge-to-Edge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun iniciarComponentes() {
        mailUser = findViewById(R.id.textEmailUser)
        usuarioUser = findViewById(R.id.textNomeUser)
        bt_sair = findViewById(R.id.bt_sair)
        btnIrCadastro = findViewById(R.id.btnIrCadastroProduto)
        btnIrLista = findViewById(R.id.btnIrListaProdutos)
        btnIrPerfil = findViewById(R.id.btnIrPerfil)
    }

    override fun onStart() {
        super.onStart()
        val email = FirebaseAuth.getInstance().currentUser?.email
        if (email != null) {
            buscarNomeDoEmail(email)
        }
    }

    private fun buscarNomeDoEmail(email: String) {
        val usuarioID = FirebaseAuth.getInstance().currentUser?.uid
        if (usuarioID != null) {
            db.collection("usuarios").document(usuarioID)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val nome = document.getString("nome")
                        usuarioUser.text = "Olá, $nome"
                    }
                }
        }
    }
}
