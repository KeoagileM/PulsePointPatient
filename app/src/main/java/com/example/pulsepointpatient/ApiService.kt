
package com.example.pulsepointpatient

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

//Register
data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val confirmPassword: String,
    val phoneNumber: String?,
    val dateOfBirth: String,
    val allergies: String?
)

// LOGIN

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val userId: String,
    val fullName: String?,
    val email: String,
    val role: String
)

// PATIENT PROFILE

data class PatientProfileDto(
    val patientId: Int,
    val userId: String,
    val patientNumber: String?,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String?,
    val dateOfBirth: String?,
    val allergies: String?
)

// DOCTORS

data class DoctorDto(
    val doctorId: Int,
    val fullName: String,
    val email: String,
    val specialization: String,
    val isActive: Boolean
)

// APPOINTMENTS

data class AppointmentDto(
    val appointmentId: Int,
    val doctorId: Int?,
    val doctorName: String,
    val startTime: String,
    val endTime: String,
    val status: String,
    val reason: String
)

data class CreateAppointmentRequest(
    val doctorId: Int,
    val startTime: String,
    val reason: String
)

// MEDICAL RECORDS

data class MedicalRecordDto(
    val consultationId: Int,
    val date: String,
    val doctorName: String,
    val diagnosis: String,
    val prescriptions: List<PrescriptionItemDto> = emptyList()
)

data class PrescriptionItemDto(
    val medicationName: String,
    val dosageInstructions: String?,
    val quantity: Int
)

// NOTIFICATIONS

data class NotificationDto(
    val notificationId: Int,
    val title: String,
    val message: String,
    val type: String,
    val createdAt: String,
    val isRead: Boolean,
    val senderName: String
)

// API SERVICE

interface ApiService {

    @POST("api/auth/register")
    fun register(
        @Body request: RegisterRequest
    ): Call<LoginResponse>
    @POST("api/auth/login")
    fun login(
        @Body request: LoginRequest
    ): Call<LoginResponse>

    @GET("api/patients/me")
    fun getMyProfile(): Call<PatientProfileDto>

    @GET("api/doctors")
    fun getDoctors(): Call<List<DoctorDto>>

    @GET("api/appointments")
    fun getAppointments(): Call<List<AppointmentDto>>

    @POST("api/appointments")
    fun bookAppointment(
        @Body request: CreateAppointmentRequest
    ): Call<okhttp3.ResponseBody>

    @GET("api/medicalrecords")
    fun getMedicalRecords(): Call<List<MedicalRecordDto>>

    @GET("api/notifications")
    fun getNotifications(): Call<List<NotificationDto>>

    @PUT("api/notifications/{id}/read")
    fun markNotificationAsRead(
        @Path("id") id: Int
    ): Call<okhttp3.ResponseBody>

    @PUT("api/notifications/read-all")
    fun markAllNotificationsAsRead(): Call<okhttp3.ResponseBody>
}
