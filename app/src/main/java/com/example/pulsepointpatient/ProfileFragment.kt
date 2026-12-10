package com.example.pulsepointpatient

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Show the real logged-in person instead of the sample "Thabo Mokoena"
        view.findViewById<TextView>(R.id.tvUserName)?.text = SessionManager.displayName()
        view.findViewById<TextView>(R.id.tvUserEmail)?.text = SessionManager.getEmail().orEmpty()
        view.findViewById<TextView>(R.id.tvProfileInitials)?.text = SessionManager.initials()

        view.findViewById<View>(R.id.btnLogout)?.setOnClickListener { confirmLogout() }

        view.findViewById<View>(R.id.btnSettings)?.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_dashboardFragment)
        }

        view.findViewById<View>(R.id.itemPersonalInfo)?.setOnClickListener {
            // Personal info click
        }
        view.findViewById<View>(R.id.itemMedicalHistory)?.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_recordsFragment)
        }
        view.findViewById<View>(R.id.itemSettings)?.setOnClickListener {
            // Settings click
        }
        view.findViewById<View>(R.id.itemHelp)?.setOnClickListener {
            // Help click
        }
        view.findViewById<View>(R.id.itemAbout)?.setOnClickListener {
            // About click
        }

        setupBottomNav(view)
    }

    private fun confirmLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Log out")
            .setMessage("Are you sure you want to log out?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Log out") { _, _ ->
                if (view == null) return@setPositiveButton

                // Before, "Log out" only changed screens and the login token stayed on the phone.
                SessionManager.clearSession()
                findNavController().navigate(R.id.action_profileFragment_to_loginFragment)
            }
            .show()
    }

    private fun setupBottomNav(view: View) {
        val navHome = view.findViewById<View>(R.id.navHome)
        val navAppointments = view.findViewById<View>(R.id.navAppointments)
        val navRecords = view.findViewById<View>(R.id.navRecords)
        val navProfile = view.findViewById<View>(R.id.navProfile)

        // Active Tab: Profile
        navProfile?.setBackgroundResource(R.drawable.bg_pill_light_teal)
        view.findViewById<TextView>(R.id.navTextProfile)?.setTextColor(requireContext().getColor(R.color.pulse_teal))

        // Inactive Tabs
        navHome?.background = null
        view.findViewById<TextView>(R.id.navTextHome)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navAppointments?.background = null
        view.findViewById<TextView>(R.id.navTextAppointments)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navRecords?.background = null
        view.findViewById<TextView>(R.id.navTextRecords)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navHome?.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_dashboardFragment)
        }
        navAppointments?.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_appointmentsFragment)
        }
        navRecords?.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_recordsFragment)
        }
        navProfile?.setOnClickListener {
            // Already here
        }
    }
}
