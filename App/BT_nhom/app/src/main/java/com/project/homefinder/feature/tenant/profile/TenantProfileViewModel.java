package com.project.homefinder.feature.tenant.profile;

import android.content.Context;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.MonthlyBill;
import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.MonthlyBillRepository;
import com.project.homefinder.core.data.repository.RentalRecordRepository;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.util.NotificationHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * ViewModel quản lý dữ liệu và logic nghiệp vụ cho màn hình Hồ sơ cá nhân (SCR_15),
 * bao gồm lắng nghe Realtime lịch hẹn & hợp đồng thuê phòng 2 chiều của Khách thuê
 * (mọi thao tác chuyển trạng thái đều dùng Firestore Transaction nguyên tử, không đột biến model trước khi commit).
 */
@HiltViewModel
public class TenantProfileViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final RoomRepository roomRepository;
    private final AppointmentRepository appointmentRepository;
    private final RentalRecordRepository rentalRecordRepository;
    private final MonthlyBillRepository monthlyBillRepository;
    private final Context appContext;

    private ListenerRegistration appointmentsListener;
    private String observingTenantId = "";

    private ListenerRegistration contractsListener;
    private String observingContractsTenantId = "";
    private final Set<String> inFlightContractIds = new HashSet<>();

    private ListenerRegistration billsListener;
    private String observingBillsTenantId = "";
    private final Set<String> inFlightBillIds = new HashSet<>();

    private final MutableLiveData<User> _user = new MutableLiveData<>();
    public final LiveData<User> user = _user;

    private final MutableLiveData<Integer> _savedRoomsCount = new MutableLiveData<>(0);
    public final LiveData<Integer> savedRoomsCount = _savedRoomsCount;

    private final MutableLiveData<Integer> _appointmentsCount = new MutableLiveData<>(0);
    public final LiveData<Integer> appointmentsCount = _appointmentsCount;

    private final MutableLiveData<Integer> _contractsCount = new MutableLiveData<>(0);
    public final LiveData<Integer> contractsCount = _contractsCount;

    private final MutableLiveData<Integer> _pendingContractsCount = new MutableLiveData<>(0);
    public final LiveData<Integer> pendingContractsCount = _pendingContractsCount;

    private final MutableLiveData<List<RentalRecord>> _tenantContracts = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<RentalRecord>> tenantContracts = _tenantContracts;

    private final MutableLiveData<List<MonthlyBill>> _tenantBills = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<MonthlyBill>> tenantBills = _tenantBills;

    private final MutableLiveData<Integer> _unpaidBillsCount = new MutableLiveData<>(0);
    public final LiveData<Integer> unpaidBillsCount = _unpaidBillsCount;

    private final MutableLiveData<String> _contractActionToast = new MutableLiveData<>();
    public final LiveData<String> contractActionToast = _contractActionToast;

    private final MutableLiveData<Boolean> _pushNotificationEnabled = new MutableLiveData<>(true);
    public final LiveData<Boolean> pushNotificationEnabled = _pushNotificationEnabled;

    @Inject
    public TenantProfileViewModel(
            AuthRepository authRepository,
            RoomRepository roomRepository,
            AppointmentRepository appointmentRepository,
            RentalRecordRepository rentalRecordRepository,
            MonthlyBillRepository monthlyBillRepository,
            @ApplicationContext Context appContext
    ) {
        this.authRepository = authRepository;
        this.roomRepository = roomRepository;
        this.appointmentRepository = appointmentRepository;
        this.rentalRecordRepository = rentalRecordRepository;
        this.monthlyBillRepository = monthlyBillRepository;
        this.appContext = appContext;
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

    public void consumeContractActionToast() {
        emit(_contractActionToast, null);
    }

    public void loadProfile() {
        User currentUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        if (currentUser != null) {
            emit(_user, currentUser);
        }

        // 1. Lấy số phòng đã lưu thực tế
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

        String tenantId = (currentUser != null && currentUser.getUserId() != null) ? currentUser.getUserId().trim() : "";

        // 2. Lắng nghe Realtime số lịch xem phòng thực tế của khách thuê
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

        // 3. Lắng nghe Realtime hợp đồng thuê phòng cô lập chặt theo tenantId
        if (!tenantId.equals(observingContractsTenantId)) {
            removeContractsListener();
            emit(_tenantContracts, new ArrayList<>());
            emit(_contractsCount, 0);
            emit(_pendingContractsCount, 0);
            observingContractsTenantId = tenantId;
        }
        if (contractsListener == null && !tenantId.isEmpty() && rentalRecordRepository != null) {
            contractsListener = rentalRecordRepository.observeRecordsForTenant(tenantId,
                    new RentalRecordRepository.Callback<List<RentalRecord>>() {
                        @Override
                        public void onSuccess(List<RentalRecord> result) {
                            List<RentalRecord> list = result != null ? result : new ArrayList<>();
                            int pending = 0;
                            for (RentalRecord r : list) {
                                if (r != null && r.isPendingConfirm()) {
                                    pending++;
                                }
                            }
                            emit(_tenantContracts, list);
                            emit(_contractsCount, list.size());
                            emit(_pendingContractsCount, pending);
                        }

                        @Override
                        public void onError(String errorMessage) {
                            removeContractsListener();
                        }
                    });
        }

        // 4. Lắng nghe Realtime hóa đơn tiền phòng hàng tháng & tự động nhắc khi đến hạn
        if (!tenantId.equals(observingBillsTenantId)) {
            removeBillsListener();
            emit(_tenantBills, new ArrayList<>());
            emit(_unpaidBillsCount, 0);
            observingBillsTenantId = tenantId;
        }
        if (billsListener == null && !tenantId.isEmpty() && monthlyBillRepository != null) {
            billsListener = monthlyBillRepository.observeBillsForTenant(tenantId,
                    new MonthlyBillRepository.Callback<List<MonthlyBill>>() {
                        @Override
                        public void onSuccess(List<MonthlyBill> result) {
                            List<MonthlyBill> list = result != null ? result : new ArrayList<>();
                            int unpaid = 0;
                            for (MonthlyBill b : list) {
                                if (b != null && b.isUnpaid()) {
                                    unpaid++;
                                }
                            }
                            emit(_tenantBills, list);
                            emit(_unpaidBillsCount, unpaid);
                        }

                        @Override
                        public void onError(String errorMessage) {
                            removeBillsListener();
                        }
                    });
        }
    }

    /**
     * Khách thuê báo đã thanh toán hóa đơn tháng -> chuyển PAID_PENDING_CONFIRM qua Transaction nguyên tử.
     */
    public void reportBillPaid(MonthlyBill bill, String paymentNote) {
        if (bill == null || bill.getId() == null || bill.getId().trim().isEmpty() || monthlyBillRepository == null) return;
        String billId = bill.getId().trim();
        String tenantId = resolveCurrentTenantId();
        if (tenantId.isEmpty()) {
            emit(_contractActionToast, "Vui lòng đăng nhập lại để xác nhận thanh toán.");
            return;
        }
        if (!inFlightBillIds.add(billId)) return;

        monthlyBillRepository.reportTenantPaidAtomically(billId, tenantId, paymentNote,
                new MonthlyBillRepository.Callback<MonthlyBill>() {
                    @Override
                    public void onSuccess(MonthlyBill updated) {
                        inFlightBillIds.remove(billId);
                        emit(_contractActionToast, "Đã gửi xác nhận thanh toán tháng "
                                + updated.getBillingMonth() + " — chờ chủ trọ xác nhận đã nhận tiền!");
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightBillIds.remove(billId);
                        emit(_contractActionToast, errorMessage != null && !errorMessage.isEmpty()
                                ? errorMessage
                                : "Không thể gửi xác nhận thanh toán.");
                    }
                });
    }

    private String resolveCurrentTenantId() {
        User u = _user.getValue();
        if (u == null && authRepository != null) {
            u = authRepository.getCurrentUserSession();
        }
        return (u != null && u.getUserId() != null) ? u.getUserId().trim() : "";
    }

    /**
     * Khách thuê đồng ý & ký xác nhận hợp đồng NGUYÊN TỬ qua Firestore Transaction.
     */
    public void acceptRentalContract(RentalRecord record) {
        if (record == null || record.getId() == null || record.getId().trim().isEmpty()) return;
        String contractId = record.getId().trim();
        String tenantId = resolveCurrentTenantId();
        if (tenantId.isEmpty()) {
            emit(_contractActionToast, "Vui lòng đăng nhập lại để ký xác nhận hợp đồng.");
            return;
        }
        if (!inFlightContractIds.add(contractId)) return;

        rentalRecordRepository.acceptContractAtomically(contractId, tenantId,
                new RentalRecordRepository.Callback<RentalRecord>() {
                    @Override
                    public void onSuccess(RentalRecord updated) {
                        inFlightContractIds.remove(contractId);
                        String safeRoomId = updated.getRoomId() != null ? updated.getRoomId().trim() : "";
                        String safeRoomCode = updated.getRoomCode() != null && !updated.getRoomCode().trim().isEmpty()
                                ? updated.getRoomCode().trim() : "phòng trọ";

                        // Tự động hủy các lịch hẹn xem phòng khác đang chờ cho phòng này sau khi transaction commit
                        if (!safeRoomId.isEmpty() && appointmentRepository != null) {
                            appointmentRepository.cancelRemainingAppointmentsForRoom(
                                    safeRoomId,
                                    updated.getTenantPhone(),
                                    new AppointmentRepository.Callback<List<Appointment>>() {
                                        @Override
                                        public void onSuccess(List<Appointment> affected) {
                                            if (affected == null || appContext == null) return;
                                            for (Appointment apt : affected) {
                                                if (apt == null || apt.getTenantId() == null || apt.getTenantId().trim().isEmpty()) continue;
                                                NotificationHelper.sendRealtimeNotification(
                                                        appContext,
                                                        "TENANT",
                                                        apt.getTenantId().trim(),
                                                        "🏠 Phòng đã có người thuê",
                                                        "Lịch hẹn xem " + safeRoomCode + " đã tự động hủy vì phòng vừa được ký hợp đồng thuê.",
                                                        "appointment"
                                                );
                                            }
                                        }

                                        @Override
                                        public void onError(String errorMessage) {}
                                    });
                        }

                        if (appContext != null && updated.getLandlordId() != null && !updated.getLandlordId().trim().isEmpty()) {
                            NotificationHelper.sendRealtimeNotification(
                                    appContext,
                                    "LANDLORD",
                                    updated.getLandlordId().trim(),
                                    "🎉 Khách đã ký xác nhận hợp đồng thuê!",
                                    "Khách " + (updated.getTenantName() != null ? updated.getTenantName() : "")
                                            + " đã xác nhận ký hợp đồng thuê " + safeRoomCode
                                            + ". Phòng đã tự động chuyển sang trạng thái Đã thuê.",
                                    "contract"
                            );
                        }
                        emit(_contractActionToast, "Đã ký xác nhận hợp đồng thuê " + safeRoomCode + " thành công!");
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightContractIds.remove(contractId);
                        emit(_contractActionToast, errorMessage != null && !errorMessage.isEmpty()
                                ? errorMessage
                                : "Không thể xác nhận ký hợp đồng.");
                    }
                });
    }

    /**
     * Khách thuê từ chối đề nghị hợp đồng (Transaction kiểm tra trạng thái PENDING_CONFIRM).
     */
    public void rejectRentalContract(RentalRecord record, String reason) {
        if (record == null || record.getId() == null || record.getId().trim().isEmpty()) return;
        String contractId = record.getId().trim();
        if (!inFlightContractIds.add(contractId)) return;

        String cleanReason = reason != null ? reason.trim() : "";
        String note = cleanReason.isEmpty() ? "Khách thuê đã từ chối hợp đồng" : ("Khách từ chối: " + cleanReason);

        rentalRecordRepository.rejectPendingContractAtomically(contractId, note,
                new RentalRecordRepository.Callback<RentalRecord>() {
                    @Override
                    public void onSuccess(RentalRecord updated) {
                        inFlightContractIds.remove(contractId);
                        String safeRoomCode = updated.getRoomCode() != null && !updated.getRoomCode().trim().isEmpty()
                                ? updated.getRoomCode().trim() : "phòng trọ";
                        if (appContext != null && updated.getLandlordId() != null && !updated.getLandlordId().trim().isEmpty()) {
                            NotificationHelper.sendRealtimeNotification(
                                    appContext,
                                    "LANDLORD",
                                    updated.getLandlordId().trim(),
                                    "❌ Khách từ chối đề nghị hợp đồng",
                                    "Khách " + (updated.getTenantName() != null ? updated.getTenantName() : "")
                                            + " đã từ chối hợp đồng thuê " + safeRoomCode
                                            + (cleanReason.isEmpty() ? "." : (" — Lý do: " + cleanReason)),
                                    "contract"
                            );
                        }
                        emit(_contractActionToast, "Đã từ chối đề nghị hợp đồng thuê " + safeRoomCode + ".");
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightContractIds.remove(contractId);
                        emit(_contractActionToast, errorMessage != null && !errorMessage.isEmpty()
                                ? errorMessage
                                : "Không thể từ chối hợp đồng.");
                    }
                });
    }

    /**
     * Khách thuê gửi yêu cầu gia hạn hợp đồng (+6 / +12 tháng) qua Transaction (chỉ hợp lệ khi ACTIVE).
     */
    public void requestRenewal(RentalRecord record, int extendMonths, String note) {
        if (record == null || record.getId() == null || record.getId().trim().isEmpty()) return;
        String contractId = record.getId().trim();
        if (!inFlightContractIds.add(contractId)) return;

        int safeMonths = Math.max(1, extendMonths);
        String cleanNote = note != null ? note.trim() : "";
        String reqNote = cleanNote.isEmpty()
                ? ("Xin gia hạn thêm " + safeMonths + " tháng")
                : ("Xin gia hạn +" + safeMonths + " tháng: " + cleanNote);

        rentalRecordRepository.submitTenantLeaseRequestAtomically(
                contractId,
                resolveCurrentTenantId(),
                RentalRecord.STATUS_RENEWAL_REQUESTED,
                safeMonths,
                reqNote,
                new RentalRecordRepository.Callback<RentalRecord>() {
                    @Override
                    public void onSuccess(RentalRecord updated) {
                        inFlightContractIds.remove(contractId);
                        String safeRoomCode = updated.getRoomCode() != null && !updated.getRoomCode().trim().isEmpty()
                                ? updated.getRoomCode().trim() : "phòng trọ";
                        if (appContext != null && updated.getLandlordId() != null && !updated.getLandlordId().trim().isEmpty()) {
                            NotificationHelper.sendRealtimeNotification(
                                    appContext,
                                    "LANDLORD",
                                    updated.getLandlordId().trim(),
                                    "🔄 Khách xin gia hạn hợp đồng " + safeRoomCode,
                                    "Khách " + (updated.getTenantName() != null ? updated.getTenantName() : "")
                                            + " muốn gia hạn thêm " + safeMonths + " tháng cho " + safeRoomCode
                                            + ". Mở Dashboard → Hợp đồng để duyệt.",
                                    "contract"
                            );
                        }
                        emit(_contractActionToast, "Đã gửi yêu cầu gia hạn +" + safeMonths + " tháng tới chủ trọ!");
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightContractIds.remove(contractId);
                        emit(_contractActionToast, errorMessage != null && !errorMessage.isEmpty()
                                ? errorMessage
                                : "Không thể gửi yêu cầu gia hạn.");
                    }
                });
    }

    /**
     * Khách thuê gửi yêu cầu trả phòng / thanh lý hợp đồng qua Transaction (chỉ hợp lệ khi ACTIVE).
     */
    public void requestCheckout(RentalRecord record, String reason) {
        if (record == null || record.getId() == null || record.getId().trim().isEmpty()) return;
        String contractId = record.getId().trim();
        if (!inFlightContractIds.add(contractId)) return;

        String cleanReason = reason != null ? reason.trim() : "";
        String reqNote = cleanReason.isEmpty() ? "Khách đề nghị trả phòng & thanh lý hợp đồng" : cleanReason;

        rentalRecordRepository.submitTenantLeaseRequestAtomically(
                contractId,
                resolveCurrentTenantId(),
                RentalRecord.STATUS_CHECKOUT_REQUESTED,
                0,
                reqNote,
                new RentalRecordRepository.Callback<RentalRecord>() {
                    @Override
                    public void onSuccess(RentalRecord updated) {
                        inFlightContractIds.remove(contractId);
                        String safeRoomCode = updated.getRoomCode() != null && !updated.getRoomCode().trim().isEmpty()
                                ? updated.getRoomCode().trim() : "phòng trọ";
                        if (appContext != null && updated.getLandlordId() != null && !updated.getLandlordId().trim().isEmpty()) {
                            NotificationHelper.sendRealtimeNotification(
                                    appContext,
                                    "LANDLORD",
                                    updated.getLandlordId().trim(),
                                    "🚪 Khách báo trả phòng " + safeRoomCode,
                                    "Khách " + (updated.getTenantName() != null ? updated.getTenantName() : "")
                                            + " vừa gửi yêu cầu trả phòng " + safeRoomCode
                                            + (cleanReason.isEmpty() ? "" : (" (" + cleanReason + ")"))
                                            + ". Mở Dashboard → Hợp đồng để xác nhận thanh lý.",
                                    "contract"
                            );
                        }
                        emit(_contractActionToast, "Đã gửi yêu cầu trả phòng tới chủ trọ — chờ xác nhận thanh lý!");
                    }

                    @Override
                    public void onError(String errorMessage) {
                        inFlightContractIds.remove(contractId);
                        emit(_contractActionToast, errorMessage != null && !errorMessage.isEmpty()
                                ? errorMessage
                                : "Không thể gửi yêu cầu trả phòng.");
                    }
                });
    }

    private void removeAppointmentsListener() {
        if (appointmentsListener != null) {
            appointmentsListener.remove();
            appointmentsListener = null;
        }
        observingTenantId = "";
    }

    private void removeContractsListener() {
        if (contractsListener != null) {
            contractsListener.remove();
            contractsListener = null;
        }
        observingContractsTenantId = "";
    }

    private void removeBillsListener() {
        if (billsListener != null) {
            billsListener.remove();
            billsListener = null;
        }
        observingBillsTenantId = "";
    }

    @Override
    protected void onCleared() {
        removeAppointmentsListener();
        removeContractsListener();
        removeBillsListener();
        super.onCleared();
    }

    public void setPushNotification(boolean enabled) {
        emit(_pushNotificationEnabled, enabled);
    }

    public void logout() {
        removeAppointmentsListener();
        removeContractsListener();
        removeBillsListener();
        if (authRepository != null) {
            authRepository.logout();
        }
    }
}
