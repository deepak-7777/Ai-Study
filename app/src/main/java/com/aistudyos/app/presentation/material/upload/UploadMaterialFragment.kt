package com.aistudyos.app.presentation.material.upload

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.aistudyos.app.R
import com.aistudyos.app.core.common.extensions.showToast
import com.aistudyos.app.core.common.models.UiState
import com.aistudyos.app.databinding.FragmentUploadMaterialBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class UploadMaterialFragment : Fragment(R.layout.fragment_upload_material) {

    private var _b: FragmentUploadMaterialBinding? = null
    private val b get() = _b!!
    private val viewModel: UploadViewModel by viewModels()
    private val args: UploadMaterialFragmentArgs by navArgs()

    private val pickFile = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri = result.data?.data ?: return@registerForActivityResult
            viewModel.selectedFileUri = uri
            val name = uri.lastPathSegment ?: "Selected file"
            viewModel.selectedFileName = name
            b.tvSelectedFile.text = name
            b.tvSelectedFile.isVisible = true
            b.ivFileIcon.isVisible = true
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _b = FragmentUploadMaterialBinding.bind(view)

        b.uploadStudyMaterial.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        b.btnPickFile.setOnClickListener {
            val mimeType = if (viewModel.selectedFileType == "PDF") "application/pdf" else "audio/*"
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = mimeType
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            pickFile.launch(intent)
        }

        b.rgFileType.setOnCheckedChangeListener { _, id ->
            viewModel.selectedFileType = if (id == R.id.rb_pdf) "PDF" else "AUDIO"
        }

        b.btnUpload.setOnClickListener {
            val title = b.etTitle.text.toString().trim()
            if (viewModel.selectedFileUri == null) { showToast("Please select a file"); return@setOnClickListener }
            viewModel.upload(args.subjectId, title)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uploadState.collect { state ->
                    b.progressBar.isVisible = state is UiState.Loading
                    b.btnUpload.isEnabled   = state !is UiState.Loading
                    when (state) {
                        is UiState.Success -> {
                            showToast("Upload successful!")
                            findNavController().navigateUp()
                        }
                        is UiState.Error -> {
                            showToast(state.message)
                            b.tvUploadError.isVisible = true
                            b.tvUploadError.text = state.message
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
