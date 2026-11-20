package com.project.homefinder.feature.tenant.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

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

    public void loadProfile() {
        User currentUser = authRepository.getCurrentUserSession();
        if (currentUser != null) {
            _user.setValue(currentUser);
        }

        // Lấy số phòng đã lưu thực tế
        roomRepository.getFavoriteRooms(new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                if (result != null) {
                    _savedRoomsCount.postValue(result.size());
                }
            }

            @Override
            public void onError(String errorMessage) {}
        });

        // Lấy số lịch xem phòng thực tế của khách thuê
        String tenantId = currentUser != null ? currentUser.getUserId() : "";
        appointmentRepository.getAppointments(tenantId, new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                if (result != null) {
                    _appointmentsCount.postValue(result.size());
                }
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    public void setPushNotification(boolean enabled) {
        _pushNotificationEnabled.setValue(enabled);
    }

    public void logout() {
        authRepository.logout();
    }
}
