package com.lacosec.mesg

import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.lacosec.mesg.adapters.MessageAdapter
import com.lacosec.mesg.database.DatabaseProvider
import com.lacosec.mesg.events.EventBus
import com.lacosec.mesg.events.EventType
import com.lacosec.mesg.events.SendMessageEvent
import com.lacosec.mesg.models.Contact
import com.lacosec.mesg.models.Message
import com.lacosec.mesg.services.crypto.KeyManager
import com.lacosec.mesg.utils.AESUtil
import kotlin.concurrent.thread
import kotlin.time.Duration

class ChatActivity: AppCompatActivity(), EventBus.EventListener {
    private lateinit var nameDisplay: TextView
    private lateinit var pubKeyDisplay: TextView
    private lateinit var messageAdapter: MessageAdapter
    private lateinit var recyclerView: RecyclerView

    private lateinit var sendButton: FloatingActionButton

    private lateinit var textInput: TextInputEditText
    private lateinit var contact: Contact
    private val messages =
        mutableListOf<Message>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.register(EventType.MESSAGE_LOCALLY_STORED, this)
        setContentView(R.layout.chat_main)

        nameDisplay = findViewById(R.id.userNameDisplay)
        pubKeyDisplay = findViewById(R.id.userPublicKeyDisplay)
        sendButton = findViewById(R.id.messageSend)
        textInput = findViewById(R.id.messageTextBox)
        recyclerView =
            findViewById(R.id.messageRecycler)
        sendButton.setOnClickListener {
            val sendMessageEvent = SendMessageEvent(contact.pubKey,
                textInput.text.toString(), contact.contactId)
            EventBus.emit(sendMessageEvent, EventType.SEND_MESSAGE, this)
            textInput.text?.clear()
        }

        val contactId = intent.getStringExtra("contactId")
        val exists = intent.getBooleanExtra("isExisting", false);
        messageAdapter = MessageAdapter(messages)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = messageAdapter

        thread {
            val appDatabase = DatabaseProvider.get(this)
            val contactDao = appDatabase.contactDao()
            val messageDao = appDatabase.messageDao()
            val internalContact = contactDao.getById(contactId)
            contact = internalContact;
            if(internalContact != null) {
                nameDisplay.text = contact.name
                pubKeyDisplay.text = contact.pubKey
                if(contact.hasUnreadMessages) {
                    contact.hasUnreadMessages = false
                    contactDao.insert(contact);
                }
            }
            runOnUiThread {
                if(exists)
                    Toast.makeText(this, "Contact with same publicKey Exists", Toast.LENGTH_SHORT)
                        .show()
            }
            val fetchedMessages = messageDao.getMessagesOfContact(contactId);
            if(fetchedMessages != null && fetchedMessages.isNotEmpty()) {
                val secretKey = KeyManager.getLocalMasterKey()
                val decryptedMessages = fetchedMessages.map {
                    val decrypted = AESUtil.decrypt(it.content, secretKey,
                        it.iv)
                    it.content = decrypted
                    it
                }
                runOnUiThread {
                    messages.clear()
                    messages.addAll(decryptedMessages)
                    messageAdapter.notifyDataSetChanged()

                    if(messages.isNotEmpty()) {
                        recyclerView.scrollToPosition(messages.size - 1)
                    }
                }

            }
        }
    }

    override fun onEvent(event: Any?, context: Context?) {
        val message = event as Message;
        if(!message.contactId.equals(contact.contactId))
            return
        val decryptedText = AESUtil.decrypt(message.content,
            KeyManager.getLocalMasterKey(), message.iv)
        val decryptedMessage = Message(message.messageId, message.contactId, message.timeStamp,
            null, decryptedText,
            message.isMine, message.isDelivered, message.serverId)
        val position = messages.size
        runOnUiThread {
            messages.add(position, decryptedMessage)
            recyclerView.scrollToPosition( position )
            messageAdapter.notifyItemInserted(position)
        }
    }

    override fun onResume() {
        super.onResume()

    }
}