package com.example.pulsepointpatient

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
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
    private lateinit var tilDateOfBirth: TextInputLayout

    private lateinit var btnRegister: Button
    private lateinit var cbTerms: CheckBox
    private lateinit var strengthBars: LinearLayout
    private lateinit var tvStrengthHint: TextView

    private val selectedAllergies = linkedSetOf<String>()
    private var selectedDate: String? = null
    private var isRegistering = false
    private var registerCall: Call<LoginResponse>? = null

    private val phonePattern = Regex("^[0-9+() \\-]{7,20}$")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_register, container, false)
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
        tilDateOfBirth = view.findViewById(R.id.tilDateOfBirth)

        btnRegister = view.findViewById(R.id.btnRegister)
        cbTerms = view.findViewById(R.id.cbTerms)
        strengthBars = view.findViewById(R.id.llStrengthBars)
        tvStrengthHint = view.findViewById(R.id.tvStrengthHint)

        isRegistering = false

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            findNavController().navigateUp()
        }

        view.findViewById<TextView>(R.id.tvLoginLink).setOnClickListener {
            findNavController().navigateUp()
        }

        etDateOfBirth.setOnClickListener { showDatePicker() }

        // Live feedback while typing
        etPassword.doAfterTextChanged { updateStrength(it?.toString().orEmpty()) }
        updateStrength("")

        setupAllergyChips(view)

        btnRegister.setOnClickListener { registerPatient() }
    }

    // ------------------------------------------------------------------
    // Date of birth
    // ------------------------------------------------------------------
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val datePicker = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->

                val chosen = Calendar.getInstance().apply { set(year, month, dayOfMonth) }

                selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(chosen.time)

                etDateOfBirth.setText(
                    SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(chosen.time)
                )
                tilDateOfBirth.error = null
            },
            calendar.get(Calendar.YEAR) - 30,
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Not in the future, and not more than 120 years ago (the server checks the same).
        datePicker.datePicker.maxDate = System.currentTimeMillis()
        datePicker.datePicker.minDate = Calendar.getInstance().apply {
            add(Calendar.YEAR, -120)
        }.timeInMillis
        datePicker.show()
    }

    // ------------------------------------------------------------------
    // Password strength bars
    // ------------------------------------------------------------------
    private fun updateStrength(password: String) {
        val hasLength = password.length >= 8
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }
        val mixedCase = password.any { it.isUpperCase() } && password.any { it.isLowerCase() }

        val score = if (password.isEmpty()) 0 else
            listOf(hasLength, hasDigit, hasSymbol, mixedCase).count { it }

        for (i in 0 until strengthBars.childCount) {
            strengthBars.getChildAt(i).setBackgroundResource(
                if (i < score) R.drawable.bg_pill_teal else R.drawable.bg_step_inactive
            )
        }

        tvStrengthHint.text = when {
            password.isEmpty() -> "Use 8+ characters with a number and a symbol"
            hasLength && hasDigit && hasSymbol -> if (mixedCase) "Strong password" else "Good password"
            else -> {
                val missing = buildList {
                    if (!hasLength) add("8+ characters")
                    if (!hasDigit) add("a number")
                    if (!hasSymbol) add("a symbol")
                }
                "Still needed: " + missing.joinToString(", ")
            }
        }
    }

    // ------------------------------------------------------------------
    // Allergy chips
    // ------------------------------------------------------------------
    private fun setupAllergyChips(view: View) {

        val allergyOptions = mapOf(
            R.id.chipPenicillin to "Penicillin",
            R.id.chipPeanuts to "Peanuts",
            R.id.chipLatex to "Latex",
            R.id.chipPollen to "Pollen"
        )

        // The layout draws Penicillin and Peanuts as already chosen, but nothing is chosen
        // yet. Start every chip unselected so what you SEE is what gets sent.
        allergyOptions.forEach { (viewId, allergy) ->
            val chip = view.findViewById<TextView>(viewId)
            updateAllergyChip(chip, false)

            chip.setOnClickListener {
                if (!selectedAllergies.add(allergy)) selectedAllergies.remove(allergy)

                updateAllergyChip(chip, allergy in selectedAllergies)
                updateNoneChip(view)
            }
        }

        view.findViewById<TextView>(R.id.chipNone).setOnClickListener {
            selectedAllergies.clear()

            allergyOptions.forEach { (viewId, _) ->
                updateAllergyChip(view.findViewById(viewId), false)
            }
            updateNoneChip(view)
        }

        view.findViewById<TextView>(R.id.chipOther).setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Please contact the clinic to record another allergy.",
                Toast.LENGTH_SHORT
            ).show()
        }

        updateNoneChip(view)
    }

    private fun updateAllergyChip(chip: TextView, selected: Boolean) {
        val plainText = chip.text.toString().removePrefix("✓ ")
        if (selected) {
            chip.text = "✓ $plainText"
            chip.setBackgroundResource(R.drawable.bg_pill_teal)
            chip.setTextColor(requireContext().getColor(R.color.white))
        } else {
            chip.text = plainText
            chip.setBackgroundResource(R.drawable.bg_search_input)
            chip.setTextColor(requireContext().getColor(R.color.pulse_navy))
        }
    }

    private fun updateNoneChip(view: View) {
        val noneChip = view.findViewById<TextView>(R.id.chipNone)

        if (selectedAllergies.isEmpty()) {
            noneChip.text = "✓ None known"
            noneChip.setBackgroundResource(R.drawable.bg_pill_teal)
            noneChip.setTextColor(requireContext().getColor(R.color.white))
        } else {
            noneChip.text = "None known"
            noneChip.setBackgroundResource(R.drawable.bg_search_input)
            noneChip.setTextColor(requireContext().getColor(R.color.pulse_navy))
        }
    }

    // ------------------------------------------------------------------
    // Validation + sending
    // ------------------------------------------------------------------
    private fun registerPatient() {

        if (isRegistering) return

        tilFullName.error = null
        tilEmail.error = null
        tilPhone.error = null
        tilPassword.error = null
        tilDateOfBirth.error = null

        val fullName = etFullName.text?.toString()?.trim().orEmpty()
        val email = etEmail.text?.toString()?.trim().orEmpty()
        val phone = etPhone.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString().orEmpty()
        val dateOfBirth = selectedDate

        val nameParts = fullName.split(Regex("\\s+")).filter { it.isNotEmpty() }

        if (nameParts.size < 2 ||
            nameParts[0].length < 2 ||
            nameParts.drop(1).joinToString(" ").length < 2
        ) {
            tilFullName.error = "Enter your first name and surname"
            etFullName.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Enter a valid email address"
            etEmail.requestFocus()
            return
        }

        // Phone is optional, but if it is typed it must look like a phone number.
        if (phone.isNotEmpty() && !phonePattern.matches(phone)) {
            tilPhone.error = "Enter a valid phone number"
            etPhone.requestFocus()
            return
        }

        if (dateOfBirth == null) {
            tilDateOfBirth.error = "Select your date of birth"
            return
        }

        if (password.length < 8) {
            tilPassword.error = "Password must have at least 8 characters"
            etPassword.requestFocus()
            return
        }

        if (!password.any { it.isDigit() } || !password.any { !it.isLetterOrDigit() }) {
            tilPassword.error = "Include at least one number and one symbol"
            etPassword.requestFocus()
            return
        }

        if (!cbTerms.isChecked) {
            showMessage("Please agree to the Terms and Privacy Policy.")
            return
        }

        val request = RegisterRequest(
            firstName = nameParts.first(),
            lastName = nameParts.drop(1).joinToString(" "),
            email = email,
            password = password,
            confirmPassword = password,
            phoneNumber = phone.ifBlank { null },
            dateOfBirth = dateOfBirth,
            allergies = if (selectedAllergies.isEmpty()) "None" else selectedAllergies.joinToString(", ")
        )

        sendRegistrationRequest(request)
    }

    private fun sendRegistrationRequest(request: RegisterRequest) {

        isRegistering = true
        btnRegister.isEnabled = false
        btnRegister.text = "Creating account..."

        val call = ApiClient.apiService.register(request)
        registerCall = call

        call.enqueue(object : Callback<LoginResponse> {

            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (view == null || call.isCanceled) return

                finishLoading()

                if (!response.isSuccessful) {
                    showMessage(
                        when (response.code()) {
                            400 -> ApiErrors.message(response, "Please check your registration details.")
                            409 -> ApiErrors.message(response, "An account with this email already exists.")
                            500 -> "A server error occurred. Please try again."
                            else -> "Registration failed. Please try again."
                        }
                    )
                    return
                }

                val result = response.body()

                if (result == null || result.token.isBlank() || result.userId.isBlank()) {
                    showMessage("Account response was incomplete. Please try logging in.")
                    return
                }

                if (!result.role.equals("Patient", ignoreCase = true)) {
                    showMessage("The returned account does not have patient access.")
                    return
                }

                SessionManager.saveSession(
                    token = result.token,
                    userId = result.userId,
                    email = result.email,
                    fullName = result.fullName ?: "${request.firstName} ${request.lastName}",
                    role = result.role,
                    rememberMe = true
                )

                showMessage("Your account was created successfully.")

                findNavController().navigate(R.id.action_registerFragment_to_dashboardFragment)
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                if (view == null || call.isCanceled) return

                finishLoading()
                showMessage("Could not connect to the server. Check your connection and try again.")
            }
        })
    }

    private fun finishLoading() {
        isRegistering = false
        btnRegister.isEnabled = true
        btnRegister.text = "Create account"
    }

    private fun showMessage(message: String) {
        if (view != null) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        registerCall?.cancel()
        registerCall = null
        super.onDestroyView()
    }
}
