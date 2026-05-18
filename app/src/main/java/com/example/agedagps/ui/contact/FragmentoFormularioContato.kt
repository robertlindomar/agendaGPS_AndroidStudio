package com.example.agedagps.ui.contact

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.agedagps.R
import com.example.agedagps.databinding.FragmentContactFormBinding
import com.example.agedagps.util.AuxiliarPermissao
import com.example.agedagps.util.NavegacaoMapas
import com.example.agedagps.viewmodel.FabricaViewModelContato
import com.example.agedagps.viewmodel.ViewModelContato
import kotlinx.coroutines.launch

class FragmentoFormularioContato : Fragment() {

    private var _binding: FragmentContactFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ViewModelContato by viewModels {
        FabricaViewModelContato(requireActivity().application)
    }

    private var latitudeCapturada: Double? = null
    private var longitudeCapturada: Double? = null

    private val idContatoExistente: Long
        get() = arguments?.getLong(FragmentoListaContatos.ARG_ID_CONTATO, 0L) ?: 0L

    private val lancadorPermissaoLocalizacao = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { concedidas ->
        if (concedidas.values.all { it }) {
            capturarLocalizacao()
        } else {
            Toast.makeText(requireContext(), R.string.location_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnUseLocation.setOnClickListener {
            if (AuxiliarPermissao.temPermissaoLocalizacao(this)) {
                capturarLocalizacao()
            } else {
                AuxiliarPermissao.solicitarPermissaoLocalizacao(lancadorPermissaoLocalizacao)
            }
        }

        binding.btnSave.setOnClickListener { salvarContato() }

        binding.btnDelete.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                val contato = viewModel.obterContato(idContatoExistente)
                if (contato != null) {
                    viewModel.excluirContato(contato)
                }
            }
        }

        binding.btnNavigate.setOnClickListener {
            val lat = latitudeCapturada
            val lon = longitudeCapturada
            if (lat != null && lon != null) {
                NavegacaoMapas.navegarAteContato(requireContext(), lat, lon)
            } else {
                Toast.makeText(requireContext(), R.string.no_location, Toast.LENGTH_SHORT).show()
            }
        }

        if (idContatoExistente != 0L) {
            binding.btnDelete.visibility = View.VISIBLE
            binding.btnNavigate.visibility = View.VISIBLE
            carregarContato(idContatoExistente)
        } else {
            binding.btnDelete.visibility = View.GONE
            binding.btnNavigate.visibility = View.GONE
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estadoOperacao.collect { estado ->
                    when (estado) {
                        is ViewModelContato.EstadoOperacao.Sucesso,
                        is ViewModelContato.EstadoOperacao.Excluido -> {
                            viewModel.reiniciarEstadoOperacao()
                            findNavController().navigateUp()
                        }
                        is ViewModelContato.EstadoOperacao.Erro -> {
                            Toast.makeText(requireContext(), estado.mensagem, Toast.LENGTH_LONG).show()
                            viewModel.reiniciarEstadoOperacao()
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    // Carrega os dados de um contato existente nos campos do formulário.
    private fun carregarContato(id: Long) {
        viewLifecycleOwner.lifecycleScope.launch {
            val contato = viewModel.obterContato(id) ?: return@launch
            binding.inputNome.setText(contato.nome)
            binding.inputTelefone.setText(contato.telefone)
            binding.inputEmail.setText(contato.email)
            binding.inputEndereco.setText(contato.endereco)
            latitudeCapturada = contato.latitude
            longitudeCapturada = contato.longitude
            atualizarRotuloLocalizacao()
        }
    }

    // Captura a localização GPS atual do dispositivo.
    private fun capturarLocalizacao() {
        binding.btnUseLocation.isEnabled = false
        viewModel.capturarLocalizacaoAtual(
            aoSucesso = { lat, lon ->
                latitudeCapturada = lat
                longitudeCapturada = lon
                atualizarRotuloLocalizacao()
                binding.btnUseLocation.isEnabled = true
                Toast.makeText(requireContext(), R.string.location_captured, Toast.LENGTH_SHORT).show()
            },
            aoErro = {
                binding.btnUseLocation.isEnabled = true
                Toast.makeText(requireContext(), R.string.location_error, Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Atualiza o texto que mostra as coordenadas capturadas.
    private fun atualizarRotuloLocalizacao() {
        val lat = latitudeCapturada
        val lon = longitudeCapturada
        binding.locationStatus.text = if (lat != null && lon != null) {
            getString(R.string.location_coordinates, lat, lon)
        } else {
            getString(R.string.no_location)
        }
    }

    // Valida e envia os dados do formulário para salvar.
    private fun salvarContato() {
        val nome = binding.inputNome.text?.toString().orEmpty()
        if (nome.isBlank()) {
            binding.inputNomeLayout.error = getString(R.string.field_required)
            return
        }
        binding.inputNomeLayout.error = null

        viewModel.salvarContato(
            id = idContatoExistente,
            nome = nome,
            telefone = binding.inputTelefone.text?.toString().orEmpty(),
            email = binding.inputEmail.text?.toString().orEmpty(),
            endereco = binding.inputEndereco.text?.toString().orEmpty(),
            latitude = latitudeCapturada,
            longitude = longitudeCapturada,
            geocodificarEndereco = true
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
