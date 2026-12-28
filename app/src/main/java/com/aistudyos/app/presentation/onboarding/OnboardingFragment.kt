package com.aistudyos.app.presentation.onboarding

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.aistudyos.app.R
import com.aistudyos.app.data.local.prefs.SessionManager
import com.aistudyos.app.databinding.FragmentOnboardingBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingFragment : Fragment(R.layout.fragment_onboarding) {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    @Inject lateinit var sessionManager: SessionManager

    private val pages = listOf(
        OnboardingPage(R.drawable.ic_onboard_study, "Smart Study AI", "Upload PDFs & audio. AI generates notes, quizzes & revision plans for you."),
        OnboardingPage(R.drawable.ic_onboard_chat,  "Chat With Material", "Ask any question about your uploaded material and get instant AI answers."),
        OnboardingPage(R.drawable.ic_onboard_quiz,  "Quiz & Track Progress", "Auto-generated quizzes identify weak topics and track your improvement.")
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentOnboardingBinding.bind(view)

        val adapter = OnboardingAdapter(pages)
        binding.viewPager.adapter = adapter
        binding.dotsIndicator.attachTo(binding.viewPager)

        binding.btnNext.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current < pages.size - 1) {
                binding.viewPager.currentItem = current + 1
            } else {
                finishOnboarding()
            }
        }

        binding.tvSkip.setOnClickListener { finishOnboarding() }

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.btnNext.text = if (position == pages.size - 1) "Get Started" else "Next"
                binding.tvSkip.visibility = if (position == pages.size - 1) View.INVISIBLE else View.VISIBLE
            }
        })
    }



    //    private fun finishOnboarding() {
//        lifecycleScope.launch {
//            sessionManager.setOnboardingDone()
//            findNavController().navigate(R.id.action_onboarding_to_login)
//        }
//    }
private fun finishOnboarding() {
    lifecycleScope.launch {
        sessionManager.setOnboardingDone()

        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.onboardingFragment) {
            navController.navigate(R.id.action_onboarding_to_login)
        }
    }
}

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

data class OnboardingPage(val imageRes: Int, val title: String, val description: String)
