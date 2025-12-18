package com.example.firebasehomework

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.firebasehomework.databinding.ProductItemBinding

class ProductAdapter : ListAdapter<Product, ProductAdapter.MyViewHolder>(DiffUtilCallback()) {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val binding = ProductItemBinding.bind(itemView)

        fun bind(item: Product) = with(binding) {
            productNameTV.text = item.name
            productPriceTV.text = "Price: $${String.format("%.2f", item.price)}"
            productStockTV.text = "Stock: ${item.stock}"
        }
    }

    class DiffUtilCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.name == newItem.name
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.product_item, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val product = getItem(position)
        holder.bind(product)
        
        holder.itemView.setOnClickListener {
            val message = "Product: ${product.name}\nPrice: $${String.format("%.2f", product.price)}\nStock: ${product.stock}"
            Toast.makeText(holder.itemView.context, message, Toast.LENGTH_SHORT).show()
        }
    }
}

