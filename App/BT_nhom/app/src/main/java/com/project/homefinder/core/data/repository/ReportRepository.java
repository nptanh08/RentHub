package com.project.homefinder.core.data.repository;

import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.core.data.model.ViolationReport;

import java.util.List;

public interface ReportRepository {

    interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    /**
     * Khách thuê gửi báo cáo tin đăng vi phạm lên Firestore collection "reports".
     * Chặn báo cáo phòng của chính mình và chặn gửi trùng khi đã có báo cáo PENDING.
     */
    void submitReport(ViolationReport report, Callback<String> callback);

    /**
     * Lắng nghe Realtime danh sách báo cáo vi phạm thuộc riêng một chủ trọ (lọc chặt theo landlordId).
     */
    ListenerRegistration observeReportsByLandlord(String landlordId, Callback<List<ViolationReport>> callback);

    /**
     * Lắng nghe Realtime toàn bộ báo cáo vi phạm cho vai trò Quản trị viên (Admin).
     */
    ListenerRegistration observeAllReports(Callback<List<ViolationReport>> callback);

    /**
     * Sau khi Chủ trọ chỉnh sửa tin khắc phục vi phạm:
     * - Báo cáo HIDDEN_ROOM -> LANDLORD_FIXED (chờ Admin duyệt mở lại phòng).
     * - Báo cáo RESOLVED_WARNED -> RESOLVED_CLOSED (đã khắc phục xong, tự ẩn cảnh báo đỏ).
     */
    void markReportsAsFixedByLandlord(String roomId, String landlordId, Callback<Void> callback);
}
