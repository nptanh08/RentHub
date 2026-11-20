package com.project.homefinder.feature.landlord.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.RoomRepository;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class LandlordDashboardViewModel extends ViewModel {

    private final RoomRepository roomRepository;
    private final AppointmentRepository appointmentRepository;
    private final AuthRepository authRepository;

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

    private final MutableLiveData<String> _confirmSuccessEvent = new MutableLiveData<>();
    public final LiveData<String> confirmSuccessEvent = _confirmSuccessEvent;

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

    public void loadDashboard() {
        User currentUser = authRepository.getCurrentUserSession();
        if (currentUser == null || currentUser.getUserId() == null || currentUser.getUserId().trim().isEmpty()) {
            _totalRooms.postValue(0);
            _availableRooms.postValue(0);
            _rentedRooms.postValue(0);
            _occupancyPercent.postValue(0);
            _projectedRevenue.postValue("0 đ");
            _collectedRooms.postValue("0/0 phòng đã có khách (0%)");
            _unpaidRooms.postValue("0 phòng đang trống");
            _pendingAppointmentsCount.postValue(0);
            _recentAppointments.postValue(new ArrayList<>());
            return;
        }
        _user.setValue(currentUser);

        final String landlordId = currentUser.getUserId().trim();

        // Đồng bộ danh sách hợp đồng thuê thực tế của chủ trọ từ Firestore
        com.project.homefinder.core.data.repository.RentalRecordRepository.getInstance()
                .fetchRecordsForLandlordFromFirestore(landlordId, null);

        // 1. Tải danh sách phòng thực tế của chủ nhà từ Firestore để tính toán chỉ số
        roomRepository.getRoomsByLandlord(landlordId, new RoomRepository.Callback<List<Room>>() {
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
                            && !"PENDING_REVIEW".equalsIgnoreCase(r.getStatus())) {
                        available++;
                    }
                }

                _totalRooms.postValue(total);
                _availableRooms.postValue(available);
                _rentedRooms.postValue(rented);
                int occupancy = total > 0 ? (int) Math.round(((double) rented / total) * 100) : 0;
                _occupancyPercent.postValue(occupancy);

                java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
                _projectedRevenue.postValue(df.format(totalValue).replace(',', '.') + " đ");
                _collectedRooms.postValue(rented + "/" + total + " phòng đã có khách (" + occupancy + "%)");
                _unpaidRooms.postValue(available + " phòng đang trống");
            }

            @Override
            public void onError(String errorMessage) {}
        });

        // 2. Nạp danh sách lịch hẹn chờ duyệt thực tế của chủ nhà từ Firestore
        appointmentRepository.getAppointmentsForLandlord(landlordId, new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                List<Appointment> pending = new ArrayList<>();
                if (result != null) {
                    for (Appointment apt : result) {
                        if (Appointment.STATUS_PENDING.equalsIgnoreCase(apt.getStatus())) {
                            pending.add(apt);
                        }
                    }
                }
                _pendingAppointmentsCount.postValue(pending.size());
                _recentAppointments.postValue(pending);
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    public void confirmAppointment(String appointmentId) {
        appointmentRepository.confirmAppointment(appointmentId, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                _confirmSuccessEvent.postValue(appointmentId);
                List<Appointment> currentList = _recentAppointments.getValue();
                if (currentList != null) {
                    List<Appointment> updated = new ArrayList<>();
                    for (Appointment apt : currentList) {
                        if (!appointmentId.equals(apt.getId()) && !appointmentId.equals(apt.getBookingCode())) {
                            updated.add(apt);
                        }
                    }
                    _recentAppointments.postValue(updated);
                    _pendingAppointmentsCount.postValue(updated.size());
                } else {
                    Integer current = _pendingAppointmentsCount.getValue();
                    if (current != null && current > 0) {
                        _pendingAppointmentsCount.postValue(current - 1);
                    }
                }
            }

            @Override
            public void onError(String errorMessage) {
                // Xử lý lỗi nếu có
            }
        });
    }

    public void sendPaymentReminder() {
        _reminderSentEvent.setValue(true);
    }
}