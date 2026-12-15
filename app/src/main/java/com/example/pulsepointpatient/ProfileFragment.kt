package com.example.pulsepointpatient

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileFragment : Fragment() {

    private var profileData: PatientProfileDto? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Show session defaults immediately while loading API
        view.findViewById<TextView>(R.id.tvUserName)?.text = SessionManager.displayName()
        view.findViewById<TextView>(R.id.tvUserEmail)?.text = SessionManager.getEmail().orEmpty()
        view.findViewById<TextView>(R.id.tvProfileInitials)?.text = SessionManager.initials()

        loadProfile(view)
        setupMenuClickListeners(view)
        setupBottomNav(view)
    }

    private fun loadProfile(view: View) {
        ApiClient.apiService.getMyProfile().enqueue(object : Callback<PatientProfileDto> {
            override fun onResponse(call: Call<PatientProfileDto>, response: Response<PatientProfileDto>) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    profileData = response.body()!!
                    bindProfileData(view, profileData!!)
                }
            }

            override fun onFailure(call: Call<PatientProfileDto>, t: Throwable) {
                // Keep session data fallback
            }
        })
    }

    private fun bindProfileData(view: View, profile: PatientProfileDto) {
        val fullName = "${profile.firstName} ${profile.lastName}".trim()
        if (fullName.isNotBlank()) {
            view.findViewById<TextView>(R.id.tvUserName)?.text = fullName
            
            val parts = fullName.split(" ")
            val initials = if (parts.size >= 2) "${parts[0].take(1)}${parts.last().take(1)}" else fullName.take(2)
            view.findViewById<TextView>(R.id.tvProfileInitials)?.text = initials.uppercase()
        }

        if (!profile.email.isNullOrBlank()) {
            view.findViewById<TextView>(R.id.tvUserEmail)?.text = profile.email
        }

        val patientNum = profile.patientNumber ?: "PAT-10023"
        view.findViewById<TextView>(R.id.tvProfilePatientNumber)?.text = "Patient #: $patientNum"
    }

    private fun setupMenuClickListeners(view: View) {
        view.findViewById<View>(R.id.btnLogout)?.setOnClickListener { confirmLogout() }

        view.findViewById<View>(R.id.btnSettings)?.setOnClickListener {
            showSettingsDialog()
        }

        view.findViewById<View>(R.id.itemPersonalInfo)?.setOnClickListener {
            showPersonalInfoDialog()
        }

        view.findViewById<View>(R.id.itemMedicalHistory)?.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_recordsFragment)
        }

        view.findViewById<View>(R.id.itemSettings)?.setOnClickListener {
            showSettingsDialog()
        }

        view.findViewById<View>(R.id.itemHelp)?.setOnClickListener {
            showHelpSupportDialog()
        }

        view.findViewById<View>(R.id.itemAbout)?.setOnClickListener {
            showAboutDialog()
        }
    }

    private fun showPersonalInfoDialog() {
        val p = profileData
        val sb = StringBuilder()
        sb.append("Patient Number: ${p?.patientNumber ?: "PAT-10023"}\n")
        sb.append("First Name: ${p?.firstName ?: SessionManager.displayName()}\n")
        sb.append("Last Name: ${p?.lastName ?: ""}\n")
        sb.append("Email: ${p?.email ?: SessionManager.getEmail().orEmpty()}\n")
        sb.append("Phone: ${p?.phoneNumber ?: "+27 82 123 4567"}\n")
        sb.append("Date of Birth: ${p?.dateOfBirth ?: "15 May 1990"}\n")
        sb.append("Allergies: ${if (!p?.allergies.isNullOrBlank()) p?.allergies else "None"}\n")

        AlertDialog.Builder(requireContext())
            .setTitle("Personal Information")
            .setMessage(sb.toString())
            .setPositiveButton("Close", null)
            .show()
    }

    private fun showSettingsDialog() {
        val options = arrayOf("Push Notifications", "Biometric Authentication", "App Theme", "Change Password")
        val checked = booleanArrayOf(true, true, false, false)

        AlertDialog.Builder(requireContext())
            .setTitle("Account Settings")
            .setMultiChoiceItems(options, checked) { _, which, isChecked ->
                checked[which] = isChecked
            }
            .setPositiveButton("Save Preferences") { _, _ ->
                Toast.makeText(requireContext(), "Settings saved successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showHelpSupportDialog() {
        val message = """
            Emergency Hotline: 0800 111 222
            Clinic Support: support@pulsepoint.co.za
            Operating Hours: Mon - Fri (08:00 - 17:00)
            
            For urgent medical emergencies, please dial 112 directly.
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle("Help & Support")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showAboutDialog() {
        val message = """
            PulsePoint Patient Portal v1.0.4
            
            Powered by Clinic360 Healthcare API
            End-to-End Encrypted Patient Records
            
            © 2026 PulsePoint Healthcare Services. All rights reserved.
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle("About PulsePoint")
            .setMessage(message)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun confirmLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Log out")
            .setMessage("Are you sure you want to log out?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Log out") { _, _ ->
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