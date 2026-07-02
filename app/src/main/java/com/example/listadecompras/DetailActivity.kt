package com.example.listadecompras

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.listadecompras.data.AppDatabase
import com.example.listadecompras.data.Item
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    private lateinit var textName: TextView
    private lateinit var textQuantity: TextView
    private lateinit var checkPurchased: CheckBox
    private lateinit var btnDelete: Button
    private lateinit var db: AppDatabase

    private var itemId: Int = 0
    private var currentItem: Item? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        db = AppDatabase.getInstance(this)

        textName = findViewById(R.id.textName)
        textQuantity = findViewById(R.id.textQuantity)
        checkPurchased = findViewById(R.id.checkPurchased)
        btnDelete = findViewById(R.id.btnDelete)

        itemId = intent.getIntExtra("item_id", 0)
        if (itemId == 0) {
            finish()
            return
        }

        loadItem()

        checkPurchased.setOnCheckedChangeListener { _, isChecked ->
            currentItem?.let {
                it.purchased = isChecked
                updateItem(it)
            }
        }

        btnDelete.setOnClickListener {
            currentItem?.let { deleteItem(it) }
        }
    }

    private fun loadItem() {
        CoroutineScope(Dispatchers.IO).launch {
            val item = db.itemDao().getItemById(itemId)
            if (item != null) {
                currentItem = item
                runOnUiThread {
                    textName.text = item.name
                    textQuantity.text = "Quantidade: ${item.quantity}"
                    checkPurchased.isChecked = item.purchased
                }
            } else {
                runOnUiThread { finish() }
            }
        }
    }

    private fun updateItem(item: Item) {
        CoroutineScope(Dispatchers.IO).launch {
            db.itemDao().update(item)
            startNotificationService()
        }
    }

    private fun deleteItem(item: Item) {
        CoroutineScope(Dispatchers.IO).launch {
            db.itemDao().delete(item)
            startNotificationService()
            runOnUiThread {
                Toast.makeText(this@DetailActivity, "Item excluído", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun startNotificationService() {
        startService(Intent(this, NotificationService::class.java))
    }
}