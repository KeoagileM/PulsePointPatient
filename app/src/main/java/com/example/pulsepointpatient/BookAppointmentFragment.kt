package com.example.pulsepointpatient

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class BookAppointmentFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_book_appointment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            findNavController().navigateUp()
        }

        view.findViewById<View>(R.id.btnNextStep)?.setOnClickListener {
            findNavController().navigateUp()
        }

        view.findViewById<View>(R.id.cardDoctor1)?.setOnClickListener {
            // Select Doctor 1
        }
        view.findViewById<View>(R.id.cardDoctor2)?.setOnClickListener {
            // Select Doctor 2
        }
        view.findViewById<View>(R.id.cardDoctor3)?.setOnClickListener {
            // Select Doctor 3
        }
        view.findViewById<View>(R.id.cardDoctor4)?.setOnClickListener {
            // Select Doctor 4
        }
    }
}