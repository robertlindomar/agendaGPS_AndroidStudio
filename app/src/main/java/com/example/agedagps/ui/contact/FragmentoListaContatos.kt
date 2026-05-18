package com.example.agedagps.ui.contact

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.agedagps.R
import com.example.agedagps.databinding.FragmentContactListBinding
import com.example.agedagps.util.AuxiliarPermissao
import com.example.agedagps.util.UtilitarioDistancia
import com.example.agedagps.viewmodel.FabricaViewModelContato
import com.example.agedagps.viewmodel.ViewModelContato
import kotlinx.coroutines.launch

class FragmentoListaContatos : Fragment() {

    private var _binding: FragmentContactListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ViewModelContato by viewModels {
        FabricaViewModelContato(requireActivity().application)
    }

    private lateinit var adaptador: AdaptadorContato

    private val lancadorPermissaoLocalizacao = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { viewModel.atualizarLocalizacaoUsuario() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adaptador = AdaptadorContato(
            aoClicarItem = { contato ->
                findNavController().navigate(
                    R.id.fragmentoFormularioContato,
                    bundleOf(ARG_ID_CONTATO to contato.id)
                )
            },
            provedorDistancia = { contato ->
                val locUsuario = viewModel.localizacaoUsuario.value
                if (locUsuario != null) {
                    UtilitarioDistancia.distanciaAteContato(locUsuario.first, locUsuario.second, contato)
                } else null
            }
        )

        binding.listaContatos.adapter = adaptador
        binding.listaContatos.setHasFixedSize(true)

        binding.fabAdicionarContato.setOnClickListener {
            findNavController().navigate(
                R.id.fragmentoFormularioContato,
                bundleOf(ARG_ID_CONTATO to 0L)
            )
        }

        if (AuxiliarPermissao.temPermissaoLocalizacao(this)) {
            viewModel.atualizarLocalizacaoUsuario()
        } else {
            AuxiliarPermissao.solicitarPermissaoLocalizacao(lancadorPermissaoLocalizacao)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.contatos.collect { contatos ->
                    adaptador.submitList(contatos)
                    binding.vistaVazia.visibility =
                        if (contatos.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (AuxiliarPermissao.temPermissaoLocalizacao(this)) {
            viewModel.atualizarLocalizacaoUsuario()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_ID_CONTATO = "idContato"
    }
}
