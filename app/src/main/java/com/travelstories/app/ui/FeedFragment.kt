package com.travelstories.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ListenerRegistration
import com.travelstories.app.data.FirebaseRepository
import com.travelstories.app.data.Story
import com.travelstories.app.databinding.FragmentFeedBinding
import com.travelstories.app.util.show

class FeedFragment : Fragment() {
    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private val adapter = StoryAdapter()
    private var listener: ListenerRegistration? = null
    private var allStories: List<Story> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.storiesList.layoutManager = LinearLayoutManager(requireContext())
        binding.storiesList.adapter = adapter
        binding.searchInput.editText?.addTextChangedListener { filter(it?.toString().orEmpty()) }
        binding.swipeRefresh.setOnRefreshListener { startListening() }
        startListening()
    }

    private fun startListening() {
        listener?.remove()
        binding.progress.show(true)
        binding.errorMessage.show(false)
        listener = repository.listenToFeed(
            onChanged = { stories ->
                if (!isAdded) return@listenToFeed
                binding.progress.show(false)
                binding.swipeRefresh.isRefreshing = false
                allStories = stories
                filter(binding.searchInput.editText?.text?.toString().orEmpty())
            },
            onError = { error ->
                if (!isAdded) return@listenToFeed
                binding.progress.show(false)
                binding.swipeRefresh.isRefreshing = false
                binding.errorMessage.text = error.localizedMessage ?: "Could not load stories. Check your connection."
                binding.errorMessage.show(true)
                binding.emptyMessage.show(allStories.isEmpty())
            }
        )
    }

    // Case-insensitive, live client-side search avoids an extra query/index for this small free-tier project.
    private fun filter(query: String) {
        val normalized = query.trim().lowercase()
        val visible = if (normalized.isBlank()) allStories else allStories.filter {
            it.destinationNameLowercase.contains(normalized) || it.travelCategoryLowercase.contains(normalized)
        }
        adapter.submitList(visible)
        binding.emptyMessage.text = if (normalized.isBlank()) "No stories yet. Add the first one!" else "No matching destination or travel type."
        binding.emptyMessage.show(visible.isEmpty())
    }

    override fun onStop() {
        listener?.remove()
        listener = null
        super.onStop()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
