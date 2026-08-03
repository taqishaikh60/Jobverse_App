package com.example.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.databinding.ItemExpertCardBinding
import com.example.databinding.ItemJobCardBinding
import com.example.data.model.User
import com.example.data.model.Job

class ExpertAdapter(private val onClick: (User) -> Unit) : ListAdapter<User, ExpertAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemExpertCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemExpertCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.tvExpertItemName.text = item.name
        holder.binding.tvExpertItemCategory.text = item.skills ?: "All"
        holder.binding.tvExpertItemExperience.text = "${item.experience} years experience"
        holder.binding.tvExpertItemLocation.text = item.location ?: "Sindh"
        holder.binding.tvExpertItemRating.text = String.format("%.1f", item.rating ?: 5.0f)

        // Set initials
        val initials = if (item.name.length >= 2) item.name.substring(0, 2).uppercase() else "HM"
        holder.binding.tvExpertItemAvatarInitials.text = initials

        holder.itemView.setOnClickListener { onClick(item) }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.cnic == newItem.cnic
        override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
    }
}

class JobAdapter(private val onDelete: ((Job) -> Unit)? = null, private val onClick: (Job) -> Unit) : ListAdapter<Job, JobAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemJobCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemJobCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.tvJobItemTitle.text = item.title
        holder.binding.tvJobItemOwner.text = "Posted by: ${item.postedByUserName}"
        holder.binding.tvJobItemBudget.text = item.budget
        holder.binding.tvJobItemDescription.text = item.description
        holder.binding.tvJobItemLocation.text = item.location
        holder.binding.tvJobItemCategoryLabel.text = item.category

        // Select emoji matching category
        val categoryEmoji = when (item.category.lowercase()) {
            "electrician" -> "💡"
            "plumber" -> "🔧"
            "carpenter" -> "🪚"
            "mason" -> "🧱"
            "painter" -> "🎨"
            "tailor" -> "🪡"
            "gardener" -> "🌿"
            else -> "📝"
        }
        holder.binding.tvJobItemCategoryEmoji.text = categoryEmoji

        holder.itemView.setOnClickListener { onClick(item) }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Job>() {
        override fun areItemsTheSame(oldItem: Job, newItem: Job) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Job, newItem: Job) = oldItem == newItem
    }
}
