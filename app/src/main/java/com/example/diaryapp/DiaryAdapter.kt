package com.example.diaryapp

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.net.Uri
import android.widget.ImageView
import android.content.Intent
import android.app.Activity
import androidx.appcompat.app.AppCompatActivity



class DiaryAdapter(
    private val context: Context, //the screen where this adapter is used
    private val viewModel: MyViewModel //view model holding the diary data
) : RecyclerView.Adapter<DiaryAdapter.EntryViewHolder>() {

    //list to store diary entries
    private var list: List<DiaryEntry> = emptyList()

    //update function once new data is entered
    fun update(newList: List<DiaryEntry>) {
        list = newList //replace older list with new one
        notifyDataSetChanged() //telling RecyclerView to refresh and show new data
    }

    //each row/entry of the diary
    inner class EntryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        //connecting layout items to variables
        val date: TextView = view.findViewById(R.id.itemDate)
        val text: TextView = view.findViewById(R.id.itemText)
        val btnEdit: Button = view.findViewById(R.id.btnEdit)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    //called when new row is to created
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_diary_entry, parent, false)
        return EntryViewHolder(view)
    }

    //number of diary entries
    override fun getItemCount(): Int = list.size


    //connects each diary entry for each row to the ui
    override fun onBindViewHolder(holder: EntryViewHolder, position: Int) {
        //get diary entry at this position
        val item = list[position]
        val img = holder.itemView.findViewById<ImageView>(R.id.itemImage)

        holder.date.text = item.date
        holder.text.text = item.text

        //if entry has an image saved, show the image.
        if (!item.imageUri.isNullOrEmpty()) {
            img.setImageURI(Uri.parse(item.imageUri))
            img.visibility = View.VISIBLE
        } else {
            img.visibility = View.GONE
        }

        // EDIT
        holder.btnEdit.setOnClickListener {

            //creating textbox for user to edit the diary text
            val input = EditText(context)
            input.setText(item.text) //set text to previous entry

            //pop up dialog for user to edit the entry
            AlertDialog.Builder(context)
                .setTitle("Edit Entry")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    viewModel.editEntry(item, input.text.toString())
                }
                .setNegativeButton("Cancel", null)
                .show()
        }


        // DELETE
        holder.btnDelete.setOnClickListener {
            viewModel.deleteEntry(item) //remove entry on clicking button
        }

    }
}
