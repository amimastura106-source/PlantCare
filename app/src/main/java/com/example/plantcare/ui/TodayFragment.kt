package com.example.plantcare.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.plantcare.R
import com.example.plantcare.data.UiState
import com.example.plantcare.databinding.FragmentTodayBinding
import com.example.plantcare.util.daysUntilDue
import com.example.plantcare.util.nextDueMillis
import com.example.plantcare.viewmodel.PlantViewModel
import com.google.android.material.snackbar.Snackbar

class TodayFragment : Fragment() {

    private var _binding: FragmentTodayBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlantViewModel by activityViewModels()
    private lateinit var adapter: PlantAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTodayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PlantAdapter(
            showWaterButton = true,
            onClick = { plant ->
                startActivity(PlantDetailActivity.newIntent(requireContext(), plant.id))
            },
            onWater = { plant ->
                viewModel.markWatered(plant)
                Snackbar.make(
                    binding.root,
                    getString(R.string.msg_watered, plant.nama),
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        )
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        binding.btnRetry.setOnClickListener { viewModel.retry() }
        viewModel.state.observe(viewLifecycleOwner) { render() }
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.setTitle(R.string.tab_today)
    }

    private fun render() {
        val state = viewModel.state.value ?: return

        binding.progress.isVisible = state is UiState.Loading
        binding.errorView.isVisible = state is UiState.Error
        binding.recycler.isVisible = false
        binding.emptyView.isVisible = false
        binding.tvSummary.isVisible = false

        when (state) {
            is UiState.Loading -> Unit
            is UiState.Error -> binding.tvError.text = state.message
            is UiState.Success -> {
                val due = state.plants
                    .filter { it.daysUntilDue() <= 0 }
                    .sortedBy { it.nextDueMillis() }
                adapter.submitList(due)
                binding.recycler.isVisible = due.isNotEmpty()
                binding.emptyView.isVisible = due.isEmpty()
                binding.tvSummary.isVisible = due.isNotEmpty()
                binding.tvSummary.text = getString(R.string.today_summary, due.size)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
