package com.project.homefinder;

import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.model.ViolationReport;
import com.project.homefinder.core.data.repository.ReportRepository;
import com.project.homefinder.core.data.repository.ReportRepositoryImpl;
import com.project.homefinder.feature.auth.login.LoginFragment;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử:
 * 1. Báo cáo tin đăng vi phạm (Khách thuê gửi -> Admin xác minh -> Chủ trọ theo dõi tin bị báo cáo).
 * 2. Chặn Chủ trọ tự đặt lịch xem phòng của chính mình / vai trò Chủ trọ không thể đặt lịch.
 */
public class ViolationReportAndLandlordBookingGuardTest {

    private ReportRepository reportRepository;

    @Before
    public void setUp() {
        reportRepository = new ReportRepositoryImpl(null);
    }

    @Test
    public void testViolationReportModel_statusHelpersAndLabels() {
        ViolationReport report = new ViolationReport();
        assertEquals(ViolationReport.STATUS_PENDING, report.getStatus());
        assertTrue(report.isPending());
        assertTrue(report.isActionRequiredForLandlord());
        assertTrue(report.getStatusDisplayLabel().contains("chờ Admin"));

        report.setStatus(ViolationReport.STATUS_RESOLVED_WARNED);
        assertFalse(report.isPending());
        assertTrue(report.isActionRequiredForLandlord());
        assertTrue(report.getStatusDisplayLabel().contains("cảnh cáo"));

        report.setStatus(ViolationReport.STATUS_HIDDEN_ROOM);
        assertTrue(report.isActionRequiredForLandlord());
        assertFalse(report.isClosedOrDismissed());
        assertTrue(report.getStatusDisplayLabel().contains("tạm ẩn"));

        report.setStatus(ViolationReport.STATUS_LANDLORD_FIXED);
        assertFalse(report.isPending());
        assertFalse(report.isActionRequiredForLandlord());
        assertFalse(report.isClosedOrDismissed());
        assertTrue(report.getStatusDisplayLabel().contains("Đã sửa tin"));

        report.setStatus(ViolationReport.STATUS_RESOLVED_CLOSED);
        assertFalse(report.isActionRequiredForLandlord());
        assertTrue(report.isClosedOrDismissed());
        assertTrue(report.getStatusDisplayLabel().contains("khắc phục xong"));

        report.setStatus(ViolationReport.STATUS_DISMISSED);
        assertFalse(report.isActionRequiredForLandlord());
        assertTrue(report.isClosedOrDismissed());
        assertTrue(report.getStatusDisplayLabel().contains("Bác bỏ"));

        // Kiểm tra alias legacy RESOLVED_HIDDEN
        report.setStatus("RESOLVED_HIDDEN");
        assertTrue(report.isHiddenRoomStatus());
        assertTrue(report.isActionRequiredForLandlord());
        assertFalse(report.isClosedOrDismissed());
        assertTrue(report.getStatusDisplayLabel().contains("tạm ẩn"));
    }

    @Test
    public void testViolationReportModel_emptyTargetRoomIdFallsBackToRoomId() {
        ViolationReport report = new ViolationReport();
        report.setTargetRoomId("   ");
        report.setRoomId(" room_legacy_99 ");
        assertEquals("room_legacy_99", report.getTargetRoomId());
        assertEquals("room_legacy_99", report.getRoomId());

        ViolationReport report2 = new ViolationReport();
        report2.setTargetRoomId(" room_primary_42 ");
        report2.setRoomId("");
        assertEquals("room_primary_42", report2.getTargetRoomId());
        assertEquals("room_primary_42", report2.getRoomId());
    }

    @Test
    public void testMarkReportsAsFixedByLandlord_safeWhenFirestoreUnavailable() {
        AtomicReference<Boolean> completed = new AtomicReference<>(false);
        reportRepository.markReportsAsFixedByLandlord("room_101", "landlord_01", new ReportRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                completed.set(true);
            }

            @Override
            public void onError(String errorMessage) {
                completed.set(false);
            }
        });
        assertTrue("Khi Firestore chưa khởi tạo vẫn phải trả về onSuccess an toàn", completed.get());
    }

    @Test
    public void testSubmitReport_blocksSelfReportAndShortReason() {
        ViolationReport selfReport = new ViolationReport();
        selfReport.setTargetRoomId("room_101");
        selfReport.setLandlordId("uid_landlord_1");
        selfReport.setReporterId("uid_landlord_1");
        selfReport.setReportCategory(ViolationReport.CATEGORIES[0]);
        selfReport.setReportReason("Tự báo cáo phòng của mình để kiểm tra chặn lỗi");

        AtomicReference<String> errorRef = new AtomicReference<>();
        reportRepository.submitReport(selfReport, new ReportRepository.Callback<String>() {
            @Override
            public void onSuccess(String result) {}

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage);
            }
        });
        assertNotNull("Không được phép tự báo cáo phòng của chính mình", errorRef.get());
        assertTrue(errorRef.get().contains("chính mình"));

        // Lý do quá ngắn (< 10 ký tự)
        ViolationReport shortReason = new ViolationReport();
        shortReason.setTargetRoomId("room_101");
        shortReason.setLandlordId("uid_landlord_1");
        shortReason.setReporterId("uid_tenant_1");
        shortReason.setReportCategory(ViolationReport.CATEGORIES[1]);
        shortReason.setReportReason("Sai giá");

        errorRef.set(null);
        reportRepository.submitReport(shortReason, new ReportRepository.Callback<String>() {
            @Override
            public void onSuccess(String result) {}

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage);
            }
        });
        assertNotNull("Lý do ngắn dưới 10 ký tự phải bị chặn", errorRef.get());
        assertTrue(errorRef.get().contains("10 ký tự"));
    }

    @Test
    public void testObserveReports_isolatedAndSafeWhenFirestoreUnavailable() {
        AtomicReference<List<ViolationReport>> landlordReports = new AtomicReference<>();
        ListenerRegistration reg1 = reportRepository.observeReportsByLandlord(
                "landlord_01",
                new ReportRepository.Callback<List<ViolationReport>>() {
                    @Override
                    public void onSuccess(List<ViolationReport> result) {
                        landlordReports.set(result);
                    }

                    @Override
                    public void onError(String errorMessage) {}
                });
        assertNull(reg1);
        assertNotNull(landlordReports.get());
        assertEquals(0, landlordReports.get().size());

        AtomicReference<List<ViolationReport>> allReports = new AtomicReference<>();
        ListenerRegistration reg2 = reportRepository.observeAllReports(new ReportRepository.Callback<List<ViolationReport>>() {
            @Override
            public void onSuccess(List<ViolationReport> result) {
                allReports.set(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });
        assertNull(reg2);
        assertNotNull(allReports.get());
        assertEquals(0, allReports.get().size());
    }

    @Test
    public void testLandlordRoleDetection_preventsBookingOwnRooms() {
        User landlord = new User();
        landlord.setUserId("landlord_abc");
        landlord.setRole(User.ROLE_LANDLORD);
        assertTrue("Tài khoản Chủ trọ phải bị nhận diện để chặn đặt lịch", LoginFragment.isLandlordUser(landlord));

        User tenant = new User();
        tenant.setUserId("tenant_xyz");
        tenant.setRole(User.ROLE_TENANT);
        assertFalse("Tài khoản Khách thuê phải được phép đặt lịch", LoginFragment.isLandlordUser(tenant));
    }
}
