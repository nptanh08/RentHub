package com.project.homefinder.core.data.repository;

import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.core.data.model.Appointment;

import java.util.List;

public interface AppointmentRepository {

    interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    void getAppointments(String tenantId, Callback<List<Appointment>> callback);

    ListenerRegistration observeAppointments(String tenantId, Callback<List<Appointment>> callback);

    void getAppointmentsByStatus(String tenantId, String status, Callback<List<Appointment>> callback);

    void createAppointment(Appointment appointment, Callback<String> callback);

    void cancelAppointment(String appointmentId, Callback<Void> callback);

    void cancelAppointment(String appointmentId, String reason, String cancelledBy, Callback<Void> callback);

    void requestCancelAppointment(String appointmentId, String requestedBy, String reason, Callback<Void> callback);

    void respondToCancelRequest(String appointmentId, String actorRole, boolean approve, Callback<Void> callback);

    void cancelRemainingAppointmentsForRoom(String roomId, String rentedTenantPhone, Callback<List<Appointment>> callback);

    void confirmAppointment(String appointmentId, Callback<Void> callback);

    void completeAppointment(String appointmentId, Callback<Void> callback);

    void getAppointmentById(String appointmentId, Callback<Appointment> callback);

    void getAppointmentsForLandlord(String landlordId, Callback<List<Appointment>> callback);

    ListenerRegistration observeAppointmentsForLandlord(String landlordId, Callback<List<Appointment>> callback);

    default void expireOverduePendingAppointments(List<Appointment> appointments) {}

    void clearSessionCache();
}
