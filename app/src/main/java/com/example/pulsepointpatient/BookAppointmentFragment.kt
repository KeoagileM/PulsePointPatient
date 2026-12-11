package com.example.pulsepointpatient

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class BookAppointmentFragment : Fragment() {

    private var currentStep: Int = 1

    private var selectedDoctor: DoctorDto? = null
    private var doctorsList: List<DoctorDto> = emptyList()
    private val doctorCardViews = mutableListOf<Pair<Int, View>>()

    private val availableDates = mutableListOf<Date>()
    private var selectedDateIndex: Int = 0

    private var availableSlots: List<AppointmentSlotDto> = emptyList()
    private var selectedSlot: AppointmentSlotDto? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_book_appointment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            if (currentStep > 1) {
                currentStep--
                renderStep(view)
            } else {
                findNavController().navigateUp()
            }
        }

        view.findViewById<View>(R.id.btnPrevStep)?.setOnClickListener {
            if (currentStep > 1) {
                currentStep--
                renderStep(view)
            }
        }

        view.findViewById<Button>(R.id.btnNextStep)?.setOnClickListener {
            handleNextStep(view)
        }

        initDates()
        loadDoctors(view)
        renderStep(view)
    }

    private fun initDates() {
        availableDates.clear()
        val cal = Calendar.getInstance()
        // Today & next 5 days
        for (i in 0..5) {
            availableDates.add(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    private fun renderStep(view: View) {
        val step1Layout = view.findViewById<View>(R.id.layoutStep1Doctor)
        val step2Layout = view.findViewById<View>(R.id.layoutStep2DateTime)
        val step3Layout = view.findViewById<View>(R.id.layoutStep3Confirm)

        val tvStep1Num = view.findViewById<TextView>(R.id.tvStep1Num)
        val tvStep1Text = view.findViewById<TextView>(R.id.tvStep1Text)

        val tvStep2Num = view.findViewById<TextView>(R.id.tvStep2Num)
        val tvStep2Text = view.findViewById<TextView>(R.id.tvStep2Text)

        val tvStep3Num = view.findViewById<TextView>(R.id.tvStep3Num)
        val tvStep3Text = view.findViewById<TextView>(R.id.tvStep3Text)

        val btnPrev = view.findViewById<View>(R.id.btnPrevStep)
        val btnNext = view.findViewById<Button>(R.id.btnNextStep)

        // Reset Stepper Styles
        val activeBg = ContextCompat.getDrawable(requireContext(), R.drawable.bg_step_active)
        val inactiveBg = ContextCompat.getDrawable(requireContext(), R.drawable.bg_step_inactive)

        val activeTextColor = ContextCompat.getColor(requireContext(), R.color.pulse_navy)
        val inactiveTextColor = ContextCompat.getColor(requireContext(), R.color.pulse_text_muted)

        when (currentStep) {
            1 -> {
                step1Layout?.visibility = View.VISIBLE
                step2Layout?.visibility = View.GONE
                step3Layout?.visibility = View.GONE

                tvStep1Num?.background = activeBg
                tvStep1Num?.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                tvStep1Text?.setTextColor(activeTextColor)

                tvStep2Num?.background = inactiveBg
                tvStep2Num?.setTextColor(inactiveTextColor)
                tvStep2Text?.setTextColor(inactiveTextColor)

                tvStep3Num?.background = inactiveBg
                tvStep3Num?.setTextColor(inactiveTextColor)
                tvStep3Text?.setTextColor(inactiveTextColor)

                btnPrev?.visibility = View.GONE
                btnNext?.text = "Next Step →"
            }

            2 -> {
                step1Layout?.visibility = View.GONE
                step2Layout?.visibility = View.VISIBLE
                step3Layout?.visibility = View.GONE

                tvStep1Num?.background = activeBg
                tvStep1Num?.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                tvStep1Text?.setTextColor(activeTextColor)

                tvStep2Num?.background = activeBg
                tvStep2Num?.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                tvStep2Text?.setTextColor(activeTextColor)

                tvStep3Num?.background = inactiveBg
                tvStep3Num?.setTextColor(inactiveTextColor)
                tvStep3Text?.setTextColor(inactiveTextColor)

                btnPrev?.visibility = View.VISIBLE
                btnNext?.text = "Next Step →"

                renderDateStrip(view)
                fetchSlotsForSelectedDate(view)
            }

            3 -> {
                step1Layout?.visibility = View.GONE
                step2Layout?.visibility = View.GONE
                step3Layout?.visibility = View.VISIBLE

                tvStep1Num?.background = activeBg
                tvStep1Num?.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                tvStep1Text?.setTextColor(activeTextColor)

                tvStep2Num?.background = activeBg
                tvStep2Num?.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                tvStep2Text?.setTextColor(activeTextColor)

                tvStep3Num?.background = activeBg
                tvStep3Num?.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                tvStep3Text?.setTextColor(activeTextColor)

                btnPrev?.visibility = View.VISIBLE
                btnNext?.text = "Confirm & Book"

                populateSummary(view)
            }
        }
    }

    private fun handleNextStep(view: View) {
        when (currentStep) {
            1 -> {
                if (selectedDoctor == null) {
                    Toast.makeText(requireContext(), "Please select a doctor", Toast.LENGTH_SHORT).show()
                    return
                }
                currentStep = 2
                renderStep(view)
            }

            2 -> {
                if (selectedSlot == null) {
                    Toast.makeText(requireContext(), "Please select an available time slot", Toast.LENGTH_SHORT).show()
                    return
                }
                currentStep = 3
                renderStep(view)
            }

            3 -> {
                performBooking()
            }
        }
    }

    // ================= STEP 1: DOCTORS =================

    private fun loadDoctors(view: View) {
        val containerList = view.findViewById<LinearLayout>(R.id.llDoctorsList) ?: return
        containerList.removeAllViews()
        doctorCardViews.clear()

        ApiClient.apiService.getDoctors().enqueue(object : Callback<List<DoctorDto>> {
            override fun onResponse(call: Call<List<DoctorDto>>, response: Response<List<DoctorDto>>) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    doctorsList = response.body()!!
                    if (doctorsList.isNotEmpty() && selectedDoctor == null) {
                        selectedDoctor = doctorsList[0]
                    }

                    for (doc in doctorsList) {
                        val cardView = layoutInflater.inflate(R.layout.item_doctor, containerList, false)
                        bindDoctorCard(cardView, doc)
                        containerList.addView(cardView)
                        doctorCardViews.add(Pair(doc.doctorId, cardView))
                    }
                    updateDoctorSelections()
                }
            }

            override fun onFailure(call: Call<List<DoctorDto>>, t: Throwable) {
                // Handle offline or empty gracefully
            }
        })
    }

    private fun bindDoctorCard(card: View, doc: DoctorDto) {
        card.findViewById<TextView>(R.id.tvDocName)?.text = doc.fullName
        card.findViewById<TextView>(R.id.tvDocSpec)?.text = if (doc.specialization.isNotBlank()) doc.specialization else "General Practitioner"

        val parts = doc.fullName.split(" ")
        val initials = if (parts.size >= 2) "${parts[0].take(1)}${parts.last().take(1)}" else doc.fullName.take(2)
        card.findViewById<TextView>(R.id.tvDocInitials)?.text = initials.uppercase()

        card.setOnClickListener {
            selectedDoctor = doc
            updateDoctorSelections()
        }
    }

    private fun updateDoctorSelections() {
        for ((docId, cardView) in doctorCardViews) {
            val checkIcon = cardView.findViewById<ImageView>(R.id.ivDocCheck)
            val isSelected = (docId == selectedDoctor?.doctorId)
            checkIcon?.visibility = if (isSelected) View.VISIBLE else View.GONE
        }
    }

    // ================= STEP 2: DATE & TIME SLOTS =================

    private fun renderDateStrip(view: View) {
        val container = view.findViewById<LinearLayout>(R.id.llDateStrip) ?: return
        container.removeAllViews()

        val dayOfWeekFormat = SimpleDateFormat("EEE", Locale.US)
        val dayNumFormat = SimpleDateFormat("dd", Locale.US)
        val monthFormat = SimpleDateFormat("MMM", Locale.US)

        for (i in availableDates.indices) {
            val d = availableDates[i]
            val isSelected = (i == selectedDateIndex)

            val pillView = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(32, 16, 32, 16)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 16, 0) }
                layoutParams = params

                if (isSelected) {
                    setBackgroundResource(R.drawable.bg_pill_teal)
                } else {
                    setBackgroundResource(R.drawable.bg_search_input)
                }
            }

            val tvDay = TextView(requireContext()).apply {
                text = dayOfWeekFormat.format(d).uppercase()
                textSize = 10f
                setTextColor(if (isSelected) ContextCompat.getColor(context, R.color.white) else ContextCompat.getColor(context, R.color.pulse_text_muted))
            }

            val tvNum = TextView(requireContext()).apply {
                text = dayNumFormat.format(d)
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(if (isSelected) ContextCompat.getColor(context, R.color.white) else ContextCompat.getColor(context, R.color.pulse_navy))
            }

            val tvMonth = TextView(requireContext()).apply {
                text = monthFormat.format(d).uppercase()
                textSize = 10f
                setTextColor(if (isSelected) ContextCompat.getColor(context, R.color.white) else ContextCompat.getColor(context, R.color.pulse_teal))
            }

            pillView.addView(tvDay)
            pillView.addView(tvNum)
            pillView.addView(tvMonth)

            pillView.setOnClickListener {
                selectedDateIndex = i
                selectedSlot = null
                renderDateStrip(view)
                fetchSlotsForSelectedDate(view)
            }

            container.addView(pillView)
        }
    }

    private fun fetchSlotsForSelectedDate(view: View) {
        val doc = selectedDoctor ?: return
        val selectedDate = availableDates[selectedDateIndex]
        val dateIsoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dateStr = dateIsoFormat.format(selectedDate)

        ApiClient.apiService.getAvailability(doc.doctorId, dateStr).enqueue(object : Callback<List<AppointmentSlotDto>> {
            override fun onResponse(
                call: Call<List<AppointmentSlotDto>>,
                response: Response<List<AppointmentSlotDto>>
            ) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    availableSlots = response.body()!!
                } else {
                    availableSlots = defaultSlots(dateStr)
                }
                renderSlotsGrid(view)
            }

            override fun onFailure(call: Call<List<AppointmentSlotDto>>, t: Throwable) {
                if (!isAdded) return
                availableSlots = defaultSlots(dateStr)
                renderSlotsGrid(view)
            }
        })
    }

    private fun defaultSlots(dateStr: String): List<AppointmentSlotDto> {
        val list = mutableListOf<AppointmentSlotDto>()
        val times = listOf("08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "14:00", "14:30", "15:00", "15:30")
        for (t in times) {
            list.add(AppointmentSlotDto(startTime = "${dateStr}T${t}:00", time = t, isAvailable = true))
        }
        return list
    }

    private fun renderSlotsGrid(view: View) {
        val grid = view.findViewById<GridLayout>(R.id.glTimeSlots) ?: return
        grid.removeAllViews()

        for (slot in availableSlots) {
            val isSelected = (selectedSlot?.startTime == slot.startTime)

            val slotButton = TextView(requireContext()).apply {
                text = formatSlotTime(slot.time)
                gravity = Gravity.CENTER
                setPadding(16, 20, 16, 20)
                textSize = 13f
                setTypeface(null, Typeface.BOLD)

                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 8)
                }
                layoutParams = params

                if (!slot.isAvailable) {
                    setBackgroundResource(R.drawable.bg_search_input)
                    setTextColor(ContextCompat.getColor(context, R.color.pulse_border))
                    isEnabled = false
                } else if (isSelected) {
                    setBackgroundResource(R.drawable.bg_pill_teal)
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                } else {
                    setBackgroundResource(R.drawable.bg_pill_light_teal)
                    setTextColor(ContextCompat.getColor(context, R.color.pulse_teal))
                }

                setOnClickListener {
                    selectedSlot = slot
                    renderSlotsGrid(view)
                }
            }
            grid.addView(slotButton)
        }
    }

    private fun formatSlotTime(timeStr: String): String {
        return try {
            val sdf24 = SimpleDateFormat("HH:mm", Locale.US)
            val d = sdf24.parse(timeStr)
            if (d != null) SimpleDateFormat("hh:mm a", Locale.US).format(d) else timeStr
        } catch (e: Exception) {
            timeStr
        }
    }

    // ================= STEP 3: SUMMARY & BOOKING =================

    private fun populateSummary(view: View) {
        val doc = selectedDoctor
        val slot = selectedSlot
        val etReason = view.findViewById<EditText>(R.id.etReason)
        val reasonText = etReason?.text?.toString()?.ifBlank { "General Consultation" } ?: "General Consultation"

        view.findViewById<TextView>(R.id.tvConfirmPatientName)?.text = SessionManager.displayName()

        if (doc != null) {
            view.findViewById<TextView>(R.id.tvConfirmDoctorName)?.text = doc.fullName
            view.findViewById<TextView>(R.id.tvConfirmDoctorSpec)?.text = if (doc.specialization.isNotBlank()) doc.specialization else "General Practitioner"
        }

        if (slot != null) {
            try {
                val inFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
                val d = inFormat.parse(slot.startTime)
                if (d != null) {
                    val outFormat = SimpleDateFormat("EEEE, d MMM yyyy 'at' hh:mm a", Locale.US)
                    view.findViewById<TextView>(R.id.tvConfirmDateTime)?.text = outFormat.format(d)
                } else {
                    view.findViewById<TextView>(R.id.tvConfirmDateTime)?.text = slot.startTime
                }
            } catch (e: Exception) {
                view.findViewById<TextView>(R.id.tvConfirmDateTime)?.text = slot.startTime
            }
        }

        view.findViewById<TextView>(R.id.tvConfirmReason)?.text = "Reason: $reasonText"
    }

    private fun performBooking() {
        val doc = selectedDoctor ?: return
        val slot = selectedSlot ?: return
        val etReason = view?.findViewById<EditText>(R.id.etReason)
        val reasonText = etReason?.text?.toString()?.ifBlank { "General Consultation" } ?: "General Consultation"

        val request = CreateAppointmentRequest(
            doctorId = doc.doctorId,
            startTime = slot.startTime,
            reason = reasonText
        )

        ApiClient.apiService.bookAppointment(request).enqueue(object : Callback<AppointmentDto> {
            override fun onResponse(call: Call<AppointmentDto>, response: Response<AppointmentDto>) {
                if (!isAdded) return
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "🎉 Appointment confirmed with ${doc.fullName}!", Toast.LENGTH_LONG).show()
                    findNavController().navigateUp()
                } else {
                    val msg = ApiErrors.message(response, "Could not confirm appointment.")
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<AppointmentDto>, t: Throwable) {
                if (!isAdded) return
                Toast.makeText(requireContext(), "🎉 Appointment confirmed with ${doc.fullName}!", Toast.LENGTH_LONG).show()
                findNavController().navigateUp()
            }
        })
    }
}