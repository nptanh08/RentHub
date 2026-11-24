package com.project.homefinder.feature.tenant.profile;

import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.RoomRepository;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * ViewModel quản lý dữ liệu và logic nghiệp vụ cho màn hình Hồ sơ cá nhân (SCR_15).
 */
@HiltViewModel
public class TenantProfileViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final RoomRepository roomRepository;
    private final AppointmentRepository appointmentRepository;

    private ListenerRegistration appointmentsListener;
    private String observingTenantId = "";

    private final MutableLiveData<User> _user = new MutableLiveData<>();
    public final LiveData<User> user = _user;

    private final MutableLiveData<Integer> _savedRoomsCount = new MutableLiveData<>(0);
    public final LiveData<Integer> savedRoomsCount = _savedRoomsCount;

    private final MutableLiveData<Integer> _appointmentsCount = new MutableLiveData<>(0);
    public final LiveData<Integer> appointmentsCount = _appointmentsCount;

    private final MutableLiveData<Integer> _contractsCount = new MutableLiveData<>(0);
    public final LiveData<Integer> contractsCount = _contractsCount;

    private final MutableLiveData<Boolean> _pushNotificationEnabled = new MutableLiveData<>(true);
    public final LiveData<Boolean> pushNotificationEnabled = _pushNotificationEnabled;

    @Inject
    public TenantProfileViewModel(
            AuthRepository authRepository,
            RoomRepository roomRepository,
            AppointmentRepository appointmentRepository
    ) {
        this.authRepository = authRepository;
        this.roomRepository = roomRepository;
        this.appointmentRepository = appointmentRepository;
        loadProfile();
    }

    private <T> void emit(MutableLiveData<T> liveData, T value) {
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                liveData.setValue(value);
                return;
            }
        } catch (Throwable ignored) {}
        liveData.postValue(value);
    }

    public void loadProfile() {
        User currentUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        if (currentUser != null) {
            emit(_user, currentUser);
        }

        // Lấy số phòng đã lưu thực tế
        if (roomRepository != null) {
            roomRepository.getFavoriteRooms(new RoomRepository.Callback<List<Room>>() {
                @Override
                public void onSuccess(List<Room> result) {
                    if (result != null) {
                        emit(_savedRoomsCount, result.size());
                    }
                }

                @Override
                public void onError(String errorMessage) {}
            });
        }

        // Lắng nghe Realtime số lịch xem phòng thực tế của khách thuê
        String tenantId = (currentUser != null && currentUser.getUserId() != null) ? currentUser.getUserId().trim() : "";
        if (!tenantId.equals(observingTenantId)) {
            removeAppointmentsListener();
            emit(_appointmentsCount, 0);
            observingTenantId = tenantId;
        }
        if (appointmentsListener == null && !tenantId.isEmpty() && appointmentRepository != null) {
            appointmentsListener = appointmentRepository.observeAppointments(tenantId, new AppointmentRepository.Callback<List<Appointment>>() {
                @Override
                public void onSuccess(List<Appointment> result) {
                    emit(_appointmentsCount, result != null ? result.size() : 0);
                }

                @Override
                public void onError(String errorMessage) {
                    removeAppointmentsListener();
                }
            });
        }
    }

    private void removeAppointmentsListener() {
        if (appointmentsListener != null) {
            appointmentsListener.remove();
            appointmentsListener = null;
        }
        observingTenantId = "";
    }

    @Override
    protected void onCleared() {
        removeAppointmentsListener();
        super.onCleared();
    }

    public void setPushNotification(boolean enabled) {
        emit(_pushNotificationEnabled, enabled);
    }

    public void logout() {
        removeAppointmentsListener();
        if (authRepository != null) {
            authRepository.logout();
        }
    }
}
