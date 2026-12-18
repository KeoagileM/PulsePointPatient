package com.example.pulsepointpatient

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showWelcomeGreeting(view)
        setupNavigationListeners(view)
        loadDashboardData(view)
        setupBottomNav(view)
    }

    private fun showWelcomeGreeting(view: View) {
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

    private fun setupNavigationListeners(view: View) {
        // Notification Bell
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
        view.findViewById<View>(R.id.btnBookAppointmentNow)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_bookAppointmentFragment)
        }
        view.findViewById<View>(R.id.cardHealthBanner)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_bookAppointmentFragment)
        }

        // Clinical Vitals Listeners
        view.findViewById<View>(R.id.cardBloodPressure)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_recordsFragment)
        }
        view.findViewById<View>(R.id.cardBloodGlucose)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_recordsFragment)
        }
        view.findViewById<View>(R.id.tvSeeAllVitals)?.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_recordsFragment)
        }
    }

    private fun loadDashboardData(view: View) {
        ApiClient.apiService.getDashboard().enqueue(object : Callback<DashboardDto> {
            override fun onResponse(call: Call<DashboardDto>, response: Response<DashboardDto>) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    val dash = response.body()!!
                    bindDashboardData(view, dash)
                }
            }

            override fun onFailure(call: Call<DashboardDto>, t: Throwable) {
                // Keep default user layout
            }
        })
    }

    private fun bindDashboardData(view: View, dash: DashboardDto) {
        // Name & Initials
        if (dash.fullName.isNotBlank()) {
            view.findViewById<TextView>(R.id.tvDashName)?.text = dash.fullName
        }
        if (dash.initials.isNotBlank()) {
            view.findViewById<TextView>(R.id.tvDashInitials)?.text = dash.initials
        }

        // Patient Number
        if (dash.patientNumber.isNotBlank()) {
            view.findViewById<TextView>(R.id.tvPatientNumber)?.text = "Patient #: ${dash.patientNumber}"
        }

        // Notifications Badge
        val badgeView = view.findViewById<TextView>(R.id.tvNotificationBadge)
        if (dash.unreadNotifications > 0) {
            badgeView?.visibility = View.VISIBLE
            badgeView?.text = dash.unreadNotifications.toString()
        } else {
            badgeView?.visibility = View.GONE
        }

        // Allergies
        val llAllergies = view.findViewById<View>(R.id.llDashAllergies)
        val tvAllergies = view.findViewById<TextView>(R.id.tvDashAllergies)
        if (dash.allergies.isNotBlank() && !dash.allergies.equals("None", ignoreCase = true)) {
            llAllergies?.visibility = View.VISIBLE
            tvAllergies?.text = "⚠️ Allergies: ${dash.allergies}"
        } else {
            llAllergies?.visibility = View.GONE
        }

        // Last Visit
        val tvLastVisitDate = view.findViewById<TextView>(R.id.tvLastVisitDate)
        val tvLastVisit = view.findViewById<TextView>(R.id.tvLastVisit)

        if (dash.lastVisit != null) {
            val dateStr = formatDateString(dash.lastVisit.date)
            tvLastVisitDate?.visibility = View.VISIBLE
            tvLastVisitDate?.text = dateStr

            val docStr = if (dash.lastVisit.doctorName.isNotBlank()) "${dash.lastVisit.doctorName} · " else ""
            val diagStr = if (dash.lastVisit.diagnosis.isNotBlank()) dash.lastVisit.diagnosis else "Consultation"
            tvLastVisit?.visibility = View.VISIBLE
            tvLastVisit?.text = "Last Visit: $docStr$diagStr"
        } else {
            tvLastVisitDate?.visibility = View.GONE
            tvLastVisit?.visibility = View.VISIBLE
            tvLastVisit?.text = "Last Visit: No previous consultations"
        }

        // Next Appointment
        val hasApptLayout = view.findViewById<View>(R.id.llHasNextAppointment)
        val noApptLayout = view.findViewById<View>(R.id.llNoAppointment)

        val appt = dash.nextAppointment
        if (appt != null) {
            hasApptLayout?.visibility = View.VISIBLE
            noApptLayout?.visibility = View.GONE

            view.findViewById<TextView>(R.id.tvWhenLabel)?.text = appt.whenLabel.ifBlank { "Upcoming" }
            view.findViewById<TextView>(R.id.tvDocInitials)?.text = appt.doctorInitials.ifBlank { "DR" }
            view.findViewById<TextView>(R.id.tvApptDoctor)?.text = appt.doctorName
            view.findViewById<TextView>(R.id.tvApptSpec)?.text = if (appt.specialization.isNotBlank()) appt.specialization else "General Practitioner"
            view.findViewById<TextView>(R.id.tvApptDate)?.text = formatAppointmentStartTime(appt.startTime)
        } else {
            hasApptLayout?.visibility = View.GONE
            noApptLayout?.visibility = View.VISIBLE
        }

        // Active Prescription & Refill Tracker Card
        val cardMedication = view.findViewById<View>(R.id.cardMedication)
        if (dash.recentMedications.isNotEmpty()) {
            cardMedication?.visibility = View.VISIBLE
            val med = dash.recentMedications[0]
            view.findViewById<TextView>(R.id.tvDashMedName)?.text = med.medicationName

            val dosageStr = med.dosageInstructions ?: "As directed"
            view.findViewById<TextView>(R.id.tvDashMedDosage)?.text = "$dosageStr · ${med.doctorName}"

            val btnRequestRefill = view.findViewById<Button>(R.id.btnRequestRefill)
            btnRequestRefill?.setOnClickListener {
                Toast.makeText(requireContext(), "💊 Refill requested for ${med.medicationName}!", Toast.LENGTH_SHORT).show()
                btnRequestRefill.text = "✓ Requested"
                btnRequestRefill.isEnabled = false
            }
        } else {
            cardMedication?.visibility = View.GONE
        }
    }

    private fun formatDateString(dateStr: String?): String {
        if (dateStr.isNullOrBlank()) return "N/A"
        return try {
            val inFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val d = inFormat.parse(dateStr)
            if (d != null) SimpleDateFormat("dd MMM yyyy", Locale.US).format(d) else dateStr
        } catch (e: Exception) {
            dateStr
        }
    }

    private fun formatAppointmentStartTime(startTimeStr: String?): String {
        if (startTimeStr.isNullOrBlank()) return "Scheduled"
        return try {
            val inFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val d = inFormat.parse(startTimeStr)
            if (d != null) SimpleDateFormat("EEE, d MMM yyyy · hh:mm a", Locale.US).format(d) else startTimeStr
        } catch (e: Exception) {
            startTimeStr
        }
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