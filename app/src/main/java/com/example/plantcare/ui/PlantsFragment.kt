package com.example.plantcare.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.plantcare.R
import com.example.plantcare.data.UiState
import com.example.plantcare.databinding.FragmentPlantsBinding
import com.example.plantcare.util.NetworkUtils
import com.example.plantcare.util.filterPlants
import com.example.plantcare.viewmodel.PlantViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar

class PlantsFragment : Fragment() {

    private var _binding: FragmentPlantsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlantViewModel by activityViewModels()
    private lateinit var adapter: PlantAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlantsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PlantAdapter(
            showWaterButton = false,
            onClick = { plant ->
                startActivity(PlantDetailActivity.newIntent(requireContext(), plant.id))
            },
            onWater = { }
        )
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        setupChips()
        setupSearch()

        binding.fabAdd.setOnClickListener {
            startActivity(PlantFormActivity.newIntent(requireContext(), null))
        }
        binding.btnRetry.setOnClickListener { viewModel.retry() }
        binding.btnSeedEmpty.setOnClickListener {
            viewModel.addSamples()
            Snackbar.make(binding.root, R.string.samples_added, Snackbar.LENGTH_SHORT).show()
        }

        viewModel.state.observe(viewLifecycleOwner) { render() }
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.setTitle(R.string.tab_plants)
    }

    private fun setupChips() {
        val jenisValues: List<String> = resources.getStringArray(R.array.jenis_array).toList()
        val chipLabels: List<String> = listOf(getString(R.string.filter_all)) + jenisValues
        val chipValues: List<String> = listOf("") + jenisValues

        chipLabels.forEachIndexed { index, label ->
            val chip = layoutInflater.inflate(
                R.layout.item_chip_filter, binding.chipGroupJenis, false
            ) as Chip
            chip.id = View.generateViewId()
            chip.text = label
            chip.tag = chipValues[index]
            chip.isChecked = chipValues[index] == viewModel.jenis
            binding.chipGroupJenis.addView(chip)
        }

        binding.chipGroupJenis.setOnCheckedStateChangeListener { group, checkedIds ->
            val chip = checkedIds.firstOrNull()?.let { group.findViewById<Chip>(it) }
            viewModel.jenis = (chip?.tag as? String) ?: ""
            render()
        }
    }

    private fun setupSearch() {
        binding.searchView.setQuery(viewModel.query, false)
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.query = newText.orEmpty()
                render()
                return true
            }
        })
    }

    private fun render() {
        val state = viewModel.state.value ?: return

        binding.progress.isVisible = state is UiState.Loading
        binding.errorView.isVisible = state is UiState.Error
        binding.recycler.isVisible = false
        binding.emptyView.isVisible = false
        binding.tvOffline.isVisible = false

        when (state) {
            is UiState.Loading -> Unit
            is UiState.Error -> binding.tvError.text = state.message
            is UiState.Success -> {
                val filtered = filterPlants(state.plants, viewModel.query, viewModel.jenis)
                adapter.submitList(filtered)
                binding.recycler.isVisible = filtered.isNotEmpty()
                binding.emptyView.isVisible = filtered.isEmpty()
                binding.tvEmpty.setText(
                    if (state.plants.isEmpty()) R.string.empty_plants else R.string.empty_search
                )
                binding.btnSeedEmpty.isVisible = state.plants.isEmpty()
                binding.tvOffline.isVisible =
                    state.fromCache && !NetworkUtils.isOnline(requireContext())
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
