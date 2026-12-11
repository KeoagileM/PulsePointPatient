package com.example.pulsepointpatient

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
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
import java.util.Date
import java.util.Locale

class RecordsFragment : Fragment() {

    private var activeTab: Int = 1 // 1 = Consultations, 2 = Prescriptions

    private var recordsList: List<MedicalRecordDto> = emptyList()
    private var prescriptionsList: List<PrescribedMedicationDto> = emptyList()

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

        view.findViewById<View>(R.id.btnRefreshRecords)?.setOnClickListener {
            loadSummary(view)
            if (activeTab == 1) loadConsultations(view) else loadPrescriptions(view)
        }

        val tabConsultations = view.findViewById<TextView>(R.id.tabConsultations)
        val tabPrescriptions = view.findViewById<TextView>(R.id.tabPrescriptions)

        tabConsultations?.setOnClickListener {
            activeTab = 1
            updateTabStyles(view)
            loadConsultations(view)
        }

        tabPrescriptions?.setOnClickListener {
            activeTab = 2
            updateTabStyles(view)
            loadPrescriptions(view)
        }

        val etSearch = view.findViewById<EditText>(R.id.etSearchRecords)
        etSearch?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim()
                if (activeTab == 1) {
                    loadConsultations(view, query)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadSummary(view)
        loadConsultations(view)
        setupBottomNav(view)
    }

    private fun updateTabStyles(view: View) {
        val tabConsultations = view.findViewById<TextView>(R.id.tabConsultations)
        val tabPrescriptions = view.findViewById<TextView>(R.id.tabPrescriptions)

        if (activeTab == 1) {
            tabConsultations?.setBackgroundResource(R.drawable.bg_pill_teal)
            tabConsultations?.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

            tabPrescriptions?.setBackgroundResource(R.drawable.bg_search_input)
            tabPrescriptions?.setTextColor(ContextCompat.getColor(requireContext(), R.color.pulse_text_muted))
        } else {
            tabPrescriptions?.setBackgroundResource(R.drawable.bg_pill_teal)
            tabPrescriptions?.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

            tabConsultations?.setBackgroundResource(R.drawable.bg_search_input)
            tabConsultations?.setTextColor(ContextCompat.getColor(requireContext(), R.color.pulse_text_muted))
        }
    }

    private fun loadSummary(view: View) {
        ApiClient.apiService.getMedicalRecordSummary().enqueue(object : Callback<MedicalRecordSummaryDto> {
            override fun onResponse(
                call: Call<MedicalRecordSummaryDto>,
                response: Response<MedicalRecordSummaryDto>
            ) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    val summary = response.body()!!
                    view.findViewById<TextView>(R.id.tvSummaryVisitsCount)?.text = summary.totalConsultations.toString()
                    view.findViewById<TextView>(R.id.tvSummaryMedsCount)?.text = summary.totalPrescribedItems.toString()
                    
                    val allergiesText = if (summary.allergies.isNotBlank()) summary.allergies else "None"
                    view.findViewById<TextView>(R.id.tvAllergiesText)?.text = "Allergies: $allergiesText"
                }
            }

            override fun onFailure(call: Call<MedicalRecordSummaryDto>, t: Throwable) {
                // Keep UI as is
            }
        })
    }

    private fun loadConsultations(view: View, query: String? = null) {
        val container = view.findViewById<LinearLayout>(R.id.llRecordsList) ?: return
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmptyRecords)
        container.removeAllViews()

        ApiClient.apiService.getMedicalRecords(query).enqueue(object : Callback<List<MedicalRecordDto>> {
            override fun onResponse(
                call: Call<List<MedicalRecordDto>>,
                response: Response<List<MedicalRecordDto>>
            ) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    recordsList = response.body()!!
                    if (recordsList.isEmpty()) {
                        tvEmpty?.visibility = View.VISIBLE
                    } else {
                        tvEmpty?.visibility = View.GONE
                        for (rec in recordsList) {
                            val cardView = layoutInflater.inflate(R.layout.item_medical_record, container, false)
                            bindRecordCard(cardView, rec)
                            container.addView(cardView)
                        }
                    }
                } else {
                    tvEmpty?.visibility = View.VISIBLE
                }
            }

            override fun onFailure(call: Call<List<MedicalRecordDto>>, t: Throwable) {
                if (!isAdded) return
                tvEmpty?.visibility = View.VISIBLE
            }
        })
    }

    private fun bindRecordCard(card: View, record: MedicalRecordDto) {
        val formattedDate = formatDateString(record.date)
        card.findViewById<TextView>(R.id.tvRecordDate)?.text = formattedDate

        val docText = if (record.specialization.isNotBlank()) "${record.doctorName} · ${record.specialization}" else record.doctorName
        card.findViewById<TextView>(R.id.tvRecordDoctor)?.text = docText

        val reasonText = if (record.reason.isNotBlank()) record.reason else "General Check-up"
        card.findViewById<TextView>(R.id.tvRecordReason)?.text = reasonText

        val diagText = if (record.diagnosis.isNotBlank()) record.diagnosis else "No diagnosis recorded"
        card.findViewById<TextView>(R.id.tvRecordDiagnosis)?.text = "• $diagText"

        // Prescriptions List inside record card
        val prescriptionsContainer = card.findViewById<LinearLayout>(R.id.llPrescriptionList)
        prescriptionsContainer?.removeAllViews()

        if (record.prescriptions.isNotEmpty()) {
            for (p in record.prescriptions) {
                val pView = TextView(requireContext()).apply {
                    val dosage = if (!p.dosageInstructions.isNullOrBlank()) " (${p.dosageInstructions})" else ""
                    val formStr = if (!p.form.isNullOrBlank()) " [${p.form}]" else ""
                    text = "💊 ${p.medicationName}$formStr$dosage - Qty: ${p.quantity}"
                    textSize = 13f
                    setTextColor(ContextCompat.getColor(context, R.color.pulse_navy))
                    setPadding(0, 4, 0, 4)
                }
                prescriptionsContainer?.addView(pView)
            }
        } else {
            val pView = TextView(requireContext()).apply {
                text = "No medications prescribed."
                textSize = 12f
                setTextColor(ContextCompat.getColor(context, R.color.pulse_text_muted))
            }
            prescriptionsContainer?.addView(pView)
        }

        card.findViewById<View>(R.id.btnRecordDetails)?.setOnClickListener {
            showRecordDetailsDialog(record)
        }
    }

    private fun loadPrescriptions(view: View) {
        val container = view.findViewById<LinearLayout>(R.id.llRecordsList) ?: return
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmptyRecords)
        container.removeAllViews()

        ApiClient.apiService.getPrescribedMedications().enqueue(object : Callback<List<PrescribedMedicationDto>> {
            override fun onResponse(
                call: Call<List<PrescribedMedicationDto>>,
                response: Response<List<PrescribedMedicationDto>>
            ) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    prescriptionsList = response.body()!!
                    if (prescriptionsList.isEmpty()) {
                        tvEmpty?.visibility = View.VISIBLE
                    } else {
                        tvEmpty?.visibility = View.GONE
                        for (med in prescriptionsList) {
                            val cardView = layoutInflater.inflate(R.layout.item_prescribed_med, container, false)
                            bindPrescribedMedCard(cardView, med)
                            container.addView(cardView)
                        }
                    }
                } else {
                    tvEmpty?.visibility = View.VISIBLE
                }
            }

            override fun onFailure(call: Call<List<PrescribedMedicationDto>>, t: Throwable) {
                if (!isAdded) return
                tvEmpty?.visibility = View.VISIBLE
            }
        })
    }

    private fun bindPrescribedMedCard(card: View, med: PrescribedMedicationDto) {
        card.findViewById<TextView>(R.id.tvMedName)?.text = med.medicationName

        val formStr = if (!med.form.isNullOrBlank()) "${med.form} · " else ""
        val dosageStr = if (!med.dosageInstructions.isNullOrBlank()) med.dosageInstructions else "As directed"
        card.findViewById<TextView>(R.id.tvMedDosage)?.text = "$formStr$dosageStr"

        val formattedDate = formatDateString(med.prescribedAt)
        card.findViewById<TextView>(R.id.tvMedDoctor)?.text = "Prescribed $formattedDate by ${med.doctorName}"

        card.findViewById<TextView>(R.id.tvMedQty)?.text = "Qty: ${med.quantity}"
    }

    private fun showRecordDetailsDialog(record: MedicalRecordDto) {
        val formattedDate = formatDateString(record.date)
        val sb = StringBuilder()
        sb.append("Consultation ID: #${record.consultationId}\n")
        sb.append("Date: $formattedDate\n")
        sb.append("Doctor: ${record.doctorName}\n")
        if (record.specialization.isNotBlank()) sb.append("Specialization: ${record.specialization}\n")
        sb.append("Reason: ${if (record.reason.isNotBlank()) record.reason else "General Check-up"}\n\n")
        sb.append("Diagnosis:\n${record.diagnosis.ifBlank { "No diagnosis recorded" }}\n\n")

        sb.append("Prescriptions:\n")
        if (record.prescriptions.isNotEmpty()) {
            for (p in record.prescriptions) {
                sb.append("• ${p.medicationName}")
                if (!p.form.isNullOrBlank()) sb.append(" (${p.form})")
                if (!p.dosageInstructions.isNullOrBlank()) sb.append("\n   Instructions: ${p.dosageInstructions}")
                sb.append("\n   Quantity: ${p.quantity}")
                if (!p.nappiCode.isNullOrBlank()) sb.append(" | NAPPI: ${p.nappiCode}")
                sb.append("\n\n")
            }
        } else {
            sb.append("No medications prescribed.\n")
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Medical Consultation Record")
            .setMessage(sb.toString())
            .setPositiveButton("Close", null)
            .show()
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