package com.example.listadecompras

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.example.listadecompras.data.AppDatabase
import com.example.listadecompras.data.Item
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddEditActivity : AppCompatActivity() {

    private lateinit var editName: EditText
    private lateinit var editQuantity: EditText
    private lateinit var btnSave: Button
    private lateinit var db: AppDatabase
    private var itemId: Int = 0
    private var isEditing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        db = AppDatabase.getInstance(this)

        editName = findViewById(R.id.editName)
        editQuantity = findViewById(R.id.editQuantity)
        btnSave = findViewById(R.id.btnSave)

        itemId = intent.getIntExtra("item_id", 0)
        if (itemId != 0) {
            isEditing = true
            supportActionBar?.title = "Editar Item"
            loadItem(itemId)
        } else {
            supportActionBar?.title = "Adicionar Item"
        }

        btnSave.setOnClickListener { saveItem() }
    }

    private fun loadItem(id: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val item = db.itemDao().getItemById(id)
            if (item != null) {
                runOnUiThread {
                    editName.setText(item.name)
                    editQuantity.setText(item.quantity.toString())
                }
            }
        }
    }

    private fun saveItem() {
        val name = editName.text.toString().trim()
        val quantityText = editQuantity.text.toString().trim()
        if (name.isEmpty() || quantityText.isEmpty()) return
        val quantity = quantityText.toIntOrNull() ?: 0

        CoroutineScope(Dispatchers.IO).launch {
            if (isEditing) {
                val item = db.itemDao().getItemById(itemId)
                item?.let {
                    it.name = name
                    it.quantity = quantity
                    db.itemDao().update(it)
                }
            } else {
                val newItem = Item(name = name, quantity = quantity)
                db.itemDao().insert(newItem)
            }
            startNotificationService()
            runOnUiThread { finish() }
        }
    }

    private fun startNotificationService() {
        startService(Intent(this, NotificationService::class.java))
    }
}