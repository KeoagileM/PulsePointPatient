package com.example.pulsepointpatient

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import java.util.Calendar

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showWelcome(view)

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
        view.findViewById<View>(R.id.cardMedsAction)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_recordsFragment)
        }
        view.findViewById<View>(R.id.cardTipsAction)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_notificationsFragment)
        }
        view.findViewById<View>(R.id.btnViewDetails)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_appointmentsFragment)
        }
        view.findViewById<View>(R.id.btnReschedule)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_bookAppointmentFragment)
        }

        setupBottomNav(view)
    }

    /** Greeting by time of day, plus the real name and initials of whoever logged in. */
    private fun showWelcome(view: View) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }

        view.findViewById<TextView>(R.id.tvGreeting)?.text = greeting
        view.findViewById<TextView>(R.id.tvDashName)?.text = SessionManager.displayName()
        view.findViewById<TextView>(R.id.tvDashInitials)?.text = SessionManager.initials()
    }

    private fun setupBottomNav(view: View) {
        val navHome = view.findViewById<View>(R.id.navHome)
        val navAppointments = view.findViewById<View>(R.id.navAppointments)
        val navRecords = view.findViewById<View>(R.id.navRecords)
        val navProfile = view.findViewById<View>(R.id.navProfile)

        // Active Tab: Home
        navHome?.setBackgroundResource(R.drawable.bg_pill_light_teal)
        view.findViewById<TextView>(R.id.navTextHome)?.setTextColor(requireContext().getColor(R.color.pulse_teal))

        // Inactive Tabs
        navAppointments?.background = null
        view.findViewById<TextView>(R.id.navTextAppointments)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navRecords?.background = null
        view.findViewById<TextView>(R.id.navTextRecords)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navProfile?.background = null
        view.findViewById<TextView>(R.id.navTextProfile)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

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
