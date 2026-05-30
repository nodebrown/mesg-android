package com.lacosec.mesg.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.lacosec.mesg.R
import com.lacosec.mesg.models.Message

class MessageAdapter(
    private val messages: MutableList<Message>
) : RecyclerView.Adapter<MessageAdapter.ViewHolder>() {

    companion object {

        private const val MY_MESSAGE = 1

        private const val OTHER_MESSAGE = 0
    }

    class ViewHolder(view: View)
        : RecyclerView.ViewHolder(view) {

        val messageText: TextView =
            view.findViewById(R.id.messageText)
    }

    override fun getItemViewType(
        position: Int
    ): Int {

        return if(messages[position].isMine) {
            MY_MESSAGE
        } else {
            OTHER_MESSAGE
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val layoutId =
            if(viewType == MY_MESSAGE) {

                R.layout.my_message_item

            } else {

                R.layout.other_message_item
            }

        val view =
            LayoutInflater.from(parent.context)
                .inflate(
                    layoutId,
                    parent,
                    false
                )

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val message = messages[position]

        holder.messageText.text =
            message.content
    }

    override fun getItemCount(): Int {

        return messages.size
    }
}