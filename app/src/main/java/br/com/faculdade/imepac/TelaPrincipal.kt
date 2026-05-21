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

        // Ajuste de barras do sistema (Edge-to-Edge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        fetchAllNames() // Busca todos os nomes para log
    }

    private fun iniciarComponentes() {
        mailUser = findViewById(R.id.textEmailUser)
        usuarioUser = findViewById(R.id.textNomeUser)
        bt_sair = findViewById(R.id.bt_sair)
    }

    override fun onStart() {
        super.onStart()
        val email = FirebaseAuth.getInstance().currentUser?.email
        if (email != null) {
            mailUser.text = email
            buscarNomeDoEmail(email)
        }
    }

    private fun buscarNomeDoEmail(email: String) {
        db.collection("usuarios")
            .whereEqualTo("email", email)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    val document = querySnapshot.documents[0]
                    val nome = document.getString("nome")
                    usuarioUser.text = nome ?: "Nome não encontrado"
                } else {
                    Log.d("Firestore", "Nenhum documento encontrado para o email: $email")
                }
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Erro ao buscar nome do email: $email", e)
            }
    }

    private fun fetchAllNames() {
        db.collection("usuarios")
            .get()
            .addOnSuccessListener { querySnapshot ->
                for (document in querySnapshot.documents) {
                    val nome = document.getString("nome")
                    Log.d("Firestore", "Nome cadastrado: $nome")
                }
            }
            .addOnFailureListener { exception ->
                Log.e("Firestore", "Erro ao buscar nomes", exception)
            }
    }
}
