package com.example.agedagps

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.agedagps.databinding.ActivityMainBinding

class AtividadePrincipal : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val barrasSistema = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barrasSistema.left, barrasSistema.top, barrasSistema.right, barrasSistema.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)

        val fragmentoNavHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_content_main) as NavHostFragment
        val controladorNav = fragmentoNavHost.navController

        val configuracaoAppBar = AppBarConfiguration(
            setOf(
                R.id.fragmentoListaContatos,
                R.id.fragmentoBusca
            )
        )
        setupActionBarWithNavController(controladorNav, configuracaoAppBar)
        binding.bottomNavigation.setupWithNavController(controladorNav)

        controladorNav.addOnDestinationChangedListener { _, destino, _ ->
            binding.bottomNavigation.visibility = when (destino.id) {
                R.id.fragmentoFormularioContato -> View.GONE
                else -> View.VISIBLE
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val fragmentoNavHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_content_main) as NavHostFragment
        return fragmentoNavHost.navController.navigateUp() || super.onSupportNavigateUp()
    }
}
