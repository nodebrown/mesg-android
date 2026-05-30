package com.lacosec.mesg

import android.Manifest
import android.os.Bundle
import android.os.PersistableBundle
import android.text.Editable
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.material.textfield.TextInputEditText
import com.lacosec.mesg.events.EventBus
import com.lacosec.mesg.events.EventType
import com.lacosec.mesg.models.Contact
import com.lacosec.mesg.services.crypto.KeyManager

class ContactAddActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.contact_add);
        val contactNameElement = findViewById<TextInputEditText>(R.id.nameInput)
        val publicKeyElement = findViewById<TextInputEditText>(R.id.publicKeyInput)
        val contactAddButton = findViewById<Button>(R.id.addContactButton)

        contactAddButton.setOnClickListener {
            val name = contactNameElement.text.toString()
            val publicKeyValue = publicKeyElement.text.toString()
            if (
                name.isEmpty()
                || publicKeyValue.isEmpty()
            ) {

                Toast.makeText(
                    this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }
            try {
                val publicKeyByte = KeyManager.publicKeyFromBase64(publicKeyValue)
                val contact = Contact("", name, publicKeyValue)
                contactNameElement.text?.clear()
                publicKeyElement.text?.clear()
                EventBus.emit(contact, EventType.ADD_CONTACT, this)
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this,
                        "Invalid publicKey",
                        Toast.LENGTH_SHORT)
                        .show()
                }
                e.printStackTrace();
            }
        }
    }
}