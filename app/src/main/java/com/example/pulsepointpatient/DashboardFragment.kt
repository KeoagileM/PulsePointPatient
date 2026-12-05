package com.example.pulsepointpatient

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Notification Icon
        view.findViewById<View>(R.id.flNotificationIcon)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_notificationsFragment)
        }

        // Quick Actions
        view.findViewById<View>(R.id.cardBookAction)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_bookAppointmentFragment)
        }
        view.findViewById<View>(R.id.cardRecordsAction)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_recordsFragment)
        }
        view.findViewById<View>(R.id.cardNotifAction)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_notificationsFragment)
        }
        view.findViewById<View>(R.id.cardTipsAction)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_notificationsFragment)
        }
        view.findViewById<View>(R.id.btnViewDetails)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_appointmentsFragment)
        }

        setupBottomNav(view)
    }

    private fun setupBottomNav(view: View) {
        val navHome = view.findViewById<View>(R.id.navHome)
        val navAppointments = view.findViewById<View>(R.id.navAppointments)
        val navRecords = view.findViewById<View>(R.id.navRecords)
        val navProfile = view.findViewById<View>(R.id.navProfile)

        // Highlight Home tab
        view.findViewById<ImageView>(R.id.navIconHome)?.setColorFilter(requireContext().getColor(R.color.pulse_teal))
        view.findViewById<TextView>(R.id.navTextHome)?.setTextColor(requireContext().getColor(R.color.pulse_teal))

        navHome?.setOnClickListener {
            // Already here
        }
        navAppointments?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_appointmentsFragment)
        }
        navRecords?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_recordsFragment)
        }
        navProfile?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_profileFragment)
        }
    }
}