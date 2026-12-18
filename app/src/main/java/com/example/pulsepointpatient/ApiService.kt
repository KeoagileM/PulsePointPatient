package com.example.pulsepointpatient

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// REGISTER & LOGIN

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

data class UpdateProfileRequest(
    val firstName: String,
    val lastName: String,
    val phoneNumber: String?,
    val dateOfBirth: String,
    val allergies: String = "None"
)

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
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
    val specialization: String? = null,
    val startTime: String,
    val endTime: String,
    val status: String,
    val reason: String,
    val canCancel: Boolean? = false,
    val canReschedule: Boolean? = false
)

data class CreateAppointmentRequest(
    val doctorId: Int,
    val startTime: String,
    val reason: String
)

data class RescheduleAppointmentRequest(
    val startTime: String
)

data class AppointmentSlotDto(
    val startTime: String,
    val time: String,
    val isAvailable: Boolean
)

// MEDICAL RECORDS

data class MedicalRecordDto(
    val consultationId: Int,
    val appointmentId: Int = 0,
    val date: String,
    val doctorId: Int = 0,
    val doctorName: String = "",
    val specialization: String = "",
    val reason: String = "",
    val diagnosis: String = "",
    val prescriptions: List<PrescriptionItemDto> = emptyList()
)

data class PrescriptionItemDto(
    val medicationName: String = "",
    val dosageInstructions: String? = null,
    val quantity: Int = 0,
    val form: String? = null,
    val nappiCode: String? = null,
    val prescribedAt: String? = null
)

data class MedicalRecordSummaryDto(
    val totalConsultations: Int = 0,
    val totalPrescribedItems: Int = 0,
    val lastVisit: String? = null,
    val lastDoctorName: String? = null,
    val lastDiagnosis: String? = null,
    val allergies: String = "None"
)

data class PrescribedMedicationDto(
    val consultationId: Int,
    val prescribedAt: String,
    val doctorName: String,
    val diagnosis: String,
    val medicationName: String,
    val dosageInstructions: String?,
    val quantity: Int,
    val form: String?
)

// DASHBOARD

data class DashboardDto(
    val patientId: Int,
    val patientNumber: String = "",
    val fullName: String = "",
    val initials: String = "",
    val allergies: String = "None",
    val unreadNotifications: Int = 0,
    val upcomingAppointments: Int = 0,
    val nextAppointment: DashboardAppointmentDto? = null,
    val lastVisit: DashboardLastVisitDto? = null,
    val recentMedications: List<DashboardMedicationDto> = emptyList()
)

data class DashboardAppointmentDto(
    val appointmentId: Int,
    val doctorId: Int,
    val doctorName: String = "",
    val doctorInitials: String = "",
    val specialization: String = "",
    val startTime: String = "",
    val status: String = "",
    val reason: String = "",
    val daysUntil: Int = 0,
    val whenLabel: String = "",
    val canCancel: Boolean = false,
    val canReschedule: Boolean = false
)

data class DashboardLastVisitDto(
    val consultationId: Int,
    val date: String = "",
    val doctorName: String = "",
    val diagnosis: String = ""
)

data class DashboardMedicationDto(
    val medicationName: String = "",
    val dosageInstructions: String? = null,
    val quantity: Int = 0,
    val prescribedAt: String = "",
    val doctorName: String = ""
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

// API SERVICE INTERFACE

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

    @PUT("api/patients/me")
    fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Call<PatientProfileDto>

    @POST("api/auth/change-password")
    fun changePassword(
        @Body request: ChangePasswordRequest
    ): Call<ResponseBody>

    @PUT("api/patients/me/password")
    fun changePatientPassword(
        @Body request: ChangePasswordRequest
    ): Call<ResponseBody>

    @GET("api/doctors")
    fun getDoctors(): Call<List<DoctorDto>>

    @GET("api/appointments")
    fun getAppointments(): Call<List<AppointmentDto>>

    @GET("api/appointments/next")
    fun getNextAppointment(): Call<AppointmentDto>

    @GET("api/appointments/availability")
    fun getAvailability(
        @Query("doctorId") doctorId: Int,
        @Query("date") date: String
    ): Call<List<AppointmentSlotDto>>

    @POST("api/appointments")
    fun bookAppointment(
        @Body request: CreateAppointmentRequest
    ): Call<AppointmentDto>

    @PUT("api/appointments/{id}/reschedule")
    fun rescheduleAppointment(
        @Path("id") id: Int,
        @Body request: RescheduleAppointmentRequest
    ): Call<AppointmentDto>

    @PUT("api/appointments/{id}/cancel")
    fun cancelAppointment(
        @Path("id") id: Int
    ): Call<AppointmentDto>

    @GET("api/dashboard")
    fun getDashboard(): Call<DashboardDto>

    @GET("api/medicalrecords")
    fun getMedicalRecords(
        @Query("search") search: String? = null
    ): Call<List<MedicalRecordDto>>

    @GET("api/medicalrecords/{id}")
    fun getMedicalRecordDetail(
        @Path("id") id: Int
    ): Call<MedicalRecordDto>

    @GET("api/medicalrecords/latest")
    fun getLatestMedicalRecord(): Call<MedicalRecordDto>

    @GET("api/medicalrecords/summary")
    fun getMedicalRecordSummary(): Call<MedicalRecordSummaryDto>

    @GET("api/medicalrecords/prescriptions")
    fun getPrescribedMedications(): Call<List<PrescribedMedicationDto>>

    @GET("api/notifications")
    fun getNotifications(): Call<List<NotificationDto>>

    @PUT("api/notifications/{id}/read")
    fun markNotificationAsRead(
        @Path("id") id: Int
    ): Call<ResponseBody>

    @PUT("api/notifications/read-all")
    fun markAllNotificationsAsRead(): Call<ResponseBody>
}