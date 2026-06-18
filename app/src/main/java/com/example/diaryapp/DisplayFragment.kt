package com.example.diaryapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar
import android.app.DatePickerDialog
import java.text.SimpleDateFormat
import java.util.Locale

//fragment to display the diary content
class DisplayFragment : Fragment() {

    private lateinit var viewModel: MyViewModel
    private lateinit var adapter: DiaryAdapter //adapter to show entries in recycler view

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        //inflate layout xml for this fragment, ie, turn xml file into ui
        return inflater.inflate(R.layout.fragment_display, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        //get recyclerview and search input from the layout
        val recycler = view.findViewById<RecyclerView>(R.id.recyclerEntries)
        val searchInput = view.findViewById<EditText>(R.id.editSearch)

        //get the shared view model from the activity
        viewModel = ViewModelProvider(requireActivity())[MyViewModel::class.java]

        //get the button to filter by date
        val btnFilterDate = view.findViewById<Button>(R.id.btnFilterDate)

        //when button is clicked
        btnFilterDate.setOnClickListener {
            val cal = Calendar.getInstance() //get current date
            val dp = DatePickerDialog(requireContext(),
                { _, year, month, day ->
                    val c = Calendar.getInstance() //create calender object with selected date
                    c.set(year, month, day)
                    val dateString =
                        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(c.time) //format date

                    //viewmodel filters entries by this date
                    viewModel.setFilterDate(dateString)
                    //update text on button to show selected date
                    btnFilterDate.text = "Date: $dateString"

                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dp.show() //show the datepicker dialog
        }

        //button to clear date filter
        val btnClearDate = view.findViewById<Button>(R.id.btnClearDate)
        btnClearDate.setOnClickListener {
            viewModel.setFilterDate("")
            btnFilterDate.text = "Filter by Date" //reset text on button
        }

        //create/initialize adapter to display diary entries
        adapter = DiaryAdapter(requireContext(), viewModel)

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        // observe filtered list
        viewModel.displayedEntries.observe(viewLifecycleOwner) { list ->
            adapter.update(list)
        }

        // watch search input text for changes
        searchInput.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s.toString())
            }
        })
    }
}
