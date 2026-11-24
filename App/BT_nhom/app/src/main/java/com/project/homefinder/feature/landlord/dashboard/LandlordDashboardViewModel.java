package com.project.homefinder.feature.landlord.dashboard;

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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class LandlordDashboardViewModel extends ViewModel {

    private final RoomRepository roomRepository;
    private final AppointmentRepository appointmentRepository;
    private final AuthRepository authRepository;
    private final Set<String> inFlightConfirmIds = new HashSet<>();

    private ListenerRegistration roomsListener;
    private ListenerRegistration appointmentsListener;
    private String observingLandlordId = "";

    private final MutableLiveData<User> _user = new MutableLiveData<>();
    public final LiveData<User> user = _user;

    private final MutableLiveData<Integer> _totalRooms = new MutableLiveData<>(0);
    public final LiveData<Integer> totalRooms = _totalRooms;

    private final MutableLiveData<Integer> _availableRooms = new MutableLiveData<>(0);
    public final LiveData<Integer> availableRooms = _availableRooms;

    private final MutableLiveData<Integer> _rentedRooms = new MutableLiveData<>(0);
    public final LiveData<Integer> rentedRooms = _rentedRooms;

    private final MutableLiveData<Integer> _occupancyPercent = new MutableLiveData<>(0);
    public final LiveData<Integer> occupancyPercent = _occupancyPercent;

    private final MutableLiveData<Integer> _pendingAppointmentsCount = new MutableLiveData<>(0);
    public final LiveData<Integer> pendingAppointmentsCount = _pendingAppointmentsCount;

    private final MutableLiveData<List<Appointment>> _recentAppointments = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<Appointment>> recentAppointments = _recentAppointments;

    private final MutableLiveData<String> _projectedRevenue = new MutableLiveData<>("0 đ");
    public final LiveData<String> projectedRevenue = _projectedRevenue;

    private final MutableLiveData<String> _collectedRevenue = new MutableLiveData<>("0 đ");
    public final LiveData<String> collectedRevenue = _collectedRevenue;

    private final MutableLiveData<Integer> _collectedPercent = new MutableLiveData<>(0);
    public final LiveData<Integer> collectedPercent = _collectedPercent;

    private final MutableLiveData<String> _collectedRooms = new MutableLiveData<>("0/0 phòng đã có khách");
    public final LiveData<String> collectedRooms = _collectedRooms;

    private final MutableLiveData<String> _unpaidRooms = new MutableLiveData<>("0 phòng trống");
    public final LiveData<String> unpaidRooms = _unpaidRooms;

    private final MutableLiveData<Appointment> _confirmSuccessEvent = new MutableLiveData<>();
    public final LiveData<Appointment> confirmSuccessEvent = _confirmSuccessEvent;

    private final MutableLiveData<String> _errorMessage = new MutableLiveData<>();
    public final LiveData<String> errorMessage = _errorMessage;

    private final MutableLiveData<Boolean> _reminderSentEvent = new MutableLiveData<>();
    public final LiveData<Boolean> reminderSentEvent = _reminderSentEvent;

    @Inject
    public LandlordDashboardViewModel(RoomRepository roomRepository,
                                      AppointmentRepository appointmentRepository,
                                      AuthRepository authRepository) {
        this.roomRepository = roomRepository;
        this.appointmentRepository = appointmentRepository;
        this.authRepository = authRepository;
        loadDashboard();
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

    public void consumeErrorMessage() {
        emit(_errorMessage, null);
    }

    public void consumeConfirmSuccessEvent() {
        emit(_confirmSuccessEvent, null);
    }

    private void resetDashboardState() {
        inFlightConfirmIds.clear();
        emit(_totalRooms, 0);
        emit(_availableRooms, 0);
        emit(_rentedRooms, 0);
        emit(_occupancyPercent, 0);
        emit(_projectedRevenue, "0 đ");
        emit(_collectedRooms, "0/0 phòng đã có khách (0%)");
        emit(_unpaidRooms, "0 phòng đang trống");
        emit(_pendingAppointmentsCount, 0);
        emit(_recentAppointments, new ArrayList<>());
    }

    /**
     * Lắng nghe Realtime cả danh sách phòng lẫn lịch hẹn của Chủ trọ từ Cloud Firestore.
     * Tự động cập nhật ngay khi khách đặt lịch mới hoặc trạng thái lịch hẹn/phòng thay đổi
     * mà không cần chuyển tab quay lại.
     */
    public void loadDashboard() {
        User currentUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        if (currentUser == null || currentUser.getUserId() == null || currentUser.getUserId().trim().isEmpty()) {
            removeListeners();
            resetDashboardState();
            return;
        }
        emit(_user, currentUser);

        final String landlordId = currentUser.getUserId().trim();

        // Đồng bộ danh sách hợp đồng thuê thực tế của chủ trọ từ Firestore
        com.project.homefinder.core.data.repository.RentalRecordRepository.getInstance()
                .fetchRecordsForLandlordFromFirestore(landlordId, null);

        if (!landlordId.equals(observingLandlordId)) {
            removeListeners();
            resetDashboardState();
            observingLandlordId = landlordId;
        }

        // 1. Lắng nghe Realtime danh sách phòng của chủ nhà
        if (roomsListener == null && roomRepository != null) {
            roomsListener = roomRepository.observeRoomsByLandlord(landlordId, new RoomRepository.Callback<List<Room>>() {
                @Override
                public void onSuccess(List<Room> rooms) {
                    if (rooms == null) rooms = new ArrayList<>();
                    int total = rooms.size();
                    int available = 0;
                    int rented = 0;
                    double totalValue = 0;

                    for (Room r : rooms) {
                        if ("RENTED".equalsIgnoreCase(r.getStatus())) {
                            rented++;
                            totalValue += r.getPrice();
                        } else if ("APPROVED".equalsIgnoreCase(r.getModerationStatus())
                                && !"REJECTED".equalsIgnoreCase(r.getStatus())
                                && !"HIDDEN".equalsIgnoreCase(r.getStatus())
                                && !"PENDING_REVIEW".equalsIgnoreCase(r.getStatus())) {
                            available++;
                        }
                    }

                    // Emit rentedRooms & availableRooms trước totalRooms để observer totalRooms đọc đúng số rented mới nhất
                    emit(_availableRooms, available);
                    emit(_rentedRooms, rented);
                    emit(_totalRooms, total);
                    int occupancy = total > 0 ? (int) Math.round(((double) rented / total) * 100) : 0;
                    emit(_occupancyPercent, occupancy);

                    java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
                    emit(_projectedRevenue, df.format(totalValue).replace(',', '.') + " đ");
                    emit(_collectedRooms, rented + "/" + total + " phòng đã có khách (" + occupancy + "%)");
                    emit(_unpaidRooms, available + " phòng đang trống");
                }

                @Override
                public void onError(String errorMessage) {
                    if (roomsListener != null) {
                        roomsListener.remove();
                        roomsListener = null;
                    }
                }
            });
        }

        // 2. Lắng nghe Realtime danh sách lịch hẹn chờ duyệt của chủ nhà
        if (appointmentsListener == null && appointmentRepository != null) {
            appointmentsListener = appointmentRepository.observeAppointmentsForLandlord(landlordId, new AppointmentRepository.Callback<List<Appointment>>() {
                @Override
                public void onSuccess(List<Appointment> result) {
                    List<Appointment> pending = new ArrayList<>();
                    if (result != null) {
                        for (Appointment apt : result) {
                            if (apt != null && Appointment.STATUS_PENDING.equalsIgnoreCase(apt.getStatus())) {
                                pending.add(apt);
                            }
                        }
                    }
                    emit(_pendingAppointmentsCount, pending.size());
                    emit(_recentAppointments, pending);
                }

                @Override
                public void onError(String errorMessage) {
                    if (appointmentsListener != null) {
                        appointmentsListener.remove();
                        appointmentsListener = null;
                    }
                }
            });
        }
    }

    private void removeListeners() {
        if (roomsListener != null) {
            roomsListener.remove();
            roomsListener = null;
        }
        if (appointmentsListener != null) {
            appointmentsListener.remove();
            appointmentsListener = null;
        }
        observingLandlordId = "";
    }

    @Override
    protected void onCleared() {
        removeListeners();
        super.onCleared();
    }

    public void confirmAppointment(String appointmentId) {
        Appointment stub = new Appointment();
        stub.setId(appointmentId);
        confirmAppointment(stub);
    }

    public void confirmAppointment(Appointment appointment) {
        if (appointment == null || appointment.getId() == null || appointment.getId().trim().isEmpty()) return;
        final String cleanId = appointment.getId().trim();
        if (!inFlightConfirmIds.add(cleanId)) return;

        appointmentRepository.confirmAppointment(cleanId, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                inFlightConfirmIds.remove(cleanId);
                List<Appointment> currentList = _recentAppointments.getValue();
                if (currentList != null) {
                    List<Appointment> updated = new ArrayList<>();
                    for (Appointment apt : currentList) {
                        if (!cleanId.equals(apt.getId()) && !cleanId.equals(apt.getBookingCode())) {
                            updated.add(apt);
                        }
                    }
                    emit(_recentAppointments, updated);
                    emit(_pendingAppointmentsCount, updated.size());
                } else {
                    Integer current = _pendingAppointmentsCount.getValue();
                    if (current != null && current > 0) {
                        emit(_pendingAppointmentsCount, current - 1);
                    }
                }
                emit(_confirmSuccessEvent, appointment);
            }

            @Override
            public void onError(String errorMessage) {
                inFlightConfirmIds.remove(cleanId);
                // Re-emit danh sách hiện tại để giao diện khôi phục lại trạng thái nút Duyệt thay vì bị khóa vĩnh viễn
                List<Appointment> currentList = _recentAppointments.getValue();
                if (currentList != null) {
                    emit(_recentAppointments, new ArrayList<>(currentList));
                }
                emit(_errorMessage, "Không thể duyệt lịch hẹn: " + errorMessage);
            }
        });
    }

    public void sendPaymentReminder() {
        emit(_reminderSentEvent, true);
    }
}