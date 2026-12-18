package com.example.pulsepointpatient

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class NotificationsFragment : Fragment() {

    private val combinedNotifications = mutableListOf<NotificationItem>()

    data class NotificationItem(
        val id: Int = 0,
        val title: String,
        val message: String,
        val timeLabel: String,
        val isUnread: Boolean,
        val isMorningAppt: Boolean = false,
        val isBookingReminder: Boolean = false
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_notifications, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            findNavController().navigateUp()
        }

        view.findViewById<View>(R.id.btnMarkAllRead)?.setOnClickListener {
            markAllAsRead(view)
        }

        loadNotifications(view)
        setupBottomNav(view)
    }

    private fun loadNotifications(view: View) {
        combinedNotifications.clear()

        // 1. Check for Morning Appointment Reminder (Today)
        checkTodayAppointmentReminder(view)
    }

    private fun checkTodayAppointmentReminder(view: View) {
        ApiClient.apiService.getNextAppointment().enqueue(object : Callback<AppointmentDto> {
            override fun onResponse(call: Call<AppointmentDto>, response: Response<AppointmentDto>) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    val appt = response.body()!!
                    val todaySdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val todayStr = todaySdf.format(Date())

                    if (appt.startTime.startsWith(todayStr)) {
                        val timeFormatted = formatTimeOnly(appt.startTime)
                        combinedNotifications.add(
                            NotificationItem(
                                id = 9991,
                                title = "📅 Morning Appointment Reminder",
                                message = "Good morning! You have an appointment scheduled for TODAY at $timeFormatted with ${appt.doctorName}. Please arrive 10 minutes early.",
                                timeLabel = "Today · Morning Reminder",
                                isUnread = true,
                                isMorningAppt = true
                            )
                        )
                    } else {
                        // Check if patient needs an inactive booking reminder
                        checkInactiveBookingReminder(appt)
                    }
                } else {
                    checkInactiveBookingReminder(null)
                }
                fetchBackendNotifications(view)
            }

            override fun onFailure(call: Call<AppointmentDto>, t: Throwable) {
                if (!isAdded) return
                checkInactiveBookingReminder(null)
                fetchBackendNotifications(view)
            }
        })
    }

    private fun checkInactiveBookingReminder(nextAppt: AppointmentDto?) {
        // If no upcoming appointment scheduled for today or near future, add a friendly booking reminder
        if (nextAppt == null) {
            combinedNotifications.add(
                NotificationItem(
                    id = 9992,
                    title = "💡 Time for a Health Check-up",
                    message = "It's been a while since your last visit! Stay proactive with your health and book your next consultation today.",
                    timeLabel = "Health Reminder",
                    isUnread = true,
                    isBookingReminder = true
                )
            )
        }
    }

    private fun fetchBackendNotifications(view: View) {
        ApiClient.apiService.getNotifications().enqueue(object : Callback<List<NotificationDto>> {
            override fun onResponse(
                call: Call<List<NotificationDto>>,
                response: Response<List<NotificationDto>>
            ) {
                if (!isAdded) return
                if (response.isSuccessful && response.body() != null) {
                    val backendNotifs = response.body()!!
                    for (n in backendNotifs) {
                        combinedNotifications.add(
                            NotificationItem(
                                id = n.notificationId,
                                title = n.title,
                                message = n.message,
                                timeLabel = formatDateLabel(n.createdAt),
                                isUnread = !n.isRead
                            )
                        )
                    }
                }
                renderNotificationsList(view)
            }

            override fun onFailure(call: Call<List<NotificationDto>>, t: Throwable) {
                if (!isAdded) return
                renderNotificationsList(view)
            }
        })
    }

    private fun renderNotificationsList(view: View) {
        val container = view.findViewById<LinearLayout>(R.id.llNotificationsList) ?: return
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmptyNotifications)

        container.removeAllViews()

        if (combinedNotifications.isEmpty()) {
            tvEmpty?.visibility = View.VISIBLE
        } else {
            tvEmpty?.visibility = View.GONE
            for (item in combinedNotifications) {
                val cardView = layoutInflater.inflate(R.layout.item_notification, container, false)
                bindNotificationCard(cardView, item)
                container.addView(cardView)
            }
        }
    }

    private fun bindNotificationCard(card: View, item: NotificationItem) {
        card.findViewById<TextView>(R.id.tvNotifTitle)?.text = item.title
        card.findViewById<TextView>(R.id.tvNotifMessage)?.text = item.message
        card.findViewById<TextView>(R.id.tvNotifTime)?.text = item.timeLabel

        val unreadDot = card.findViewById<View>(R.id.vUnreadDot)
        unreadDot?.visibility = if (item.isUnread) View.VISIBLE else View.GONE

        val btnAction = card.findViewById<Button>(R.id.btnNotifAction)
        if (item.isBookingReminder) {
            btnAction?.visibility = View.VISIBLE
            btnAction?.text = "Book Appointment Now →"
            btnAction?.setOnClickListener {
                findNavController().navigate(R.id.action_notificationsFragment_to_bookAppointmentFragment)
            }
        } else if (item.isMorningAppt) {
            btnAction?.visibility = View.VISIBLE
            btnAction?.text = "View Appointment →"
            btnAction?.setOnClickListener {
                findNavController().navigate(R.id.action_notificationsFragment_to_appointmentsFragment)
            }
        } else {
            btnAction?.visibility = View.GONE
        }

        val iconView = card.findViewById<ImageView>(R.id.ivNotifIcon)
        if (item.isMorningAppt) {
            iconView?.setImageResource(R.drawable.ic_calendar)
        } else if (item.isBookingReminder) {
            iconView?.setImageResource(R.drawable.ic_heart)
        } else {
            iconView?.setImageResource(R.drawable.ic_bell)
        }
    }

    private fun markAllAsRead(view: View) {
        ApiClient.apiService.markAllNotificationsAsRead().enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (!isAdded) return
                Toast.makeText(requireContext(), "All notifications marked as read", Toast.LENGTH_SHORT).show()
                for (i in combinedNotifications.indices) {
                    combinedNotifications[i] = combinedNotifications[i].copy(isUnread = false)
                }
                renderNotificationsList(view)
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                if (!isAdded) return
                for (i in combinedNotifications.indices) {
                    combinedNotifications[i] = combinedNotifications[i].copy(isUnread = false)
                }
                renderNotificationsList(view)
            }
        })
    }

    private fun formatTimeOnly(startTimeStr: String): String {
        return try {
            val inFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val d = inFormat.parse(startTimeStr)
            if (d != null) SimpleDateFormat("hh:mm a", Locale.US).format(d) else "09:30 AM"
        } catch (e: Exception) {
            "09:30 AM"
        }
    }

    private fun formatDateLabel(createdAtStr: String?): String {
        if (createdAtStr.isNullOrBlank()) return "Recent"
        return try {
            val inFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val d = inFormat.parse(createdAtStr)
            if (d != null) SimpleDateFormat("dd MMM · hh:mm a", Locale.US).format(d) else createdAtStr
        } catch (e: Exception) {
            createdAtStr
        }
    }

    private fun setupBottomNav(view: View) {
        val navHome = view.findViewById<View>(R.id.navHome)
        val navAppointments = view.findViewById<View>(R.id.navAppointments)
        val navRecords = view.findViewById<View>(R.id.navRecords)
        val navProfile = view.findViewById<View>(R.id.navProfile)

        navHome?.setOnClickListener {
            findNavController().navigate(R.id.action_notificationsFragment_to_dashboardFragment)
        }
        navAppointments?.setOnClickListener {
            findNavController().navigate(R.id.action_notificationsFragment_to_appointmentsFragment)
        }
        navRecords?.setOnClickListener {
            findNavController().navigate(R.id.action_notificationsFragment_to_recordsFragment)
        }
        navProfile?.setOnClickListener {
            findNavController().navigate(R.id.action_notificationsFragment_to_profileFragment)
        }
    }
}