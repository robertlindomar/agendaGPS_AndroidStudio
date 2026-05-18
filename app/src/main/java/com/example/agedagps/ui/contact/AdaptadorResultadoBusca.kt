package com.example.agedagps.ui.contact

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.agedagps.databinding.ItemContactBinding
import com.example.agedagps.util.NavegacaoMapas
import com.example.agedagps.util.UtilitarioDistancia
import com.example.agedagps.viewmodel.ContatoComDistancia

class AdaptadorResultadoBusca(
    private val aoClicarItem: (ContatoComDistancia) -> Unit
) : ListAdapter<ContatoComDistancia, AdaptadorResultadoBusca.ViewHolder>(CallbackDiferenca()) {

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

        // Exibe contato com distância; toque longo abre navegação no mapa.
        fun vincular(item: ContatoComDistancia) {
            val contato = item.contato
            binding.nomeContato.text = contato.nome
            binding.telefoneContato.text = contato.telefone
            binding.distanciaContato.text = when {
                item.distanciaMetros != null -> UtilitarioDistancia.formatarDistancia(item.distanciaMetros)
                contato.temLocalizacao() -> binding.root.context.getString(com.example.agedagps.R.string.location_saved)
                else -> binding.root.context.getString(com.example.agedagps.R.string.no_location)
            }
            binding.root.setOnClickListener { aoClicarItem(item) }
            binding.root.setOnLongClickListener {
                val lat = contato.latitude
                val lon = contato.longitude
                if (lat != null && lon != null) {
                    NavegacaoMapas.navegarAteContato(binding.root.context, lat, lon)
                }
                true
            }
        }
    }

    class CallbackDiferenca : DiffUtil.ItemCallback<ContatoComDistancia>() {
        override fun areItemsTheSame(itemAntigo: ContatoComDistancia, itemNovo: ContatoComDistancia) =
            itemAntigo.contato.id == itemNovo.contato.id

        override fun areContentsTheSame(itemAntigo: ContatoComDistancia, itemNovo: ContatoComDistancia) =
            itemAntigo == itemNovo
    }
}
