package com.example.pulsepointpatient

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginFragment : Fragment() {

    private var loginCall: Call<LoginResponse>? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val emailInput = view.findViewById<EditText>(R.id.etEmail)
        val passwordInput = view.findViewById<EditText>(R.id.etPassword)
        val loginButton = view.findViewById<Button>(R.id.btnLogin)
        val rememberMe = view.findViewById<CheckBox>(R.id.cbRememberMe)

        loginButton.setOnClickListener {

            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isEmpty()) {
                emailInput.error = "Email is required"
                emailInput.requestFocus()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailInput.error = "Enter a valid email address"
                emailInput.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                passwordInput.error = "Password is required"
                passwordInput.requestFocus()
                return@setOnClickListener
            }

            performLogin(email, password, rememberMe?.isChecked ?: false, loginButton)
        }

        view.findViewById<View>(R.id.btnCreateAccount)?.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        view.findViewById<View>(R.id.tvForgotPassword)?.setOnClickListener {
            showMessage("Please contact the clinic reception to reset your password.")
        }

        view.findViewById<View>(R.id.btnFingerprint)?.setOnClickListener {
            showMessage("Fingerprint authentication is not available yet.")
        }
    }

    private fun performLogin(
        email: String,
        password: String,
        rememberMe: Boolean,
        loginButton: Button
    ) {
        loginButton.isEnabled = false
        loginButton.text = "Signing in..."

        val call = ApiClient.apiService.login(LoginRequest(email = email, password = password))
        loginCall = call

        call.enqueue(object : Callback<LoginResponse> {

            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                // The screen may have been closed while we waited.
                if (view == null || call.isCanceled) return

                loginButton.isEnabled = true
                loginButton.text = "Log in"

                if (!response.isSuccessful) {
                    showMessage(
                        when (response.code()) {
                            401 -> "Incorrect email or password."
                            403 -> ApiErrors.message(response, "This app is only for patient accounts.")
                            400 -> ApiErrors.message(response, "Please check your login details.")
                            500 -> "A server error occurred. Please try again."
                            else -> "Login failed. Error: ${response.code()}"
                        }
                    )
                    return
                }

                val result = response.body()

                if (result == null) {
                    showMessage("The server returned an empty response.")
                    return
                }

                if (result.token.isBlank() || result.userId.isBlank()) {
                    showMessage("The server sent an incomplete login answer. Please try again.")
                    return
                }

                if (!result.role.equals("Patient", ignoreCase = true)) {
                    showMessage("This application is only for patient accounts.")
                    return
                }

                SessionManager.saveSession(
                    token = result.token,
                    userId = result.userId,
                    email = result.email,
                    fullName = result.fullName ?: "",
                    role = result.role,
                    rememberMe = rememberMe
                )

                findNavController().navigate(R.id.action_loginFragment_to_dashboardFragment)
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                if (view == null || call.isCanceled) return

                loginButton.isEnabled = true
                loginButton.text = "Log in"

                showMessage("Unable to connect to Clinic360. Check that the API is running.")
            }
        })
    }

    private fun showMessage(message: String) {
        if (view != null) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        loginCall?.cancel()
        loginCall = null
        super.onDestroyView()
    }
}
