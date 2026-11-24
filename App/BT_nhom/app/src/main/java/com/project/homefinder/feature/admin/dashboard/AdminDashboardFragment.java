package com.project.homefinder.feature.admin.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.model.ViolationReport;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.ReportRepository;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentAdminDashboardBinding;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AdminDashboardFragment extends Fragment {

    @Inject
    AuthRepository authRepository;

    @Inject
    FirebaseFirestore firestore;

    @Inject
    ReportRepository reportRepository;

    private FragmentAdminDashboardBinding binding;
    private int totalUsersCount = 0;
    private int tenantUsersCount = 0;
    private int landlordUsersCount = 0;
    private int totalRoomsCount = 0;
    private int pendingRoomsCount = 0;
    private int pendingReportsCount = 0;
    private final List<ViolationReport> realtimeReports = new ArrayList<>();
    private ListenerRegistration reportsListenerRegistration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initAdminData();
        fetchRealAdminStatsFromFirestore();
        setupClickListeners();
        setupOnBackPressed();
    }

    private void setupOnBackPressed() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        confirmLogout();
                    }
                });
    }

    private void initAdminData() {
        User user = authRepository.getCurrentUserSession();
        if (user != null) {
            binding.tvAdminName.setText(user.getFullName() != null && !user.getFullName().isEmpty() ? user.getFullName() : "Quản Trị Viên");
            binding.tvAdminEmail.setText(user.getEmail() != null ? user.getEmail() : "");
        }
    }

    private void fetchRealAdminStatsFromFirestore() {
        if (firestore == null) return;

        firestore.collection("users").get().addOnSuccessListener(snap -> {
            if (!isAdded() || snap == null) return;
            totalUsersCount = snap.size();
            int t = 0, l = 0;
            for (DocumentSnapshot d : snap.getDocuments()) {
                String role = d.getString("role");
                if ("LANDLORD".equalsIgnoreCase(role)) l++;
                else if (!"ADMIN".equalsIgnoreCase(role)) t++;
            }
            tenantUsersCount = t;
            landlordUsersCount = l;
        });

        firestore.collection("rooms").get().addOnSuccessListener(snap -> {
            if (!isAdded() || snap == null) return;
            totalRoomsCount = snap.size();
            int pending = 0;
            for (DocumentSnapshot d : snap.getDocuments()) {
                Room r = d.toObject(Room.class);
                if (r != null && "PENDING_REVIEW".equalsIgnoreCase(r.getModerationStatus())) {
                    pending++;
                }
            }
            pendingRoomsCount = pending;
        });

        if (reportsListenerRegistration != null) {
            reportsListenerRegistration.remove();
            reportsListenerRegistration = null;
        }
        if (reportRepository != null) {
            reportsListenerRegistration = reportRepository.observeAllReports(new ReportRepository.Callback<List<ViolationReport>>() {
                @Override
                public void onSuccess(List<ViolationReport> result) {
                    if (!isAdded()) return;
                    realtimeReports.clear();
                    int pending = 0;
                    if (result != null) {
                        realtimeReports.addAll(result);
                        for (ViolationReport r : result) {
                            if (r != null && r.isPending()) pending++;
                        }
                    }
                    pendingReportsCount = pending;
                }

                @Override
                public void onError(String errorMessage) {
                    if (reportsListenerRegistration != null) {
                        reportsListenerRegistration.remove();
                        reportsListenerRegistration = null;
                    }
                }
            });
        }
    }

    private void setupClickListeners() {
        binding.btnQuickLogout.setOnClickListener(v -> confirmLogout());
        binding.btnAdminLogout.setOnClickListener(v -> confirmLogout());

        binding.itemReviewRooms.setOnClickListener(v -> {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("📋")
                    .setTitle(getString(R.string.admin_action_review_rooms))
                    .setSubtitle("Dữ liệu thực tế từ Firebase: Hiện có " + pendingRoomsCount + " bài đăng đang chờ kiểm duyệt trong tổng số " + totalRoomsCount + " phòng. Vui lòng sử dụng Web Admin Portal để phê duyệt chi tiết.")
                    .setPrimaryButton(getString(R.string.btn_agree), null)
                    .show();
        });

        binding.itemManageUsers.setOnClickListener(v -> {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("👥")
                    .setTitle(getString(R.string.admin_action_manage_users))
                    .setSubtitle("Dữ liệu thực tế từ Firebase: Hệ thống hiện có " + totalUsersCount + " người dùng (" + tenantUsersCount + " Khách thuê và " + landlordUsersCount + " Chủ trọ).")
                    .setPrimaryButton(getString(R.string.btn_agree), null)
                    .show();
        });

        binding.itemManageReports.setOnClickListener(v -> {
            RentHubDialog.Builder builder = RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_DANGER)
                    .setIcon("🚩")
                    .setTitle(getString(R.string.admin_action_manage_reports))
                    .setSubtitle("Đồng bộ Realtime Firebase: Hiện có " + pendingReportsCount
                            + " báo cáo đang chờ xác minh trong tổng số " + realtimeReports.size()
                            + " báo cáo. Vui lòng dùng Web Admin Portal để cảnh cáo hoặc ẩn bài đăng.");
            int shown = 0;
            for (ViolationReport r : realtimeReports) {
                if (shown >= 5) break;
                String label = (!r.getRoomCode().isEmpty() ? r.getRoomCode() + " • " : "")
                        + (!r.getRoomTitle().isEmpty() ? r.getRoomTitle() : "Phòng trọ");
                String val = r.getReportCategory() + " (" + r.getStatusDisplayLabel() + ")";
                builder.addInfoRow(label, val, r.isPending());
                shown++;
            }
            builder.setPrimaryButton(getString(R.string.btn_agree), null).show();
        });

        binding.itemSystemSettings.setOnClickListener(v -> {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("⚙️")
                    .setTitle(getString(R.string.admin_action_system_settings))
                    .setSubtitle("Kết nối trực tiếp Firebase Cloud Firestore (renthub-d1cd0). Quản trị toàn diện qua RentHub Web Admin Portal.")
                    .setPrimaryButton(getString(R.string.btn_agree), null)
                    .show();
        });
    }

    private void confirmLogout() {
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("🚪")
                .setTitle(getString(R.string.admin_btn_logout))
                .setSubtitle(getString(R.string.admin_logout_confirm_msg))
                .setPrimaryButton(getString(R.string.landlord_profile_logout_btn_confirm), dialog -> {
                    authRepository.logout();
                    try {
                        NavController navController = Navigation.findNavController(requireView());
                        navController.navigate(R.id.action_admin_to_login);
                    } catch (Exception e) {
                        requireActivity().finish();
                    }
                })
                .setSecondaryButton(getString(R.string.landlord_profile_logout_btn_cancel), null)
                .show();
    }

    @Override
    public void onDestroyView() {
        if (reportsListenerRegistration != null) {
            reportsListenerRegistration.remove();
            reportsListenerRegistration = null;
        }
        super.onDestroyView();
        binding = null;
    }
}

