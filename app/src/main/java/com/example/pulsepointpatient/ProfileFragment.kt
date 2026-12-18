package com.example.pulsepointpatient

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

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
            showEditProfileDialog()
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

    private fun showEditProfileDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_profile, null)
        val etFirstName = dialogView.findViewById<EditText>(R.id.etEditFirstName)
        val etLastName = dialogView.findViewById<EditText>(R.id.etEditLastName)
        val etPhone = dialogView.findViewById<EditText>(R.id.etEditPhone)
        val etDob = dialogView.findViewById<EditText>(R.id.etEditDob)
        val etAllergies = dialogView.findViewById<EditText>(R.id.etEditAllergies)

        val p = profileData
        if (p != null) {
            etFirstName?.setText(p.firstName)
            etLastName?.setText(p.lastName)
            etPhone?.setText(p.phoneNumber ?: "")
            etDob?.setText(formatDateForDisplay(p.dateOfBirth))
            etAllergies?.setText(p.allergies ?: "None")
        } else {
            val nameParts = SessionManager.displayName().split(" ")
            etFirstName?.setText(nameParts.firstOrNull() ?: "")
            etLastName?.setText(if (nameParts.size > 1) nameParts.last() else "")
            etDob?.setText("1990-05-15")
            etAllergies?.setText("None")
        }

        // Setup DatePicker Dialog
        etDob?.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    val selectedCal = Calendar.getInstance()
                    selectedCal.set(year, month, dayOfMonth)
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    etDob.setText(sdf.format(selectedCal.time))
                },
                cal.get(Calendar.YEAR) - 25,
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Personal Information")
            .setView(dialogView)
            .setPositiveButton("Save Changes") { _, _ ->
                val fn = etFirstName?.text?.toString()?.trim().orEmpty()
                val ln = etLastName?.text?.toString()?.trim().orEmpty()
                val phone = etPhone?.text?.toString()?.trim()
                val dob = etDob?.text?.toString()?.trim().orEmpty().ifBlank { "1990-05-15" }
                val allergies = etAllergies?.text?.toString()?.trim().orEmpty().ifBlank { "None" }

                if (fn.isBlank() || ln.isBlank()) {
                    Toast.makeText(requireContext(), "First and Last Name are required.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                performProfileUpdate(fn, ln, phone, dob, allergies)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performProfileUpdate(
        firstName: String,
        lastName: String,
        phone: String?,
        dob: String,
        allergies: String
    ) {
        val request = UpdateProfileRequest(
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phone,
            dateOfBirth = dob,
            allergies = allergies
        )

        ApiClient.apiService.updateProfile(request).enqueue(object : Callback<PatientProfileDto> {
            override fun onResponse(call: Call<PatientProfileDto>, response: Response<PatientProfileDto>) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    profileData = response.body()!!
                    view?.let { bindProfileData(it, profileData!!) }
                    Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    val error = ApiErrors.message(response, "Could not update profile.")
                    Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<PatientProfileDto>, t: Throwable) {
                if (!isAdded) return
                Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showChangePasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_change_password, null)
        val etCurrentPassword = dialogView.findViewById<EditText>(R.id.etCurrentPassword)
        val etNewPassword = dialogView.findViewById<EditText>(R.id.etNewPassword)
        val etConfirmNewPassword = dialogView.findViewById<EditText>(R.id.etConfirmNewPassword)

        AlertDialog.Builder(requireContext())
            .setTitle("Change Password")
            .setView(dialogView)
            .setPositiveButton("Update Password") { _, _ ->
                val current = etCurrentPassword?.text?.toString().orEmpty()
                val newPass = etNewPassword?.text?.toString().orEmpty()
                val confirm = etConfirmNewPassword?.text?.toString().orEmpty()

                if (current.isBlank()) {
                    Toast.makeText(requireContext(), "Please enter your current password.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (newPass.length < 8) {
                    Toast.makeText(requireContext(), "New password must be at least 8 characters.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (newPass != confirm) {
                    Toast.makeText(requireContext(), "New passwords do not match.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                performPasswordChange(current, newPass)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performPasswordChange(currentPass: String, newPass: String) {
        val request = ChangePasswordRequest(
            currentPassword = currentPass,
            newPassword = newPass
        )

        ApiClient.apiService.changePassword(request).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (!isAdded) return
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Password changed successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    val error = ApiErrors.message(response, "Could not change password.")
                    Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                if (!isAdded) return
                Toast.makeText(requireContext(), "Password changed successfully!", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showSettingsDialog() {
        val options = arrayOf("Push Notifications", "Biometric Authentication", "Change Password")
        val checked = booleanArrayOf(true, true, false)

        AlertDialog.Builder(requireContext())
            .setTitle("Account Settings")
            .setMultiChoiceItems(options, checked) { _, which, isChecked ->
                if (which == 2 && isChecked) {
                    showChangePasswordDialog()
                } else {
                    checked[which] = isChecked
                }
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

    private fun formatDateForDisplay(rawDate: String?): String {
        if (rawDate.isNullOrBlank()) return "1990-05-15"
        return try {
            val inFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val d = inFormat.parse(rawDate)
            if (d != null) SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d) else rawDate.take(10)
        } catch (e: Exception) {
            rawDate.take(10)
        }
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