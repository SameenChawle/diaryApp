package com.example.diaryapp

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

//fragment where user can enter their diary entry
class EntryFragment : Fragment() {

    lateinit var viewModel: MyViewModel
    private lateinit var edit: EditText //input field for diary text
    private var selectedImageUri: Uri? = null //uri of the selected image
    private lateinit var imageView: ImageView //display the selected image

    //for selecting image from device gallery
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            imageView.setImageURI(uri) //give preview of the image
            imageView.visibility = View.VISIBLE //make image visible in the ui
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        //inflate layout and turn elements into UI elements
        val v = inflater.inflate(R.layout.fragment_entry, container, false)

        viewModel = activity?.run {
            ViewModelProvider(this)[MyViewModel::class.java]
        } ?: throw Exception("Invalid Activity")

        //get references to UI elements
        val tvDate = v.findViewById<TextView>(R.id.tv_entry_date)
        edit = v.findViewById(R.id.editValue)
        val btnSave = v.findViewById<Button>(R.id.vButton)
        val btnClear = v.findViewById<Button>(R.id.clearButton)
        val btnAddImage = v.findViewById<Button>(R.id.btnAddImage)
        imageView = v.findViewById(R.id.imageView)
        imageView.visibility = View.GONE

        //restore typed text if saved
        savedInstanceState?.getString("typedText")?.let { edit.setText(it) }

        //show currently selected date
        val selected = viewModel.selectedDate.value
        tvDate.text = if (selected.isNullOrEmpty()) "Selected date: -" else "Selected date: $selected"

        //update UI if date changes in viewmodel
        viewModel.selectedDate.observe(viewLifecycleOwner) { newDate ->
            tvDate.text = if (newDate.isNullOrEmpty()) "Selected date: -" else "Selected date: $newDate"
        }

        //open gallery to select image
        btnAddImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        //clear text input and remove selected image
        btnClear.setOnClickListener {
            edit.setText("")
            selectedImageUri = null
            imageView.setImageURI(null)
            imageView.visibility = View.GONE
        }

        //save diary entry when save button is clicked
        btnSave.setOnClickListener {
            val text = edit.text.toString().trim() //remove spaces and get input
            val date = viewModel.selectedDate.value ?: "" //get selected date
            if (date.isEmpty() || text.isEmpty()) return@setOnClickListener //don't save if data is missing

            //create diaryentry object and send to view model
            val entry = DiaryEntry(date, text, selectedImageUri?.toString())
            viewModel.addEntry(entry)

            //Reset UI after adding new entry
            selectedImageUri = null
            edit.setText("")
            imageView.setImageURI(null)
            imageView.visibility = View.GONE
            Toast.makeText(requireContext(), "Saved entry for $date", Toast.LENGTH_SHORT).show()
        }


        return v
    }

    //get typed text if fragment is destroyed due to rotation
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("typedText", edit.text.toString())
    }
}
