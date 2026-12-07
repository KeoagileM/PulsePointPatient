package com.example.pulsepointpatient

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class RecordsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_records, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            findNavController().navigateUp()
        }

        setupBottomNav(view)
    }

    private fun setupBottomNav(view: View) {
        val navHome = view.findViewById<View>(R.id.navHome)
        val navAppointments = view.findViewById<View>(R.id.navAppointments)
        val navRecords = view.findViewById<View>(R.id.navRecords)
        val navProfile = view.findViewById<View>(R.id.navProfile)

        // Active Tab: Records
        navRecords?.setBackgroundResource(R.drawable.bg_pill_light_teal)
        view.findViewById<TextView>(R.id.navTextRecords)?.setTextColor(requireContext().getColor(R.color.pulse_teal))

        // Inactive Tabs
        navHome?.background = null
        view.findViewById<TextView>(R.id.navTextHome)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navAppointments?.background = null
        view.findViewById<TextView>(R.id.navTextAppointments)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navProfile?.background = null
        view.findViewById<TextView>(R.id.navTextProfile)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navHome?.setOnClickListener {
            findNavController().navigate(R.id.action_recordsFragment_to_dashboardFragment)
        }
        navAppointments?.setOnClickListener {
            findNavController().navigate(R.id.action_recordsFragment_to_appointmentsFragment)
        }
        navRecords?.setOnClickListener {
            // Already here
        }
        navProfile?.setOnClickListener {
            findNavController().navigate(R.id.action_recordsFragment_to_profileFragment)
        }
    }
}