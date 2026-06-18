package com.example.diaryapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import java.text.SimpleDateFormat
import java.util.*

class DateFragment : Fragment() {

    //view model to share data between fragments
    lateinit var viewModel: MyViewModel

    //formatting date into correct formatted date text
    private val dateFormat = SimpleDateFormat("yyyy-M           M-dd", Locale.getDefault())

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        //get view model so all fragments can share same data
        viewModel = activity?.run {
            ViewModelProvider(this)[MyViewModel::class.java]
        } ?: throw Exception("Invalid Activity")

        //connect fragment to xml layout
        val v = inflater.inflate(R.layout.fragment_date, container, false)

        //get buttons and the text from the layout
        val btnSelect = v.findViewById<Button>(R.id.btn_select_date)
        val tvSelected = v.findViewById<TextView>(R.id.tv_selected_date)

        // show current selected date if any
        val current = viewModel.selectedDate.value
        tvSelected.text = if (current.isNullOrEmpty()) "No date selected" else current

        btnSelect.setOnClickListener {
            // show DatePickerDialog with today as default
            val cal = Calendar.getInstance()

            //creating the date picker dialog
            val dp = DatePickerDialog(requireContext(),
                { _, year, month, dayOfMonth ->

                    val calSelected = Calendar.getInstance()
                    calSelected.set(year, month, dayOfMonth)
                    //convert selected date to string format
                    val dateString = dateFormat.format(calSelected.time)
                    //save selected date in to viewmodel
                    viewModel.selectedDate.value = dateString
                    //show selected date on screen
                    tvSelected.text = dateString
                },
                //default date showing in the picker
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dp.show()
        }

        return v
    }
}
