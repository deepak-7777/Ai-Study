package com.aistudyos.app.presentation.onboarding

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.aistudyos.app.databinding.ItemOnboardingPageBinding

class OnboardingAdapter(private val pages: List<OnboardingPage>) :
    RecyclerView.Adapter<OnboardingAdapter.PageVH>() {

    inner class PageVH(val b: ItemOnboardingPageBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        PageVH(ItemOnboardingPageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = pages.size

    override fun onBindViewHolder(holder: PageVH, position: Int) {
        val page = pages[position]
        holder.b.ivIllustration.setImageResource(page.imageRes)
        holder.b.tvTitle.text = page.title
        holder.b.tvDescription.text = page.description
    }
}
