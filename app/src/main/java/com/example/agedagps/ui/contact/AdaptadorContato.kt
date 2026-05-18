package com.example.agedagps.ui.contact

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.agedagps.data.Contato
import com.example.agedagps.databinding.ItemContactBinding
import com.example.agedagps.util.UtilitarioDistancia

class AdaptadorContato(
    private val aoClicarItem: (Contato) -> Unit,
    private val provedorDistancia: (Contato) -> Double? = { null }
) : ListAdapter<Contato, AdaptadorContato.ViewHolder>(CallbackDiferenca()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.vincular(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        // Preenche os campos do card com os dados do contato.
        fun vincular(contato: Contato) {
            binding.nomeContato.text = contato.nome
            binding.telefoneContato.text = contato.telefone
            val distancia = provedorDistancia(contato)
            binding.distanciaContato.text = if (distancia != null) {
                UtilitarioDistancia.formatarDistancia(distancia)
            } else if (contato.temLocalizacao()) {
                binding.root.context.getString(com.example.agedagps.R.string.location_saved)
            } else {
                binding.root.context.getString(com.example.agedagps.R.string.no_location)
            }
            binding.root.setOnClickListener { aoClicarItem(contato) }
        }
    }

    class CallbackDiferenca : DiffUtil.ItemCallback<Contato>() {
        override fun areItemsTheSame(itemAntigo: Contato, itemNovo: Contato) = itemAntigo.id == itemNovo.id
        override fun areContentsTheSame(itemAntigo: Contato, itemNovo: Contato) = itemAntigo == itemNovo
    }
}
