package com.example.plantcare.ui

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import com.example.plantcare.R
import com.example.plantcare.data.UiState
import com.example.plantcare.databinding.FragmentProfileBinding
import com.example.plantcare.util.ProfilePhotoStore
import com.example.plantcare.util.ReminderScheduler
import com.example.plantcare.util.ThemePrefs
import com.example.plantcare.util.countDueToday
import com.example.plantcare.util.countOverdue
import com.example.plantcare.viewmodel.PlantViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlantViewModel by activityViewModels()

    private val pickAvatar =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uri != null && uid != null && _binding != null) {
                val saved = ProfilePhotoStore.save(requireContext(), uid, uri)
                if (saved != null) {
                    showAvatar()
                } else {
                    Snackbar.make(binding.root, R.string.profile_photo_failed, Snackbar.LENGTH_LONG).show()
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = FirebaseAuth.getInstance().currentUser
        val name = user?.displayName?.takeIf { it.isNotBlank() } ?: getString(R.string.default_user)
        binding.tvName.text = name
        binding.tvEmail.text = user?.email.orEmpty()
        binding.tvAvatar.text = name.first().uppercase()
        showAvatar()
        binding.avatarContainer.setOnClickListener { onAvatarClicked() }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            if (state is UiState.Success) {
                binding.tvCount.text = state.plants.size.toString()
                binding.tvDueToday.text = state.plants.countDueToday().toString()
                binding.tvOverdue.text = state.plants.countOverdue().toString()
            } else {
                val empty = getString(R.string.placeholder_empty)
                binding.tvCount.text = empty
                binding.tvDueToday.text = empty
                binding.tvOverdue.text = empty
            }
        }

        binding.btnSeed.setOnClickListener {
            viewModel.addSamples()
            Snackbar.make(binding.root, R.string.samples_added, Snackbar.LENGTH_SHORT).show()
        }

        val nightMask = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        binding.switchDark.isChecked = nightMask == Configuration.UI_MODE_NIGHT_YES
        binding.switchDark.setOnCheckedChangeListener { _, checked ->
            ThemePrefs.setDarkMode(requireContext(), checked)
        }

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setPositiveButton(R.string.logout) { _, _ -> logout() }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun showAvatar() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val photo = if (uid != null) ProfilePhotoStore.get(requireContext(), uid) else null
        if (photo != null) {
            binding.imgAvatar.isVisible = true
            binding.tvAvatar.isVisible = false
            Glide.with(binding.imgAvatar)
                .load(photo)
                .signature(ObjectKey(photo.lastModified()))
                .centerCrop()
                .into(binding.imgAvatar)
        } else {
            binding.imgAvatar.isVisible = false
            binding.tvAvatar.isVisible = true
        }
    }

    private fun launchAvatarPicker() {
        pickAvatar.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    private fun onAvatarClicked() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        if (ProfilePhotoStore.get(requireContext(), uid) == null) {
            launchAvatarPicker()
            return
        }
        val options = arrayOf(
            getString(R.string.profile_photo_change),
            getString(R.string.profile_photo_remove)
        )
        MaterialAlertDialogBuilder(requireContext())
            .setItems(options) { _, which ->
                if (which == 0) {
                    launchAvatarPicker()
                } else {
                    ProfilePhotoStore.delete(requireContext(), uid)
                    showAvatar()
                    Snackbar.make(binding.root, R.string.profile_photo_removed, Snackbar.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.setTitle(R.string.tab_profile)
    }

    private fun logout() {
        ReminderScheduler.cancelAll(requireContext())
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
