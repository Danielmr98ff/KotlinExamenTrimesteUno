package com.example.kotlin_examen_1tri

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kotlin_examen_1tri.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var listaPlantas: MutableList<Planta>
    private lateinit var adapter: PlantaAdapter
    private lateinit var nuevaPlantaLauncher: ActivityResultLauncher<Intent>
    private lateinit var detalleLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)

        listaPlantas = restaurarLista(savedInstanceState) ?: PlantaProvider.cargarLista()
        initLaunchers()
        initRecyclerView()
        setupSwipeRefresh()
    }

    @Suppress("UNCHECKED_CAST", "DEPRECATION")
    private fun restaurarLista(savedInstanceState: Bundle?): MutableList<Planta>? {
        val guardada = savedInstanceState?.getSerializable(KEY_LISTA) as? ArrayList<Planta>
        return guardada?.toMutableList()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putSerializable(KEY_LISTA, ArrayList(listaPlantas))
    }

    private fun initLaunchers() {
        nuevaPlantaLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.getPlantaExtra()?.let { nueva ->
                    listaPlantas.add(nueva)
                    actualizarLista { binding.rvPlantas.scrollToPosition(listaPlantas.lastIndex) }
                }
            }
        }

        detalleLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.getPlantaExtra()?.let { actualizada ->
                    val posicion = listaPlantas.indexOfFirst { it.id == actualizada.id }
                    if (posicion != -1) {
                        listaPlantas[posicion] = actualizada
                        actualizarLista()
                    }
                }
            }
        }
    }

    private fun initRecyclerView() {
        adapter = PlantaAdapter { planta -> onItemSelected(planta) }
        binding.rvPlantas.layoutManager = LinearLayoutManager(this)
        binding.rvPlantas.adapter = adapter
        binding.rvPlantas.setHasFixedSize(true)
        binding.rvPlantas.itemAnimator = DefaultItemAnimator()
        actualizarLista()
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(R.color.verde_primario)
        binding.swipeRefresh.setOnRefreshListener {
            listaPlantas.sortWith(
                compareBy<Planta> { if (it.estadoSalud == EstadoSalud.NECESITA_ATENCION) 0 else 1 }
                    .thenBy { it.fechaHoraUltimoRiego }
            )
            actualizarLista { binding.rvPlantas.scrollToPosition(0) }
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun actualizarLista(alTerminar: (() -> Unit)? = null) {
        adapter.submitList(listaPlantas.toList()) { alTerminar?.invoke() }
    }

    private fun onItemSelected(planta: Planta) {
        val intent = Intent(this, PlantaDetalleActivity::class.java)
        intent.putExtra(Extras.PLANTA, planta)
        detalleLauncher.launch(intent)
    }

    private fun abrirNuevaPlanta() {
        nuevaPlantaLauncher.launch(Intent(this, NuevaPlantaActivity::class.java))
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        menu?.findItem(R.id.action_add)?.actionView?.setOnClickListener { abrirNuevaPlanta() }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_add -> {
                abrirNuevaPlanta()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    companion object {
        private const val KEY_LISTA = "lista_plantas"
    }
}