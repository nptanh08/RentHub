package com.project.homefinder.feature.landlord.appointments;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AuthRepository;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class LandlordAppointmentsViewModel extends ViewModel {

    public static final String FILTER_PENDING = "pending";
    public static final String FILTER_CONFIRMED = "confirmed";
    public static final String FILTER_CANCELLED = "cancelled";

    private final AppointmentRepository appointmentRepository;
    private final AuthRepository authRepository;

    private final List<Appointment> masterList = new ArrayList<>();

    private final MutableLiveData<User> _user = new MutableLiveData<>();
    public final LiveData<User> user = _user;

    private final MutableLiveData<List<Appointment>> _appointments = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<Appointment>> appointments = _appointments;

    private final MutableLiveData<String> _currentFilter = new MutableLiveData<>(FILTER_PENDING);
    public final LiveData<String> currentFilter = _currentFilter;

    private final MutableLiveData<Integer> _pendingCount = new MutableLiveData<>(0);
    public final LiveData<Integer> pendingCount = _pendingCount;

    private final MutableLiveData<Integer> _confirmedCount = new MutableLiveData<>(0);
    public final LiveData<Integer> confirmedCount = _confirmedCount;

    private final MutableLiveData<Integer> _cancelledCount = new MutableLiveData<>(0);
    public final LiveData<Integer> cancelledCount = _cancelledCount;

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public final LiveData<Boolean> isLoading = _isLoading;

    private final MutableLiveData<String> _statusMessage = new MutableLiveData<>();
    public final LiveData<String> statusMessage = _statusMessage;

    private final MutableLiveData<Appointment> _latestConfirmedAppointment = new MutableLiveData<>();
    public final LiveData<Appointment> latestConfirmedAppointment = _latestConfirmedAppointment;

    @Inject
    public LandlordAppointmentsViewModel(AppointmentRepository appointmentRepository,
                                         AuthRepository authRepository) {
        this.appointmentRepository = appointmentRepository;
        this.authRepository = authRepository;
        loadUser();
        loadAppointments();
    }

    public void loadUser() {
        User currentUser = null;
        if (authRepository != null) {
            currentUser = authRepository.getCurrentUserSession();
        }
        _user.setValue(currentUser);
    }

    public void loadAppointments() {
        _isLoading.setValue(true);
        String landlordId = _user.getValue() != null ? _user.getValue().getUserId() : "";

        appointmentRepository.getAppointmentsForLandlord(landlordId, new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                _isLoading.postValue(false);
                masterList.clear();
                if (result != null) {
                    masterList.addAll(result);
                }
                recalculateCountsAndFilter();
            }

            @Override
            public void onError(String errorMessage) {
                _isLoading.postValue(false);
                _statusMessage.postValue(errorMessage);
            }
        });
    }

    public void setFilter(String filter) {
        if (filter == null) filter = FILTER_PENDING;
        _currentFilter.setValue(filter);
        applyFilter(filter);
    }

    private void recalculateCountsAndFilter() {
        int pending = 0;
        int confirmed = 0;
        int cancelled = 0;
        Appointment latestConfirmed = null;

        for (Appointment apt : masterList) {
            if (apt.getStatus() == null) continue;
            switch (apt.getStatus().toLowerCase()) {
                case Appointment.STATUS_CONFIRMED:
                    confirmed++;
                    if (latestConfirmed == null) {
                        latestConfirmed = apt;
                    }
                    break;
                case Appointment.STATUS_CANCELLED:
                    cancelled++;
                    break;
                case Appointment.STATUS_PENDING:
                default:
                    pending++;
                    break;
            }
        }

        _pendingCount.postValue(pending);
        _confirmedCount.postValue(confirmed);
        _cancelledCount.postValue(cancelled);
        _latestConfirmedAppointment.postValue(latestConfirmed);

        String current = _currentFilter.getValue();
        applyFilter(current != null ? current : FILTER_PENDING);
    }

    private void applyFilter(String filter) {
        List<Appointment> filtered = new ArrayList<>();
        for (Appointment apt : masterList) {
            if (apt.getStatus() == null) continue;
            if (filter.equalsIgnoreCase(apt.getStatus())) {
                filtered.add(apt);
            }
        }
        _appointments.postValue(filtered);
    }

    public void confirmAppointment(String appointmentId) {
        if (appointmentId == null || appointmentId.isEmpty()) return;

        appointmentRepository.confirmAppointment(appointmentId, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Cập nhật trạng thái trong masterList
                for (Appointment apt : masterList) {
                    if (appointmentId.equals(apt.getId()) || appointmentId.equals(apt.getBookingCode())) {
                        apt.setStatus(Appointment.STATUS_CONFIRMED);
                        break;
                    }
                }
                recalculateCountsAndFilter();
                _statusMessage.postValue("Đã đồng ý lịch hẹn thành công!");
            }

            @Override
            public void onError(String errorMessage) {
                _statusMessage.postValue("Không thể xác nhận: " + errorMessage);
            }
        });
    }

    public void cancelAppointment(String appointmentId, String reason) {
        if (appointmentId == null || appointmentId.isEmpty()) return;

        appointmentRepository.cancelAppointment(appointmentId, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                for (Appointment apt : masterList) {
                    if (appointmentId.equals(apt.getId()) || appointmentId.equals(apt.getBookingCode())) {
                        apt.setStatus(Appointment.STATUS_CANCELLED);
                        break;
                    }
                }
                recalculateCountsAndFilter();
                _statusMessage.postValue("Đã từ chối lịch hẹn.");
            }

            @Override
            public void onError(String errorMessage) {
                _statusMessage.postValue("Không thể từ chối: " + errorMessage);
            }
        });
    }
}
