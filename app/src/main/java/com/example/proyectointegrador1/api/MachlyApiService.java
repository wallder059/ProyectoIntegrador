package com.example.proyectointegrador1.api;

import com.example.proyectointegrador1.api.models.LoginRequest;
import com.example.proyectointegrador1.api.models.LoginResponse;
import com.example.proyectointegrador1.api.models.RegisterRequest;
import com.example.proyectointegrador1.api.models.dto.AdminStatsDto;
import com.example.proyectointegrador1.api.models.dto.BlockDatesDto;
import com.example.proyectointegrador1.api.models.dto.BookingDetailDto;
import com.example.proyectointegrador1.api.models.dto.CreateBookingDto;
import com.example.proyectointegrador1.api.models.dto.CreateMachineDto;
import com.example.proyectointegrador1.api.models.dto.CreateReviewDto;
import com.example.proyectointegrador1.api.models.dto.MachineDetailDto;
import com.example.proyectointegrador1.api.models.dto.ReviewDto;
import com.example.proyectointegrador1.api.models.dto.UpdateStatusDto;
import com.example.proyectointegrador1.api.models.dto.UpdateRoleDto;
import com.example.proyectointegrador1.api.models.dto.UpdateUserDto;
import com.example.proyectointegrador1.api.models.dto.UserDto;
import com.example.proyectointegrador1.api.models.dto.UserRoleResponseDto;
import com.example.proyectointegrador1.api.models.dto.VerifyProviderDto;
import com.example.proyectointegrador1.models.CalendarEntry;
import com.example.proyectointegrador1.models.Machine;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.models.enums.BookingStatus;
import com.example.proyectointegrador1.models.enums.MachineCategory;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Interfaz que define todos los endpoints de la API Machly
 * Coincide exactamente con los controladores del backend C#
 * 
 * Base URL: https://machlyapi.onrender.com/
 * Todos los endpoints excepto Auth requieren autenticación JWT (manejado por AuthInterceptor)
 */
public interface MachlyApiService {

    // ============ AUTENTICACIÓN ============
    // Endpoints: AuthController
    
    /**
     * Registro de nuevo usuario
     * POST /api/Auth/register
     * Retorna directamente LoginResponseDto (no ApiResponse wrapper)
     */
    @POST("api/Auth/register")
    Call<LoginResponse> register(@Body RegisterRequest request);
    
    /**
     * Iniciar sesión
     * POST /api/Auth/login
     * Retorna directamente LoginResponseDto (no ApiResponse wrapper)
     */
    @POST("api/Auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);
    
    // ============ USUARIOS ============
    // Endpoints: UsersController
    
    /**
     * Obtener usuario por ID
     * GET /api/users/{id}
     * Retorna directamente UserDto (no ApiResponse wrapper)
     */
    @GET("api/users/{id}")
    Call<UserDto> getUsuarioById(@Path("id") String id);
    
    /**
     * Actualizar perfil de usuario
     * PUT /api/users/{id}
     * Retorna directamente UserDto (no ApiResponse wrapper)
     */
    @PUT("api/users/{id}")
    Call<UserDto> updateUsuario(@Path("id") String id, @Body UpdateUserDto dto);
    
    /**
     * Subir foto de perfil de usuario
     * POST /api/users/{id}/photo
     * Retorna directamente { url: string } (no ApiResponse wrapper)
     */
    @Multipart
    @POST("api/users/{id}/photo")
    Call<ResponseBody> uploadUserPhoto(@Path("id") String id, @Part MultipartBody.Part photo);
    
    /**
     * Actualizar rol de usuario
     * PUT /api/users/{id}/role
     * Solo permite cambiar de RENTER (2) a PROVIDER (1)
     * Retorna directamente UserRoleResponseDto (no ApiResponse wrapper)
     */
    @PUT("api/users/{id}/role")
    Call<UserRoleResponseDto> updateUserRole(@Path("id") String id, @Body UpdateRoleDto dto);
    
    // ============ MAQUINARIAS PÚBLICAS ============
    // Endpoints: MachinesController
    
    /**
     * Buscar máquinas
     * GET /api/machines?lat={lat}&lng={lng}&radius={radius}&category={category}
     * Retorna directamente List<MachineDetailDto> (no ApiResponse wrapper)
     */
    @GET("api/machines")
    Call<List<MachineDetailDto>> searchMachines(
            @Query("lat") Double lat,
            @Query("lng") Double lng,
            @Query("radius") Double radius,
            @Query("category") MachineCategory category
    );
    
    /**
     * Obtener máquina por ID
     * GET /api/machines/{id}
     * Retorna directamente MachineDetailDto (no ApiResponse wrapper)
     */
    @GET("api/machines/{id}")
    Call<MachineDetailDto> getMachineById(@Path("id") String id);
    
    /**
     * Obtener calendario de una máquina
     * GET /api/machines/{id}/calendar
     * Retorna directamente List<CalendarEntry> (no ApiResponse wrapper)
     */
    @GET("api/machines/{id}/calendar")
    Call<List<CalendarEntry>> getMachineCalendar(@Path("id") String id);
    
    /**
     * Verificar disponibilidad de una máquina
     * GET /api/machines/disponibilidad?machineId={id}&start={start}&end={end}
     * Retorna directamente boolean (no ApiResponse wrapper)
     * Las fechas deben enviarse como strings en formato ISO 8601 (DateTime)
     */
    @GET("api/machines/disponibilidad")
    Call<Boolean> checkAvailability(
            @Query("machineId") String machineId,
            @Query("start") String start, // DateTime como string ISO 8601
            @Query("end") String end // DateTime como string ISO 8601
    );
    
    // ============ MAQUINARIAS DEL PROVIDER ============
    // Endpoints: ProviderMachinesController
    // Requiere rol PROVIDER
    
    /**
     * Obtener todas las máquinas del provider actual
     * GET /api/provider/machines
     * Retorna directamente List<MachineDetailDto> (no ApiResponse wrapper)
     */
    @GET("api/provider/machines")
    Call<List<MachineDetailDto>> getProviderMachines();
    
    /**
     * Crear nueva máquina (provider)
     * POST /api/provider/machines
     * Retorna directamente MachineDetailDto (no ApiResponse wrapper)
     */
    @POST("api/provider/machines")
    Call<MachineDetailDto> createProviderMachine(@Body CreateMachineDto dto);
    
    /**
     * Actualizar máquina del provider
     * PUT /api/provider/machines/{id}
     * Retorna NoContent (204)
     */
    @PUT("api/provider/machines/{id}")
    Call<ResponseBody> updateProviderMachine(@Path("id") String id, @Body CreateMachineDto dto);
    
    /**
     * Eliminar máquina del provider
     * DELETE /api/provider/machines/{id}
     * Retorna NoContent (204)
     */
    @DELETE("api/provider/machines/{id}")
    Call<ResponseBody> deleteProviderMachine(@Path("id") String id);
    
    /**
     * Subir fotos de una máquina
     * POST /api/provider/machines/{id}/photos
     * Retorna directamente List<String> (URLs de las fotos) (no ApiResponse wrapper)
     */
    @Multipart
    @POST("api/provider/machines/{id}/photos")
    Call<List<String>> uploadMachinePhotos(@Path("id") String id, @Part List<MultipartBody.Part> photos);
    
    /**
     * Bloquear fechas en el calendario de una máquina
     * POST /api/provider/machines/{id}/calendar
     * Retorna directamente CalendarEntry (no ApiResponse wrapper)
     */
    @POST("api/provider/machines/{id}/calendar")
    Call<CalendarEntry> blockDates(@Path("id") String id, @Body BlockDatesDto dto);
    
    /**
     * Desbloquear fechas del calendario de una máquina
     * DELETE /api/provider/machines/{id}/calendar/{entryId}
     * Retorna NoContent (204)
     */
    @DELETE("api/provider/machines/{id}/calendar/{entryId}")
    Call<ResponseBody> unblockDates(@Path("id") String id, @Path("entryId") String entryId);
    
    // ============ BOOKINGS (RESERVAS) ============
    // Endpoints: BookingsController
    
    /**
     * Crear nueva reserva (booking)
     * POST /api/Bookings
     * Requiere rol RENTER
     * Retorna directamente BookingDetailDto (no ApiResponse wrapper)
     */
    @POST("api/Bookings")
    Call<BookingDetailDto> createBooking(@Body CreateBookingDto dto);
    
    /**
     * Obtener reserva por ID
     * GET /api/Bookings/{id}
     * Retorna directamente BookingDetailDto (no ApiResponse wrapper)
     */
    @GET("api/Bookings/{id}")
    Call<BookingDetailDto> getBookingById(@Path("id") String id);
    
    /**
     * Actualizar estado de reserva
     * PUT /api/Bookings/{id}/status
     * Requiere rol PROVIDER
     * Retorna NoContent (204)
     */
    @PUT("api/Bookings/{id}/status")
    Call<ResponseBody> updateBookingStatus(@Path("id") String id, @Body UpdateStatusDto dto);
    
    /**
     * Check-in de reserva
     * POST /api/Bookings/{id}/checkin
     * Retorna directamente { message: string } (no ApiResponse wrapper)
     */
    @Multipart
    @POST("api/Bookings/{id}/checkin")
    Call<ResponseBody> checkinBooking(
            @Path("id") String id,
            @Part List<MultipartBody.Part> photos,
            @Part("notes") okhttp3.RequestBody notes
    );
    
    /**
     * Check-out de reserva
     * POST /api/Bookings/{id}/checkout
     * Retorna directamente { message: string } (no ApiResponse wrapper)
     */
    @Multipart
    @POST("api/Bookings/{id}/checkout")
    Call<ResponseBody> checkoutBooking(
            @Path("id") String id,
            @Part List<MultipartBody.Part> photos,
            @Part("notes") okhttp3.RequestBody notes
    );
    
    // ============ RESERVAS DEL PROVIDER ============
    // Endpoints: ProviderBookingsController
    // Requiere rol PROVIDER
    
    /**
     * Obtener reservas del provider actual
     * GET /api/provider/bookings
     * Retorna directamente List<BookingDetailDto> (no ApiResponse wrapper)
     */
    @GET("api/provider/bookings")
    Call<List<BookingDetailDto>> getProviderBookings();
    
    // ============ RESERVAS DEL RENTER ============
    // Endpoints: RenterBookingsController
    // Requiere rol RENTER
    
    /**
     * Obtener reservas del renter (cliente) actual
     * GET /api/renter/bookings
     * Retorna directamente List<BookingDetailDto> (no ApiResponse wrapper)
     */
    @GET("api/renter/bookings")
    Call<List<BookingDetailDto>> getRenterBookings();
    
    // ============ REVIEWS (RESEÑAS) ============
    // Endpoints: ReviewsController
    
    /**
     * Obtener reseñas de una máquina
     * GET /api/machines/{machineId}/reviews
     * Retorna directamente List<ReviewDto> (no ApiResponse wrapper)
     */
    @GET("api/machines/{machineId}/reviews")
    Call<List<ReviewDto>> getMachineReviews(@Path("machineId") String machineId);
    
    /**
     * Crear reseña para una máquina
     * POST /api/machines/{machineId}/reviews
     * Requiere rol RENTER
     * Retorna directamente ReviewDto (no ApiResponse wrapper)
     */
    @POST("api/machines/{machineId}/reviews")
    Call<ReviewDto> createMachineReview(@Path("machineId") String machineId, @Body CreateReviewDto dto);
    
    // ============ ADMIN ============
    // Endpoints: AdminController
    // Requiere rol ADMIN
    
    /**
     * Obtener estadísticas de admin
     * GET /api/admin/stats
     * Retorna directamente AdminStatsDto (no ApiResponse wrapper)
     */
    @GET("api/admin/stats")
    Call<AdminStatsDto> getAdminStats();
    
    /**
     * Obtener todos los usuarios (admin)
     * GET /api/admin/users?role={role}
     * Retorna directamente List<User> (no ApiResponse wrapper)
     */
    @GET("api/admin/users")
    Call<List<Usuario>> getAdminUsers(@Query("role") String role);
    
    /**
     * Obtener usuario por ID (admin)
     * GET /api/admin/users/{id}
     * Retorna directamente User (no ApiResponse wrapper)
     */
    @GET("api/admin/users/{id}")
    Call<Usuario> getAdminUserById(@Path("id") String id);
    
    /**
     * Verificar usuario (admin)
     * PUT /api/admin/users/{id}/verify
     * Retorna directamente { message: string } (no ApiResponse wrapper)
     */
    @PUT("api/admin/users/{id}/verify")
    Call<ResponseBody> verifyAdminUser(@Path("id") String id, @Body VerifyProviderDto dto);
    
    /**
     * Eliminar usuario (admin)
     * DELETE /api/admin/users/{id}
     * Retorna directamente { message: string } (no ApiResponse wrapper)
     */
    @DELETE("api/admin/users/{id}")
    Call<ResponseBody> deleteAdminUser(@Path("id") String id);
    
    /**
     * Obtener todas las máquinas (admin)
     * GET /api/admin/machines?category={category}
     * Retorna directamente List<MachineDetailDto> (no ApiResponse wrapper)
     */
    @GET("api/admin/machines")
    Call<List<MachineDetailDto>> getAdminMachines(@Query("category") MachineCategory category);
    
    /**
     * Eliminar máquina (admin)
     * DELETE /api/admin/machines/{id}
     * Retorna directamente { message: string } (no ApiResponse wrapper)
     */
    @DELETE("api/admin/machines/{id}")
    Call<ResponseBody> deleteAdminMachine(@Path("id") String id);
    
    /**
     * Toggle estado de máquina (admin)
     * PUT /api/admin/machines/{id}/toggle
     * Retorna directamente { message: string, isActive: boolean } (no ApiResponse wrapper)
     */
    @PUT("api/admin/machines/{id}/toggle")
    Call<ResponseBody> toggleAdminMachine(@Path("id") String id);
    
    /**
     * Obtener todas las reservas (admin)
     * GET /api/admin/bookings?status={status}
     * Retorna directamente List<BookingDetailDto> (no ApiResponse wrapper)
     */
    @GET("api/admin/bookings")
    Call<List<BookingDetailDto>> getAdminBookings(@Query("status") BookingStatus status);
    
    /**
     * Cancelar reserva (admin)
     * PUT /api/admin/bookings/{id}/cancel
     * Retorna directamente { message: string } (no ApiResponse wrapper)
     */
    @PUT("api/admin/bookings/{id}/cancel")
    Call<ResponseBody> cancelAdminBooking(@Path("id") String id);
    
    /**
     * Eliminar reseña (admin)
     * DELETE /api/admin/reviews/{id}
     * Retorna directamente { message: string } (no ApiResponse wrapper)
     */
    @DELETE("api/admin/reviews/{id}")
    Call<ResponseBody> deleteAdminReview(@Path("id") String id);
}