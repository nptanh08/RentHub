package com.project.homefinder.feature.tenant.detail;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.navigation.Navigation;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.RoomReview;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.model.ViolationReport;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.ReportRepository;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.util.NotificationHelper;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentRoomDetailBinding;
import com.project.homefinder.feature.auth.login.LoginFragment;
import com.project.homefinder.feature.tenant.appointments.BookAppointmentFragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * SCR_09: Màn hình Chi tiết phòng trọ (Room Listing Detail Fragment).
 * Thuộc kiến trúc Single Activity (chạy trong MainActivity qua Jetpack Navigation).
 * Cung cấp slider ảnh phòng, bảng chi phí điện/nước/cọc minh bạch, tiện nghi,
 * thông tin chủ trọ, bản đồ vị trí và nút Gọi điện thoại trực tiếp cho chủ nhà.
 */
@AndroidEntryPoint
public class RoomDetailFragment extends BaseFragment<FragmentRoomDetailBinding> {

    public static final String ARG_ROOM = "ARG_ROOM";
    public static final String ARG_ROOM_ID = "ARG_ROOM_ID";
    public static final String ARG_OPEN_REVIEW = "ARG_OPEN_REVIEW";

    @Inject
    RoomRepository roomRepository;

    @Inject
    AuthRepository authRepository;

    @Inject
    ReportRepository reportRepository;

    private Room room;
    private ImageSliderAdapter sliderAdapter;
    private ViewPager2.OnPageChangeCallback pageChangeCallback;
    private List<String> imageGalleryList = new ArrayList<>();
    private boolean isFavorite = false;
    private boolean isSubmittingReport = false;
    private ListenerRegistration roomListenerRegistration;

    @Override
    protected FragmentRoomDetailBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentRoomDetailBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        // 1. Nhận dữ liệu Room từ Arguments (Navigation Bundle)
        if (getArguments() != null && getArguments().containsKey(ARG_ROOM)) {
            room = (Room) getArguments().getSerializable(ARG_ROOM);
        }

        // 2. Lắng nghe cập nhật phòng realtime từ Firestore
        String targetRoomId = null;
        if (getArguments() != null) {
            targetRoomId = getArguments().getString(ARG_ROOM_ID);
            if (targetRoomId == null) targetRoomId = getArguments().getString("room_id");
        }
        if (targetRoomId == null && room != null) {
            targetRoomId = room.getId();
        }
        if (targetRoomId != null && !targetRoomId.isEmpty()) {
            startObservingRoomRealtime(targetRoomId);
        }

        if (room == null) {
            if (targetRoomId == null || targetRoomId.isEmpty()) {
                showToast("Không tìm thấy thông tin phòng trọ");
                Navigation.findNavController(requireView()).navigateUp();
            }
            return;
        }

        isFavorite = roomRepository != null ? roomRepository.isFavorite(room.getId()) : room.isFavorite();
        imageGalleryList = room.getFullImageGallery();

        // 3. Thiết lập Image Slider
        setupImageSlider();

        // 4. Đổ dữ liệu thông tin phòng
        bindRoomDetails();

        // 5. Nếu điều hướng từ nút "Đánh giá phòng" của lịch hẹn đã hoàn thành -> mở hộp thoại đánh giá 1 lần
        Bundle args = getArguments();
        if (args != null && args.getBoolean(ARG_OPEN_REVIEW, false)) {
            args.remove(ARG_OPEN_REVIEW);
            binding.getRoot().post(this::showWriteReviewDialog);
        }
    }

    private void startObservingRoomRealtime(String roomId) {
        if (roomListenerRegistration != null) {
            roomListenerRegistration.remove();
            roomListenerRegistration = null;
        }
        if (roomId == null || roomRepository == null) return;

        roomListenerRegistration = roomRepository.observeRoomById(roomId, new RoomRepository.Callback<Room>() {
            @Override
            public void onSuccess(Room fetched) {
                if (fetched != null && isAdded() && binding != null) {
                    room = fetched;
                    isFavorite = room.isFavorite();
                    imageGalleryList = room.getFullImageGallery();
                    setupImageSlider();
                    bindRoomDetails();
                }
            }

            @Override
            public void onError(String error) {}
        });
    }

    private void setupImageSlider() {
        sliderAdapter = new ImageSliderAdapter();
        sliderAdapter.setImages(imageGalleryList);
        binding.vpImageSlider.setAdapter(sliderAdapter);

        // Click ảnh slider -> Mở SCR_10: Gallery Ảnh toàn màn hình
        sliderAdapter.setOnImageClickListener(position -> openFullscreenGallery(position));

        setupDotsIndicator(imageGalleryList.size());
        updateSlideCounter(0, imageGalleryList.size());

        if (pageChangeCallback != null) {
            binding.vpImageSlider.unregisterOnPageChangeCallback(pageChangeCallback);
        }
        pageChangeCallback = new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateSlideCounter(position, imageGalleryList.size());
                updateDotsIndicator(position);
            }
        };
        binding.vpImageSlider.registerOnPageChangeCallback(pageChangeCallback);
    }

    private void setupDotsIndicator(int count) {
        if (!isAdded() || getContext() == null) return;
        binding.layoutDotsIndicator.removeAllViews();
        if (count <= 1) return;

        float density = getResources().getDisplayMetrics().density;
        int activeWidth = (int) (24 * density);
        int inactiveWidth = (int) (8 * density);
        int dotHeight = (int) (6 * density);
        int margin = (int) (3 * density);

        for (int i = 0; i < count; i++) {
            View dot = new View(requireContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    i == 0 ? activeWidth : inactiveWidth, dotHeight
            );
            params.setMargins(margin, 0, margin, 0);
            dot.setLayoutParams(params);
            dot.setBackgroundResource(R.drawable.bg_pill_chip);
            dot.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), 
                    i == 0 ? R.color.white : R.color.border));
            binding.layoutDotsIndicator.addView(dot);
        }
    }

    private void updateDotsIndicator(int selectedPos) {
        if (!isAdded() || getContext() == null) return;
        float density = getResources().getDisplayMetrics().density;
        int activeWidth = (int) (24 * density);
        int inactiveWidth = (int) (8 * density);

        int count = binding.layoutDotsIndicator.getChildCount();
        for (int i = 0; i < count; i++) {
            View dot = binding.layoutDotsIndicator.getChildAt(i);
            boolean isSelected = (i == selectedPos);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) dot.getLayoutParams();
            params.width = isSelected ? activeWidth : inactiveWidth;
            dot.setLayoutParams(params);
            dot.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(),
                    isSelected ? R.color.white : R.color.border));
        }
    }

    private void updateSlideCounter(int currentPosition, int totalCount) {
        binding.tvSlideCounter.setText(String.format("%d/%d", currentPosition + 1, totalCount));
    }

    private void bindRoomDetails() {
        if (room == null || binding == null || !isAdded()) return;

        // Giá & Tiêu đề & Địa chỉ
        binding.tvDetailPrice.setText(String.format("%,d", (long) room.getPrice()).replace(',', '.'));
        binding.tvDetailTitle.setText(room.getTitle() != null ? room.getTitle() : "");
        binding.tvDetailAddress.setText(room.getAddress() != null ? room.getAddress() : "");

        // Quick Specs: Diện tích, Tầng, Sức chứa
        binding.tvDetailArea.setText(room.getArea() > 0 ? room.getFormattedArea() : "Chưa cập nhật");
        binding.tvDetailFloor.setText(room.getFloor() != null && !room.getFloor().trim().isEmpty() ? room.getFloor() : "Chưa cập nhật");
        binding.tvDetailCapacity.setText(room.getCapacity() != null && !room.getCapacity().trim().isEmpty() ? room.getCapacity() : "Chưa cập nhật");

        // Bảng chi phí chi tiết (không điền giả nếu chủ trọ chưa nhập)
        binding.tvCostRent.setText(room.getFormattedPrice());
        binding.tvCostElectricity.setText(room.getElectricityPrice() != null && !room.getElectricityPrice().trim().isEmpty() ? room.getElectricityPrice() : "Chưa cập nhật");
        binding.tvCostWater.setText(room.getWaterPrice() != null && !room.getWaterPrice().trim().isEmpty() ? room.getWaterPrice() : "Chưa cập nhật");
        binding.tvCostService.setText(room.getServiceFee() != null && !room.getServiceFee().trim().isEmpty() ? room.getServiceFee() : "Chưa cập nhật");
        binding.tvCostDeposit.setText(room.getFormattedDeposit());

        // Tiện ích (Render 100% động từ Firestore room.getAmenities())
        bindDynamicAmenities(room.getAmenities());

        // Khoảng cách & Bản đồ
        String distInfo = room.getDistanceInfo();
        if (distInfo != null && !distInfo.trim().isEmpty()) {
            binding.tvDetailDistanceBadge.setVisibility(View.VISIBLE);
            binding.tvDetailDistanceBadge.setText(distInfo);
        } else {
            binding.tvDetailDistanceBadge.setVisibility(View.GONE);
        }
        binding.ivMapPreview.setImageResource(R.drawable.placeholder_room);

        // Thông tin chủ trọ & Huy hiệu xác thực thật
        binding.tvLandlordName.setText(room.getLandlordName() != null && !room.getLandlordName().trim().isEmpty()
                ? room.getLandlordName() : "Chủ phòng trọ");
        boolean landlordVerified = room.isLandlordVerified();
        binding.ivLandlordVerifiedTick.setVisibility(landlordVerified ? View.VISIBLE : View.GONE);
        binding.tvLandlordVerifiedBadge.setVisibility(landlordVerified ? View.VISIBLE : View.GONE);

        String respRate = room.getLandlordResponseRate();
        if (respRate != null && !respRate.trim().isEmpty()) {
            binding.tvLandlordResponseRate.setVisibility(View.VISIBLE);
            binding.tvLandlordResponseRate.setText(respRate);
        } else {
            binding.tvLandlordResponseRate.setVisibility(View.GONE);
        }

        if (room.getLandlordAvatar() != null && !room.getLandlordAvatar().trim().isEmpty()) {
            Glide.with(this)
                    .load(room.getLandlordAvatar())
                    .placeholder(R.drawable.ic_person)
                    .error(R.drawable.ic_person)
                    .centerCrop()
                    .into(binding.ivLandlordAvatar);
        } else {
            binding.ivLandlordAvatar.setImageResource(R.drawable.ic_person);
        }

        // Banner khiên kiểm định chỉ hiển thị khi phòng đã được RentHub xác thực thực sự
        binding.layoutSafeRulesNotice.setVisibility(room.isVerified() ? View.VISIBLE : View.GONE);

        // Nút yêu thích
        updateFavoriteButtonState();

        // Badge trạng thái phòng & Nút Đặt lịch xem
        updateRoomStatusBadgeAndBookingAction();

        // Đánh giá & Nhận xét thực tế từ Firestore
        bindRatingAndReviews();

        // Các căn phòng khác cùng tòa nhà (lọc chặt theo cùng landlordId + buildingName)
        bindSameBuildingRooms();
    }

    private void bindDynamicAmenities(List<String> amenities) {
        if (binding == null || !isAdded()) return;
        binding.gridAmenities.removeAllViews();
        if (amenities == null || amenities.isEmpty()) {
            binding.tvAmenityCount.setText("Chưa cập nhật");
            return;
        }
        binding.tvAmenityCount.setText(amenities.size() + " tiện ích");
        float density = getResources().getDisplayMetrics().density;
        int pad = (int) (8 * density);
        int margin = (int) (3 * density);
        int iconSize = (int) (18 * density);

        for (String amenity : amenities) {
            if (amenity == null || amenity.trim().isEmpty()) continue;
            LinearLayout itemView = new LinearLayout(requireContext());
            itemView.setOrientation(LinearLayout.HORIZONTAL);
            itemView.setGravity(Gravity.CENTER_VERTICAL);
            itemView.setBackgroundResource(R.drawable.bg_chip_unselected);
            itemView.setPadding(pad, pad, pad, pad);

            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0;
            glp.height = GridLayout.LayoutParams.WRAP_CONTENT;
            glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            glp.setMargins(margin, margin, margin, margin);
            itemView.setLayoutParams(glp);

            ImageView icon = new ImageView(requireContext());
            icon.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
            icon.setImageResource(R.drawable.ic_check_circle);
            icon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.primary));
            itemView.addView(icon);

            TextView tv = new TextView(requireContext());
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            tlp.setMarginStart((int) (8 * density));
            tv.setLayoutParams(tlp);
            tv.setText(amenity.trim());
            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            tv.setTextSize(12);
            itemView.addView(tv);

            binding.gridAmenities.addView(itemView);
        }
    }

    private boolean isCurrentUserRoomOwner() {
        User currentUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        if (currentUser == null || room == null) return false;
        String uid = currentUser.getUserId() != null ? currentUser.getUserId().trim() : "";
        String landlordId = room.getLandlordId() != null ? room.getLandlordId().trim() : "";
        return !uid.isEmpty() && uid.equals(landlordId);
    }

    private boolean isCurrentUserLandlord() {
        User currentUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        return LoginFragment.isLandlordUser(currentUser);
    }

    private void updateRoomStatusBadgeAndBookingAction() {
        if (room == null || binding == null || !isAdded()) return;

        boolean isRented = "RENTED".equalsIgnoreCase(room.getStatus());
        boolean isPending = "PENDING_REVIEW".equalsIgnoreCase(room.getModerationStatus());
        boolean isRejected = "REJECTED".equalsIgnoreCase(room.getModerationStatus());
        boolean isHidden = !room.isListingActive();
        boolean isOwnRoom = isCurrentUserRoomOwner();
        boolean isLandlord = isCurrentUserLandlord();

        // Ẩn các thao tác dành riêng cho khách thuê khi Chủ trọ đang xem tin
        boolean showTenantOnlyActions = !isOwnRoom && !isLandlord;
        binding.btnReportRoom.setVisibility(showTenantOnlyActions ? View.VISIBLE : View.GONE);
        binding.btnReportListingFooter.setVisibility(showTenantOnlyActions ? View.VISIBLE : View.GONE);
        binding.btnFavoriteDetail.setVisibility(isOwnRoom ? View.GONE : View.VISIBLE);
        binding.btnWriteReview.setVisibility(showTenantOnlyActions ? View.VISIBLE : View.GONE);
        binding.btnQuickRate.setVisibility(showTenantOnlyActions ? View.VISIBLE : View.GONE);

        // 1. Huy hiệu trạng thái phòng luôn phản ánh trạng thái thật trên Firestore
        if (isRented) {
            binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#757575")));
            binding.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#9E9E9E")));
            binding.tvDetailStatus.setText("Đã cho thuê");
        } else if (isPending) {
            binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E65100")));
            binding.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFB74D")));
            binding.tvDetailStatus.setText("Chờ duyệt");
        } else if (isRejected) {
            binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#B71C1C")));
            binding.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EF9A9A")));
            binding.tvDetailStatus.setText("Bị từ chối");
        } else if (isHidden) {
            binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E65100")));
            binding.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFB74D")));
            binding.tvDetailStatus.setText("Đang ẩn tin");
        } else {
            binding.layoutStatusBadge.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.tertiary));
            binding.viewStatusDot.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.tertiary_fixed));
            binding.tvDetailStatus.setText("Còn phòng");
        }

        // 2. Nút Đặt lịch xem: khóa chặt khi là Chủ trọ hoặc chính chủ phòng đang xem tin
        if (isOwnRoom) {
            binding.tvBookTourLabel.setText("Phòng của bạn");
            binding.btnBookTour.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#9E9E9E")));
            binding.btnBookTour.setAlpha(0.75f);
            binding.btnCallLandlord.setVisibility(View.GONE);
            binding.btnChatLandlord.setVisibility(View.GONE);
        } else if (isLandlord) {
            binding.tvBookTourLabel.setText("Chỉ khách thuê đặt lịch");
            binding.btnBookTour.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#9E9E9E")));
            binding.btnBookTour.setAlpha(0.75f);
            binding.btnCallLandlord.setVisibility(View.VISIBLE);
            binding.btnChatLandlord.setVisibility(View.VISIBLE);
        } else {
            binding.btnCallLandlord.setVisibility(View.VISIBLE);
            binding.btnChatLandlord.setVisibility(View.VISIBLE);
            if (isRented) {
                binding.tvBookTourLabel.setText("Phòng đã cho thuê");
                binding.btnBookTour.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#9E9E9E")));
                binding.btnBookTour.setAlpha(0.85f);
            } else if (isPending) {
                binding.tvBookTourLabel.setText("Đang chờ duyệt");
                binding.btnBookTour.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#9E9E9E")));
                binding.btnBookTour.setAlpha(0.85f);
            } else if (isRejected) {
                binding.tvBookTourLabel.setText("Tin không khả dụng");
                binding.btnBookTour.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#9E9E9E")));
                binding.btnBookTour.setAlpha(0.85f);
            } else if (isHidden) {
                binding.tvBookTourLabel.setText("Phòng đang tạm ẩn");
                binding.btnBookTour.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#9E9E9E")));
                binding.btnBookTour.setAlpha(0.85f);
            } else {
                binding.tvBookTourLabel.setText("Đặt lịch xem");
                binding.btnBookTour.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.primary));
                binding.btnBookTour.setAlpha(1.0f);
            }
        }
    }

    private void bindSameBuildingRooms() {
        if (room == null || binding == null || !isAdded()) return;

        String buildingName = room.getBuildingName();
        String roomCode = room.getRoomCode();
        if (buildingName != null && !buildingName.trim().isEmpty()) {
            String codeStr = (roomCode != null && !roomCode.isEmpty()) ? " • " + roomCode : "";
            binding.tvBuildingNameBadge.setText("🏢 " + buildingName + codeStr);
            binding.tvBuildingNameBadge.setVisibility(View.VISIBLE);
        } else if (roomCode != null && !roomCode.isEmpty()) {
            binding.tvBuildingNameBadge.setText("🏢 " + roomCode);
            binding.tvBuildingNameBadge.setVisibility(View.VISIBLE);
        } else {
            binding.tvBuildingNameBadge.setVisibility(View.GONE);
        }

        // Mặc định ẩn khối "Các căn phòng khác cùng tòa", chỉ hiện nếu CÙNG CHỦ TRỌ & CÙNG TÒA NHÀ có >= 2 căn đã duyệt
        binding.cardSameBuildingSection.setVisibility(View.GONE);

        final String currentLandlordId = room.getLandlordId();
        final String finalBuildingName = buildingName != null ? buildingName.trim() : "";

        if (roomRepository == null || currentLandlordId == null || currentLandlordId.trim().isEmpty() || finalBuildingName.isEmpty()) {
            return;
        }

        roomRepository.getRoomsByLandlord(currentLandlordId, new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> landlordRooms) {
                if (!isAdded() || binding == null) return;

                List<Room> sameBuilding = new ArrayList<>();
                for (Room r : landlordRooms) {
                    if (r == null) continue;
                    boolean isCurrent = r.getId() != null && r.getId().equals(room.getId());
                    if (!isCurrent && !r.isPubliclyVisibleForTenant()) {
                        continue;
                    }
                    String otherBuilding = r.getBuildingName() != null ? r.getBuildingName().trim() : "";
                    if (finalBuildingName.equalsIgnoreCase(otherBuilding)) {
                        sameBuilding.add(r);
                    }
                }

                // Nếu cơ sở này chỉ có duy nhất 1 phòng (phòng đang xem) -> ẩn hoàn toàn khối các phòng khác
                if (sameBuilding.size() <= 1) {
                    binding.cardSameBuildingSection.setVisibility(View.GONE);
                    return;
                }

                binding.cardSameBuildingSection.setVisibility(View.VISIBLE);
                renderSameBuildingChips(sameBuilding, finalBuildingName);
            }

            @Override
            public void onError(String errorMessage) {
                if (isAdded() && binding != null) {
                    binding.cardSameBuildingSection.setVisibility(View.GONE);
                }
            }
        });
    }

    private void renderSameBuildingChips(List<Room> rooms, String buildingName) {
        if (!isAdded() || binding == null) return;

        binding.layoutSameBuildingChips.removeAllViews();
        int availableCount = 0;
        for (Room r : rooms) {
            if (r.isPubliclyVisibleForTenant()) {
                availableCount++;
            }
        }

        binding.tvSameBuildingHeaderTitle.setText("Các căn phòng khác tại " + buildingName);
        binding.tvSameBuildingCount.setText(availableCount + " còn trống / " + rooms.size() + " căn");
        binding.tvSameBuildingDesc.setText("Các căn phòng khác cùng tòa nhà này. Bấm vào từng căn để xem chi tiết:");

        int marginEnd = (int) (8 * getResources().getDisplayMetrics().density);
        float density = getResources().getDisplayMetrics().density;
        int chipWidth = (int) (165 * density);
        int chipHeight = (int) (84 * density);
        int paddingHoriz = (int) (12 * density);
        int paddingVert = (int) (8 * density);

        for (Room r : rooms) {
            boolean isCurrent = r.getId() != null && r.getId().equals(room.getId());

            LinearLayout chip = new LinearLayout(requireContext());
            chip.setOrientation(LinearLayout.VERTICAL);
            chip.setPadding(paddingHoriz, paddingVert, paddingHoriz, paddingVert);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(chipWidth, chipHeight);
            lp.setMarginEnd(marginEnd);
            chip.setLayoutParams(lp);

            if (isCurrent) {
                chip.setBackgroundResource(R.drawable.bg_chip_room_selected);
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_unselected);
            }

            LinearLayout row1 = new LinearLayout(requireContext());
            row1.setOrientation(LinearLayout.HORIZONTAL);
            row1.setGravity(android.view.Gravity.CENTER_VERTICAL);

            TextView tvCode = new TextView(requireContext());
            String code = (r.getRoomCode() != null && !r.getRoomCode().trim().isEmpty())
                    ? r.getRoomCode().trim()
                    : (r.getTitle() != null && !r.getTitle().trim().isEmpty() ? r.getTitle().trim() : "Phòng");
            tvCode.setText(code);
            tvCode.setTextSize(13);
            tvCode.setSingleLine(true);
            tvCode.setEllipsize(TextUtils.TruncateAt.END);
            tvCode.setTypeface(null, android.graphics.Typeface.BOLD);
            tvCode.setTextColor(ContextCompat.getColor(requireContext(), isCurrent ? R.color.white : R.color.text_primary));

            LinearLayout.LayoutParams lpCode = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            lpCode.setMarginEnd((int) (6 * density));
            row1.addView(tvCode, lpCode);

            TextView tvBadge = new TextView(requireContext());
            tvBadge.setTextSize(10);
            tvBadge.setTypeface(null, android.graphics.Typeface.BOLD);
            if (isCurrent) {
                tvBadge.setText("Đang xem");
                tvBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            } else {
                tvBadge.setText("Còn trống");
                tvBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_available));
            }
            row1.addView(tvBadge);
            chip.addView(row1);

            TextView tvSub = new TextView(requireContext());
            String floorPart = (r.getFloor() != null && !r.getFloor().trim().isEmpty()) ? r.getFloor().trim() : "";
            String areaPart = r.getArea() > 0 ? r.getFormattedArea() : "";
            String subText = !floorPart.isEmpty() && !areaPart.isEmpty()
                    ? (floorPart + " • " + areaPart)
                    : (!floorPart.isEmpty() ? floorPart : areaPart);
            tvSub.setText(subText);
            tvSub.setTextSize(11);
            tvSub.setSingleLine(true);
            tvSub.setEllipsize(TextUtils.TruncateAt.END);
            tvSub.setTextColor(ContextCompat.getColor(requireContext(), isCurrent ? R.color.primary_light : R.color.text_secondary));
            tvSub.setPadding(0, (int) (3 * density), 0, (int) (2 * density));
            chip.addView(tvSub);

            TextView tvPrice = new TextView(requireContext());
            tvPrice.setText(r.getFormattedPrice());
            tvPrice.setTextSize(13);
            tvPrice.setSingleLine(true);
            tvPrice.setEllipsize(TextUtils.TruncateAt.END);
            tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);
            tvPrice.setTextColor(ContextCompat.getColor(requireContext(), isCurrent ? R.color.white : R.color.primary_dark));
            chip.addView(tvPrice);

            if (!isCurrent) {
                chip.setClickable(true);
                chip.setFocusable(true);
                chip.setOnClickListener(v -> {
                    this.room = r;
                    this.isFavorite = roomRepository != null ? roomRepository.isFavorite(r.getId()) : r.isFavorite();
                    this.imageGalleryList = r.getFullImageGallery();
                    if (r.getId() != null) {
                        startObservingRoomRealtime(r.getId());
                    }
                    setupImageSlider();
                    bindRoomDetails();
                    updateFavoriteButtonState();
                    binding.nestedScrollView.smoothScrollTo(0, 0);
                    showToast("Đang xem " + code + " (" + buildingName + ")");
                });
            }

            binding.layoutSameBuildingChips.addView(chip);
        }
    }

    private void bindRatingAndReviews() {
        if (!isAdded() || getContext() == null || binding == null || room == null) return;

        double rating = room.getRating();
        int reviewCount = room.getReviewCount();

        if (reviewCount > 0 && rating > 0) {
            String formattedRating = String.format(Locale.US, "%.1f", rating);
            binding.tvDetailRatingSummary.setText(String.format(Locale.US, "★ %s (%d đánh giá)", formattedRating, reviewCount));
            binding.tvAverageRatingBig.setText(formattedRating);
            binding.tvTotalReviewsSub.setText(String.format(Locale.US, "Dựa trên %d đánh giá thực tế từ khách thuê", reviewCount));
            String qualityLabel = rating >= 4.7 ? "Rất hài lòng"
                    : (rating >= 4.0 ? "Hài lòng" : "Đánh giá thực tế");
            binding.tvRatingStarsVisual.setText(buildStarsString((int) Math.round(rating)) + " • " + qualityLabel);
        } else {
            binding.tvDetailRatingSummary.setText("Chưa có đánh giá");
            binding.tvAverageRatingBig.setText("--");
            binding.tvRatingStarsVisual.setText("Chưa có đánh giá");
            binding.tvTotalReviewsSub.setText("Chưa có nhận xét nào từ khách thuê");
        }

        binding.layoutReviewsContainer.removeAllViews();
        if (roomRepository == null || room.getId() == null || room.getId().trim().isEmpty()) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        roomRepository.getRoomReviews(room.getId(), new RoomRepository.Callback<List<RoomReview>>() {
            @Override
            public void onSuccess(List<RoomReview> reviews) {
                if (!isAdded() || binding == null) return;
                binding.layoutReviewsContainer.removeAllViews();
                if (reviews == null || reviews.isEmpty()) {
                    TextView tvEmpty = new TextView(requireContext());
                    tvEmpty.setText("Hãy là người đầu tiên gửi đánh giá thực tế cho phòng này.");
                    tvEmpty.setTextSize(13);
                    tvEmpty.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_hint));
                    tvEmpty.setPadding(0, (int) (8 * density), 0, (int) (4 * density));
                    binding.layoutReviewsContainer.addView(tvEmpty);
                    return;
                }

                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm - dd/MM/yyyy", Locale.getDefault());
                for (RoomReview rev : reviews) {
                    String timeStr = rev.getCreatedAt() > 0 ? sdf.format(new Date(rev.getCreatedAt())) : "";
                    addReviewItemView(
                            rev.getAuthorName().isEmpty() ? "Khách thuê" : rev.getAuthorName(),
                            rev.getRating(),
                            timeStr,
                            rev.getComment(),
                            density
                    );
                }
            }

            @Override
            public void onError(String errorMessage) {
                // Không chèn dữ liệu giả khi lỗi
            }
        });
    }

    private String buildStarsString(int stars) {
        int clamped = Math.max(1, Math.min(5, stars));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i < clamped ? "★" : "☆");
        }
        return sb.toString();
    }

    private void addReviewItemView(String author, int stars, String time, String comment, float density) {
        if (!isAdded() || getContext() == null) return;
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_input_field_white);
        int pad = (int) (12 * density);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = (int) (8 * density);
        card.setLayoutParams(params);

        LinearLayout topRow = new LinearLayout(requireContext());
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvAuthor = new TextView(requireContext());
        tvAuthor.setText(author);
        tvAuthor.setTextSize(13f);
        tvAuthor.setTypeface(null, Typeface.BOLD);
        tvAuthor.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        LinearLayout.LayoutParams authorParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tvAuthor.setLayoutParams(authorParams);

        TextView tvStars = new TextView(requireContext());
        tvStars.setText(buildStarsString(stars));
        tvStars.setTextSize(12f);
        tvStars.setTypeface(null, Typeface.BOLD);
        tvStars.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary));

        topRow.addView(tvAuthor);
        topRow.addView(tvStars);

        TextView tvComment = new TextView(requireContext());
        tvComment.setText(comment);
        tvComment.setTextSize(13f);
        tvComment.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        LinearLayout.LayoutParams commentParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        commentParams.topMargin = (int) (4 * density);
        tvComment.setLayoutParams(commentParams);

        TextView tvTime = new TextView(requireContext());
        tvTime.setText(time);
        tvTime.setTextSize(11f);
        tvTime.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_hint));
        LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        timeParams.topMargin = (int) (4 * density);
        tvTime.setLayoutParams(timeParams);

        card.addView(topRow);
        card.addView(tvComment);
        card.addView(tvTime);

        binding.layoutReviewsContainer.addView(card);
    }

    private void showWriteReviewDialog() {
        if (!isAdded() || getContext() == null || room == null) return;
        float density = getResources().getDisplayMetrics().density;
        int pad = (int) (20 * density);

        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, (int) (4 * density), 0, (int) (4 * density));

        TextView tvRatingHint = new TextView(requireContext());
        tvRatingHint.setText("★★★★★ • 5 sao (Rất hài lòng)");
        tvRatingHint.setTextSize(14f);
        tvRatingHint.setTypeface(null, Typeface.BOLD);
        tvRatingHint.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary));
        tvRatingHint.setGravity(Gravity.CENTER_HORIZONTAL);
        container.addView(tvRatingHint);

        RatingBar ratingBar = new RatingBar(requireContext(), null, android.R.attr.ratingBarStyleIndicator);
        ratingBar.setNumStars(5);
        ratingBar.setStepSize(1.0f);
        ratingBar.setRating(5.0f);
        ratingBar.setIsIndicator(false);
        LinearLayout.LayoutParams rbParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rbParams.gravity = Gravity.CENTER_HORIZONTAL;
        rbParams.topMargin = (int) (8 * density);
        rbParams.bottomMargin = (int) (12 * density);
        ratingBar.setLayoutParams(rbParams);
        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) -> {
            int stars = Math.max(1, Math.round(rating));
            if (rating < 1f) {
                bar.setRating(1f);
            }
            String desc = stars == 5 ? "Rất hài lòng"
                    : stars == 4 ? "Khá tốt"
                    : stars == 3 ? "Bình thường"
                    : stars == 2 ? "Cần cải thiện" : "Chưa hài lòng";
            tvRatingHint.setText(buildStarsString(stars) + " • " + stars + " sao (" + desc + ")");
        });
        container.addView(ratingBar);

        EditText etComment = new EditText(requireContext());
        etComment.setHint("Chia sẻ trải nghiệm thực tế của bạn về phòng trọ, giờ giấc, chủ nhà...");
        etComment.setMinLines(3);
        etComment.setMaxLines(5);
        etComment.setGravity(Gravity.TOP | Gravity.START);
        etComment.setTextSize(13f);
        etComment.setBackgroundResource(R.drawable.bg_input_field_white);
        int inputPad = (int) (12 * density);
        etComment.setPadding(inputPad, inputPad, inputPad, inputPad);

        // Hàng gợi ý nhận xét nhanh
        LinearLayout quickTagsLayout = new LinearLayout(requireContext());
        quickTagsLayout.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tagsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        tagsParams.bottomMargin = (int) (10 * density);
        quickTagsLayout.setLayoutParams(tagsParams);

        String[] quickTags = new String[]{"Phòng giống ảnh 100%", "Chủ nhà nhiệt tình", "An ninh tốt"};
        for (String tag : quickTags) {
            TextView chip = new TextView(requireContext());
            chip.setText("+ " + tag);
            chip.setTextSize(11f);
            chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
            chip.setBackgroundResource(R.drawable.bg_pill_chip);
            int chipPadH = (int) (8 * density);
            int chipPadV = (int) (4 * density);
            chip.setPadding(chipPadH, chipPadV, chipPadH, chipPadV);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cp.rightMargin = (int) (6 * density);
            chip.setLayoutParams(cp);
            chip.setOnClickListener(v -> {
                String current = etComment.getText() != null ? etComment.getText().toString().trim() : "";
                String updated = current.isEmpty() ? tag : (current + ", " + tag.toLowerCase());
                etComment.setText(updated);
                etComment.setSelection(updated.length());
            });
            quickTagsLayout.addView(chip);
        }

        container.addView(quickTagsLayout);
        container.addView(etComment);

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_GOLD)
                .setIcon("⭐")
                .setTitle("Đánh giá phòng trọ")
                .setSubtitle(room.getTitle())
                .setCustomView(container)
                .setSecondaryButton("Hủy", null)
                .setPrimaryButton("Gửi đánh giá", dialog -> {
                    int selectedStars = Math.max(1, Math.round(ratingBar.getRating()));
                    String comment = etComment.getText() != null ? etComment.getText().toString().trim() : "";
                    if (comment.isEmpty()) {
                        showToast("Vui lòng nhập nhận xét thực tế của bạn");
                        return;
                    }
                    submitUserReview(selectedStars, comment);
                })
                .show();
    }

    private void submitUserReview(int stars, String comment) {
        if (!isAdded() || getContext() == null || room == null || room.getId() == null || roomRepository == null) return;

        User currentUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        if (currentUser == null || currentUser.getUserId() == null || currentUser.getUserId().isEmpty()) {
            showToast("Vui lòng đăng nhập để gửi đánh giá");
            return;
        }
        String authorName = (currentUser.getFullName() != null && !currentUser.getFullName().isEmpty())
                ? currentUser.getFullName()
                : "Khách thuê";

        RoomReview review = new RoomReview(
                room.getId(),
                currentUser.getUserId(),
                authorName,
                stars,
                comment,
                System.currentTimeMillis()
        );

        roomRepository.addRoomReview(room.getId(), review, new RoomRepository.Callback<Room>() {
            @Override
            public void onSuccess(Room updatedRoom) {
                if (!isAdded() || getContext() == null) return;
                if (updatedRoom != null) {
                    room = updatedRoom;
                }
                bindRatingAndReviews();
                showToast("Cảm ơn bạn! Đã lưu đánh giá " + stars + " sao lên Firebase.");
                if (room.getLandlordId() != null && !room.getLandlordId().isEmpty()) {
                    NotificationHelper.sendRealtimeNotification(
                            requireContext(),
                            "LANDLORD",
                            room.getLandlordId(),
                            "⭐ Đánh giá mới (" + stars + " sao)",
                            authorName + " vừa đánh giá phòng '" + room.getTitle() + "': " + comment,
                            "rating"
                    );
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) return;
                showToast("Không thể gửi đánh giá: " + errorMessage);
            }
        });
    }

    private void updateFavoriteButtonState() {
        if (!isAdded() || getContext() == null) return;
        if (isFavorite) {
            binding.ivFavoriteIcon.setImageResource(R.drawable.ic_heart_filled);
            binding.ivFavoriteIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.favorite_red));
        } else {
            binding.ivFavoriteIcon.setImageResource(R.drawable.ic_heart_outline);
            binding.ivFavoriteIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.text_primary));
        }
    }

    @Override
    protected void initListener() {
        // Nút quay lại (Navigate Up trong NavController)
        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        // Nút chia sẻ tin đăng
        binding.btnShare.setOnClickListener(v -> shareListing());

        // Nút báo cáo tin đăng vi phạm (Khách thuê -> gửi Realtime cho Admin)
        binding.btnReportRoom.setOnClickListener(v -> showReportListingDialog());
        binding.btnReportListingFooter.setOnClickListener(v -> showReportListingDialog());

        // Nút lưu tin đăng yêu thích
        binding.btnFavoriteDetail.setOnClickListener(v -> {
            if (room == null) return;
            isFavorite = !isFavorite;
            room.setFavorite(isFavorite);
            if (roomRepository != null && room.getId() != null) {
                roomRepository.toggleFavorite(room.getId(), null);
            }
            updateFavoriteButtonState();
            showToast(isFavorite ? "Đã lưu vào danh sách yêu thích!" : "Đã hủy lưu tin đăng.");
        });

        // Nút Đánh giá & Nhận xét phòng trọ
        binding.btnWriteReview.setOnClickListener(v -> showWriteReviewDialog());
        binding.btnQuickRate.setOnClickListener(v -> showWriteReviewDialog());
        binding.tvDetailRatingSummary.setOnClickListener(v -> {
            binding.nestedScrollView.smoothScrollTo(0, binding.cardRatingSection.getTop());
        });

        // Xem bản đồ lớn
        binding.btnOpenMap.setOnClickListener(v -> openMapLocation());
        binding.cardMapPreview.setOnClickListener(v -> openMapLocation());

        // Nhắn tin cho chủ trọ
        binding.btnChatLandlord.setOnClickListener(v -> chatWithLandlord());

        // Nút Sticky 1: Gọi điện trực tiếp cho chủ nhà (Quay số)
        binding.btnCallLandlord.setOnClickListener(v -> makePhoneCall());

        // Nút Sticky 2: Đặt lịch xem phòng
        binding.btnBookTour.setOnClickListener(v -> {
            if (room == null) return;
            if (isCurrentUserRoomOwner()) {
                showToast("Đây là phòng do bạn đăng, không thể tự đặt lịch xem phòng.");
                return;
            }
            if (isCurrentUserLandlord()) {
                showToast("Tài khoản Chủ trọ không thể đặt lịch xem phòng. Vui lòng sử dụng tài khoản Khách thuê.");
                return;
            }
            if ("RENTED".equalsIgnoreCase(room.getStatus())) {
                showToast("Phòng này hiện đã được cho thuê. Quý khách vui lòng tham khảo các căn khác cùng tòa.");
                return;
            }
            if ("PENDING_REVIEW".equalsIgnoreCase(room.getModerationStatus())) {
                showToast("Tin đăng này đang chờ Admin kiểm duyệt, chưa thể đặt lịch xem phòng.");
                return;
            }
            if ("REJECTED".equalsIgnoreCase(room.getModerationStatus())) {
                showToast("Tin đăng này đã bị từ chối kiểm duyệt.");
                return;
            }
            if (!room.isListingActive()) {
                showToast("Chủ trọ hiện đang tạm ẩn tin đăng phòng này. Quý khách vui lòng chọn phòng khác cùng tòa.");
                return;
            }
            openBookAppointment(v);
        });
    }

    /**
     * Hộp thoại cho Khách thuê gửi báo cáo tin đăng vi phạm lên Firestore ("reports")
     * và đẩy thông báo Realtime sang Admin để xác minh.
     */
    private void showReportListingDialog() {
        if (!isAdded() || getContext() == null || room == null) return;
        if (isCurrentUserRoomOwner()) {
            showToast("Bạn không thể tự báo cáo tin đăng phòng của chính mình.");
            return;
        }
        if (isCurrentUserLandlord()) {
            showToast("Chức năng báo cáo tin đăng chỉ dành cho tài khoản Khách thuê.");
            return;
        }
        User currentUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        if (currentUser == null || currentUser.getUserId() == null || currentUser.getUserId().trim().isEmpty()) {
            showToast("Vui lòng đăng nhập để gửi báo cáo tin vi phạm.");
            return;
        }
        if (reportRepository == null) {
            showToast("Hệ thống báo cáo chưa sẵn sàng, vui lòng thử lại.");
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);

        TextView tvCategoryLabel = new TextView(requireContext());
        tvCategoryLabel.setText("Chọn loại vi phạm:");
        tvCategoryLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        tvCategoryLabel.setTextSize(13f);
        tvCategoryLabel.setTypeface(null, Typeface.BOLD);
        container.addView(tvCategoryLabel);

        android.widget.RadioGroup radioGroup = new android.widget.RadioGroup(requireContext());
        radioGroup.setOrientation(android.widget.RadioGroup.VERTICAL);
        LinearLayout.LayoutParams rgLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rgLp.topMargin = (int) (6 * density);
        radioGroup.setLayoutParams(rgLp);

        for (int i = 0; i < ViolationReport.CATEGORIES.length; i++) {
            android.widget.RadioButton rb = new android.widget.RadioButton(requireContext());
            rb.setId(View.generateViewId());
            rb.setText(ViolationReport.CATEGORIES[i]);
            rb.setTextSize(13f);
            rb.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            rb.setTag(ViolationReport.CATEGORIES[i]);
            radioGroup.addView(rb);
            if (i == 0) rb.setChecked(true);
        }
        container.addView(radioGroup);

        TextView tvReasonLabel = new TextView(requireContext());
        tvReasonLabel.setText("Mô tả chi tiết phản ánh:");
        tvReasonLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        tvReasonLabel.setTextSize(13f);
        tvReasonLabel.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams rlLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlLp.topMargin = (int) (10 * density);
        tvReasonLabel.setLayoutParams(rlLp);
        container.addView(tvReasonLabel);

        EditText etReason = new EditText(requireContext());
        etReason.setHint("Mô tả rõ sai lệch hoặc vấn đề bạn gặp phải (tối thiểu 10 ký tự)...");
        etReason.setMinLines(3);
        etReason.setMaxLines(5);
        etReason.setTextSize(13f);
        etReason.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        etReason.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.text_hint));
        int pad = (int) (10 * density);
        etReason.setPadding(pad, pad, pad, pad);
        etReason.setBackgroundResource(R.drawable.bg_pill_search_tag);
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        etLp.topMargin = (int) (6 * density);
        etReason.setLayoutParams(etLp);
        container.addView(etReason);

        String roomCode = (room.getRoomCode() != null && !room.getRoomCode().trim().isEmpty())
                ? room.getRoomCode().trim() : "Phòng trọ";
        String roomTitle = (room.getTitle() != null && !room.getTitle().trim().isEmpty())
                ? room.getTitle().trim() : roomCode;

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_DANGER)
                .setIcon("🚩")
                .setTitle("Báo cáo tin đăng vi phạm")
                .setSubtitle("Phản ánh của bạn sẽ được gửi trực tiếp tới Quản trị viên RentHub theo thời gian thực để xác minh và xử lý.")
                .addInfoRow("Phòng bị báo cáo", roomCode + " • " + roomTitle)
                .setCustomView(container)
                .setAutoDismissPrimary(false)
                .setSecondaryButton("Hủy", null)
                .setPrimaryButton("Gửi báo cáo", dialog -> {
                    if (isSubmittingReport) return;
                    if (!isNetworkAvailable()) {
                        showToast("Không có kết nối mạng. Vui lòng thử lại.");
                        return;
                    }
                    int checkedId = radioGroup.getCheckedRadioButtonId();
                    View checkedView = radioGroup.findViewById(checkedId);
                    String selectedCategory = (checkedView != null && checkedView.getTag() instanceof String)
                            ? (String) checkedView.getTag()
                            : ViolationReport.CATEGORIES[0];

                    String reason = etReason.getText() != null ? etReason.getText().toString().trim() : "";
                    if (reason.length() < ViolationReport.MIN_REASON_LENGTH) {
                        etReason.setError("Vui lòng nhập chi tiết phản ánh tối thiểu " + ViolationReport.MIN_REASON_LENGTH + " ký tự");
                        etReason.requestFocus();
                        return;
                    }

                    isSubmittingReport = true;
                    Context appCtx = requireContext().getApplicationContext();

                    ViolationReport report = new ViolationReport();
                    report.setTargetRoomId(room.getId());
                    report.setRoomId(room.getId());
                    report.setRoomTitle(roomTitle);
                    report.setRoomCode(roomCode);
                    report.setLandlordId(room.getLandlordId());
                    report.setLandlordName(room.getLandlordName() != null ? room.getLandlordName() : "Chủ trọ");
                    report.setReporterId(currentUser.getUserId().trim());
                    report.setReporterName(currentUser.getFullName() != null && !currentUser.getFullName().trim().isEmpty()
                            ? currentUser.getFullName().trim() : "Khách thuê");
                    report.setReporterPhone(currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber().trim() : "");
                    report.setReportCategory(selectedCategory);
                    report.setReportReason(reason);

                    reportRepository.submitReport(report, new ReportRepository.Callback<String>() {
                        @Override
                        public void onSuccess(String reportId) {
                            isSubmittingReport = false;
                            // 1. Đẩy thông báo Realtime sang Quản trị viên (Web Admin + Mobile Admin) để xác minh ngay
                            NotificationHelper.sendRealtimeNotification(
                                    appCtx,
                                    "ADMIN",
                                    null,
                                    "🚩 Báo cáo tin vi phạm mới (" + roomCode + ")",
                                    report.getReporterName() + " vừa báo cáo phòng '" + roomTitle
                                            + "' — Loại: " + selectedCategory + ". Lý do: \"" + reason + "\".",
                                    "report"
                            );
                            // 2. Đẩy thông báo cảnh báo Realtime tới Chủ trọ sở hữu phòng (ẩn danh người báo cáo)
                            if (room.getLandlordId() != null && !room.getLandlordId().trim().isEmpty()) {
                                NotificationHelper.sendRealtimeNotification(
                                        appCtx,
                                        "LANDLORD",
                                        room.getLandlordId().trim(),
                                        "⚠️ Tin phòng của bạn vừa bị báo cáo (" + roomCode + ")",
                                        "Tin đăng '" + roomTitle + "' vừa nhận phản ánh về: " + selectedCategory
                                                + ". Quản trị viên đang xác minh; bạn có thể theo dõi trong mục Tin bị báo cáo.",
                                        "report"
                                );
                            }
                            // 3. Lưu thông báo xác nhận cục bộ cho Khách thuê
                            NotificationHelper.addNotification(
                                    appCtx,
                                    "🚩 Đã gửi báo cáo vi phạm",
                                    "Báo cáo về phòng '" + roomTitle + "' (" + selectedCategory
                                            + ") đã được gửi tới Quản trị viên để xác minh.",
                                    false
                            );
                            if (isAdded()) {
                                try {
                                    if (dialog.isShowing()) dialog.dismiss();
                                } catch (Exception ignored) {}
                                showToast("Đã gửi báo cáo vi phạm tới Quản trị viên để xác minh!");
                            }
                        }

                        @Override
                        public void onError(String errorMessage) {
                            isSubmittingReport = false;
                            if (isAdded()) {
                                showToast(errorMessage != null ? errorMessage : "Không thể gửi báo cáo vi phạm");
                            }
                        }
                    });
                })
                .show();
    }

    private void shareListing() {
        if (room == null) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareBody = "🏡 " + room.getTitle() + "\n" +
                "💰 Giá thuê: " + room.getFormattedPrice() + "\n" +
                "📍 Địa chỉ: " + room.getAddress() + "\n" +
                "Xem ngay trên ứng dụng RentHub: https://renthub.vn/room/" + room.getId();
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, room.getTitle());
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(shareIntent, "Chia sẻ tin đăng phòng trọ"));
    }

    private void openFullscreenGallery(int startPosition) {
        Bundle bundle = new Bundle();
        bundle.putStringArrayList(ImageGalleryFragment.ARG_IMAGES, new ArrayList<>(imageGalleryList));
        bundle.putInt(ImageGalleryFragment.ARG_CURRENT_INDEX, startPosition);
        Navigation.findNavController(requireView()).navigate(R.id.action_room_detail_to_gallery, bundle);
    }

    private void openMapLocation() {
        if (!isAdded() || getContext() == null) return;
        try {
            Navigation.findNavController(requireView()).navigate(R.id.action_room_detail_to_map);
        } catch (Exception e) {
            String uriStr = "geo:0,0?q=" + Uri.encode(room.getAddress());
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            startActivity(mapIntent);
        }
    }

    private void chatWithLandlord() {
        String phone = room != null ? room.getLandlordPhone() : null;
        if (phone == null || phone.trim().isEmpty()) {
            showToast("Chủ phòng chưa cập nhật số điện thoại liên hệ");
            return;
        }
        Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
        smsIntent.setData(Uri.parse("smsto:" + phone.trim()));
        smsIntent.putExtra("sms_body", "Xin chào " + (room.getLandlordName() != null ? room.getLandlordName() : "") +
                ", mình quan tâm tới phòng '" + (room.getTitle() != null ? room.getTitle() : "") + "' trên ứng dụng RentHub.");
        startActivity(smsIntent);
    }

    private void makePhoneCall() {
        String phone = room != null ? room.getLandlordPhone() : null;
        if (phone == null || phone.trim().isEmpty()) {
            showToast("Chủ phòng chưa cập nhật số điện thoại liên hệ");
            return;
        }
        Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.trim()));
        startActivity(callIntent);
    }

    private void openBookAppointment(View v) {
        if (room == null) return;
        Bundle bundle = new Bundle();
        bundle.putSerializable(BookAppointmentFragment.ARG_ROOM, room);
        Navigation.findNavController(v).navigate(R.id.action_room_detail_to_book_appointment, bundle);
    }

    @Override
    protected void initData() {}

    @Override
    public void onDestroyView() {
        if (roomListenerRegistration != null) {
            roomListenerRegistration.remove();
            roomListenerRegistration = null;
        }
        if (binding != null && pageChangeCallback != null) {
            binding.vpImageSlider.unregisterOnPageChangeCallback(pageChangeCallback);
            pageChangeCallback = null;
        }
        super.onDestroyView();
    }
}
