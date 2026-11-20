package com.project.homefinder.feature.tenant.appointments;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.homefinder.core.base.BaseViewModel;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.util.Resource;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AppointmentsViewModel extends BaseViewModel {

    private final AppointmentRepository appointmentRepository;
    private final AuthRepository authRepository;

    private final MutableLiveData<List<Appointment>> _appointments = new MutableLiveData<>();
    public LiveData<List<Appointment>> appointments = _appointments;

    private final MutableLiveData<String> _activeTab = new MutableLiveData<>(Appointment.STATUS_PENDING);
    public LiveData<String> activeTab = _activeTab;

    private final MutableLiveData<Integer> _pendingCount = new MutableLiveData<>(0);
    public LiveData<Integer> pendingCount = _pendingCount;

    private final MutableLiveData<Integer> _confirmedCount = new MutableLiveData<>(0);
    public LiveData<Integer> confirmedCount = _confirmedCount;

    private final MutableLiveData<Integer> _cancelledCount = new MutableLiveData<>(0);
    public LiveData<Integer> cancelledCount = _cancelledCount;

    private final MutableLiveData<Resource<String>> _createAppointmentResult = new MutableLiveData<>();
    public LiveData<Resource<String>> createAppointmentResult = _createAppointmentResult;

    private List<Appointment> allAppointmentsList = new ArrayList<>();

    @Inject
    public AppointmentsViewModel(AppointmentRepository appointmentRepository, AuthRepository authRepository) {
        this.appointmentRepository = appointmentRepository;
        this.authRepository = authRepository;
    }

    public User getCurrentUser() {
        return authRepository.getCurrentUserSession();
    }

    public void loadAppointments() {
        setLoading(true);
        User user = authRepository.getCurrentUserSession();
        String tenantId = (user != null && user.getUserId() != null) ? user.getUserId().trim() : "";

        appointmentRepository.getAppointments(tenantId, new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                setLoading(false);
                allAppointmentsList = (result != null) ? new ArrayList<>(result) : new ArrayList<>();
                updateCounts();
                applyCurrentFilter();
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                setErrorMessage(errorMessage);
            }
        });
    }

    public void setFilterTab(String status) {
        _activeTab.setValue(status);
        applyCurrentFilter();
    }

    private void updateCounts() {
        int pending = 0;
        int confirmed = 0;
        int cancelled = 0;

        for (Appointment apt : allAppointmentsList) {
            if (Appointment.STATUS_PENDING.equalsIgnoreCase(apt.getStatus())) {
                pending++;
            } else if (Appointment.STATUS_CONFIRMED.equalsIgnoreCase(apt.getStatus())) {
                confirmed++;
            } else if (Appointment.STATUS_CANCELLED.equalsIgnoreCase(apt.getStatus())) {
                cancelled++;
            }
        }

        _pendingCount.setValue(pending);
        _confirmedCount.setValue(confirmed);
        _cancelledCount.setValue(cancelled);
    }

    private void applyCurrentFilter() {
        String currentTab = _activeTab.getValue();
        if (currentTab == null) currentTab = Appointment.STATUS_PENDING;

        List<Appointment> filtered = new ArrayList<>();
        for (Appointment apt : allAppointmentsList) {
            if (currentTab.equalsIgnoreCase(apt.getStatus())) {
                filtered.add(apt);
            }
        }
        _appointments.setValue(filtered);
    }

    public void createAppointment(Appointment appointment) {
        _createAppointmentResult.setValue(Resource.loading());
        appointmentRepository.createAppointment(appointment, new AppointmentRepository.Callback<String>() {
            @Override
            public void onSuccess(String bookingCode) {
                _createAppointmentResult.setValue(Resource.success(bookingCode));
                loadAppointments(); // Tải lại danh sách
            }

            @Override
            public void onError(String errorMessage) {
                _createAppointmentResult.setValue(Resource.error(errorMessage));
            }
        });
    }

    public void cancelAppointment(String appointmentId) {
        setLoading(true);
        appointmentRepository.cancelAppointment(appointmentId, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                setLoading(false);
                // Cập nhật trạng thái cục bộ
                for (Appointment apt : allAppointmentsList) {
                    if ((apt.getId() != null && apt.getId().equals(appointmentId)) ||
                            (apt.getBookingCode() != null && apt.getBookingCode().equals(appointmentId))) {
                        apt.setStatus(Appointment.STATUS_CANCELLED);
                        break;
                    }
                }
                updateCounts();
                applyCurrentFilter();
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                setErrorMessage(errorMessage);
            }
        });
    }
}
