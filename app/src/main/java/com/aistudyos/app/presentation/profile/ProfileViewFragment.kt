package com.aistudyos.app.presentation.profile

import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.aistudyos.app.R
import com.aistudyos.app.databinding.FragmentProfileViewBinding
import com.bumptech.glide.Glide

class ProfileViewFragment : Fragment(R.layout.fragment_profile_view) {

    private var _binding: FragmentProfileViewBinding? = null
    private val binding get() = _binding!!

    // 🔥 Zoom variables
    private val matrix = Matrix()
    private var scale = 1f
    private lateinit var scaleDetector: ScaleGestureDetector
    private lateinit var gestureDetector: GestureDetector

    private var startY = 0f

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileViewBinding.bind(view)

        val imageUrl = arguments?.getString("image_url")

        // 🔥 Load image
        if (imageUrl?.startsWith("content://") == true) {
            Glide.with(requireContext())
                .load(Uri.parse(imageUrl))
                .into(binding.profileImageView)
        } else {
            Glide.with(requireContext())
                .load(imageUrl)
                .into(binding.profileImageView)
        }

        // 🔙 Back
        binding.ProfileViewToolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        // 🔥 Enable matrix scale
        binding.profileImageView.scaleType = android.widget.ImageView.ScaleType.MATRIX

        // 🔥 Pinch Zoom
        scaleDetector = ScaleGestureDetector(requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    scale *= detector.scaleFactor
                    scale = scale.coerceIn(1f, 4f)

                    matrix.setScale(scale, scale,
                        detector.focusX,
                        detector.focusY
                    )

                    binding.profileImageView.imageMatrix = matrix
                    return true
                }
            })

        // 🔥 Double Tap Zoom
        gestureDetector = GestureDetector(requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDoubleTap(e: MotionEvent): Boolean {
                    scale = if (scale > 1f) 1f else 2f

                    matrix.setScale(scale, scale,
                        e.x,
                        e.y
                    )
                    binding.profileImageView.imageMatrix = matrix
                    return true
                }
            })

        // 🔥 Touch listener (zoom + swipe down)
        binding.profileImageView.setOnTouchListener { _, event ->

            scaleDetector.onTouchEvent(event)
            gestureDetector.onTouchEvent(event)

            when (event.action) {
                MotionEvent.ACTION_DOWN -> startY = event.rawY

                MotionEvent.ACTION_MOVE -> {
                    val diffY = event.rawY - startY

                    if (diffY > 300 && scale == 1f) { // 👈 only when not zoomed
                        findNavController().popBackStack()
                    }
                }
            }
            true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}