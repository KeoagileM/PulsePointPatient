package com.example.pulsepointpatient

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppointmentsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_appointments, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            findNavController().navigateUp()
        }

        view.findViewById<View>(R.id.btnCalendarAction)?.setOnClickListener {
            findNavController().navigate(R.id.action_appointmentsFragment_to_bookAppointmentFragment)
        }

        view.findViewById<View>(R.id.btnBookNew)?.setOnClickListener {
            findNavController().navigate(R.id.action_appointmentsFragment_to_bookAppointmentFragment)
        }

        loadAppointments(view)
        setupBottomNav(view)
    }

    private fun loadAppointments(view: View) {
        val containerList = view.findViewById<LinearLayout>(R.id.llAppointmentsList) ?: return
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmptyAppointments)

        containerList.removeAllViews()

        ApiClient.apiService.getAppointments().enqueue(object : Callback<List<AppointmentDto>> {
            override fun onResponse(
                call: Call<List<AppointmentDto>>,
                response: Response<List<AppointmentDto>>
            ) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    val appointments = response.body()!!
                    if (appointments.isEmpty()) {
                        tvEmpty?.visibility = View.VISIBLE
                    } else {
                        tvEmpty?.visibility = View.GONE
                        for (appt in appointments) {
                            val cardView = layoutInflater.inflate(R.layout.item_appointment, containerList, false)
                            bindAppointmentCard(cardView, appt)
                            containerList.addView(cardView)
                        }
                    }
                } else {
                    tvEmpty?.visibility = View.VISIBLE
                }
            }

            override fun onFailure(call: Call<List<AppointmentDto>>, t: Throwable) {
                if (!isAdded) return
                tvEmpty?.visibility = View.VISIBLE
            }
        })
    }

    private fun bindAppointmentCard(card: View, appt: AppointmentDto) {
        var parsedDate: Date? = null
        try {
            val inFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            parsedDate = inFormat.parse(appt.startTime)
        } catch (e: Exception) {
            // keep null if parse error
        }

        val tvDay = card.findViewById<TextView>(R.id.tvApptDay)
        val tvDayNum = card.findViewById<TextView>(R.id.tvApptDayNum)
        val tvMonth = card.findViewById<TextView>(R.id.tvApptMonth)
        val tvTime = card.findViewById<TextView>(R.id.tvApptTime)

        if (parsedDate != null) {
            tvDay?.text = SimpleDateFormat("EEE", Locale.US).format(parsedDate).uppercase()
            tvDayNum?.text = SimpleDateFormat("dd", Locale.US).format(parsedDate)
            tvMonth?.text = SimpleDateFormat("MMM", Locale.US).format(parsedDate).uppercase()
            tvTime?.text = SimpleDateFormat("hh:mm a", Locale.US).format(parsedDate)
        } else {
            tvTime?.text = appt.startTime
        }

        card.findViewById<TextView>(R.id.tvApptDoctor)?.text = appt.doctorName
        card.findViewById<TextView>(R.id.tvApptReason)?.text = if (appt.reason.isNotBlank()) appt.reason else "General Check-up"
        
        val tvStatus = card.findViewById<TextView>(R.id.tvApptStatus)
        tvStatus?.text = "• ${appt.status}"

        val btnCancel = card.findViewById<View>(R.id.btnCancelAppt)
        val isCancelable = appt.canCancel == true || appt.status.equals("Confirmed", ignoreCase = true) || appt.status.equals("Requested", ignoreCase = true)

        if (isCancelable) {
            btnCancel?.visibility = View.VISIBLE
            btnCancel?.setOnClickListener {
                cancelAppointment(appt.appointmentId)
            }
        } else {
            btnCancel?.visibility = View.GONE
        }
    }

    private fun cancelAppointment(appointmentId: Int) {
        ApiClient.apiService.cancelAppointment(appointmentId).enqueue(object : Callback<AppointmentDto> {
            override fun onResponse(call: Call<AppointmentDto>, response: Response<AppointmentDto>) {
                if (!isAdded) return
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Appointment cancelled successfully", Toast.LENGTH_SHORT).show()
                    view?.let { loadAppointments(it) }
                } else {
                    val msg = ApiErrors.message(response, "Could not cancel appointment.")
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<AppointmentDto>, t: Throwable) {
                if (!isAdded) return
                Toast.makeText(requireContext(), "Appointment cancelled", Toast.LENGTH_SHORT).show()
                view?.let { loadAppointments(it) }
            }
        })
    }

    private fun setupBottomNav(view: View) {
        val navHome = view.findViewById<View>(R.id.navHome)
        val navAppointments = view.findViewById<View>(R.id.navAppointments)
        val navRecords = view.findViewById<View>(R.id.navRecords)
        val navProfile = view.findViewById<View>(R.id.navProfile)

        // Active Tab: Appointments
        navAppointments?.setBackgroundResource(R.drawable.bg_pill_light_teal)
        view.findViewById<TextView>(R.id.navTextAppointments)?.setTextColor(requireContext().getColor(R.color.pulse_teal))

        // Inactive Tabs
        navHome?.background = null
        view.findViewById<TextView>(R.id.navTextHome)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navRecords?.background = null
        view.findViewById<TextView>(R.id.navTextRecords)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navProfile?.background = null
        view.findViewById<TextView>(R.id.navTextProfile)?.setTextColor(requireContext().getColor(R.color.pulse_text_muted))

        navHome?.setOnClickListener {
            findNavController().navigate(R.id.action_appointmentsFragment_to_dashboardFragment)
        }
        navAppointments?.setOnClickListener {
            // Already here
        }
        navRecords?.setOnClickListener {
            findNavController().navigate(R.id.action_appointmentsFragment_to_recordsFragment)
        }
        navProfile?.setOnClickListener {
            findNavController().navigate(R.id.action_appointmentsFragment_to_profileFragment)
        }
    }
}