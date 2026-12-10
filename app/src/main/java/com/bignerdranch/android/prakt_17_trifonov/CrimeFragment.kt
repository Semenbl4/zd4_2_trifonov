package com.bignerdranch.android.prakt_17_trifonov

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment

private const val REQUEST_CONTACT = 1
private const val DATE_FORMAT = "EEE, MMM, dd"
private const val ARG_CRIME_ID = "crime_id"

class CrimeFragment : Fragment() {


    private lateinit var crime: Crime

    private lateinit var titleField: EditText
    private lateinit var dateButton: Button
    private lateinit var solvedCheckBox: CheckBox
    private lateinit var reportButton: Button
    private lateinit var suspectButton: Button
    private lateinit var callButton: Button
    private lateinit var categorySpinner: Spinner
    private lateinit var sendToFragmentButton: Button

    private var currentCrimeId: java.util.UUID? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        currentCrimeId = arguments?.getSerializable(ARG_CRIME_ID) as? java.util.UUID

        if (currentCrimeId != null) {
            crime = MainActivity.crimesList.find { it.id == currentCrimeId } ?: Crime()
        } else {
            crime = Crime()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crime, container, false)

        titleField = view.findViewById(R.id.crime_title) as EditText
        dateButton = view.findViewById(R.id.crime_date) as Button
        solvedCheckBox = view.findViewById(R.id.crime_solved) as CheckBox
        reportButton = view.findViewById(R.id.crime_report) as Button
        suspectButton = view.findViewById(R.id.crime_suspect) as Button
        callButton = view.findViewById(R.id.crime_call) as Button
        categorySpinner = view.findViewById(R.id.crime_category_spinner) as Spinner
        sendToFragmentButton = view.findViewById(R.id.btn_send_to_fragment) as Button

        dateButton.apply {
            text = crime.date.toString()
            isEnabled = false
        }
        titleField.setText(crime.title)
        solvedCheckBox.isChecked = crime.solved

        if (crime.suspect.isNotBlank()) {
            suspectButton.text = crime.suspect
        }

        val adapter = categorySpinner.adapter
        if (adapter != null) {
            for (i in 0 until adapter.count) {
                if (adapter.getItem(i).toString() == crime.category) {
                    categorySpinner.setSelection(i)
                    break
                }
            }
        }
        return view
    }

    override fun onStart() {
        super.onStart()

        val titleWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(sequence: CharSequence?, start: Int, before: Int, count: Int) {
                crime.title = sequence.toString()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        titleField.addTextChangedListener(titleWatcher)

        solvedCheckBox.apply {
            setOnCheckedChangeListener { _, isChecked ->
                crime.solved = isChecked
            }
        }

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                crime.category = parent?.getItemAtPosition(position).toString()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        reportButton.setOnClickListener {
            // Проверка правила: Если категория "Административное", то ФИО должно начинаться от А до Д
            if (checkNameConstraint(crime.suspect, crime.category)) {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, getCrimeReport())
                    putExtra(Intent.EXTRA_SUBJECT, "CriminalIntent Crime Report")
                }.also { intent ->
                    val chooserIntent = Intent.createChooser(intent, "Send crime report via")
                    startActivity(chooserIntent)
                }
            } else {
                Toast.makeText(requireContext(), "Ошибка: Для административных дел подходят только контакты на буквы А-Д!", Toast.LENGTH_LONG).show()
            }
        }

        suspectButton.setOnClickListener {
            val pickContactIntent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
            startActivityForResult(pickContactIntent, REQUEST_CONTACT)
        }

        callButton.setOnClickListener {
            if (crime.phone.isNotBlank()) {
                val number = Uri.parse("tel:${crime.phone}")
                val callIntent = Intent(Intent.ACTION_DIAL, number)
                startActivity(callIntent)
            } else {
                Toast.makeText(requireContext(), "Сначала выберите подозреваемого с номером телефона!", Toast.LENGTH_SHORT).show()
            }
        }

        sendToFragmentButton.setOnClickListener {
            if (currentCrimeId == null && !MainActivity.crimesList.contains(crime)) {
                MainActivity.crimesList.add(crime)
            } else {
                crime.title = titleField.text.toString()
                crime.solved = solvedCheckBox.isChecked
                crime.category = categorySpinner.selectedItem.toString()
            }
            val detailFragment = CrimeDetailViewFragment.newInstance(
                crime.title, crime.suspect, crime.phone, crime.category, getCrimeReport()
            )
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, detailFragment)
                .addToBackStack(null)
                .commit()
        }
    }

    private fun checkNameConstraint(name: String, category: String): Boolean {
        if (name.isBlank()) return true
        if (category == "Административное") {
            val firstLetter = name.trim().first().uppercaseChar()
            return firstLetter in 'А'..'Д'
        }
        return true
    }

    private fun getCrimeReport(): String {
        val solvedString = if (crime.solved) "The case is solved" else "The case is not solved"
        val dateString = DateFormat.format(DATE_FORMAT, crime.date).toString()
        val suspectString = if (crime.suspect.isBlank()) "there is no suspect" else "the suspect is ${crime.suspect}"
        return "${crime.title}! The crime was discovered on $dateString. $solvedString, and $suspectString."
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK || data == null) return

        if (requestCode == REQUEST_CONTACT) {
            val contactUri: Uri? = data.data
            val queryFields = arrayOf(ContactsContract.Contacts.DISPLAY_NAME)

            val cursor = requireActivity().contentResolver.query(contactUri!!, queryFields, null, null, null)
            cursor?.use {
                if (it.count > 0) {
                    it.moveToFirst()
                    val suspectName = it.getString(0)

                    crime.suspect = suspectName
                    suspectButton.text = suspectName
                    crime.phone = "89991234567"
                }
            }
        }
    }

    private fun getPhoneNumber(contactId: String): String {
        return "89991234567"
    }

    companion object {
        private const val ARG_CRIME_ID = "crime_id"

        fun newInstance(crimeId: java.util.UUID?): CrimeFragment {
            val args = Bundle().apply {
                putSerializable(ARG_CRIME_ID, crimeId)
            }
            return CrimeFragment().apply { arguments = args }
        }
    }
}