package com.example.pulsepointpatient

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController

class SplashFragment : Fragment() {

    private val handler = Handler(Looper.getMainLooper())
    private val goNext = Runnable { next() }
    private var navigated = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        handler.postDelayed(goNext, 2000)

        // Tapping skips the wait. The delayed timer is cancelled so we never navigate twice
        // (the old code did, which could crash the app).
        view.setOnClickListener {
            handler.removeCallbacks(goNext)
            next()
        }
    }

    private fun next() {
        if (navigated || !isAdded || view == null) return
        navigated = true

        val remembered = SessionManager.shouldRemember() && SessionManager.isLoggedIn()

        if (remembered) {
            // Skip the login screen for someone who ticked "Remember me" and whose token is still valid.
            findNavController().navigate(
                R.id.dashboardFragment,
                null,
                NavOptions.Builder().setPopUpTo(R.id.splashFragment, true).build()
            )
        } else {
            SessionManager.clearSession()
            findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
        }
    }

    override fun onDestroyView() {
        handler.removeCallbacks(goNext)
        super.onDestroyView()
    }
}
