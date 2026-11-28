package com.example.sipolahmobile.ui.feature.kumpul

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sipolahmobile.databinding.ItemLoadMoreBinding

/**
 * Simple adapter that shows a single "Load more" button at the end of the list.
 * The activity should handle the click and request more items from the ViewModel.
 */
class LoadMoreAdapter(
    private val onLoadMoreClicked: () -> Unit
) : RecyclerView.Adapter<LoadMoreAdapter.LoadMoreViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoadMoreViewHolder {
        val binding = ItemLoadMoreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LoadMoreViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LoadMoreViewHolder, position: Int) {
        holder.binding.btnLoadMore.setOnClickListener { onLoadMoreClicked() }
    }

    override fun getItemCount(): Int = 1 // always a single button

    class LoadMoreViewHolder(val binding: ItemLoadMoreBinding) : RecyclerView.ViewHolder(binding.root)
}
