package com.project.homefinder.feature.landlord.rooms;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.ViolationReport;
import com.project.homefinder.core.util.RentHubDialog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Hộp thoại hiển thị mục "Tin bị báo cáo" dành riêng cho Chủ trọ (dữ liệu Realtime từ Firestore).
 * Tách rõ 2 khu vực: "Đang cần xử lý / Chờ xác minh" và "Lịch sử đã xử lý / Đã khắc phục"
 * để tin đã khắc phục xong không còn treo cảnh báo đỏ vĩnh viễn.
 */
public final class LandlordReportedListingsDialog {

    public interface OnEditReportedRoomListener {
        void onEditRoom(@NonNull Room room);
    }

    private LandlordReportedListingsDialog() {}

    public static void show(@NonNull Context context,
                            @Nullable List<ViolationReport> reports,
                            @Nullable List<Room> landlordRooms,
                            @Nullable OnEditReportedRoomListener editListener) {
        if (reports == null || reports.isEmpty()) {
            RentHubDialog.builder(context)
                    .setTheme(RentHubDialog.THEME_SUCCESS)
                    .setIcon("🛡️")
                    .setTitle("Tin bị báo cáo (0)")
                    .setSubtitle("Hiện chưa có tin đăng nào của bạn bị khách thuê báo cáo vi phạm. Hãy tiếp tục duy trì thông tin minh bạch và hình ảnh đúng thực tế!")
                    .addInfoRow("Trạng thái tài khoản", "Tốt • 0 báo cáo vi phạm", true)
                    .setPrimaryButton("Đã hiểu", null)
                    .show();
            return;
        }

        List<ViolationReport> activeReports = new ArrayList<>();
        List<ViolationReport> historyReports = new ArrayList<>();
        int actionRequiredCount = 0;
        int warnedOrHiddenCount = 0;
        int waitingReapprovalCount = 0;

        for (ViolationReport r : reports) {
            if (r == null) continue;
            if (r.isClosedOrDismissed()) {
                historyReports.add(r);
            } else {
                activeReports.add(r);
                if (r.isActionRequiredForLandlord()) {
                    actionRequiredCount++;
                }
                if (ViolationReport.STATUS_RESOLVED_WARNED.equalsIgnoreCase(r.getStatus())
                        || r.isHiddenRoomStatus()) {
                    warnedOrHiddenCount++;
                } else if (ViolationReport.STATUS_LANDLORD_FIXED.equalsIgnoreCase(r.getStatus())) {
                    waitingReapprovalCount++;
                }
            }
        }

        float density = context.getResources().getDisplayMetrics().density;
        LinearLayout listContainer = new LinearLayout(context);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm - dd/MM/yyyy", Locale.getDefault());
        final android.app.Dialog[] dialogRef = new android.app.Dialog[1];

        // Khu vực 1: Đang cần xử lý / Chờ xác minh
        addSectionHeader(context, listContainer, density,
                "🔔 Đang cần xử lý / Chờ xác minh (" + activeReports.size() + ")", false);

        if (activeReports.isEmpty()) {
            TextView tvClear = new TextView(context);
            tvClear.setText("✅ Hiện không có báo cáo vi phạm nào cần bạn xử lý. Tất cả phản ánh trước đó đã được khắc phục hoặc xác minh xong.");
            tvClear.setTextColor(Color.parseColor("#2E7D32"));
            tvClear.setTextSize(12f);
            int pad = (int) (12 * density);
            tvClear.setPadding(pad, pad, pad, pad);
            GradientDrawable clearBg = new GradientDrawable();
            clearBg.setCornerRadius(10 * density);
            clearBg.setColor(Color.parseColor("#E8F5E9"));
            clearBg.setStroke((int) Math.max(1, density), Color.parseColor("#A5D6A7"));
            tvClear.setBackground(clearBg);
            LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clearLp.bottomMargin = (int) (12 * density);
            tvClear.setLayoutParams(clearLp);
            listContainer.addView(tvClear);
        } else {
            for (ViolationReport report : activeReports) {
                listContainer.addView(buildReportCard(context, report, landlordRooms, editListener, dialogRef, sdf, density));
            }
        }

        // Khu vực 2: Lịch sử đã xử lý / Đã khắc phục
        if (!historyReports.isEmpty()) {
            addSectionHeader(context, listContainer, density,
                    "📁 Lịch sử đã xử lý / Đã khắc phục (" + historyReports.size() + ")", true);
            for (ViolationReport report : historyReports) {
                listContainer.addView(buildReportCard(context, report, landlordRooms, editListener, dialogRef, sdf, density));
            }
        }

        String subtitle;
        if (actionRequiredCount > 0) {
            subtitle = "Bạn có " + actionRequiredCount + " báo cáo cần chú ý / khắc phục"
                    + (waitingReapprovalCount > 0 ? (", " + waitingReapprovalCount + " tin đã sửa chờ duyệt lại") : "")
                    + (historyReports.isEmpty() ? "." : (" và " + historyReports.size() + " mục trong lịch sử."));
        } else if (waitingReapprovalCount > 0) {
            subtitle = "Bạn có " + waitingReapprovalCount + " tin đã chỉnh sửa và đang chờ Admin duyệt mở lại"
                    + (historyReports.isEmpty() ? "." : (" (" + historyReports.size() + " mục đã hoàn tất trong lịch sử)."));
        } else {
            subtitle = "Không còn vi phạm nào đang mở! Có " + historyReports.size()
                    + " phản ánh đã được xử lý/khắc phục xong lưu trong lịch sử.";
        }

        int theme;
        if (warnedOrHiddenCount > 0) {
            theme = RentHubDialog.THEME_DANGER;
        } else if (actionRequiredCount > 0 || waitingReapprovalCount > 0) {
            theme = RentHubDialog.THEME_WARNING;
        } else {
            theme = RentHubDialog.THEME_SUCCESS;
        }

        dialogRef[0] = RentHubDialog.builder(context)
                .setTheme(theme)
                .setIcon(actionRequiredCount > 0 ? "🚩" : (waitingReapprovalCount > 0 ? "🔄" : "🛡️"))
                .setTitle("Tin bị báo cáo (" + actionRequiredCount + " cần xử lý)")
                .setSubtitle(subtitle)
                .setCustomView(listContainer)
                .setPrimaryButton("Đóng", null)
                .show();
    }

    private static void addSectionHeader(@NonNull Context context,
                                         @NonNull LinearLayout container,
                                         float density,
                                         @NonNull String title,
                                         boolean topSpacing) {
        TextView header = new TextView(context);
        header.setText(title);
        header.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
        header.setTextSize(12.5f);
        header.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topSpacing ? (int) (8 * density) : 0;
        lp.bottomMargin = (int) (8 * density);
        header.setLayoutParams(lp);
        container.addView(header);
    }

    @NonNull
    private static View buildReportCard(@NonNull Context context,
                                        @NonNull ViolationReport report,
                                        @Nullable List<Room> landlordRooms,
                                        @Nullable OnEditReportedRoomListener editListener,
                                        @NonNull android.app.Dialog[] dialogRef,
                                        @NonNull SimpleDateFormat sdf,
                                        float density) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (12 * density);
        card.setPadding(pad, pad, pad, pad);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(12 * density);
        int bgColor;
        int strokeColor;
        int badgeTextColor;
        String st = report.getStatus();
        if (report.isHiddenRoomStatus()) {
            bgColor = Color.parseColor("#FFEBEE");
            strokeColor = Color.parseColor("#EF9A9A");
            badgeTextColor = Color.parseColor("#C62828");
        } else if (ViolationReport.STATUS_RESOLVED_WARNED.equalsIgnoreCase(st)) {
            bgColor = Color.parseColor("#FFF3E0");
            strokeColor = Color.parseColor("#FFCC80");
            badgeTextColor = Color.parseColor("#E65100");
        } else if (ViolationReport.STATUS_LANDLORD_FIXED.equalsIgnoreCase(st)) {
            bgColor = Color.parseColor("#E1F5FE");
            strokeColor = Color.parseColor("#81D4FA");
            badgeTextColor = Color.parseColor("#0277BD");
        } else if (ViolationReport.STATUS_RESOLVED_CLOSED.equalsIgnoreCase(st)
                || ViolationReport.STATUS_DISMISSED.equalsIgnoreCase(st)) {
            bgColor = Color.parseColor("#E8F5E9");
            strokeColor = Color.parseColor("#A5D6A7");
            badgeTextColor = Color.parseColor("#2E7D32");
        } else {
            bgColor = Color.parseColor("#FFF8E1");
            strokeColor = Color.parseColor("#FFE082");
            badgeTextColor = Color.parseColor("#E65100");
        }
        cardBg.setColor(bgColor);
        cardBg.setStroke((int) Math.max(1, density), strokeColor);
        card.setBackground(cardBg);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = (int) (10 * density);
        card.setLayoutParams(cardLp);

        // Tiêu đề phòng
        String roomLabel = (!report.getRoomCode().isEmpty() ? report.getRoomCode() + " • " : "")
                + (!report.getRoomTitle().isEmpty() ? report.getRoomTitle() : "Phòng trọ");
        TextView tvTitle = new TextView(context);
        tvTitle.setText("🏠 " + roomLabel);
        tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
        tvTitle.setTextSize(13f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        card.addView(tvTitle);

        // Trạng thái xác minh từ Admin
        TextView tvStatus = new TextView(context);
        tvStatus.setText(report.getStatusDisplayLabel());
        tvStatus.setTextColor(badgeTextColor);
        tvStatus.setTextSize(12f);
        tvStatus.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = (int) (3 * density);
        tvStatus.setLayoutParams(stLp);
        card.addView(tvStatus);

        // Loại vi phạm & lý do phản ánh
        TextView tvCategory = new TextView(context);
        tvCategory.setText("Loại vi phạm: " + (report.getReportCategory().isEmpty() ? "Không rõ" : report.getReportCategory()));
        tvCategory.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        tvCategory.setTextSize(12f);
        LinearLayout.LayoutParams catLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        catLp.topMargin = (int) (4 * density);
        tvCategory.setLayoutParams(catLp);
        card.addView(tvCategory);

        TextView tvReason = new TextView(context);
        tvReason.setText("Phản ánh: \"" + report.getReportReason() + "\"");
        tvReason.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
        tvReason.setTextSize(12f);
        LinearLayout.LayoutParams rsnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rsnLp.topMargin = (int) (2 * density);
        tvReason.setLayoutParams(rsnLp);
        card.addView(tvReason);

        if (!report.getAdminNotes().isEmpty()) {
            TextView tvAdminNote = new TextView(context);
            tvAdminNote.setText("Ghi chú Admin: " + report.getAdminNotes());
            tvAdminNote.setTextColor(badgeTextColor);
            tvAdminNote.setTextSize(11.5f);
            tvAdminNote.setTypeface(null, Typeface.ITALIC);
            LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            noteLp.topMargin = (int) (4 * density);
            tvAdminNote.setLayoutParams(noteLp);
            card.addView(tvAdminNote);
        }

        if (report.getCreatedAt() > 0) {
            TextView tvTime = new TextView(context);
            tvTime.setText("Thời gian báo cáo: " + sdf.format(new Date(report.getCreatedAt())));
            tvTime.setTextColor(ContextCompat.getColor(context, R.color.text_hint));
            tvTime.setTextSize(11f);
            LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            timeLp.topMargin = (int) (4 * density);
            tvTime.setLayoutParams(timeLp);
            card.addView(tvTime);
        }

        // Chỉ hiển thị nút Sửa tin khi báo cáo đang cần Chủ trọ hành động (PENDING / RESOLVED_WARNED / HIDDEN_ROOM)
        Room matchedRoom = findMatchingRoom(landlordRooms, report.getTargetRoomId());
        if (matchedRoom != null && editListener != null && report.isActionRequiredForLandlord()) {
            TextView btnEdit = new TextView(context);
            btnEdit.setText("✏️ Sửa tin phòng này ngay");
            btnEdit.setTextColor(Color.WHITE);
            btnEdit.setTextSize(12f);
            btnEdit.setTypeface(null, Typeface.BOLD);
            btnEdit.setPadding((int) (12 * density), (int) (7 * density), (int) (12 * density), (int) (7 * density));
            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setCornerRadius(8 * density);
            btnBg.setColor(ContextCompat.getColor(context, R.color.primary));
            btnEdit.setBackground(btnBg);
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            btnLp.topMargin = (int) (8 * density);
            btnEdit.setLayoutParams(btnLp);
            btnEdit.setOnClickListener(v -> {
                if (dialogRef[0] != null && dialogRef[0].isShowing()) {
                    dialogRef[0].dismiss();
                }
                editListener.onEditRoom(matchedRoom);
            });
            card.addView(btnEdit);
        }

        return card;
    }

    @Nullable
    private static Room findMatchingRoom(@Nullable List<Room> rooms, @Nullable String roomId) {
        if (rooms == null || roomId == null || roomId.trim().isEmpty()) return null;
        String target = roomId.trim();
        for (Room r : rooms) {
            if (r != null && target.equals(r.getId())) {
                return r;
            }
        }
        return null;
    }
}
