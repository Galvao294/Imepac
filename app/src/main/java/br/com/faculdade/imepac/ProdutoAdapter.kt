package br.com.faculdade.imepac

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class ProdutoAdapter(
    private val listaProdutos: MutableList<Produto>,
    private val onItemClick: (Produto) -> Unit
) : RecyclerView.Adapter<ProdutoAdapter.ProdutoViewHolder>() {

    inner class ProdutoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNome: TextView = itemView.findViewById(android.R.id.text1)
        val txtPreco: TextView = itemView.findViewById(android.R.id.text2)

        fun bind(produto: Produto) {
            txtNome.text = produto.nome
            // Especificando o Locale para evitar avisos de lint e garantir formatação correta (R$ 0,00)
            txtPreco.text = String.format(Locale("pt", "BR"), "R$ %.2f", produto.preco)
            itemView.setOnClickListener { onItemClick(produto) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProdutoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return ProdutoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProdutoViewHolder, position: Int) {
        holder.bind(listaProdutos[position])
    }

    override fun getItemCount() = listaProdutos.size
}