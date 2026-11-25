package com.project.homefinder.feature.tenant.appointments;

import android.content.Context;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.core.base.BaseViewModel;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.util.NotificationHelper;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.core.util.Resource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import dagger.hilt.android.qualifiers.ApplicationContext;

@HiltViewModel
public class AppointmentsViewModel extends BaseViewModel {

    private final AppointmentRepository appointmentRepository;
    private final AuthRepository authRepository;
    private final Context appContext;
    private final Set<String> inFlightAppointmentIds = new HashSet<>();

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
    private ListenerRegistration appointmentsListener;
    private String observingTenantId = "";

    @Inject
    public AppointmentsViewModel(AppointmentRepository appointmentRepository,
                                 AuthRepository authRepository,
                                 @ApplicationContext Context appContext) {
        this.appointmentRepository = appointmentRepository;
        this.authRepository = authRepository;
        this.appContext = appContext;
    }

    public User getCurrentUser() {
        return authRepository.getCurrentUserSession();
    }

    /**
     * Lắng nghe Realtime Firestore collection "appointments" theo tenantId hiện tại.
     * Tự động cập nhật ngay khi chủ trọ chốt cho thuê phòng (hủy lịch tự động), duyệt lịch,
     * từ chối hoặc gửi/phản hồi yêu cầu hủy lịch mà không cần thoát màn hình.
     */
    public void loadAppointments() {
        User user = authRepository.getCurrentUserSession();
        String tenantId = (user != null && user.getUserId() != null) ? user.getUserId().trim() : "";

        // Nếu đang lắng nghe đúng tài khoản hiện tại -> giữ kết nối realtime, đồng thời quét lại lịch chờ duyệt quá hạn sau khi máy thức dậy từ Doze
        if (appointmentsListener != null && tenantId.equals(observingTenantId)) {
            if (appointmentRepository != null && !allAppointmentsList.isEmpty()) {
                appointmentRepository.expireOverduePendingAppointments(allAppointmentsList);
                applyCurrentFilter();
            }
            return;
        }

        removeAppointmentsListener();
        // Xóa dữ liệu cũ ngay khi đổi tài khoản để không hiển thị tạm dữ liệu của tài khoản trước
        allAppointmentsList = new ArrayList<>();
        updateCounts();
        applyCurrentFilter();

        observingTenantId = tenantId;
        if (tenantId.isEmpty()) {
            return;
        }

        setLoading(true);
        appointmentsListener = appointmentRepository.observeAppointments(tenantId, new AppointmentRepository.Callback<List<Appointment>>() {
            @Override
            public void onSuccess(List<Appointment> result) {
                setLoading(false);
                allAppointmentsList = (result != null) ? new ArrayList<>(result) : new ArrayList<>();
                updateCounts();
                applyCurrentFilter();
            }

            @Override
            public void onError(String errorMessage) {
                // Firestore tự chấm dứt listener sau khi gặp lỗi -> hủy tham chiếu để lần onResume/load sau tự kết nối lại
                removeAppointmentsListener();
                setLoading(false);
                setErrorMessage(errorMessage);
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

    public void setFilterTab(String status) {
        emit(_activeTab, status);
        applyCurrentFilter();
    }

    private void updateCounts() {
        int pending = 0;
        int confirmed = 0;
        int cancelled = 0;

        for (Appointment apt : allAppointmentsList) {
            if (Appointment.STATUS_PENDING.equalsIgnoreCase(apt.getStatus())) {
                pending++;
            } else if (Appointment.STATUS_CONFIRMED.equalsIgnoreCase(apt.getStatus())
                    || Appointment.STATUS_CANCEL_REQUESTED.equalsIgnoreCase(apt.getStatus())
                    || Appointment.STATUS_COMPLETED.equalsIgnoreCase(apt.getStatus())) {
                confirmed++;
            } else if (Appointment.STATUS_CANCELLED.equalsIgnoreCase(apt.getStatus())) {
                cancelled++;
            }
        }

        emit(_pendingCount, pending);
        emit(_confirmedCount, confirmed);
        emit(_cancelledCount, cancelled);
    }

    private void applyCurrentFilter() {
        String currentTab = _activeTab.getValue();
        if (currentTab == null) currentTab = Appointment.STATUS_PENDING;

        List<Appointment> filtered = new ArrayList<>();
        for (Appointment apt : allAppointmentsList) {
            String st = apt.getStatus();
            if (currentTab.equalsIgnoreCase(st)) {
                filtered.add(apt);
            } else if (Appointment.STATUS_CONFIRMED.equalsIgnoreCase(currentTab)
                    && (Appointment.STATUS_CANCEL_REQUESTED.equalsIgnoreCase(st)
                    || Appointment.STATUS_COMPLETED.equalsIgnoreCase(st))) {
                // Nhóm Đã xác nhận gồm lịch đã chốt, đang chờ xác nhận hủy và đã hoàn thành xem phòng
                filtered.add(apt);
            }
        }
        if (Appointment.STATUS_CONFIRMED.equalsIgnoreCase(currentTab)) {
            // Đưa lịch sắp tới / chờ xác nhận hủy lên trên lịch đã xem xong
            filtered.sort((a, b) -> {
                int pa = Appointment.STATUS_COMPLETED.equalsIgnoreCase(a.getStatus()) ? 1 : 0;
                int pb = Appointment.STATUS_COMPLETED.equalsIgnoreCase(b.getStatus()) ? 1 : 0;
                if (pa != pb) return Integer.compare(pa, pb);
                return Long.compare(b.getCreatedAt(), a.getCreatedAt());
            });
        }
        emit(_appointments, filtered);
    }

    public void createAppointment(Appointment appointment) {
        _createAppointmentResult.setValue(Resource.loading());
        appointmentRepository.createAppointment(appointment, new AppointmentRepository.Callback<String>() {
            @Override
            public void onSuccess(String bookingCode) {
                _createAppointmentResult.setValue(Resource.success(bookingCode));
            }

            @Override
            public void onError(String errorMessage) {
                _createAppointmentResult.setValue(Resource.error(errorMessage));
            }
        });
    }

    public void cancelAppointment(String appointmentId) {
        cancelAppointment(appointmentId, "Khách thuê chủ động hủy lịch chờ duyệt");
    }

    public void cancelAppointment(String appointmentId, String reason) {
        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            setErrorMessage("Mã lịch hẹn không hợp lệ.");
            return;
        }
        String cleanId = appointmentId.trim();
        if (!inFlightAppointmentIds.add(cleanId)) return;

        setLoading(true);
        appointmentRepository.cancelAppointment(cleanId, reason, Appointment.ROLE_TENANT, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                inFlightAppointmentIds.remove(cleanId);
                setLoading(false);
                Appointment matched = null;
                for (Appointment apt : allAppointmentsList) {
                    if (cleanId.equals(apt.getId())) {
                        apt.setStatus(Appointment.STATUS_CANCELLED);
                        apt.setCancelReason(reason);
                        apt.setCancelRequestedBy(Appointment.ROLE_TENANT);
                        matched = apt;
                        break;
                    }
                }
                updateCounts();
                applyCurrentFilter();

                if (matched != null && appContext != null) {
                    String shortCode = RentHubDialog.formatShortCode(matched.getBookingCode());
                    String roomTitle = safeStr(matched.getRoomTitle(), "phòng trọ");
                    String dateTime = safeStr(matched.getDateTimeFormatted(), "");
                    String tenantName = safeStr(matched.getTenantName(), "Khách thuê");
                    NotificationHelper.addNotification(
                            appContext,
                            "📅 Đã hủy lịch hẹn " + shortCode,
                            "Bạn đã hủy lịch hẹn xem phòng tại '" + roomTitle + "'."
                    );
                    NotificationHelper.sendRealtimeNotification(
                            appContext,
                            "LANDLORD",
                            matched.getLandlordId(),
                            "⚠️ Khách hủy lịch hẹn xem phòng",
                            tenantName + " vừa hủy lịch hẹn xem phòng " + roomTitle
                                    + (dateTime.isEmpty() ? "" : " (" + dateTime + ")") + ".",
                            "appointment"
                    );
                    setSuccessMessage("Đã hủy lịch hẹn " + shortCode);
                }
            }

            @Override
            public void onError(String errorMessage) {
                inFlightAppointmentIds.remove(cleanId);
                setLoading(false);
                setErrorMessage(errorMessage);
            }
        });
    }

    /**
     * Khách thuê gửi yêu cầu hủy lịch đã xác nhận (bắt buộc trong thời hạn cho phép >= 2 giờ và có lý do).
     */
    public void requestCancelConfirmedAppointment(Appointment appointment, String reason) {
        if (appointment == null) return;
        String appointmentId = appointment.getId() != null ? appointment.getId().trim() : "";
        if (appointmentId.isEmpty()) {
            setErrorMessage("Không tìm thấy mã định danh lịch hẹn trên hệ thống.");
            return;
        }
        long now = System.currentTimeMillis();
        if (!appointment.isWithinCancellationWindow(now)) {
            setErrorMessage(appointment.getCancellationWindowViolationMessage(now));
            return;
        }
        String trimmedReason = reason != null ? reason.trim() : "";
        if (trimmedReason.length() < Appointment.MIN_CANCEL_REASON_LENGTH) {
            setErrorMessage("Vui lòng nhập lý do hủy tối thiểu " + Appointment.MIN_CANCEL_REASON_LENGTH + " ký tự.");
            return;
        }
        if (!inFlightAppointmentIds.add(appointmentId)) return;

        setLoading(true);
        appointmentRepository.requestCancelAppointment(appointmentId, Appointment.ROLE_TENANT, trimmedReason, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                inFlightAppointmentIds.remove(appointmentId);
                setLoading(false);
                for (Appointment apt : allAppointmentsList) {
                    if (appointmentId.equals(apt.getId())) {
                        apt.setStatus(Appointment.STATUS_CANCEL_REQUESTED);
                        apt.setCancelRequestedBy(Appointment.ROLE_TENANT);
                        apt.setCancelReason(trimmedReason);
                        apt.setCancelRequestedAt(System.currentTimeMillis());
                        break;
                    }
                }
                updateCounts();
                applyCurrentFilter();

                String shortCode = RentHubDialog.formatShortCode(appointment.getBookingCode());
                if (appContext != null) {
                    String tenantName = safeStr(appointment.getTenantName(), "Khách thuê");
                    String dateTime = safeStr(appointment.getDateTimeFormatted(), "");
                    NotificationHelper.addNotification(
                            appContext,
                            "⏳ Đã gửi yêu cầu hủy lịch " + shortCode,
                            "Lý do: \"" + trimmedReason + "\". Đang chờ chủ nhà xác nhận hủy."
                    );
                    NotificationHelper.sendRealtimeNotification(
                            appContext,
                            "LANDLORD",
                            appointment.getLandlordId(),
                            "⚠️ Khách yêu cầu hủy lịch đã xác nhận",
                            tenantName + " yêu cầu hủy lịch " + shortCode
                                    + (dateTime.isEmpty() ? "" : " (" + dateTime + ")")
                                    + ". Lý do: \"" + trimmedReason + "\". Vui lòng vào mục Lịch hẹn để xác nhận.",
                            "appointment"
                    );
                }
                setSuccessMessage("Đã gửi yêu cầu hủy lịch " + shortCode + ", chờ chủ nhà xác nhận.");
            }

            @Override
            public void onError(String errorMessage) {
                inFlightAppointmentIds.remove(appointmentId);
                setLoading(false);
                setErrorMessage(errorMessage);
                loadAppointments(); // Đồng bộ lại trạng thái mới nhất từ server nếu UI bị cũ
            }
        });
    }

    /**
     * Phản hồi yêu cầu hủy (approve = true -> đồng ý hủy; approve = false -> từ chối hủy / rút lại yêu cầu, giữ nguyên lịch confirmed).
     */
    public void respondToCancelRequest(Appointment appointment, boolean approve) {
        if (appointment == null) return;
        String appointmentId = appointment.getId() != null ? appointment.getId().trim() : "";
        if (appointmentId.isEmpty()) {
            setErrorMessage("Không tìm thấy mã định danh lịch hẹn trên hệ thống.");
            return;
        }
        if (!inFlightAppointmentIds.add(appointmentId)) return;

        final boolean isWithdraw = !approve && appointment.isCancelRequestedBy(Appointment.ROLE_TENANT);
        setLoading(true);
        appointmentRepository.respondToCancelRequest(appointmentId, Appointment.ROLE_TENANT, approve, new AppointmentRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                inFlightAppointmentIds.remove(appointmentId);
                setLoading(false);
                for (Appointment apt : allAppointmentsList) {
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
                updateCounts();
                applyCurrentFilter();

                String shortCode = RentHubDialog.formatShortCode(appointment.getBookingCode());
                String roomTitle = safeStr(appointment.getRoomTitle(), "phòng trọ");
                String dateTime = safeStr(appointment.getDateTimeFormatted(), "");

                if (appContext != null) {
                    if (approve) {
                        NotificationHelper.addNotification(
                                appContext,
                                "📅 Đã xác nhận hủy lịch " + shortCode,
                                "Bạn đã đồng ý yêu cầu hủy lịch hẹn xem phòng '" + roomTitle + "'."
                        );
                        NotificationHelper.sendRealtimeNotification(
                                appContext,
                                "LANDLORD",
                                appointment.getLandlordId(),
                                "✅ Khách đã đồng ý hủy lịch " + shortCode,
                                "Khách thuê đã xác nhận đồng ý hủy lịch xem phòng " + roomTitle
                                        + (dateTime.isEmpty() ? "" : " (" + dateTime + ")") + ".",
                                "appointment"
                        );
                    } else {
                        String notifTitle = isWithdraw
                                ? "🔄 Khách rút lại yêu cầu hủy lịch " + shortCode
                                : "📅 Khách muốn giữ nguyên lịch hẹn " + shortCode;
                        String notifBody = isWithdraw
                                ? "Khách thuê đã rút lại yêu cầu hủy và sẽ tới xem phòng theo đúng lịch " + dateTime + "."
                                : "Khách thuê đã từ chối yêu cầu hủy lịch " + dateTime + ". Vui lòng gọi trao đổi trực tiếp nếu cần đổi giờ.";
                        NotificationHelper.sendRealtimeNotification(
                                appContext,
                                "LANDLORD",
                                appointment.getLandlordId(),
                                notifTitle,
                                notifBody,
                                "appointment"
                        );
                    }
                }
                setSuccessMessage(approve
                        ? "Đã xác nhận hủy lịch hẹn " + shortCode
                        : (isWithdraw ? "Đã rút lại yêu cầu hủy lịch." : "Đã giữ nguyên lịch hẹn " + shortCode));
            }

            @Override
            public void onError(String errorMessage) {
                inFlightAppointmentIds.remove(appointmentId);
                setLoading(false);
                setErrorMessage(errorMessage);
                loadAppointments(); // Đồng bộ lại trạng thái mới nhất từ server nếu UI bị cũ
            }
        });
    }

    private String safeStr(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
    }
}
