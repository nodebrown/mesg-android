package com.lacosec.mesg

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.messaging.FirebaseMessaging
import com.lacosec.mesg.R.layout.mainlayout;
import com.lacosec.mesg.adapters.ContactAdapter
import com.lacosec.mesg.database.AppDatabase
import com.lacosec.mesg.database.DatabaseProvider
import com.lacosec.mesg.events.ContactCreatedEvent
import com.lacosec.mesg.events.EventBus
import com.lacosec.mesg.events.EventType
import com.lacosec.mesg.events.MessageNotificationEvent
import com.lacosec.mesg.events.NotificationEvent
import com.lacosec.mesg.models.Contact;
import com.lacosec.mesg.models.crypto.EncryptedMessage
import com.lacosec.mesg.services.BackendComService
import com.lacosec.mesg.services.InitializationService
import com.lacosec.mesg.services.crypto.KeyManager
import com.lacosec.mesg.services.crypto.MessageEncryptionService
import java.security.Permissions
import java.util.concurrent.ThreadLocalRandom
import java.util.jar.Manifest
import kotlin.concurrent.thread
import kotlin.reflect.typeOf

class MainActivity : AppCompatActivity(), EventBus.EventListener {

    private lateinit var recyclerView: RecyclerView;
    private lateinit var floatingActionButton: FloatingActionButton;

    private lateinit var contactAdapter: ContactAdapter;

    private lateinit var pubKeyButton: Button

    private val contacts = ArrayList<Contact>();
    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.register(EventType.CONTACT_CREATED, this)
        EventBus.register(EventType.MESSAGE_NOTIFICATION, this)
        KeyManager.initializeKeys();
        val initializationService = InitializationService(this)
        initializationService.initialize();
        var backendCom = BackendComService();
        setContentView(mainlayout);
        contactAdapter = ContactAdapter(contacts) { contact ->
            val intent = Intent(this, ChatActivity::class.java);
            intent.putExtra("contactId", contact.contactId);
            startActivity(intent);
        };
        recyclerView = findViewById<RecyclerView>(R.id.contactRecycler);
        pubKeyButton = findViewById(R.id.showPubKeyButton)
        recyclerView.adapter = contactAdapter;
        floatingActionButton = findViewById<FloatingActionButton>(R.id.contactAddButton);
        recyclerView.layoutManager = LinearLayoutManager(this);
        recyclerView.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        var id = 1001

        pubKeyButton.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Your publicKey")

            val textToCopy = KeyManager.getPublicKeyBase64()
            builder.setMessage(textToCopy)

            // Change "OK" button to "Copy"
            builder.setPositiveButton("Copy to Clipboard") { dialog, which ->
                // Access the Clipboard System Service
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE)
                        as ClipboardManager
                val clip = ClipData.newPlainText("Copied Text", textToCopy)
                clipboard.setPrimaryClip(clip)

                // Optional: Let the user know it worked
                Toast.makeText(this, "Public Key copied to clipboard",
                    Toast.LENGTH_SHORT).show()
            }

            builder.show()
        }
        floatingActionButton.setOnClickListener {

//            if(checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
//                PackageManager.PERMISSION_GRANTED
//            ) {
//                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1);
//            }
//
//            val intent = Intent(this, MainActivity::class.java)
//            val pendingIntent = PendingIntent.getActivity(this, 0, intent
//            , PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT);
////            val pendingIntent = PendingIntent.getActivity(this,
////                    0, intent,
////                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
//            val notificationEvent = NotificationEvent(this, id,
//                "First event message", "Hello world",
//                pendingIntent);
//            EventBus.emit(notificationEvent, EventType.DEVICE_NOTIFICATION, this);
//            Thread {
//
//            }.start()
            val intent = Intent(this, ContactAddActivity::class.java);
            startActivity(intent);
        }
//        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
//            WindowManager.LayoutParams.FLAG_FULLSCREEN);

    }

    override fun onResume() {
        super.onResume()
        loadContacts()
    }

    fun loadContacts() {
        thread {
            try {
                val database = DatabaseProvider.get(this)
                val contactDao = database.contactDao()
                val contactsFetched = contactDao.all
                runOnUiThread {
                    contacts.clear();
                    contacts.addAll(contactsFetched)
                    contactAdapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                e.printStackTrace();
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onEvent(event: Any?, context: Context?) {
        when(event) {
            is ContactCreatedEvent -> {
                intent = Intent(this, ChatActivity::class.java);
                intent.putExtra("isExisting", event.isExist)
                intent.putExtra("contactId", event.contact.contactId)
                startActivity(intent);
            }
            is MessageNotificationEvent -> {
                if(checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                        1);
                }
                val contactId = event.contactId
                val content = event.content
                thread {
                    val appDatabase = DatabaseProvider.get(this)
                    val contactDao = appDatabase.contactDao()
                    val contact = contactDao.getById(contactId)
                    if(contact != null){
                        val intent = Intent(this, ChatActivity::class.java)
                        intent.putExtra("contactId", contactId)
                        val pendingIntent = PendingIntent.getActivity(this, 0, intent
                            , PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT);
                        val notificationEvent = NotificationEvent(this,
                            ThreadLocalRandom.current().nextInt(
                            1,
                            Integer.MAX_VALUE
                        ),
                            contact.name, content,
                            pendingIntent);
                        EventBus.emit(notificationEvent, EventType.DEVICE_NOTIFICATION, this);
                    }
                }
            }
        }
    }
}