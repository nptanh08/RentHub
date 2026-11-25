package com.project.homefinder.feature.landlord.appointments;

import android.content.Context;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.util.NotificationHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import dagger.hilt.android.qualifiers.ApplicationContext;

@HiltViewModel
public class LandlordAppointmentsViewModel extends ViewModel {

    public static final String FILTER_PENDING = "pending";
    public static final String FILTER_CONFIRMED = "confirmed";
    public static final String FILTER_CANCELLED = "cancelled";

    private final AppointmentRepository appointmentRepository;
    private final AuthRepository authRepository;
    private final Context appContext;
    private final Set<String> inFlightAppointmentIds = new HashSet<>();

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

    private ListenerRegistration appointmentsListener;
    private String observingLandlordId = "";

    @Inject
    public LandlordAppointmentsViewModel(AppointmentRepository appointmentRepository,
                                         AuthRepository authRepository,
                                         @ApplicationContext Context appContext) {
        this.appointmentRepository = appointmentRepository;
        this.authRepository = authRepository;
        this.appContext = appContext;
        loadAppointments();
    }

    public void consumeStatusMessage() {
        emit(_statusMessage, null);
    }

    public void loadUser() {
        User currentUser = null;
        if (authRepository != null) {
            currentUser = authRepository.getCurrentUserSession();
        }
        emit(_user, currentUser);
    }

    /**
     * Lắng nghe Realtime Firestore collection "appointments" theo landlordId hiện tại.
     * Tự động cập nhật tức thì khi khách đặt lịch mới, hủy lịch, gửi/phản hồi yêu cầu hủy
     * hoặc khi phòng được chốt cho thuê.
     */
    public void loadAppointments() {
        loadUser();
        String landlordId = (_user.getValue() != null && _user.getValue().getUserId() != null)
                ? _user.getValue().getUserId().trim() : "";

        // Giữ nguyên listener nếu đang lắng nghe đúng chủ trọ hiện tại + quét lại lịch chờ duyệt quá hạn khi quay lại màn hình
        if (appointmentsListener != null && landlordId.equals(observingLandlordId)) {
            if (appointmentRepository != null && !masterList.isEmpty()) {
                appointmentRepository.expireOverduePendingAppointments(masterList);
                recalculateCountsAndFilter();
            }
            return;
        }

        removeAppointmentsListener();
        // Xóa dữ liệu cũ ngay khi đổi tài khoản để không hiển thị tạm dữ liệu của chủ trọ trước
        masterList.clear();
        recalculateCountsAndFilter();

        observingLandlordId = landlordId;
        if (landlordId.isEmpty()) {
            return;
        }

        _isLoading.setValue(true);
        appointmentsListener = appointmentRepository.observeAppointmentsForLandlord(landlordId, new AppointmentRepository.Callback<List<Appointment>>() {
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
                // Firestore tự chấm dứt listener sau khi gặp lỗi -> hủy tham chiếu để lần onResume/load sau tự kết nối lại
                removeAppointmentsListener();
                _isLoading.postValue(false);
                _statusMessage.postValue(errorMessage);
            }
        });
    }

    private void removeAppointmentsListener() {
        if (appointmentsListener != null) {
            appointmentsListener.remove();
            appointmentsListener = null;
        }
        observingLandlordId = "";
    }

    @Override
    protected void onCleared() {
        removeAppointmentsListener();
        super.onCleared();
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

    public void setFilter(String filter) {
        if (filter == null) filter = FILTER_PENDING;
        emit(_currentFilter, filter);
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
                case Appointment.STATUS_CANCEL_REQUESTED:
                case Appointment.STATUS_COMPLETED:
                    confirmed++;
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

        emit(_pendingCount, pending);
        emit(_confirmedCount, confirmed);
        emit(_cancelledCount, cancelled);
        emit(_latestConfirmedAppointment, latestConfirmed);

        String current = _currentFilter.getValue();
        applyFilter(current != null ? current : FILTER_PENDING);
    }

    private void applyFilter(String filter) {
        List<Appointment> filtered = new ArrayList<>();
        for (Appointment apt : masterList) {
            if (apt.getStatus() == null) continue;
            if (filter.equalsIgnoreCase(apt.getStatus())) {
                filtered.add(apt);
            } else if (FILTER_CONFIRMED.equalsIgnoreCase(filter)
                    && (Appointment.STATUS_CANCEL_REQUESTED.equalsIgnoreCase(apt.getStatus())
                    || Appointment.STATUS_COMPLETED.equalsIgnoreCase(apt.getStatus()))) {
                // Nhóm Đã xác nhận gồm lịch đang chốt, chờ xác nhận hủy và đã hoàn thành xem phòng
                filtered.add(apt);
            }
        }
        if (FILTER_CONFIRMED.equalsIgnoreCase(filter)) {
            // Đưa lịch đang chờ xử lý / sắp tới lên trên lịch đã xem xong
            filtered.sort((a, b) -> {
                int pa = Appointment.STATUS_COMPLETED.equalsIgnoreCase(a.getStatus()) ? 1 : 0;
                int pb = Appointment.STATUS_COMPLETED.equalsIgnoreCase(b.getStatus()) ? 1 : 0;
                if (pa != pb) return Integer.compare(pa, pb);
                return Long.compare(b.getCreatedAt(), a.getCreatedAt());
            });
        }
        emit(_appointments, filtered);
    }

    public void confirmAppointment(String appointmentId) {
        Appointment stub = new Appointment();
        stub.setId(appointmentId);
        confirmAppointment(stub, "");
    }

    public void confirmAppointment(Appointment appointment, String landlordNote) {
        if (appointment == null) return;
        String rawId = (appointment.getId() != null && !appointment.getId().trim().isEmpty())
                ? appointment.getId() : appointment.getBookingCode();
        if (rawId == null || rawId.trim().isEmpty()) return;
        final String cleanId = rawId.trim();
        if (!inFlightAppointmentIds.add(cleanId)) return;

        appointmentRepository.confirmAppointment(cleanId, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                inFlightAppointmentIds.remove(cleanId);
                Appointment matched = appointment;
                // Cập nhật trạng thái trong masterList ngay lập tức (song song với snapshot Realtime)
                for (Appointment apt : masterList) {
                    if (cleanId.equals(apt.getId()) || cleanId.equals(apt.getBookingCode())) {
                        apt.setStatus(Appointment.STATUS_CONFIRMED);
                        matched = apt;
                        break;
                    }
                }
                recalculateCountsAndFilter();

                // Chỉ gửi thông báo Realtime sau khi Firestore đã xác nhận ghi thành công
                if (appContext != null && matched != null && matched.getTenantId() != null && !matched.getTenantId().trim().isEmpty()) {
                    String code = safeStr(matched.getBookingCode(), "");
                    String tenantName = safeStr(matched.getTenantName(), "Khách thuê");
                    String dateTime = safeStr(matched.getDateTimeFormatted(), "");
                    NotificationHelper.addNotification(
                            appContext,
                            "✅ Lịch hẹn xem phòng đã duyệt",
                            "Bạn đã duyệt lịch hẹn " + code + " với khách " + tenantName
                                    + (dateTime.isEmpty() ? "." : " (" + dateTime + ")."),
                            true
                    );
                    String noteMsg = (landlordNote != null && !landlordNote.trim().isEmpty())
                            ? " Lời nhắn từ chủ trọ: \"" + landlordNote.trim() + "\""
                            : " Chủ nhà đã sẵn sàng đón tiếp bạn theo đúng lịch hẹn.";
                    NotificationHelper.sendRealtimeNotification(
                            appContext,
                            "TENANT",
                            matched.getTenantId(),
                            "🎉 Chủ nhà đã xác nhận lịch hẹn của bạn!",
                            "Lịch xem phòng " + code
                                    + (dateTime.isEmpty() ? "" : " lúc " + dateTime)
                                    + " đã được chủ trọ duyệt thành công." + noteMsg,
                            "appointment"
                    );
                }
                emit(_statusMessage, "Đã đồng ý lịch hẹn thành công!");
            }

            @Override
            public void onError(String errorMessage) {
                inFlightAppointmentIds.remove(cleanId);
                emit(_statusMessage, "Không thể xác nhận: " + errorMessage);
            }
        });
    }

    /**
     * Chủ trọ xác nhận buổi xem phòng đã hoàn thành (STATUS_COMPLETED) và gửi thông báo Realtime mời khách đánh giá.
     */
    public void completeAppointment(Appointment appointment) {
        if (appointment == null) return;
        String appointmentId = appointment.getId() != null ? appointment.getId().trim() : "";
        if (appointmentId.isEmpty()) {
            _statusMessage.postValue("Không tìm thấy mã định danh lịch hẹn.");
            return;
        }
        if (!inFlightAppointmentIds.add(appointmentId)) return;

        appointmentRepository.completeAppointment(appointmentId, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                inFlightAppointmentIds.remove(appointmentId);
                long now = System.currentTimeMillis();
                for (Appointment apt : masterList) {
                    if (appointmentId.equals(apt.getId())) {
                        apt.setStatus(Appointment.STATUS_COMPLETED);
                        apt.setCompletedAt(now);
                        break;
                    }
                }
                recalculateCountsAndFilter();

                if (appContext != null) {
                    String code = safeStr(appointment.getBookingCode(), "");
                    String tenantName = safeStr(appointment.getTenantName(), "Khách thuê");
                    String roomTitle = safeStr(appointment.getRoomTitle(), "phòng trọ");
                    NotificationHelper.addNotification(
                            appContext,
                            "✓ Đã hoàn thành lịch xem phòng " + code,
                            "Bạn đã xác nhận khách " + tenantName + " đã xem xong '" + roomTitle + "'.",
                            true
                    );
                    NotificationHelper.sendRealtimeNotification(
                            appContext,
                            "TENANT",
                            appointment.getTenantId(),
                            "✓ Đã hoàn thành xem phòng!",
                            "Chủ nhà đã xác nhận bạn vừa xem xong '" + roomTitle + "'"
                                    + (code.isEmpty() ? "" : " (" + code + ")")
                                    + ". Hãy để lại đánh giá thực tế về căn phòng trên RentHub nhé!",
                            "appointment"
                    );
                }
                _statusMessage.postValue("Đã xác nhận hoàn thành buổi xem phòng!");
            }

            @Override
            public void onError(String errorMessage) {
                inFlightAppointmentIds.remove(appointmentId);
                _statusMessage.postValue("Không thể hoàn thành lịch hẹn: " + errorMessage);
            }
        });
    }

    public void cancelAppointment(Appointment appointment, String reason) {
        if (appointment == null) return;
        String appointmentId = appointment.getId() != null ? appointment.getId().trim() : "";
        if (appointmentId.isEmpty()) {
            _statusMessage.postValue("Không tìm thấy mã định danh lịch hẹn.");
            return;
        }
        String trimmedReason = reason != null ? reason.trim() : "";
        if (!inFlightAppointmentIds.add(appointmentId)) return;

        appointmentRepository.cancelAppointment(appointmentId, trimmedReason, Appointment.ROLE_LANDLORD, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                inFlightAppointmentIds.remove(appointmentId);
                for (Appointment apt : masterList) {
                    if (appointmentId.equals(apt.getId())) {
                        apt.setStatus(Appointment.STATUS_CANCELLED);
                        apt.setCancelReason(trimmedReason);
                        apt.setCancelRequestedBy(Appointment.ROLE_LANDLORD);
                        break;
                    }
                }
                recalculateCountsAndFilter();

                if (appContext != null) {
                    String code = safeStr(appointment.getBookingCode(), "");
                    String tenantName = safeStr(appointment.getTenantName(), "Khách thuê");
                    String dateTime = safeStr(appointment.getDateTimeFormatted(), "");
                    NotificationHelper.sendRealtimeNotification(
                            appContext,
                            "TENANT",
                            appointment.getTenantId(),
                            "❌ Lịch hẹn xem phòng đã bị từ chối",
                            "Chủ trọ đã từ chối lịch hẹn " + code
                                    + (dateTime.isEmpty() ? "" : " (" + dateTime + ")")
                                    + (trimmedReason.isEmpty() ? "" : ". Lý do: \"" + trimmedReason + "\"")
                                    + ". Vui lòng chọn khung giờ khác.",
                            "appointment"
                    );
                    NotificationHelper.addNotification(
                            appContext,
                            "❌ Đã từ chối lịch hẹn " + code,
                            "Bạn đã từ chối lịch xem phòng của khách " + tenantName
                                    + (trimmedReason.isEmpty() ? "." : ". Lý do: " + trimmedReason),
                            true
                    );
                }
                _statusMessage.postValue("Đã từ chối lịch hẹn.");
            }

            @Override
            public void onError(String errorMessage) {
                inFlightAppointmentIds.remove(appointmentId);
                _statusMessage.postValue("Không thể từ chối: " + errorMessage);
            }
        });
    }

    /**
     * Chủ trọ gửi yêu cầu hủy lịch đã xác nhận (bắt buộc trong thời hạn >= 2 giờ trước giờ hẹn và có lý do).
     */
    public void requestCancelConfirmedAppointment(Appointment appointment, String reason) {
        if (appointment == null) return;
        String appointmentId = appointment.getId() != null ? appointment.getId().trim() : "";
        if (appointmentId.isEmpty()) {
            _statusMessage.postValue("Không tìm thấy mã định danh lịch hẹn.");
            return;
        }
        long now = System.currentTimeMillis();
        if (!appointment.isWithinCancellationWindow(now)) {
            _statusMessage.postValue(appointment.getCancellationWindowViolationMessage(now));
            return;
        }
        String trimmedReason = reason != null ? reason.trim() : "";
        if (trimmedReason.length() < Appointment.MIN_CANCEL_REASON_LENGTH) {
            _statusMessage.postValue("Vui lòng nhập lý do hủy tối thiểu " + Appointment.MIN_CANCEL_REASON_LENGTH + " ký tự.");
            return;
        }
        if (!inFlightAppointmentIds.add(appointmentId)) return;

        appointmentRepository.requestCancelAppointment(appointmentId, Appointment.ROLE_LANDLORD, trimmedReason, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                inFlightAppointmentIds.remove(appointmentId);
                for (Appointment apt : masterList) {
                    if (appointmentId.equals(apt.getId())) {
                        apt.setStatus(Appointment.STATUS_CANCEL_REQUESTED);
                        apt.setCancelRequestedBy(Appointment.ROLE_LANDLORD);
                        apt.setCancelReason(trimmedReason);
                        apt.setCancelRequestedAt(System.currentTimeMillis());
                        break;
                    }
                }
                recalculateCountsAndFilter();

                if (appContext != null) {
                    String code = safeStr(appointment.getBookingCode(), "");
                    String tenantName = safeStr(appointment.getTenantName(), "Khách thuê");
                    String dateTime = safeStr(appointment.getDateTimeFormatted(), "");
                    NotificationHelper.addNotification(
                            appContext,
                            "⏳ Đã gửi yêu cầu hủy lịch " + code,
                            "Lý do: \"" + trimmedReason + "\". Đang chờ khách " + tenantName + " xác nhận.",
                            true
                    );
                    NotificationHelper.sendRealtimeNotification(
                            appContext,
                            "TENANT",
                            appointment.getTenantId(),
                            "⚠️ Chủ nhà yêu cầu hủy lịch xem phòng",
                            "Chủ nhà yêu cầu hủy lịch " + code
                                    + (dateTime.isEmpty() ? "" : " (" + dateTime + ")")
                                    + ". Lý do: \"" + trimmedReason + "\". Vui lòng vào mục Lịch hẹn để xác nhận.",
                            "appointment"
                    );
                }
                _statusMessage.postValue("Đã gửi yêu cầu hủy lịch, chờ khách thuê xác nhận.");
            }

            @Override
            public void onError(String errorMessage) {
                inFlightAppointmentIds.remove(appointmentId);
                _statusMessage.postValue("Không thể gửi yêu cầu hủy: " + errorMessage);
                loadAppointments(); // Đồng bộ lại trạng thái mới nhất từ server
            }
        });
    }

    /**
     * Phản hồi yêu cầu hủy (approve = true -> đồng ý hủy; approve = false -> giữ lịch / rút lại yêu cầu).
     */
    public void respondToCancelRequest(Appointment appointment, boolean approve) {
        if (appointment == null) return;
        String appointmentId = appointment.getId() != null ? appointment.getId().trim() : "";
        if (appointmentId.isEmpty()) {
            _statusMessage.postValue("Không tìm thấy mã định danh lịch hẹn.");
            return;
        }
        if (!inFlightAppointmentIds.add(appointmentId)) return;

        final boolean isWithdraw = !approve && appointment.isCancelRequestedBy(Appointment.ROLE_LANDLORD);
        appointmentRepository.respondToCancelRequest(appointmentId, Appointment.ROLE_LANDLORD, approve, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                inFlightAppointmentIds.remove(appointmentId);
                for (Appointment apt : masterList) {
                    if (appointmentId.equals(apt.getId())) {
                        if (approve) {
                            apt.setStatus(Appointment.STATUS_CANCELLED);
                            apt.setCancelledAt(System.currentTimeMillis());
                        } else {
                            apt.setStatus(Appointment.STATUS_CONFIRMED);
                            apt.setCancelRequestedBy("");
                            apt.setCancelReason("");
                            apt.setCancelRequestedAt(0L);
                        }
                        break;
                    }
                }
                recalculateCountsAndFilter();

                if (appContext != null) {
                    String code = safeStr(appointment.getBookingCode(), "");
                    String tenantName = safeStr(appointment.getTenantName(), "Khách thuê");
                    String roomTitle = safeStr(appointment.getRoomTitle(), "phòng trọ");
                    String dateTime = safeStr(appointment.getDateTimeFormatted(), "");

                    if (approve) {
                        NotificationHelper.addNotification(
                                appContext,
                                "📅 Đã đồng ý hủy lịch " + code,
                                "Bạn đã xác nhận hủy lịch hẹn với khách " + tenantName + ".",
                                true
                        );
                        NotificationHelper.sendRealtimeNotification(
                                appContext,
                                "TENANT",
                                appointment.getTenantId(),
                                "✅ Chủ nhà đã đồng ý hủy lịch " + code,
                                "Yêu cầu hủy lịch hẹn xem phòng " + roomTitle
                                        + (dateTime.isEmpty() ? "" : " (" + dateTime + ")")
                                        + " của bạn đã được chủ nhà xác nhận.",
                                "appointment"
                        );
                    } else {
                        String notifTitle = isWithdraw
                                ? "🔄 Chủ nhà rút lại yêu cầu hủy lịch " + code
                                : "📅 Chủ nhà muốn giữ nguyên lịch hẹn " + code;
                        String notifBody = isWithdraw
                                ? "Chủ nhà đã rút lại yêu cầu hủy và vẫn đón bạn xem phòng theo lịch " + dateTime + "."
                                : "Chủ nhà đã từ chối yêu cầu hủy lịch " + dateTime + ". Vui lòng gọi trao đổi trực tiếp nếu bạn không thể đến.";
                        NotificationHelper.sendRealtimeNotification(
                                appContext,
                                "TENANT",
                                appointment.getTenantId(),
                                notifTitle,
                                notifBody,
                                "appointment"
                        );
                    }
                }
                _statusMessage.postValue(approve
                        ? "Đã xác nhận hủy lịch hẹn."
                        : (isWithdraw ? "Đã rút lại yêu cầu hủy lịch." : "Đã giữ nguyên lịch hẹn."));
            }

            @Override
            public void onError(String errorMessage) {
                inFlightAppointmentIds.remove(appointmentId);
                _statusMessage.postValue("Không thể cập nhật: " + errorMessage);
                loadAppointments(); // Đồng bộ lại trạng thái mới nhất từ server
            }
        });
    }

    private String safeStr(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
    }
}
