package com.project.homefinder.feature.landlord.rooms;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.RentalRecord;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.model.ViolationReport;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.RentalRecordRepository;
import com.project.homefinder.core.data.repository.ReportRepository;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.util.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import dagger.hilt.android.qualifiers.ApplicationContext;

@HiltViewModel
public class LandlordRoomsViewModel extends ViewModel {

    public static final String FILTER_ALL = "ALL";
    public static final String FILTER_AVAILABLE = "AVAILABLE";
    public static final String FILTER_RENTED = "RENTED";
    public static final String FILTER_EXPIRING = "EXPIRING";

    private final RoomRepository roomRepository;
    private final AuthRepository authRepository;
    private final RentalRecordRepository rentalRecordRepository;
    private final AppointmentRepository appointmentRepository;
    private final ReportRepository reportRepository;
    private final Context appContext;

    private final List<Room> allRoomsCache = new ArrayList<>();

    private final MutableLiveData<List<Room>> _filteredRooms = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<Room>> filteredRooms = _filteredRooms;

    private final MutableLiveData<Integer> _totalCount = new MutableLiveData<>(0);
    public final LiveData<Integer> totalCount = _totalCount;

    private final MutableLiveData<Integer> _availableCount = new MutableLiveData<>(0);
    public final LiveData<Integer> availableCount = _availableCount;

    private final MutableLiveData<Integer> _rentedCount = new MutableLiveData<>(0);
    public final LiveData<Integer> rentedCount = _rentedCount;

    private final MutableLiveData<Integer> _expiringCount = new MutableLiveData<>(0);
    public final LiveData<Integer> expiringCount = _expiringCount;

    private final MutableLiveData<String> _currentFilter = new MutableLiveData<>(FILTER_ALL);
    public final LiveData<String> currentFilter = _currentFilter;

    private final MutableLiveData<String> _searchQuery = new MutableLiveData<>("");
    public final LiveData<String> searchQuery = _searchQuery;

    private final MutableLiveData<String> _toastMessage = new MutableLiveData<>();
    public final LiveData<String> toastMessage = _toastMessage;

    private final MutableLiveData<String> _facilitiesSummary = new MutableLiveData<>("");
    public final LiveData<String> facilitiesSummary = _facilitiesSummary;

    private final MutableLiveData<List<ViolationReport>> _reportedListings = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<ViolationReport>> reportedListings = _reportedListings;

    private final MutableLiveData<Integer> _reportedCount = new MutableLiveData<>(0);
    public final LiveData<Integer> reportedCount = _reportedCount;

    private final MutableLiveData<java.util.Map<String, String>> _activeReportReasonMap =
            new MutableLiveData<>(new java.util.HashMap<>());
    public final LiveData<java.util.Map<String, String>> activeReportReasonMap = _activeReportReasonMap;

    private com.google.firebase.firestore.ListenerRegistration roomsListener;
    private com.google.firebase.firestore.ListenerRegistration reportsListener;
    private com.google.firebase.firestore.ListenerRegistration contractsListener;
    private String observingReportsLandlordId = "";
    private String observingContractsLandlordId = "";

    @Inject
    public LandlordRoomsViewModel(RoomRepository roomRepository,
                                  AuthRepository authRepository,
                                  RentalRecordRepository rentalRecordRepository,
                                  AppointmentRepository appointmentRepository,
                                  ReportRepository reportRepository,
                                  @ApplicationContext Context appContext) {
        this.roomRepository = roomRepository;
        this.authRepository = authRepository;
        this.rentalRecordRepository = rentalRecordRepository;
        this.appointmentRepository = appointmentRepository;
        this.reportRepository = reportRepository;
        this.appContext = appContext;
        loadRooms();
    }

    public void consumeToastMessage() {
        _toastMessage.setValue(null);
    }

    public void loadRooms() {
        User user = authRepository.getCurrentUserSession();
        String landlordId = (user != null && user.getUserId() != null) ? user.getUserId().trim() : "";

        if (roomsListener != null) {
            roomsListener.remove();
            roomsListener = null;
        }

        roomsListener = roomRepository.observeRoomsByLandlord(landlordId, new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                allRoomsCache.clear();
                if (result != null) {
                    allRoomsCache.addAll(result);
                }
                updateCounts();
                applyFilterAndSearch();
            }

            @Override
            public void onError(String errorMessage) {
                _toastMessage.setValue("Không thể tải danh sách phòng: " + errorMessage);
                applyFilterAndSearch();
            }
        });

        observeReportedListings(landlordId);
        observeLandlordContracts(landlordId);
    }

    private void observeLandlordContracts(String landlordId) {
        if (contractsListener != null && landlordId.equals(observingContractsLandlordId)) {
            return;
        }
        removeContractsListener();
        observingContractsLandlordId = landlordId;
        if (landlordId.isEmpty() || rentalRecordRepository == null) {
            return;
        }
        contractsListener = rentalRecordRepository.observeRecordsForLandlord(landlordId,
                new RentalRecordRepository.Callback<List<RentalRecord>>() {
                    @Override
                    public void onSuccess(List<RentalRecord> result) {}

                    @Override
                    public void onError(String errorMessage) {
                        removeContractsListener();
                    }
                });
    }

    private void removeContractsListener() {
        if (contractsListener != null) {
            contractsListener.remove();
            contractsListener = null;
        }
        observingContractsLandlordId = "";
    }

    public boolean hasPendingRentalOffer(String roomId) {
        return rentalRecordRepository != null && rentalRecordRepository.hasPendingOfferForRoom(roomId);
    }

    private void observeReportedListings(String landlordId) {
        if (reportsListener != null && landlordId.equals(observingReportsLandlordId)) {
            return;
        }
        removeReportsListener();
        _reportedListings.postValue(new ArrayList<>());
        _reportedCount.postValue(0);
        _activeReportReasonMap.postValue(new java.util.HashMap<>());

        observingReportsLandlordId = landlordId;
        if (landlordId.isEmpty() || reportRepository == null) {
            return;
        }

        reportsListener = reportRepository.observeReportsByLandlord(landlordId, new ReportRepository.Callback<List<ViolationReport>>() {
            @Override
            public void onSuccess(List<ViolationReport> result) {
                List<ViolationReport> list = result != null ? result : new ArrayList<>();
                int activeCount = 0;
                java.util.Map<String, String> warningMap = new java.util.HashMap<>();
                java.util.Map<String, Integer> severityMap = new java.util.HashMap<>();
                for (ViolationReport r : list) {
                    if (r == null) continue;
                    if (r.isActionRequiredForLandlord()) {
                        activeCount++;
                        String rid = r.getTargetRoomId();
                        if (!rid.isEmpty()) {
                            int severity = r.isHiddenRoomStatus() ? 3
                                    : (ViolationReport.STATUS_RESOLVED_WARNED.equalsIgnoreCase(r.getStatus()) ? 2 : 1);
                            Integer prevSeverity = severityMap.get(rid);
                            if (prevSeverity == null || severity > prevSeverity) {
                                String prefix = severity == 3
                                        ? "Tạm ẩn: "
                                        : (severity == 2 ? "Cảnh cáo: " : "Bị báo cáo: ");
                                String cat = !r.getReportCategory().isEmpty() ? r.getReportCategory() : "Cần kiểm tra";
                                warningMap.put(rid, prefix + cat);
                                severityMap.put(rid, severity);
                            }
                        }
                    }
                }
                _reportedListings.postValue(list);
                _reportedCount.postValue(activeCount);
                _activeReportReasonMap.postValue(warningMap);
            }

            @Override
            public void onError(String errorMessage) {
                removeReportsListener();
            }
        });
    }

    private void removeReportsListener() {
        if (reportsListener != null) {
            reportsListener.remove();
            reportsListener = null;
        }
        observingReportsLandlordId = "";
    }

    public List<Room> getAllCachedRooms() {
        return new ArrayList<>(allRoomsCache);
    }

    public void setFilter(String filter) {
        _currentFilter.setValue(filter);
        applyFilterAndSearch();
    }

    public void search(String query) {
        _searchQuery.setValue(query != null ? query.trim() : "");
        applyFilterAndSearch();
    }

    public void toggleListing(Room room, boolean isActive) {
        if (room == null) return;
        String mod = room.getModerationStatus();
        String st = room.getStatus();
        if (isActive && ("HIDDEN".equalsIgnoreCase(mod) || "HIDDEN".equalsIgnoreCase(st))) {
            room.setListingActive(false);
            applyFilterAndSearch();
            _toastMessage.setValue("Tin đang bị Admin tạm ẩn do vi phạm. Vui lòng bấm 'Sửa tin' để cập nhật thông tin và gửi duyệt mở lại.");
            return;
        }
        if (isActive && ("PENDING_REVIEW".equalsIgnoreCase(mod) || "REJECTED".equalsIgnoreCase(mod)
                || "PENDING_REVIEW".equalsIgnoreCase(st) || "REJECTED".equalsIgnoreCase(st))) {
            room.setListingActive(false);
            applyFilterAndSearch();
            _toastMessage.setValue("Tin chưa được Admin phê duyệt, chưa thể bật hiển thị công khai.");
            return;
        }
        room.setListingActive(isActive);

        // Cập nhật trạng thái
        if (isActive && "RENTED".equalsIgnoreCase(room.getStatus()) && !room.isExpiringSoon()) {
            room.setStatus("AVAILABLE");
        }

        updateCounts();
        applyFilterAndSearch();

        roomRepository.updateRoom(room, new RoomRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Đã cập nhật thành công
            }

            @Override
            public void onError(String errorMessage) {
                // Fallback nếu không có kết nối Firestore
            }
        });

        String msg = isActive 
                ? "Đã bật hiển thị tin tìm khách cho " + room.getRoomCode()
                : "Đã ẩn tin tìm khách của " + room.getRoomCode();
        _toastMessage.setValue(msg);
    }

    /**
     * Luồng cho thuê 2 chiều (dùng từ UI Chủ trọ):
     * - Nếu có tenantId (hoặc tìm thấy tài khoản RentHub theo SĐT) -> tạo hợp đồng PENDING_CONFIRM chờ khách ký xác nhận.
     * - Nếu là khách vãng lai chưa có tài khoản trên app -> kích hoạt cho thuê ngay (ACTIVE).
     */
    public void confirmRentalTwoWay(Room room, String tenantId, String tenantName, String tenantPhone,
                                    String leaseEndDate, double deposit) {
        if (room == null) return;
        String st = room.getStatus();
        String mod = room.getModerationStatus();
        if ("RENTED".equalsIgnoreCase(st)) {
            _toastMessage.postValue("Phòng này đã được cho thuê trước đó.");
            return;
        }
        if ("HIDDEN".equalsIgnoreCase(st) || "HIDDEN".equalsIgnoreCase(mod)
                || "REJECTED".equalsIgnoreCase(st) || "REJECTED".equalsIgnoreCase(mod)
                || "PENDING_REVIEW".equalsIgnoreCase(st) || "PENDING_REVIEW".equalsIgnoreCase(mod)) {
            _toastMessage.postValue("Phòng chưa được duyệt hiển thị công khai nên chưa thể gửi hợp đồng thuê.");
            return;
        }
        String safeTenantId = tenantId != null ? tenantId.trim() : "";
        if (!safeTenantId.isEmpty()) {
            sendPendingRentalContract(room, safeTenantId, tenantName, tenantPhone, leaseEndDate, deposit);
            return;
        }
        String safePhone = tenantPhone != null ? tenantPhone.trim() : "";
        if (safePhone.isEmpty() || rentalRecordRepository == null) {
            confirmRental(room, tenantName, tenantPhone, leaseEndDate, deposit);
            return;
        }
        rentalRecordRepository.findTenantIdByPhone(safePhone, new RentalRecordRepository.Callback<String>() {
            @Override
            public void onSuccess(String foundUid) {
                if (foundUid != null && !foundUid.trim().isEmpty()) {
                    sendPendingRentalContract(room, foundUid.trim(), tenantName, tenantPhone, leaseEndDate, deposit);
                } else {
                    confirmRental(room, tenantName, tenantPhone, leaseEndDate, deposit);
                }
            }

            @Override
            public void onError(String errorMessage) {
                confirmRental(room, tenantName, tenantPhone, leaseEndDate, deposit);
            }
        });
    }

    private void sendPendingRentalContract(Room room, String tenantId, String tenantName, String tenantPhone,
                                           String leaseEndDate, double deposit) {
        RentalRecord record = buildRentalRecord(room, tenantId, tenantName, tenantPhone, leaseEndDate, deposit,
                RentalRecord.STATUS_PENDING_CONFIRM, "Đề nghị hợp đồng thuê chờ khách xác nhận ký");
        final String safeRoomCode = (room.getRoomCode() != null && !room.getRoomCode().trim().isEmpty())
                ? room.getRoomCode().trim() : "phòng trọ";
        final String safeTenantName = record.getTenantName();

        rentalRecordRepository.createPendingContractAtomically(record, new RentalRecordRepository.Callback<RentalRecord>() {
            @Override
            public void onSuccess(RentalRecord saved) {
                if (appContext != null) {
                    NotificationHelper.sendRealtimeNotification(
                            appContext,
                            "TENANT",
                            tenantId,
                            "📄 Bạn có hợp đồng thuê phòng mới!",
                            "Chủ trọ " + saved.getLandlordName() + " vừa gửi đề nghị hợp đồng thuê "
                                    + safeRoomCode + " (" + saved.getFormattedPrice() + ", cọc "
                                    + saved.getFormattedDeposit() + "). Mở Tài khoản → Hợp đồng để xem & xác nhận ký ngay.",
                            "contract"
                    );
                    NotificationHelper.addNotification(
                            appContext,
                            "📤 Đã gửi hợp đồng thuê " + safeRoomCode,
                            "Đã gửi hợp đồng tới khách " + safeTenantName + ". Phòng sẽ tự khóa RENTED ngay khi khách xác nhận ký trên app.",
                            true
                    );
                }
                _toastMessage.postValue("Đã gửi hợp đồng thuê " + safeRoomCode + " cho " + safeTenantName + " — chờ khách xác nhận ký!");
            }

            @Override
            public void onError(String errorMessage) {
                _toastMessage.postValue(errorMessage != null && !errorMessage.isEmpty()
                        ? errorMessage
                        : "Không thể gửi hợp đồng lên máy chủ.");
            }
        });
    }

    private RentalRecord buildRentalRecord(Room room, String tenantId, String tenantName, String tenantPhone,
                                           String leaseEndDate, double deposit, String status, String note) {
        String todayStr = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(new Date());
        String recordId = RentalRecordRepository.generateContractId();
        String roomId = room.getId() != null ? room.getId() : ("ROOM_" + (room.getRoomCode() != null ? room.getRoomCode() : "GEN"));
        String safeTenantName = (tenantName != null && !tenantName.trim().isEmpty()) ? tenantName.trim() : "Khách thuê";
        String safeTenantPhone = tenantPhone != null ? tenantPhone.trim() : "";
        String safeEndDate = (leaseEndDate != null && !leaseEndDate.trim().isEmpty()) ? leaseEndDate.trim() : RentalRecord.addMonthsToDate(todayStr, 6);
        double resolvedDeposit = deposit >= 0 ? deposit : room.getPrice();

        RentalRecord record = new RentalRecord(
                recordId,
                roomId,
                room.getRoomCode() != null ? room.getRoomCode() : "P.---",
                room.getAddress() != null && !room.getAddress().trim().isEmpty()
                        ? room.getAddress().trim()
                        : (room.getBuildingName() != null ? room.getBuildingName() : "Nhà trọ"),
                safeTenantName,
                safeTenantPhone,
                todayStr,
                safeEndDate,
                room.getPrice(),
                resolvedDeposit,
                note
        );
        record.setStatus(status);
        record.setRoomTitle(room.getTitle() != null ? room.getTitle().trim() : "");
        if (tenantId != null && !tenantId.trim().isEmpty()) {
            record.setTenantId(tenantId.trim());
        }

        User currentSessionUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        String currentUid = currentSessionUser != null && currentSessionUser.getUserId() != null ? currentSessionUser.getUserId() : "";
        String landlordName = (room.getLandlordName() != null && !room.getLandlordName().trim().isEmpty())
                ? room.getLandlordName().trim()
                : (currentSessionUser != null && currentSessionUser.getFullName() != null ? currentSessionUser.getFullName().trim() : "Chủ cơ sở RentHub");
        String landlordPhone = (room.getLandlordPhone() != null && !room.getLandlordPhone().trim().isEmpty())
                ? room.getLandlordPhone().trim()
                : (currentSessionUser != null && currentSessionUser.getPhoneNumber() != null ? currentSessionUser.getPhoneNumber().trim() : "");

        record.setLandlordId(room.getLandlordId() != null && !room.getLandlordId().isEmpty() ? room.getLandlordId() : currentUid);
        record.setLandlordName(landlordName);
        record.setLandlordPhone(landlordPhone);

        StringBuilder utilSb = new StringBuilder();
        if (room.getElectricityPrice() != null && !room.getElectricityPrice().trim().isEmpty()) {
            utilSb.append("Điện ").append(room.getElectricityPrice().trim());
        }
        if (room.getWaterPrice() != null && !room.getWaterPrice().trim().isEmpty()) {
            if (utilSb.length() > 0) utilSb.append(" • ");
            utilSb.append("Nước ").append(room.getWaterPrice().trim());
        }
        if (room.getServiceFee() != null && !room.getServiceFee().trim().isEmpty()) {
            if (utilSb.length() > 0) utilSb.append(" • ");
            utilSb.append("DV ").append(room.getServiceFee().trim());
        }
        record.setUtilitiesInfo(utilSb.length() > 0 ? utilSb.toString() : "Theo thỏa thuận thực tế");
        return record;
    }

    public void confirmRental(Room room, String tenantName, String tenantPhone, String leaseEndDate, double deposit) {
        if (room == null) return;
        room.setStatus("RENTED");
        room.setListingActive(false);
        room.setAppointmentCount(0);
        room.setTenantName(tenantName != null ? tenantName.trim() : "Khách thuê");
        room.setTenantPhone(tenantPhone != null ? tenantPhone.trim() : "");
        room.setLeaseEndDate(leaseEndDate != null ? leaseEndDate.trim() : "15/11/2025");
        room.setDeposit(deposit >= 0 ? deposit : room.getPrice());
        room.setExpiringSoon(false);

        // Tạo bản ghi lưu vào hệ thống lịch sử thuê phòng
        RentalRecord record = buildRentalRecord(room, null, room.getTenantName(), room.getTenantPhone(),
                room.getLeaseEndDate(), room.getDeposit(), RentalRecord.STATUS_ACTIVE, "Hợp đồng thuê mới ký kết");
        record.setConfirmedAt(System.currentTimeMillis());
        rentalRecordRepository.addRentalRecord(record);

        updateCounts();
        applyFilterAndSearch();

        final String safeRoomCode = (room.getRoomCode() != null && !room.getRoomCode().trim().isEmpty())
                ? room.getRoomCode().trim() : "phòng trọ";

        roomRepository.updateRoom(room, new RoomRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (appContext != null) {
                    NotificationHelper.addNotification(
                            appContext,
                            "🔑 Cho thuê phòng thành công",
                            "Phòng " + safeRoomCode + " đã bàn giao cho khách " + room.getTenantName() + ". Hạn HĐ: " + room.getLeaseEndDate() + ".",
                            true
                    );
                }
                // Chỉ tự động hủy các lịch hẹn tồn đọng SAU KHI cập nhật phòng sang RENTED thành công trên Firestore
                if (appointmentRepository != null && room.getId() != null && !room.getId().trim().isEmpty()) {
                    appointmentRepository.cancelRemainingAppointmentsForRoom(
                            room.getId(),
                            room.getTenantPhone(),
                            new AppointmentRepository.Callback<List<Appointment>>() {
                                @Override
                                public void onSuccess(List<Appointment> affectedOtherTenants) {
                                    if (affectedOtherTenants == null || affectedOtherTenants.isEmpty()) {
                                        return;
                                    }
                                    if (appContext != null) {
                                        for (Appointment apt : affectedOtherTenants) {
                                            if (apt == null || apt.getTenantId() == null || apt.getTenantId().trim().isEmpty()) {
                                                continue;
                                            }
                                            String code = (apt.getBookingCode() != null && !apt.getBookingCode().trim().isEmpty())
                                                    ? apt.getBookingCode().trim() : "";
                                            String aptTitle = (apt.getRoomTitle() != null && !apt.getRoomTitle().trim().isEmpty())
                                                    ? apt.getRoomTitle().trim()
                                                    : (!apt.getRoomCode().trim().isEmpty() ? apt.getRoomCode().trim() : safeRoomCode);
                                            String dateTime = (apt.getDateTimeFormatted() != null && !apt.getDateTimeFormatted().trim().isEmpty())
                                                    ? " (" + apt.getDateTimeFormatted().trim() + ")" : "";
                                            NotificationHelper.sendRealtimeNotification(
                                                    appContext,
                                                    "TENANT",
                                                    apt.getTenantId(),
                                                    "🏠 Phòng đã được cho thuê",
                                                    "Lịch hẹn " + code + " xem '" + aptTitle + "'" + dateTime
                                                            + " đã tự động hủy vì phòng vừa có người thuê. Mời bạn xem các phòng tương tự khác trên RentHub.",
                                                    "appointment"
                                            );
                                        }
                                    }
                                    _toastMessage.postValue("Đã tự động hủy và thông báo tới "
                                            + affectedOtherTenants.size()
                                            + " khách có lịch hẹn sắp tới cho " + safeRoomCode + ".");
                                }

                                @Override
                                public void onError(String errorMessage) {
                                    Log.w("LandlordRoomsVM", "Không thể tự động hủy lịch hẹn tồn đọng cho " + safeRoomCode + ": " + errorMessage);
                                    _toastMessage.postValue("Đã cho thuê " + safeRoomCode
                                            + ", nhưng chưa thể tự động hủy các lịch hẹn còn lại. Vui lòng kiểm tra mục Lịch hẹn.");
                                }
                            });
                }
            }

            @Override
            public void onError(String errorMessage) {
                Log.e("LandlordRoomsVM", "Lỗi cập nhật trạng thái RENTED cho phòng " + safeRoomCode + ": " + errorMessage);
                _toastMessage.postValue("Không thể cập nhật trạng thái cho thuê lên máy chủ: "
                        + (errorMessage != null ? errorMessage : "lỗi kết nối"));
            }
        });

        _toastMessage.setValue("Đã xác nhận cho thuê " + safeRoomCode + " cho khách " + room.getTenantName() + "!");
    }

    public void checkoutRoom(Room room, String note) {
        if (room == null) return;
        String roomId = room.getId() != null ? room.getId() : ("ROOM_" + (room.getRoomCode() != null ? room.getRoomCode() : "GEN"));
        String todayStr = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        RentalRecord activeRec = rentalRecordRepository.getActiveRecordByRoomId(roomId);
        String tenantIdToNotify = (activeRec != null && activeRec.getTenantId() != null) ? activeRec.getTenantId().trim() : "";

        rentalRecordRepository.completeRental(roomId, todayStr, note != null ? note : "Khách đã trả phòng & hoàn cọc");

        room.setStatus("AVAILABLE");
        room.setListingActive(true);
        room.setTenantName(null);
        room.setTenantPhone(null);
        room.setLeaseEndDate(null);
        room.setExpiringSoon(false);

        updateCounts();
        applyFilterAndSearch();

        String code = room.getRoomCode() != null ? room.getRoomCode() : "phòng";
        roomRepository.updateRoom(room, new RoomRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (appContext != null) {
                    NotificationHelper.addNotification(
                            appContext,
                            "🔄 Trả phòng & Thanh lý thành công",
                            "Phòng " + code + " đã hoàn tất thủ tục trả phòng và chuyển về trạng thái Còn trống.",
                            true
                    );
                    if (!tenantIdToNotify.isEmpty()) {
                        NotificationHelper.sendRealtimeNotification(
                                appContext,
                                "TENANT",
                                tenantIdToNotify,
                                "🔄 Hợp đồng thuê " + code + " đã thanh lý",
                                "Chủ trọ đã xác nhận hoàn tất thủ tục trả phòng " + code + " vào ngày " + todayStr + ".",
                                "contract"
                        );
                    }
                }
            }

            @Override
            public void onError(String errorMessage) {}
        });

        _toastMessage.setValue("Đã thanh lý hợp đồng & trả phòng " + code + ". Phòng đã sẵn sàng đón khách mới và lưu vào lịch sử.");
    }

    public List<RentalRecord> getRentalHistory(String roomId) {
        return rentalRecordRepository.getHistoryByRoomId(roomId);
    }

    public RentalRecordRepository getRentalRecordRepository() {
        return rentalRecordRepository;
    }

    public void duplicateRoom(Room sourceRoom, String newRoomCode, String newFloorArea, double newPrice) {
        duplicateRoom(sourceRoom, newRoomCode, newFloorArea, sourceRoom != null ? sourceRoom.getArea() : 25.0, newPrice);
    }

    public void duplicateRoom(Room sourceRoom, String newRoomCode, String newFloor, double newArea, double newPrice) {
        if (sourceRoom == null) return;

        User user = authRepository.getCurrentUserSession();
        String landlordId = user != null ? user.getUserId() : sourceRoom.getLandlordId();
        String landlordName = user != null && user.getFullName() != null && !user.getFullName().isEmpty()
                ? user.getFullName() : sourceRoom.getLandlordName();
        String landlordPhone = user != null && user.getPhoneNumber() != null ? user.getPhoneNumber() : sourceRoom.getLandlordPhone();

        Room newRoom = new Room();
        newRoom.setTitle(sourceRoom.getTitle());
        newRoom.setAddress(sourceRoom.getAddress());
        newRoom.setLatitude(sourceRoom.getLatitude());
        newRoom.setLongitude(sourceRoom.getLongitude());
        newRoom.setDistanceInfo(sourceRoom.getDistanceInfo());
        newRoom.setCategory(sourceRoom.getCategory());
        newRoom.setAmenities(sourceRoom.getAmenities() != null ? new ArrayList<>(sourceRoom.getAmenities()) : new ArrayList<>());
        newRoom.setImages(sourceRoom.getImages() != null ? new ArrayList<>(sourceRoom.getImages()) : new ArrayList<>());
        newRoom.setImageUrl(sourceRoom.getImageUrl());
        newRoom.setDescription(sourceRoom.getDescription());
        newRoom.setArea(newArea > 0 ? newArea : sourceRoom.getArea());
        newRoom.setDeposit(newPrice);
        newRoom.setPrice(newPrice);
        newRoom.setFloor(newFloor != null && !newFloor.isEmpty() ? newFloor : sourceRoom.getFloor());
        newRoom.setCapacity(sourceRoom.getCapacity());
        newRoom.setLandlordId(landlordId);
        newRoom.setLandlordName(landlordName);
        newRoom.setLandlordPhone(landlordPhone);
        newRoom.setRoomCode(newRoomCode);
        newRoom.setRating(0);
        newRoom.setReviewCount(0);
        newRoom.setStatus("PENDING_REVIEW");
        newRoom.setModerationStatus("PENDING_REVIEW");
        newRoom.setListingActive(false);
        newRoom.setVerified(false);
        newRoom.setCreatedAt(System.currentTimeMillis());

        allRoomsCache.add(0, newRoom);
        updateCounts();
        applyFilterAndSearch();

        roomRepository.addRoom(newRoom, new RoomRepository.Callback<String>() {
            @Override
            public void onSuccess(String roomId) {
                newRoom.setId(roomId);
            }

            @Override
            public void onError(String errorMessage) {
                _toastMessage.setValue("Lỗi thêm phòng lên Firebase: " + errorMessage);
            }
        });

        _toastMessage.setValue("Đã thêm căn " + newRoomCode + " và gửi chờ Admin duyệt!");
    }

    public void deleteRoom(Room room) {
        if (room == null) return;
        allRoomsCache.remove(room);
        updateCounts();
        applyFilterAndSearch();

        if (room.getId() != null) {
            roomRepository.deleteRoom(room.getId(), new RoomRepository.Callback<Void>() {
                @Override
                public void onSuccess(Void result) {}

                @Override
                public void onError(String errorMessage) {}
            });
        }

        String code = room.getRoomCode() != null ? room.getRoomCode() : "phòng";
        _toastMessage.setValue("Đã xóa vĩnh viễn " + code + " khỏi hệ thống quản lý!");
    }

    public void publishExpiringRoom(Room room) {
        if (room == null) return;
        room.setListingActive(true);
        roomRepository.updateRoom(room, new RoomRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {}

            @Override
            public void onError(String errorMessage) {
                _toastMessage.setValue("Lỗi cập nhật trạng thái phòng: " + errorMessage);
            }
        });
        updateCounts();
        applyFilterAndSearch();
        _toastMessage.setValue("Đã bật đăng tin tìm khách mới cho phòng " + room.getRoomCode() + "!");
    }

    private void updateCounts() {
        int avail = 0;
        int rented = 0;
        int expiring = 0;

        for (Room r : allRoomsCache) {
            if (r.isExpiringSoon()) {
                expiring++;
            }
            if ("RENTED".equalsIgnoreCase(r.getStatus())) {
                rented++;
            } else {
                avail++;
            }
        }

        _totalCount.setValue(allRoomsCache.size());
        _availableCount.setValue(avail);
        _rentedCount.setValue(rented);
        _expiringCount.setValue(expiring);
        updateFacilitiesSummary();
    }

    private void updateFacilitiesSummary() {
        int total = allRoomsCache.size();
        User user = authRepository != null ? authRepository.getCurrentUserSession() : null;
        String userFacilities = (user != null && user.getFacilities() != null) ? user.getFacilities().trim() : "";

        if (total == 0) {
            if (!userFacilities.isEmpty()) {
                _facilitiesSummary.postValue("Chưa đăng phòng nào • Cơ sở: " + userFacilities);
            } else {
                _facilitiesSummary.postValue("Chưa có phòng trọ nào được đăng");
            }
            return;
        }

        java.util.Set<String> uniqueFacilities = new java.util.LinkedHashSet<>();
        for (Room r : allRoomsCache) {
            String addr = r.getAddress();
            if (addr == null || addr.trim().isEmpty()) {
                addr = r.getBuildingName() != null ? r.getBuildingName() : "Cơ sở hoạt động";
            }
            uniqueFacilities.add(addr.trim());
        }

        int facilityCount = uniqueFacilities.size();
        if (facilityCount == 1) {
            String name = uniqueFacilities.iterator().next();
            _facilitiesSummary.postValue("Đang quản lý " + total + " phòng tại cơ sở " + name);
        } else {
            _facilitiesSummary.postValue("Đang quản lý " + total + " phòng tại " + facilityCount + " cơ sở");
        }
    }

    private void applyFilterAndSearch() {
        String filter = _currentFilter.getValue();
        if (filter == null) filter = FILTER_ALL;

        String query = _searchQuery.getValue();
        if (query == null) query = "";
        query = query.toLowerCase();

        List<Room> result = new ArrayList<>();
        for (Room r : allRoomsCache) {
            // 1. Kiểm tra Filter Chip
            boolean matchesFilter = false;
            switch (filter) {
                case FILTER_AVAILABLE:
                    matchesFilter = !"RENTED".equalsIgnoreCase(r.getStatus());
                    break;
                case FILTER_RENTED:
                    matchesFilter = "RENTED".equalsIgnoreCase(r.getStatus());
                    break;
                case FILTER_EXPIRING:
                    matchesFilter = r.isExpiringSoon();
                    break;
                case FILTER_ALL:
                default:
                    matchesFilter = true;
                    break;
            }

            if (!matchesFilter) continue;

            // 2. Kiểm tra Search Query (Số phòng, địa chỉ, tiêu đề)
            if (!query.isEmpty()) {
                boolean matchesSearch = (r.getRoomCode() != null && r.getRoomCode().toLowerCase().contains(query))
                        || (r.getTitle() != null && r.getTitle().toLowerCase().contains(query))
                        || (r.getAddress() != null && r.getAddress().toLowerCase().contains(query));
                if (!matchesSearch) continue;
            }

            result.add(r);
        }

        _filteredRooms.setValue(result);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (roomsListener != null) {
            roomsListener.remove();
            roomsListener = null;
        }
        removeReportsListener();
        removeContractsListener();
    }
}
