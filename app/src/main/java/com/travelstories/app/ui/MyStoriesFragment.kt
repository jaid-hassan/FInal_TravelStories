package com.travelstories.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.travelstories.app.data.FirebaseRepository
import com.travelstories.app.data.Story
import com.travelstories.app.databinding.FragmentMyStoriesBinding
import com.travelstories.app.util.ImageCodec
import com.travelstories.app.util.show
import com.travelstories.app.util.textValue

/** Editing happens in the top panel of this page, never on a separate screen. */
class MyStoriesFragment : Fragment() {
    private var _binding: FragmentMyStoriesBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private val adapter = StoryAdapter(::openEditor)
    private var listener: ListenerRegistration? = null
    private var editingStory: Story? = null
    private var replacementPhoto: Uri? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            persistReadPermission(it)
            replacementPhoto = it
            binding.editPhotoPreview.setImageURI(it)
            binding.editPhotoHint.text = "New photo selected"
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyStoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.storiesList.layoutManager = LinearLayoutManager(requireContext())
        binding.storiesList.adapter = adapter
        binding.changePhotoButton.setOnClickListener { imagePicker.launch(arrayOf("image/*")) }
        binding.saveButton.setOnClickListener { saveChanges() }
        binding.deleteButton.setOnClickListener { confirmDelete() }
        binding.cancelEditButton.setOnClickListener { closeEditor() }
        startListening()
    }

    private fun startListening() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        listener?.remove()
        binding.progress.show(true)
        listener = repository.listenToMyStories(uid,
            onChanged = { stories ->
                if (!isAdded) return@listenToMyStories
                binding.progress.show(false)
                adapter.submitList(stories)
                binding.emptyMessage.show(stories.isEmpty())
            },
            onError = { error ->
                if (!isAdded) return@listenToMyStories
                binding.progress.show(false)
                binding.errorMessage.text = error.localizedMessage ?: "Could not load your stories."
                binding.errorMessage.show(true)
            }
        )
    }

    private fun openEditor(story: Story) = with(binding) {
        editingStory = story
        replacementPhoto = null
        editPanel.show(true)
        editDestinationInput.editText?.setText(story.destinationName)
        editTravelCategoryInput.editText?.setText(story.travelCategory)
        editStoryTextInput.editText?.setText(story.storyText)
        editRatingBar.rating = story.rating.toFloat()
        ImageCodec.loadDataUri(editPhotoPreview, story.photoBase64)
        editPhotoHint.text = "Keep current photo or choose a replacement"
        editPanel.requestFocus()
        scrollContainer.smoothScrollTo(0, 0)
    }

    private fun saveChanges() {
        val story = editingStory ?: return
        val destination = binding.editDestinationInput.textValue()
        val travelCategory = binding.editTravelCategoryInput.textValue()
        val storyText = binding.editStoryTextInput.textValue()
        val rating = binding.editRatingBar.rating.toLong()
        listOf(binding.editDestinationInput, binding.editTravelCategoryInput, binding.editStoryTextInput).forEach { it.error = null }
        when {
            destination.length !in 2..60 -> binding.editDestinationInput.error = "Use 2–60 characters."
            travelCategory.length !in 2..30 -> binding.editTravelCategoryInput.error = "Use 2–30 characters."
            rating !in 1L..5L -> binding.editRatingHint.text = "Choose a rating from 1 to 5."
            storyText.length !in 10..1024 -> binding.editStoryTextInput.error = "Your story must be 10–1024 characters."
            else -> {
                setLoading(true)
                val imageResult = replacementPhoto?.let { ImageCodec.toSmallDataUri(requireContext(), it) }
                    ?: Result.success(story.photoBase64)
                imageResult.onSuccess { image ->
                    repository.updateStory(story, destination, travelCategory, rating, storyText, image) { result ->
                        if (!isAdded) return@updateStory
                        setLoading(false)
                        result.onSuccess { closeEditor() }
                            .onFailure { showEditError(it.localizedMessage ?: "Could not save your changes.") }
                    }
                }.onFailure {
                    setLoading(false)
                    showEditError(it.localizedMessage ?: "Could not prepare this image.")
                }
            }
        }
    }

    private fun confirmDelete() {
        val story = editingStory ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete story?")
            .setMessage("This will permanently remove your story and its photo.")
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton("Delete") { _, _ ->
                setLoading(true)
                repository.deleteStory(story.id) { result ->
                    if (!isAdded) return@deleteStory
                    setLoading(false)
                    result.onSuccess { closeEditor() }
                        .onFailure { showEditError(it.localizedMessage ?: "Could not delete this story.") }
                }
            }.show()
    }

    private fun showEditError(message: String) {
        binding.editMessage.text = message
        binding.editMessage.show(true)
    }

    private fun closeEditor() = with(binding) {
        editingStory = null
        replacementPhoto = null
        editPanel.show(false)
        editMessage.show(false)
    }

    private fun setLoading(loading: Boolean) {
        binding.saveButton.isEnabled = !loading
        binding.deleteButton.isEnabled = !loading
        binding.changePhotoButton.isEnabled = !loading
        binding.progress.show(loading)
        if (loading) binding.editMessage.show(false)
    }

    override fun onStop() {
        listener?.remove()
        listener = null
        super.onStop()
    }

    private fun persistReadPermission(uri: Uri) {
        try {
            requireContext().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Some providers do not support persistence; the immediate read permission still works.
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
