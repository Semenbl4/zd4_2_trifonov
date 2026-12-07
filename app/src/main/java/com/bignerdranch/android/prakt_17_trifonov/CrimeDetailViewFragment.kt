package com.bignerdranch.android.prakt_17_trifonov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class CrimeDetailViewFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crime_detail_view, container, false)

        val tvTitle = view.findViewById(R.id.tv_detail_title) as TextView
        val tvCategory = view.findViewById(R.id.tv_detail_category) as TextView
        val tvSuspect = view.findViewById(R.id.tv_detail_suspect) as TextView
        val tvPhone = view.findViewById(R.id.tv_detail_phone) as TextView
        val tvReport = view.findViewById(R.id.tv_detail_full_report) as TextView

        arguments?.let {
            tvTitle.text = "Название: ${it.getString(ARG_TITLE)}"
            tvCategory.text = "Категория: ${it.getString(ARG_CATEGORY)}"
            tvSuspect.text = "Подозреваемый: ${it.getString(ARG_SUSPECT)}"
            tvPhone.text = "Телефон: ${it.getString(ARG_PHONE)}"
            tvReport.text = "Сгенерированный отчет:\n${it.getString(ARG_REPORT)}"
        }

        return view
    }

    companion object {
        private const val ARG_TITLE = "arg_title"
        private const val ARG_SUSPECT = "arg_suspect"
        private const val ARG_PHONE = "arg_phone"
        private const val ARG_CATEGORY = "arg_category"
        private const val ARG_REPORT = "arg_report"

        fun newInstance(title: String, suspect: String, phone: String, category: String, report: String): CrimeDetailViewFragment {
            val args = Bundle().apply {
                putString(ARG_TITLE, title)
                putString(ARG_SUSPECT, suspect)
                putString(ARG_PHONE, phone)
                putString(ARG_CATEGORY, category)
                putString(ARG_REPORT, report)
            }
            return CrimeDetailViewFragment().apply { arguments = args }
        }
    }
}