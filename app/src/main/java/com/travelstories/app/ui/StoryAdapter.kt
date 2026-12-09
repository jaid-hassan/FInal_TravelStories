package com.travelstories.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.travelstories.app.R
import com.travelstories.app.data.Story
import com.travelstories.app.databinding.ItemStoryBinding
import com.travelstories.app.util.ImageCodec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StoryAdapter(private val onEditClick: ((Story) -> Unit)? = null) :
    RecyclerView.Adapter<StoryAdapter.StoryViewHolder>() {

    private val items = mutableListOf<Story>()

    fun submitList(newItems: List<Story>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val binding = ItemStoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) = holder.bind(items[position])
    override fun getItemCount(): Int = items.size

    inner class StoryViewHolder(private val binding: ItemStoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(story: Story) = with(binding) {
            destinationName.text = story.destinationName
            travelCategory.text = root.context.getString(R.string.category_format, story.travelCategory)
            rating.text = root.context.getString(R.string.rating_format, story.rating)
            usernameAndDate.text = root.context.getString(
                R.string.by_user_on_date,
                story.username,
                story.createdAt?.toDate()?.let(::formatDate) ?: root.context.getString(R.string.just_now)
            )
            storyText.text = story.storyText
            if (story.photoBase64.isNotBlank()) ImageCodec.loadDataUri(photo, story.photoBase64)
            else photo.setImageResource(android.R.drawable.ic_menu_report_image)
            editButton.isVisible = onEditClick != null
            editButton.setOnClickListener { onEditClick?.invoke(story) }
        }
    }

    private fun formatDate(date: Date): String =
        SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(date)
}
