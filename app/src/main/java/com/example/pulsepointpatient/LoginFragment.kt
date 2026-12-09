
package com.example.pulsepointpatient

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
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
        return inflater.inflate(
            R.layout.fragment_login,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val emailInput =
            view.findViewById<EditText>(R.id.etEmail)

        val passwordInput =
            view.findViewById<EditText>(R.id.etPassword)

        val loginButton =
            view.findViewById<Button>(R.id.btnLogin)

        loginButton.setOnClickListener {

            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isEmpty()) {
                emailInput.error = "Email is required"
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailInput.error = "Enter a valid email address"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                passwordInput.error = "Password is required"
                return@setOnClickListener
            }

            performLogin(email, password, loginButton)
        }

        view.findViewById<View>(R.id.btnCreateAccount)
            ?.setOnClickListener {
                findNavController().navigate(
                    R.id.action_loginFragment_to_registerFragment
                )
            }

        view.findViewById<View>(R.id.btnFingerprint)
            ?.setOnClickListener {
                Toast.makeText(
                    requireContext(),
                    "Fingerprint authentication is not available yet.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun performLogin(
        email: String,
        password: String,
        loginButton: Button
    ) {

        loginButton.isEnabled = false
        loginButton.text = "Signing in..."

        val request = LoginRequest(
            email = email,
            password = password
        )

        // Correct Retrofit service call
        loginCall = ApiClient.apiService.login(request)

        loginCall?.enqueue(object : Callback<LoginResponse> {

            override fun onResponse(
                call: Call<LoginResponse>,
                response: Response<LoginResponse>
            ) {

                if (!isAdded) return

                loginButton.isEnabled = true
                loginButton.text = "Log in"

                if (response.isSuccessful) {

                    val result = response.body()

                    if (result == null) {
                        showMessage("The server returned an empty response.")
                        return
                    }

                    if (result.token.isBlank()) {
                        showMessage("No authentication token was returned.")
                        return
                    }

                    if (result.userId.isBlank()) {
                        showMessage("The server did not return a user ID.")
                        return
                    }

                    if (!result.role.equals("Patient", ignoreCase = true)) {
                        showMessage(
                            "This application is only for patient accounts."
                        )
                        return
                    }

                    SessionManager.saveSession(
                        token = result.token,
                        userId = result.userId,
                        email = result.email,
                        fullName = result.fullName ?: "",
                        role = result.role
                    )

                    showMessage("Welcome back!")

                    findNavController().navigate(
                        R.id.action_loginFragment_to_dashboardFragment
                    )

                } else {

                    when (response.code()) {

                        401 -> showMessage(
                            "Incorrect email or password."
                        )

                        400 -> showMessage(
                            "Please check your login details."
                        )

                        500 -> showMessage(
                            "A server error occurred. Please try again."
                        )

                        else -> showMessage(
                            "Login failed. Error: ${response.code()}"
                        )
                    }
                }
            }

            override fun onFailure(
                call: Call<LoginResponse>,
                t: Throwable
            ) {

                if (!isAdded) return

                loginButton.isEnabled = true
                loginButton.text = "Log in"

                showMessage(
                    "Unable to connect to Clinic360. Check that the API is running."
                )
            }
        })
    }

    private fun showMessage(message: String) {
        if (isAdded) {
            Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroyView() {
        loginCall?.cancel()
        loginCall = null
        super.onDestroyView()
    }
}