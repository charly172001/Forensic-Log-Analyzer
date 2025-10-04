package com.example.forensic
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.forensic.databinding.ItemFindingBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FindingsAdapter : ListAdapter<Finding, FindingsAdapter.VH>(DIFF) {
    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Finding>() {
            override fun areItemsTheSame(o: Finding, n: Finding) = o.timestamp == n.timestamp && o.title == n.title
            override fun areContentsTheSame(o: Finding, n: Finding) = o == n
        }
        private val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    }
    inner class VH(val b: ItemFindingBinding) : RecyclerView.ViewHolder(b.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val inf = LayoutInflater.from(parent.context)
        return VH(ItemFindingBinding.inflate(inf, parent, false))
    }
    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.b.tvTitle.text = "${item.title}  (score ${item.score})"
        holder.b.tvSubtitle.text = "${sdf.format(Date(item.timestamp))} • ${item.detail}"
    }
}
