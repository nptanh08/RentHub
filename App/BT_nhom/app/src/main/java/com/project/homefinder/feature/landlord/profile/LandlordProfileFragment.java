package com.project.homefinder.feature.landlord.profile;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.util.QrCodeGenerator;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentLandlordProfileBinding;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LandlordProfileFragment extends Fragment {

    private static final String PREFS_NAME = "renthub_prefs";
    private static final String KEY_THEME_IDX = "key_theme_idx";
    private static final String KEY_LANGUAGE_IDX = "key_language_idx";

    private FragmentLandlordProfileBinding binding;
    private LandlordProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLandlordProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(LandlordProfileViewModel.class);

        setupBottomNavigation();
        setupClickListeners();
        setupOnBackPressed();
        observeViewModel();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadProfileData();
        }
    }

    private void setupOnBackPressed() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        try {
                            NavController navController = Navigation.findNavController(requireView());
                            navController.navigate(R.id.action_landlord_profile_to_dashboard);
                        } catch (Exception e) {
                            requireActivity().finish();
                        }
                    }
                });
    }

    private void setupBottomNavigation() {
        binding.navTabDashboard.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_profile_to_dashboard);
            } catch (Exception e) {
                // Ignore navigation error
            }
        });

        binding.navTabMyRooms.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_profile_to_rooms);
            } catch (Exception e) {
                // Ignore navigation error
            }
        });

        binding.navTabAppointments.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_profile_to_appointments);
            } catch (Exception e) {
                // Ignore navigation error
            }
        });

        binding.navTabProfile.setOnClickListener(v -> {
            // Already on Profile
        });
    }

    private void setupClickListeners() {
        // Notifications in Header
        binding.btnHeaderNotifications.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_profile_to_notifications);
            } catch (Exception e) {
                showToast(getString(R.string.landlord_appointments));
            }
        });

        // QR Code Dialog (Actual QR Code Bitmap)
        binding.btnQrCode.setOnClickListener(v -> {
            User u = viewModel.getCurrentUser().getValue();
            if (u == null || u.getUserId() == null || u.getUserId().trim().isEmpty()) {
                Toast.makeText(requireContext(), "Chưa tải được thông tin tài khoản", Toast.LENGTH_SHORT).show();
                return;
            }
            String ownerName = u.getFullName() != null && !u.getFullName().isEmpty()
                    ? u.getFullName() : "Chủ cơ sở";
            String code = u.getUserId().trim();
            boolean isVerifiedAccount = u.isVerified() || u.isGuaranteeSigned();

            // Sinh mã QR Code Bitmap chuẩn nét từ QrCodeGenerator
            int qrSizePx = (int) (180 * getResources().getDisplayMetrics().density);
            Bitmap qrBitmap = QrCodeGenerator.generateQrBitmap("renthub://landlord/" + code, qrSizePx);

            // Container hiển thị mã QR
            LinearLayout qrContainer = new LinearLayout(requireContext());
            qrContainer.setOrientation(LinearLayout.VERTICAL);
            qrContainer.setGravity(Gravity.CENTER);
            float density = getResources().getDisplayMetrics().density;
            int pad = (int) (8 * density);
            qrContainer.setPadding(pad, 0, pad, pad);

            androidx.cardview.widget.CardView cardView = new androidx.cardview.widget.CardView(requireContext());
            cardView.setRadius(16 * density);
            cardView.setCardElevation(3 * density);
            cardView.setUseCompatPadding(true);

            ImageView ivQr = new ImageView(requireContext());
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(qrSizePx, qrSizePx);
            ivLp.gravity = Gravity.CENTER;
            ivQr.setLayoutParams(ivLp);
            ivQr.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (qrBitmap != null) {
                ivQr.setImageBitmap(qrBitmap);
            }
            cardView.addView(ivQr);
            qrContainer.addView(cardView);

            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("📲")
                    .setTitle(getString(R.string.landlord_profile_qr_dialog_title))
                    .setSubtitle("Mã QR định danh số của " + ownerName + ". Khách thuê có thể quét mã này để xem hồ sơ chủ trọ và danh sách phòng trọ.")
                    .setCustomView(qrContainer)
                    .addInfoRow("Chủ cơ sở", isVerifiedAccount ? (ownerName + " (Đã xác minh ✓)") : ownerName, false)
                    .addInfoRow("Mã định danh", code, true)
                    .addInfoRow("Trạng thái", isVerifiedAccount ? "Đã xác minh Bảo lãnh RentHub" : "Chưa xác minh bảo lãnh", false)
                    .setPrimaryButton("Chia sẻ mã", dialog -> {
                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("text/plain");
                        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Mã định danh Chủ trọ RentHub");
                        shareIntent.putExtra(Intent.EXTRA_TEXT, "Mã định danh Chủ trọ RentHub của " + ownerName + ": " + code + ". Quét để kiểm tra hợp đồng và tin phòng chính chủ!");
                        startActivity(Intent.createChooser(shareIntent, "Chia sẻ mã định danh"));
                    })
                    .setSecondaryButton(getString(R.string.btn_agree), null)
                    .show();
        });

        // Camera Update Photo & Avatars -> Open EditProfileActivity
        View.OnClickListener avatarListener = v -> {
            Intent intent = new Intent(requireContext(), com.project.homefinder.feature.tenant.profile.EditProfileActivity.class);
            startActivity(intent);
        };
        binding.btnCamera.setOnClickListener(avatarListener);
        binding.ivAvatar.setOnClickListener(avatarListener);
        binding.ivHeaderAvatar.setOnClickListener(avatarListener);

        // Stats Clicks
        binding.tvStatRooms.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_profile_to_rooms);
            } catch (Exception ignored) {}
        });
        binding.tvStatRating.setOnClickListener(v -> {
            String score = viewModel.getRatingScore().getValue();
            String reviewsText = viewModel.getRatingReviewsCount().getValue();
            boolean hasReviews = reviewsText != null && !reviewsText.startsWith("0");

            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("⭐")
                    .setTitle(hasReviews ? ("Đánh giá tín nhiệm " + score + " / 5.0") : "Đánh giá tín nhiệm")
                    .setSubtitle(hasReviews
                            ? ("Tổng hợp từ " + reviewsText + " thực tế của khách thuê trên các phòng của bạn.")
                            : "Chưa có lượt đánh giá nào từ khách thuê. Điểm số sẽ tự động cập nhật khi khách gửi đánh giá trên Firebase.")
                    .addInfoRow("Điểm trung bình", (score != null ? score : "0.0") + " ★", false)
                    .addInfoRow("Lượt nhận xét", reviewsText != null ? reviewsText : "0 nhận xét", false)
                    .setPrimaryButton("Đã hiểu", null)
                    .show();
        });

        // Trust Banner - Giải thích chính sách & Ký kết điện tử
        binding.llTrustBanner.setOnClickListener(v -> handleTrustBannerClick());
        binding.llVerifiedPill.setOnClickListener(v -> handleTrustBannerClick());

        // Item 1: Personal Info -> Mở EditProfileActivity để sửa thông tin
        binding.itemPersonalInfo.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), com.project.homefinder.feature.tenant.profile.EditProfileActivity.class);
            startActivity(intent);
        });

        // Item 2: KYC (Xem & Cập nhật thông tin thực tế)
        binding.itemKyc.setOnClickListener(v -> showKycDialog());

        // Item 3: Locations (Đồng bộ theo dữ liệu phòng thực tế của chủ trọ)
        binding.itemLocations.setOnClickListener(v -> {
            List<Room> rooms = viewModel.getLandlordRooms().getValue();
            RentHubDialog.Builder dialogBuilder = RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("🏢")
                    .setTitle(getString(R.string.landlord_profile_item_locations));

            if (rooms == null || rooms.isEmpty()) {
                dialogBuilder.setSubtitle("Bạn chưa đăng phòng trọ nào. Hãy đăng phòng đầu tiên để tự động cập nhật cơ sở của bạn trên RentHub!")
                        .addInfoRow("Trạng thái", "Chưa có cơ sở hoạt động", false);
            } else {
                Map<String, Integer> locationMap = new LinkedHashMap<>();
                for (Room r : rooms) {
                    String addr = r.getAddress();
                    if (addr == null || addr.trim().isEmpty()) {
                        addr = r.getBuildingName() != null ? r.getBuildingName() : "Cơ sở chưa đặt tên";
                    } else {
                        addr = addr.trim();
                    }
                    locationMap.put(addr, locationMap.getOrDefault(addr, 0) + 1);
                }

                int branchIdx = 1;
                for (Map.Entry<String, Integer> entry : locationMap.entrySet()) {
                    String branchLabel = "Cơ sở " + branchIdx;
                    String branchValue = entry.getKey() + " (" + entry.getValue() + " phòng)";
                    dialogBuilder.addInfoRow(branchLabel, branchValue, false);
                    branchIdx++;
                }
                dialogBuilder.setSubtitle("Hệ thống tự động đồng bộ từ danh sách " + rooms.size() + " phòng trọ đang quản lý của bạn:");
            }

            dialogBuilder.setPrimaryButton(getString(R.string.btn_agree), null).show();
        });

        // Item 3.5: Tin bị báo cáo & Vi phạm (Realtime theo landlordId)
        binding.itemReportedListings.setOnClickListener(v -> {
            com.project.homefinder.feature.landlord.rooms.LandlordReportedListingsDialog.show(
                    requireContext(),
                    viewModel.getReportedListings().getValue(),
                    viewModel.getLandlordRooms().getValue(),
                    room -> {
                        if (!isAdded() || getView() == null) return;
                        try {
                            Bundle args = new Bundle();
                            args.putString("room_id", room.getId());
                            args.putSerializable("arg_room", room);
                            Navigation.findNavController(requireView()).navigate(R.id.landlordPostRoomFragment, args);
                        } catch (Exception e) {
                            showToast("Không thể mở form chỉnh sửa phòng");
                        }
                    }
            );
        });

        // Item 4: Market Survey Bonus Tool
        binding.itemMarketSurvey.setOnClickListener(v -> {
            try {
                NavController navController = Navigation.findNavController(requireView());
                navController.navigate(R.id.action_landlord_profile_to_market);
            } catch (Exception e) {
                showToast(getString(R.string.landlord_profile_item_market_survey));
            }
        });

        // Item 5: Notification Switch
        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            viewModel.setNotificationsEnabled(isChecked);
            showToast(isChecked
                    ? getString(R.string.landlord_profile_notif_enabled)
                    : getString(R.string.landlord_profile_notif_disabled));
        });

        // Item 6: Display Theme
        binding.itemTheme.setOnClickListener(v -> showThemeDialog());

        // Item 7: Language
        binding.itemLanguage.setOnClickListener(v -> showLanguageDialog());

        // Item 9: Hotline Direct Call
        binding.itemHotline.setOnClickListener(v -> {
            try {
                Intent callIntent = new Intent(Intent.ACTION_DIAL);
                callIntent.setData(Uri.parse("tel:19006868"));
                startActivity(callIntent);
            } catch (Exception e) {
                showToast("Hotline: 1900 6868");
            }
        });

        // Item 10: Legal & Terms
        binding.itemPolicy.setOnClickListener(v -> {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("⚖️")
                    .setTitle(getString(R.string.landlord_profile_item_policy))
                    .setSubtitle("Quy chế hoạt động sàn giao dịch phòng trọ RentHub, quy định về trách nhiệm của chủ cơ sở lưu trú và tiêu chuẩn an toàn PCCC, an ninh trật tự theo pháp luật hiện hành.")
                    .setPrimaryButton(getString(R.string.btn_agree), null)
                    .show();
        });

        // Item 11: Logout Button (Danger Zone)
        binding.itemLogout.setOnClickListener(v -> {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_DANGER)
                    .setIcon("🚪")
                    .setTitle(getString(R.string.landlord_profile_logout_confirm_title))
                    .setSubtitle(getString(R.string.landlord_profile_logout_confirm_msg))
                    .setPrimaryButton(getString(R.string.landlord_profile_logout_btn_confirm), dialog -> {
                        viewModel.logout();
                    })
                    .setSecondaryButton(getString(R.string.landlord_profile_logout_btn_cancel), null)
                    .show();
        });
    }

    private void observeViewModel() {
        viewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                bindUserData(user);
            }
        });

        viewModel.getManagedRoomsCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                binding.tvStatRooms.setText(String.valueOf(count));
            }
        });

        viewModel.getLandlordRooms().observe(getViewLifecycleOwner(), rooms -> {
            int roomCount = rooms != null ? rooms.size() : 0;
            binding.tvStatRooms.setText(String.valueOf(roomCount));

            User currentUser = viewModel.getCurrentUser().getValue();
            if (rooms == null || rooms.isEmpty()) {
                if (currentUser != null && currentUser.getFacilities() != null && !currentUser.getFacilities().trim().isEmpty()) {
                    binding.tvStatRoomsSub.setText("1 cơ sở (" + currentUser.getFacilities().trim() + ")");
                    binding.tvLocationsSub.setText("1 cơ sở (" + currentUser.getFacilities().trim() + ")");
                } else {
                    binding.tvStatRoomsSub.setText("0 cơ sở hoạt động");
                    binding.tvLocationsSub.setText("Chưa có cơ sở");
                }
            } else {
                Map<String, Integer> locMap = new LinkedHashMap<>();
                for (Room r : rooms) {
                    String addr = r.getAddress();
                    if (addr == null || addr.trim().isEmpty()) addr = r.getBuildingName();
                    if (addr != null && !addr.trim().isEmpty()) locMap.put(addr.trim(), 1);
                }
                int locCount = Math.max(1, locMap.size());
                binding.tvStatRoomsSub.setText(locCount + " cơ sở hoạt động");
                binding.tvLocationsSub.setText(locCount + " cơ sở");
            }
        });

        viewModel.getRatingScore().observe(getViewLifecycleOwner(), rating -> {
            if (rating != null) {
                binding.tvStatRating.setText(rating);
            }
        });

        viewModel.getRatingReviewsCount().observe(getViewLifecycleOwner(), reviews -> {
            if (reviews != null && binding.tvStatRatingSub != null) {
                binding.tvStatRatingSub.setText(reviews);
            }
        });

        viewModel.getReportedListings().observe(getViewLifecycleOwner(), reports -> {
            int total = reports != null ? reports.size() : 0;
            int activeCount = 0;
            int waitingReapprovalCount = 0;
            int historyCount = 0;
            if (reports != null) {
                for (com.project.homefinder.core.data.model.ViolationReport r : reports) {
                    if (r == null) continue;
                    if (r.isActionRequiredForLandlord()) {
                        activeCount++;
                    } else if (com.project.homefinder.core.data.model.ViolationReport.STATUS_LANDLORD_FIXED.equalsIgnoreCase(r.getStatus())) {
                        waitingReapprovalCount++;
                    } else if (r.isClosedOrDismissed()) {
                        historyCount++;
                    }
                }
            }
            if (activeCount > 0) {
                binding.tvReportedSub.setText("⚠️ " + activeCount + " báo cáo cần kiểm tra / sửa tin");
                binding.tvReportedBadge.setText(String.valueOf(activeCount));
                binding.tvReportedBadge.setVisibility(View.VISIBLE);
            } else if (waitingReapprovalCount > 0) {
                binding.tvReportedSub.setText("🔄 " + waitingReapprovalCount + " tin đã sửa, đang chờ Admin duyệt lại");
                binding.tvReportedBadge.setVisibility(View.GONE);
            } else if (historyCount > 0 || total > 0) {
                binding.tvReportedSub.setText("Không có vi phạm cần xử lý (" + (historyCount > 0 ? historyCount : total) + " lịch sử)");
                binding.tvReportedBadge.setVisibility(View.GONE);
            } else {
                binding.tvReportedSub.setText("Không có tin nào bị báo cáo");
                binding.tvReportedBadge.setVisibility(View.GONE);
            }
        });

        viewModel.getLogoutSuccessEvent().observe(getViewLifecycleOwner(), loggedOut -> {
            if (Boolean.TRUE.equals(loggedOut)) {
                try {
                    NavController navController = Navigation.findNavController(requireView());
                    navController.navigate(R.id.action_landlord_profile_to_login);
                } catch (Exception e) {
                    requireActivity().finish();
                }
            }
        });
    }

    private void bindUserData(User user) {
        if (user == null) return;
        String name = user.getFullName() != null && !user.getFullName().trim().isEmpty()
                ? user.getFullName().trim() : (user.getEmail() != null ? user.getEmail().split("@")[0] : "Chủ nhà");
        if (!name.contains("Chủ trọ") && !name.contains("Chủ nhà")) {
            name = name + " (Chủ trọ)";
        }
        binding.tvLandlordName.setText(name);

        String email = user.getEmail() != null && !user.getEmail().trim().isEmpty()
                ? user.getEmail().trim() : "";
        String phone = user.getPhoneNumber() != null && !user.getPhoneNumber().trim().isEmpty()
                ? user.getPhoneNumber().trim() : "";
        String contact = email;
        if (!phone.isEmpty()) {
            contact = contact.isEmpty() ? phone : (contact + " • " + phone);
        }
        binding.tvLandlordContact.setText(contact);

        if (user.getAvatarUrl() != null && !user.getAvatarUrl().trim().isEmpty() && getContext() != null) {
            try {
                com.bumptech.glide.Glide.with(this)
                        .load(user.getAvatarUrl().trim())
                        .circleCrop()
                        .placeholder(R.drawable.ic_role_landlord)
                        .error(R.drawable.ic_role_landlord)
                        .into(binding.ivAvatar);

                com.bumptech.glide.Glide.with(this)
                        .load(user.getAvatarUrl().trim())
                        .circleCrop()
                        .placeholder(R.drawable.ic_role_landlord)
                        .error(R.drawable.ic_role_landlord)
                        .into(binding.ivHeaderAvatar);
            } catch (Exception ignored) {}
        } else {
            binding.ivAvatar.setImageResource(R.drawable.ic_role_landlord);
            binding.ivHeaderAvatar.setImageResource(R.drawable.ic_role_landlord);
        }

        // Trạng thái phê duyệt Bảo lãnh & Định danh KYC
        boolean isApproved = user.isVerified() || user.isKycVerified() || user.isGuaranteeSigned() || "APPROVED".equalsIgnoreCase(user.getGuaranteeStatus());
        boolean isPending = "PENDING".equalsIgnoreCase(user.getGuaranteeStatus());

        // 1. Verified Pill
        if (binding.llVerifiedPill != null) {
            if (isApproved) {
                binding.llVerifiedPill.setVisibility(View.VISIBLE);
                binding.ivVerifiedPillIcon.setImageResource(R.drawable.ic_workspace_premium);
                binding.tvVerifiedPillText.setText(getString(R.string.landlord_profile_verified_badge));
            } else if (isPending) {
                binding.llVerifiedPill.setVisibility(View.VISIBLE);
                binding.ivVerifiedPillIcon.setImageResource(R.drawable.ic_schedule);
                binding.tvVerifiedPillText.setText("HỒ SƠ CHỜ DUYỆT ⏳");
            } else {
                binding.llVerifiedPill.setVisibility(View.VISIBLE);
                binding.ivVerifiedPillIcon.setImageResource(R.drawable.ic_badge_id);
                binding.tvVerifiedPillText.setText("CHƯA XÁC MINH (Chạm để đăng ký)");
            }
        }

        // 2. Trust Banner
        if (binding.tvTrustBannerTitle != null) {
            if (isApproved) {
                binding.tvTrustBannerTitle.setText(getString(R.string.landlord_profile_trust_banner));
                binding.ivTrustBannerIcon.setImageResource(R.drawable.ic_verified_user);
            } else if (isPending) {
                binding.tvTrustBannerTitle.setText("Hồ sơ Bảo lãnh RentHub đang chờ Admin duyệt...");
                binding.ivTrustBannerIcon.setImageResource(R.drawable.ic_schedule);
            } else {
                binding.tvTrustBannerTitle.setText("Đăng ký Bảo lãnh An tâm Cư trú RentHub >");
                binding.ivTrustBannerIcon.setImageResource(R.drawable.ic_verified_user);
            }
        }

        // 3. KYC Subtitle & Badge
        String cccd = user.getCccd();
        if (binding.tvKycSubtitle != null) {
            if (cccd != null && !cccd.trim().isEmpty()) {
                String masked = cccd.length() >= 6 ? cccd.substring(0, 6) + "••••••" : cccd;
                binding.tvKycSubtitle.setText("CCCD số " + masked);
            } else {
                binding.tvKycSubtitle.setText("Chưa cập nhật CCCD & Giấy phép KD");
            }
        }

        if (binding.tvKycBadge != null) {
            if (isApproved) {
                binding.tvKycBadge.setText("Đã duyệt ✓");
                binding.tvKycBadge.setBackgroundResource(R.drawable.bg_badge_best_value);
            } else if (isPending) {
                binding.tvKycBadge.setText("Chờ duyệt ⏳");
                binding.tvKycBadge.setBackgroundResource(R.drawable.bg_badge_secondary_fixed);
            } else {
                binding.tvKycBadge.setText("Chưa nộp");
                binding.tvKycBadge.setBackgroundResource(R.drawable.bg_badge_secondary_fixed);
            }
        }

        // 4. Update Personal Info Subtitle (Item 1)
        if (binding.tvPersonalInfoSub != null) {
            String personalSub = (user.getFullName() != null && !user.getFullName().trim().isEmpty())
                    ? user.getFullName().trim() : (user.getEmail() != null ? user.getEmail() : "Chưa cập nhật");
            if (!phone.isEmpty()) {
                personalSub = personalSub + " • " + phone;
            }
            binding.tvPersonalInfoSub.setText(personalSub);
        }
    }

    private void showLanguageDialog() {
        if (!isAdded() || getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int currentIdx = prefs.getInt(KEY_LANGUAGE_IDX, 0);

        String[] languageOptions = {
                "🇻🇳 Tiếng Việt (Mặc định)\nGiao diện hoàn chỉnh cho Chủ nhà trọ",
                "🇺🇸 English (US)\nLandlord Management Interface"
        };

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🌐")
                .setTitle(getString(R.string.landlord_profile_item_lang))
                .setSubtitle("Chọn ngôn ngữ bạn muốn sử dụng trên toàn bộ ứng dụng RentHub Pro.")
                .setOptions(languageOptions, currentIdx, (dialog, which) -> {
                    prefs.edit().putInt(KEY_LANGUAGE_IDX, which).apply();
                    if (binding != null) {
                        binding.tvCurrentLanguage.setText(which == 1 ? "English (US)" : getString(R.string.landlord_profile_item_lang_sub));
                    }
                    dialog.dismiss();

                    String langTag = (which == 1) ? "en" : "vi";
                    androidx.core.os.LocaleListCompat appLocales = androidx.core.os.LocaleListCompat.forLanguageTags(langTag);
                    AppCompatDelegate.setApplicationLocales(appLocales);

                    showToast(which == 1 ? "Switched to English (US)" : "Đã chuyển sang Tiếng Việt");
                })
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private void showThemeDialog() {
        if (!isAdded() || getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int currentIdx = prefs.getInt(KEY_THEME_IDX, 0);

        String[] themeOptions = {
                "☀️ Sáng (Mặc định)\nGiao diện sáng rõ, tối ưu quản lý phòng trọ",
                "🌙 Tối (Dark Mode)\nDịu mắt khi quản trị và xem lịch hẹn ban đêm",
                "📱 Theo hệ thống\nTự động đồng bộ Sáng / Tối theo cài đặt thiết bị"
        };

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🎨")
                .setTitle(getString(R.string.landlord_profile_item_theme))
                .setSubtitle("Tùy chỉnh chế độ hiển thị phù hợp với thiết bị của bạn.")
                .setOptions(themeOptions, currentIdx, (dialog, which) -> {
                    prefs.edit().putInt(KEY_THEME_IDX, which).apply();
                    String selectedThemeText = (which == 0) ? getString(R.string.theme_light)
                            : (which == 1) ? getString(R.string.theme_dark)
                            : getString(R.string.theme_system);
                    if (binding != null) {
                        binding.tvCurrentTheme.setText(selectedThemeText);
                    }
                    dialog.dismiss();

                    if (which == 0) {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    } else if (which == 1) {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                    } else {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                    }

                    showToast("Đã áp dụng: " + selectedThemeText);
                })
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private void handleTrustBannerClick() {
        if (!isAdded() || getContext() == null) return;
        User user = viewModel.getCurrentUser().getValue();
        boolean isApproved = user != null && (user.isVerified() || user.isKycVerified() || user.isGuaranteeSigned() || "APPROVED".equalsIgnoreCase(user.getGuaranteeStatus()));
        boolean isPending = user != null && "PENDING".equalsIgnoreCase(user.getGuaranteeStatus());

        if (isApproved) {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_SUCCESS)
                    .setIcon("🛡️")
                    .setTitle("Bảo lãnh An tâm Cư trú RentHub")
                    .setSubtitle("Chính sách độc quyền bảo vệ Chủ trọ & Khách thuê:")
                    .addInfoRow("Bảo lãnh tiền cọc", "RentHub cam kết hoàn trả 100% nếu có sai lệch thông tin phòng", false)
                    .addInfoRow("Chuẩn hóa pháp lý", "Mẫu hợp đồng theo quy định Bộ Xây dựng, hỗ trợ ký số trực tuyến", false)
                    .addInfoRow("Ưu tiên hiển thị", "Tin đăng gắn huy hiệu 'Chính chủ RentHub' tiếp cận x3 sinh viên", false)
                    .setPrimaryButton("Xem chứng nhận bảo lãnh", dialog -> {
                        Toast.makeText(requireContext(), "Cơ sở của bạn đã được cấp Chứng nhận Bảo lãnh An tâm Cư trú RentHub!", Toast.LENGTH_LONG).show();
                    })
                    .setSecondaryButton("Đóng", null)
                    .show();
        } else if (isPending) {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("⏳")
                    .setTitle("Hồ Sơ Đang Chờ Admin Phê Duyệt")
                    .setSubtitle("Hồ sơ Đăng ký Xác minh KYC & Ký kết Bảo lãnh của bạn đã được chuyển tới Ban Quản Trị RentHub. Quản trị viên đang tiến hành kiểm duyệt trên Web Admin.")
                    .addInfoRow("Tình trạng", "Chờ kiểm duyệt trên Web Admin ⏳", true)
                    .addInfoRow("Số CCCD", user.getCccd() != null ? user.getCccd() : "Đã cập nhật", false)
                    .addInfoRow("Mã số GPKD", (user.getGpkd() != null && !user.getGpkd().isEmpty()) ? user.getGpkd() : "Chưa nộp", false)
                    .setPrimaryButton("Đã hiểu", null)
                    .show();
        } else {
            showKycInputDialog(
                    user != null ? user.getCccd() : "",
                    user != null ? user.getGpkd() : ""
            );
        }
    }

    private void showKycDialog() {
        if (!isAdded() || getContext() == null) return;
        User user = viewModel.getCurrentUser().getValue();
        boolean isApproved = user != null && (user.isVerified() || user.isKycVerified() || user.isGuaranteeSigned() || "APPROVED".equalsIgnoreCase(user.getGuaranteeStatus()));

        if (isApproved) {
            String cccd = (user.getCccd() != null && !user.getCccd().trim().isEmpty()) ? user.getCccd() : "Đã xác thực";
            String gpkd = (user.getGpkd() != null && !user.getGpkd().trim().isEmpty()) ? user.getGpkd() : "Đã nộp";
            String maskedCccd = (cccd.length() >= 6 && Character.isDigit(cccd.charAt(0))) ? cccd.substring(0, 6) + "••••••" : cccd;

            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_SUCCESS)
                    .setIcon("📜")
                    .setTitle(getString(R.string.landlord_profile_item_kyc))
                    .setSubtitle("Tài khoản của bạn đã hoàn thành định danh mức 2 (Chính chủ cho thuê) trên nền tảng RentHub.")
                    .addInfoRow("Số CCCD", maskedCccd, false)
                    .addInfoRow("Tình trạng", "Đã duyệt chính chủ ✓", true)
                    .addInfoRow("Giấy phép KD", gpkd, false)
                    .setPrimaryButton("Cập nhật lại", dialog -> showKycInputDialog(cccd, gpkd))
                    .setSecondaryButton(getString(R.string.btn_agree), null)
                    .show();
        } else {
            handleTrustBannerClick();
        }
    }

    private void showKycInputDialog(String currentCccd, String currentGpkd) {
        if (!isAdded() || getContext() == null) return;
        float density = getResources().getDisplayMetrics().density;
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (14 * density);
        int padV = (int) (8 * density);
        layout.setPadding(padH, padV, padH, padV);

        android.widget.EditText etCccd = new android.widget.EditText(requireContext());
        etCccd.setHint("Nhập số CCCD (12 chữ số)");
        etCccd.setText(currentCccd != null ? currentCccd : "");
        etCccd.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etCccd.setMaxLines(1);
        layout.addView(etCccd);

        android.widget.EditText etGpkd = new android.widget.EditText(requireContext());
        etGpkd.setHint("Số GPKD / Mã số thuế / Hộ KD cá thể");
        etGpkd.setText(currentGpkd != null ? currentGpkd : "");
        etGpkd.setMaxLines(1);
        LinearLayout.LayoutParams gpkdLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gpkdLp.topMargin = (int) (10 * density);
        etGpkd.setLayoutParams(gpkdLp);
        layout.addView(etGpkd);

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("📝")
                .setTitle("Đăng Ký Xác Minh & Bảo Lãnh")
                .setSubtitle("Nhập số CCCD và Mã số GPKD/MST để gửi hồ sơ ký kết 'Bảo lãnh An tâm Cư trú RentHub' lên Ban Quản Trị:")
                .setCustomView(layout)
                .setPrimaryButton("Gửi hồ sơ duyệt", dialog -> {
                    String newCccd = etCccd.getText().toString().trim();
                    String newGpkd = etGpkd.getText().toString().trim();

                    if (newCccd.isEmpty() || newCccd.length() < 9) {
                        Toast.makeText(requireContext(), "Vui lòng nhập số CCCD hợp lệ (tối thiểu 9-12 số)", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (newGpkd.isEmpty()) {
                        newGpkd = "Chưa nộp GPKD";
                    }

                    viewModel.submitKycAndGuarantee(newCccd, newGpkd, "", new LandlordProfileViewModel.ActionCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            if (getContext() != null) {
                                Toast.makeText(requireContext(), "🛡️ Đã gửi hồ sơ Ký kết Bảo lãnh & KYC thành công! Quản trị viên Web Admin sẽ kiểm duyệt.", Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (getContext() != null) {
                                Toast.makeText(requireContext(), "Lỗi gửi hồ sơ: " + errorMessage, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                })
                .setSecondaryButton("Hủy", null)
                .show();
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

