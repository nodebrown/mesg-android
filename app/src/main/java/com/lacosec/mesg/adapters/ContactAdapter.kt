package com.lacosec.mesg.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.lacosec.mesg.R
import com.lacosec.mesg.models.Contact
import androidx.core.graphics.toColorInt

class ContactAdapter(private val contacts: MutableList<Contact>, private val onContactClick: (Contact) -> Unit):
    RecyclerView.Adapter<ContactAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById<TextView>(R.id.nameDisplay);
        val pubKey: TextView = view.findViewById<TextView>(R.id.publicKeyDisplay);
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.contact_list_item, parent, false);
        return ViewHolder(view);
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val contact = contacts[position];
        holder.name.text = contact.name;
//        holder.pubKey.text = contact.pubKey;
        if(contact.hasUnreadMessages) {
            holder.name.alpha = 1.0f;
            holder.itemView.setBackgroundColor("#E8E8FF".toColorInt())
        } else {
            holder.name.alpha = 0.7f;
            holder.itemView.setBackgroundColor(Color.TRANSPARENT)
        }
        holder.itemView.setOnClickListener {
            onContactClick(contact);
        }
    }

    override fun getItemCount(): Int {
        return contacts.size;
    }
}