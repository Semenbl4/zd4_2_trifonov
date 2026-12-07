package com.bignerdranch.android.prakt_17_trifonov

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import java.util.UUID

class MainActivity : AppCompatActivity() {

    companion object {
        val crimesList = ArrayList<Crime>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (crimesList.isEmpty()) {
            crimesList.add(Crime(title = "Грязная посуда в раковине", category = "Административное", suspect = "Vasya"))
            crimesList.add(Crime(title = "Кража печенья на кухне", category = "Уголовное", suspect = "Dima"))
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, CrimeListFragment())
                .commit()
        }
    }

    fun openCrimeEditor(crimeId: UUID?) {
        val fragment = CrimeFragment.newInstance(crimeId)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}