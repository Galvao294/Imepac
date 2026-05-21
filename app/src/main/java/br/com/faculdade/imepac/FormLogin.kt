package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class FormLogin : AppCompatActivity() {
    private lateinit var edit_email: EditText
    private lateinit var edit_senha: EditText
    private lateinit var bt_entrar: Button
    private lateinit var progressbar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContentView(R.layout.activity_form_login)
        supportActionBar?.hide()
        iniciarComponentes()

        val linkFormCadastro = findViewById<TextView>(R.id.text_tela_cadastro)
        linkFormCadastro.setOnClickListener {
            val telaCadastro = Intent(this, FormCadastro::class.java)
            startActivity(telaCadastro)
        }

        bt_entrar.setOnClickListener {
            val email = edit_email.text.toString()
            val senha = edit_senha.text.toString()
            if (email.isEmpty() || senha.isEmpty()) {
                Snackbar.make(it, "Preencha todos os campos", Snackbar.LENGTH_SHORT).show()
            } else {
                autenticarUsuario()
            }
        }
    }

    private fun iniciarComponentes() {
        edit_email = findViewById(R.id.edit_email)
        edit_senha = findViewById(R.id.edit_senha)
        bt_entrar = findViewById(R.id.bt_entrada)
        progressbar = findViewById(R.id.progressbar)
    }

    private fun autenticarUsuario() {
        val email = edit_email.text.toString()
        val senha = edit_senha.text.toString()
        
        progressbar.visibility = View.VISIBLE

        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, senha)
            .addOnCompleteListener { tarefa ->
                progressbar.visibility = View.GONE

                if (tarefa.isSuccessful) {
                    navegarParaMain()
                    val user = FirebaseAuth.getInstance().currentUser
                    val intent = Intent(this@FormLogin, TelaPerfil ::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    val erro = tarefa.exception?.message ?: "Erro ao autenticar"
                    Snackbar.make(findViewById(android.R.id.content), erro, Snackbar.LENGTH_SHORT).show()
                }
            }
    }

    private fun navegarParaMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}