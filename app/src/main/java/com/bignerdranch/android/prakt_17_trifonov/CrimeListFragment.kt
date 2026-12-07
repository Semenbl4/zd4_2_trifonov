package com.bignerdranch.android.prakt_17_trifonov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment

class CrimeListFragment : Fragment() {

    private lateinit var listContainer: LinearLayout
    private lateinit var addCrimeButton: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crime_list, container, false)
        listContainer = view.findViewById(R.id.list_container)
        addCrimeButton = view.findViewById(R.id.btn_add_crime)
        return view
    }

    override fun onStart() {
        super.onStart()

        listContainer.removeAllViews()

        for (crime in MainActivity.crimesList) {
            val itemView = TextView(requireContext()).apply {
                text = "${crime.title} [${crime.category}] \nПодозреваемый: ${if(crime.suspect.isBlank()) "Нет" else crime.suspect}\n"
                textSize = 16f
                padding = 12
                setOnClickListener {
                    (activity as MainActivity).openCrimeEditor(crime.id)
                }
            }
            listContainer.addView(itemView)
        }

        addCrimeButton.setOnClickListener {
            (activity as MainActivity).openCrimeEditor(null)
        }
    }

    private var TextView.padding: Int
        get() = 0
        set(value) {
            setPadding(value, value, value, value)
        }

    private var TextView.textSize: Float
        get() = 0f
        set(value) {
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, value)
        }
}