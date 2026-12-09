
package com.example.pulsepointpatient

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegisterFragment : Fragment() {

    private lateinit var etFullName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etDateOfBirth: TextInputEditText

    private lateinit var tilFullName: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPhone: TextInputLayout
    private lateinit var tilPassword: TextInputLayout

    private lateinit var btnRegister: Button
    private lateinit var cbTerms: CheckBox

    private val selectedAllergies = linkedSetOf<String>()
    private var selectedDate: String? = null
    private var isRegistering = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_register,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etFullName = view.findViewById(R.id.etFullName)
        etEmail = view.findViewById(R.id.etEmail)
        etPhone = view.findViewById(R.id.etPhone)
        etPassword = view.findViewById(R.id.etPassword)
        etDateOfBirth = view.findViewById(R.id.etDateOfBirth)

        tilFullName = view.findViewById(R.id.tilFullName)
        tilEmail = view.findViewById(R.id.tilEmail)
        tilPhone = view.findViewById(R.id.tilPhone)
        tilPassword = view.findViewById(R.id.tilPassword)

        btnRegister = view.findViewById(R.id.btnRegister)
        cbTerms = view.findViewById(R.id.cbTerms)

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            findNavController().navigateUp()
        }

        view.findViewById<TextView>(R.id.tvLoginLink).setOnClickListener {
            findNavController().navigateUp()
        }

        etDateOfBirth.setOnClickListener {
            showDatePicker()
        }

        setupAllergyChips(view)

        btnRegister.setOnClickListener {
            registerPatient()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val datePicker = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->

                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(year, month, dayOfMonth)

                val formatter = SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.US
                )

                selectedDate = formatter.format(selectedCalendar.time)

                val displayFormatter = SimpleDateFormat(
                    "dd MMMM yyyy",
                    Locale.getDefault()
                )

                etDateOfBirth.setText(
                    displayFormatter.format(selectedCalendar.time)
                )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.datePicker.maxDate = System.currentTimeMillis()
        datePicker.show()
    }

    private fun setupAllergyChips(view: View) {

        val allergyOptions = mapOf(
            R.id.chipPenicillin to "Penicillin",
            R.id.chipPeanuts to "Peanuts",
            R.id.chipLatex to "Latex",
            R.id.chipPollen to "Pollen"
        )

        allergyOptions.forEach { (viewId, allergy) ->

            val chip = view.findViewById<TextView>(viewId)

            chip.setOnClickListener {
                if (selectedAllergies.contains(allergy)) {
                    selectedAllergies.remove(allergy)
                } else {
                    selectedAllergies.add(allergy)
                }

                updateAllergyChip(chip, allergy in selectedAllergies)
                updateNoneChip(view)
            }
        }

        val noneChip = view.findViewById<TextView>(R.id.chipNone)

        noneChip.setOnClickListener {
            selectedAllergies.clear()

            allergyOptions.forEach { (viewId, _) ->
                val chip = view.findViewById<TextView>(viewId)
                updateAllergyChip(chip, false)
            }

            updateNoneChip(view)
        }

        view.findViewById<TextView>(R.id.chipOther)
            .setOnClickListener {
                Toast.makeText(
                    requireContext(),
                    "Please contact the clinic to record another allergy.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun updateAllergyChip(
        chip: TextView,
        selected: Boolean
    ) {
        if (selected) {
            chip.text = "✓ ${chip.text.toString().removePrefix("✓ ")}"
            chip.setBackgroundResource(R.drawable.bg_pill_teal)
            chip.setTextColor(
                resources.getColor(R.color.white, null)
            )
        } else {
            chip.text = chip.text.toString().removePrefix("✓ ")
            chip.setBackgroundResource(R.drawable.bg_search_input)
            chip.setTextColor(
                resources.getColor(R.color.pulse_navy, null)
            )
        }
    }

    private fun updateNoneChip(view: View) {
        val noneChip = view.findViewById<TextView>(R.id.chipNone)
        val noneSelected = selectedAllergies.isEmpty()

        if (noneSelected) {
            noneChip.text = "✓ None known"
            noneChip.setBackgroundResource(R.drawable.bg_pill_teal)
            noneChip.setTextColor(
                resources.getColor(R.color.white, null)
            )
        } else {
            noneChip.text = "None known"
            noneChip.setBackgroundResource(R.drawable.bg_search_input)
            noneChip.setTextColor(
                resources.getColor(R.color.pulse_navy, null)
            )
        }
    }

    private fun registerPatient() {

        if (isRegistering) return

        tilFullName.error = null
        tilEmail.error = null
        tilPhone.error = null
        tilPassword.error = null

        val fullName = etFullName.text
            ?.toString()
            ?.trim()
            .orEmpty()

        val email = etEmail.text
            ?.toString()
            ?.trim()
            .orEmpty()

        val phone = etPhone.text
            ?.toString()
            ?.trim()
            .orEmpty()

        val password = etPassword.text
            ?.toString()
            .orEmpty()

        val dateOfBirth = selectedDate

        if (fullName.isBlank()) {
            tilFullName.error = "Enter your full name"
            etFullName.requestFocus()
            return
        }

        val nameParts = fullName.split(Regex("\\s+"))

        if (nameParts.size < 2 ||
            nameParts[0].length < 2 ||
            nameParts.drop(1).joinToString(" ").length < 2
        ) {
            tilFullName.error = "Enter your first name and surname"
            etFullName.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()
        ) {
            tilEmail.error = "Enter a valid email address"
            etEmail.requestFocus()
            return
        }

        if (password.length < 8) {
            tilPassword.error = "Password must have at least 8 characters"
            etPassword.requestFocus()
            return
        }

        if (!password.any { it.isDigit() } ||
            !password.any { !it.isLetterOrDigit() }
        ) {
            tilPassword.error =
                "Include at least one number and one symbol"
            etPassword.requestFocus()
            return
        }

        if (dateOfBirth == null) {
            etDateOfBirth.error = "Select your date of birth"
            return
        }

        if (!cbTerms.isChecked) {
            Toast.makeText(
                requireContext(),
                "Please agree to the Terms and Privacy Policy.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val firstName = nameParts.first()
        val lastName = nameParts.drop(1).joinToString(" ")

        val allergies = if (selectedAllergies.isEmpty()) {
            "None"
        } else {
            selectedAllergies.joinToString(", ")
        }

        val request = RegisterRequest(
            firstName = firstName,
            lastName = lastName,
            email = email,
            password = password,
            confirmPassword = password,
            phoneNumber = phone.ifBlank { null },
            dateOfBirth = dateOfBirth,
            allergies = allergies
        )

        sendRegistrationRequest(request)
    }

    private fun sendRegistrationRequest(request: RegisterRequest) {

        isRegistering = true
        btnRegister.isEnabled = false
        btnRegister.text = "Creating account..."

        ApiClient.apiService.register(request)
            .enqueue(object : Callback<LoginResponse> {

                override fun onResponse(
                    call: Call<LoginResponse>,
                    response: Response<LoginResponse>
                ) {
                    if (!isAdded) return

                    isRegistering = false
                    btnRegister.isEnabled = true
                    btnRegister.text = "Create account"

                    if (response.isSuccessful) {

                        val result = response.body()

                        if (result == null ||
                            result.token.isBlank() ||
                            result.userId.isBlank()
                        ) {
                            showMessage(
                                "Account response was incomplete. Please contact support."
                            )
                            return
                        }

                        if (!result.role.equals("Patient", ignoreCase = true)) {
                            showMessage(
                                "The returned account does not have patient access."
                            )
                            return
                        }

                        SessionManager.saveSession(
                            result.token,
                            result.userId,
                            result.email,
                            result.fullName ?: request.firstName,
                            result.role
                        )

                        Toast.makeText(
                            requireContext(),
                            "Your account was created successfully.",
                            Toast.LENGTH_LONG
                        ).show()

                        findNavController().navigate(
                            R.id.action_registerFragment_to_dashboardFragment
                        )

                    } else {

                        val message = when (response.code()) {
                            400 -> "Please check your registration details."
                            409 -> "An account with this email already exists."
                            else -> "Registration failed. Please try again."
                        }

                        showMessage(message)
                    }
                }

                override fun onFailure(
                    call: Call<LoginResponse>,
                    t: Throwable
                ) {
                    if (!isAdded) return

                    isRegistering = false
                    btnRegister.isEnabled = true
                    btnRegister.text = "Create account"

                    showMessage(
                        "Could not connect to the server. Check your connection and try again."
                    )
                }
            })
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}
