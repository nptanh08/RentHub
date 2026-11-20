package com.project.homefinder.core.data.repository;

import com.project.homefinder.core.data.model.Appointment;

import java.util.List;

public interface AppointmentRepository {

    interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    void getAppointments(String tenantId, Callback<List<Appointment>> callback);

    void getAppointmentsByStatus(String tenantId, String status, Callback<List<Appointment>> callback);

    void createAppointment(Appointment appointment, Callback<String> callback);

    void cancelAppointment(String appointmentId, Callback<Void> callback);

    void confirmAppointment(String appointmentId, Callback<Void> callback);

    void getAppointmentById(String appointmentId, Callback<Appointment> callback);

    void getAppointmentsForLandlord(String landlordId, Callback<List<Appointment>> callback);

    void clearSessionCache();
}
