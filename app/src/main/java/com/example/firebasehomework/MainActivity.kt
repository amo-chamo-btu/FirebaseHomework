package com.example.firebasehomework

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.firebasehomework.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val dbRef: DatabaseReference = FirebaseDatabase.getInstance().getReference("products")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        upload()
        rvInit()
    }

    private fun rvInit() = with(binding) {
        val adapter = ProductAdapter()
        rv.adapter = adapter
        rv.layoutManager = LinearLayoutManager(this@MainActivity)
        loadProducts { products ->
        adapter.submitList(products)
        }
    }

    private fun loadProducts(onComplete: (List<Product>) -> Unit) {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
            val products = mutableListOf<Product>()
            for (productSnapshot in snapshot.children) {
                val product = productSnapshot.getValue(Product::class.java)
                if (product != null) {
                    products.add(product)
                }
            }
            onComplete(products)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@MainActivity,
                    error.message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun upload() = with(binding) {
        uploadBtn.setOnClickListener {
            val name = productNameET.text.toString()
            val price = productPriceET.text.toString()
            val stock = productStockET.text.toString()

            if (name.isEmpty() || price.isEmpty() || stock.isEmpty()) {
                return@setOnClickListener
            }

            val productPrice = price.toDouble()
            val productStock = stock.toInt()

            val product = Product(
                name = name,
                price = productPrice,
                stock = productStock
            )

            dbRef.child(name).setValue(product)
            .addOnCompleteListener { result ->
                if (result.isSuccessful) {
                    productNameET.text.clear()
                    productPriceET.text.clear()
                    productStockET.text.clear()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        result.exception?.message ?: "Upload failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this@MainActivity,
                    it.message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun createSampleProducts() {
        val sampleProducts = listOf(
            Product("Laptop", 999.99, 15),
            Product("Smartphone", 699.99, 30),
            Product("Tablet", 399.99, 25),
            Product("Headphones", 149.99, 50),
            Product("Keyboard", 79.99, 40)
        )

        sampleProducts.forEach { product ->
            dbRef.child(product.name).setValue(product)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    Toast.makeText(
                        this,
                        "Sample product ${product.name} added",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}