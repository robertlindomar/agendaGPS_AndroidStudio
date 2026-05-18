package com.example.agedagps.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.agedagps.R
import com.example.agedagps.databinding.FragmentSearchBinding
import com.example.agedagps.ui.contact.AdaptadorResultadoBusca
import com.example.agedagps.ui.contact.FragmentoListaContatos
import com.example.agedagps.viewmodel.ContatoComDistancia
import com.example.agedagps.viewmodel.FabricaViewModelBusca
import com.example.agedagps.viewmodel.ViewModelBusca
import kotlinx.coroutines.launch

class FragmentoBusca : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ViewModelBusca by viewModels {
        FabricaViewModelBusca(requireActivity().application)
    }

    private lateinit var adaptador: AdaptadorResultadoBusca

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adaptador = AdaptadorResultadoBusca { item -> aoSelecionarContato(item) }
        binding.searchResultsRecycler.adapter = adaptador

        binding.searchInput.doAfterTextChanged { texto ->
            viewModel.definirConsultaBusca(texto?.toString().orEmpty())
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.resultadosBusca.collect { resultados ->
                    adaptador.submitList(resultados)
                    binding.emptySearchView.visibility =
                        if (resultados.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    // Navega para o formulário de edição do contato selecionado.
    private fun aoSelecionarContato(item: ContatoComDistancia) {
        findNavController().navigate(
            R.id.fragmentoFormularioContato,
            bundleOf(FragmentoListaContatos.ARG_ID_CONTATO to item.contato.id)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
