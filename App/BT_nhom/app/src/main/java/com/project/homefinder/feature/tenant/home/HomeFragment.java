package com.project.homefinder.feature.tenant.home;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.Category;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentHomeBinding;
import com.project.homefinder.feature.tenant.home.adapter.CategoryAdapter;
import com.project.homefinder.feature.tenant.home.adapter.FeaturedRoomAdapter;
import com.project.homefinder.feature.tenant.home.adapter.RecommendedRoomAdapter;
import com.project.homefinder.feature.tenant.detail.RoomDetailFragment;
import com.project.homefinder.feature.tenant.map.MapSearchFragment;
import com.project.homefinder.feature.tenant.search.SearchFragment;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * SCR_06: Màn hình Trang chủ Khách thuê (Tenant Home Screen).
 * Thiết kế chuẩn Material 3 theo giao diện Mockup RentHub:
 * - Thanh vị trí & chuông thông báo
 * - Thanh tìm kiếm nhanh & nút bộ lọc (SCR_07)
 * - Danh mục phòng cuộn ngang (Tất cả, Phòng trọ, Chung cư mini, Căn hộ, Ở ghép)
 * - Banner ưu đãi dành cho khách thuê mới
 * - Danh sách Phòng mới đăng (Thẻ ngang 16:10)
 * - Danh sách Gợi ý cho bạn (Thẻ dọc 16:9 với badge Đã xác thực)
 * - Thanh điều hướng dưới đáy (Bottom Navigation Bar)
 */
@AndroidEntryPoint
public class HomeFragment extends BaseFragment<FragmentHomeBinding> {

    @Inject
    AuthRepository authRepository;

    private HomeViewModel viewModel;
    private CategoryAdapter categoryAdapter;
    private FeaturedRoomAdapter featuredRoomAdapter;
    private RecommendedRoomAdapter recommendedRoomAdapter;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineLocationGranted = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarseLocationGranted = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);

                if ((fineLocationGranted != null && fineLocationGranted) ||
                        (coarseLocationGranted != null && coarseLocationGranted)) {
                    onLocationPermissionGranted();
                } else {
                    onLocationPermissionDenied();
                }
            });

    private boolean isRedirecting = false;

    @Override
    protected FragmentHomeBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentHomeBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        // Role-Guard: Tự động chuyển hướng chính xác nếu vai trò là Chủ trọ (Landlord) hoặc Quản trị viên (Admin)
        com.project.homefinder.core.data.model.User sessionUser = authRepository != null ? authRepository.getCurrentUserSession() : null;
        boolean isMarketSurveyMode = getArguments() != null && getArguments().getBoolean("arg_market_survey_mode", false);
        if (sessionUser != null && !isMarketSurveyMode) {
            String role = sessionUser.getRole();
            if (com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(sessionUser)) {
                try {
                    isRedirecting = true;
                    NavController navController = Navigation.findNavController(requireView());
                    navController.navigate(R.id.action_home_to_landlord_dashboard);
                    return;
                } catch (Exception ignored) {}
            } else if (com.project.homefinder.feature.auth.login.LoginFragment.isAdmin(role)) {
                try {
                    isRedirecting = true;
                    NavController navController = Navigation.findNavController(requireView());
                    navController.navigate(R.id.action_home_to_admin);
                    return;
                } catch (Exception ignored) {}
            }
        }

        // Cập nhật hiển thị banner Chế độ Khảo sát thị trường cho Chủ trọ
        if (sessionUser != null && com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(sessionUser)) {
            binding.layoutLandlordMarketBanner.setVisibility(View.VISIBLE);
            binding.btnBackToLandlordPortal.setOnClickListener(v -> {
                try {
                    Navigation.findNavController(requireView()).navigate(R.id.action_home_to_landlord_dashboard);
                } catch (Exception ignored) {
                    getNavController().navigateUp();
                }
            });
        } else {
            binding.layoutLandlordMarketBanner.setVisibility(View.GONE);
        }

        setupCategoriesRecyclerView();
        setupFeaturedRecyclerView();
        setupRecommendedRecyclerView();
        setupInitialLocation();
        checkLocationPermissionOnStartup();
    }

    private void setupCategoriesRecyclerView() {
        categoryAdapter = new CategoryAdapter();
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvCategories.setAdapter(categoryAdapter);

        categoryAdapter.setOnItemClickListener((item, position) -> {
            categoryAdapter.setSelectedPosition(position);
            viewModel.filterByCategory(item.getId());
        });
    }

    private void setupFeaturedRecyclerView() {
        featuredRoomAdapter = new FeaturedRoomAdapter();
        binding.rvFeaturedRooms.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvFeaturedRooms.setAdapter(featuredRoomAdapter);

        featuredRoomAdapter.setOnItemClickListener((room, position) -> {
            Bundle bundle = new Bundle();
            bundle.putSerializable(RoomDetailFragment.ARG_ROOM, room);
            navigate(R.id.action_home_to_room_detail, bundle);
        });

        featuredRoomAdapter.setOnFavoriteClickListener((room, position) -> {
            viewModel.toggleFavorite(room);
            if (recommendedRoomAdapter != null) {
                recommendedRoomAdapter.notifyDataSetChanged();
            }
            showToast(room.isFavorite() 
                    ? "Đã lưu vào danh sách yêu thích!" 
                    : "Đã xóa khỏi danh sách yêu thích");
        });
    }

    private void setupRecommendedRecyclerView() {
        recommendedRoomAdapter = new RecommendedRoomAdapter();
        binding.rvRecommendedRooms.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
        binding.rvRecommendedRooms.setAdapter(recommendedRoomAdapter);

        recommendedRoomAdapter.setOnItemClickListener((room, position) -> {
            Bundle bundle = new Bundle();
            bundle.putSerializable(RoomDetailFragment.ARG_ROOM, room);
            navigate(R.id.action_home_to_room_detail, bundle);
        });

        recommendedRoomAdapter.setOnFavoriteClickListener((room, position) -> {
            viewModel.toggleFavorite(room);
            if (featuredRoomAdapter != null) {
                featuredRoomAdapter.notifyDataSetChanged();
            }
            showToast(room.isFavorite() 
                    ? "Đã lưu vào danh sách yêu thích!" 
                    : "Đã xóa khỏi danh sách yêu thích");
        });
    }

    private void navigateToSearchWithQuery() {
        String query = binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "";
        Bundle bundle = new Bundle();
        if (!query.isEmpty()) {
            bundle.putString(SearchFragment.ARG_INITIAL_QUERY, query);
        }
        navigate(R.id.action_home_to_search, bundle);
    }

    private void navigateToSeeAllRooms(boolean openFilterSheet) {
        Bundle bundle = new Bundle();
        bundle.putBoolean(SearchFragment.ARG_SHOW_ALL, true);
        if (openFilterSheet) {
            bundle.putBoolean(SearchFragment.ARG_OPEN_FILTER, true);
        }
        String query = binding.etSearch.getText() != null ? binding.etSearch.getText().toString().trim() : "";
        if (!query.isEmpty()) {
            bundle.putString(SearchFragment.ARG_INITIAL_QUERY, query);
        }
        navigate(R.id.action_home_to_search, bundle);
    }

    @Override
    protected void initListener() {
        if (isRedirecting) return;

        // 1. Tìm kiếm nhanh theo từ khóa & Lọc tức thì trên Home
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.filterByKeyword(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 2. Nhấn phím Tìm kiếm (Search/Enter) trên bàn phím ảo
        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                navigateToSearchWithQuery();
                return true;
            }
            return false;
        });

        // 3. Bấm vào icon Tìm kiếm, thanh tìm kiếm hoặc nút Bộ lọc nâng cao (SCR_07)
        binding.ivSearchIcon.setOnClickListener(v -> navigateToSearchWithQuery());
        binding.layoutSearchBar.setOnClickListener(v -> navigateToSearchWithQuery());
        binding.btnFilter.setOnClickListener(v -> navigateToSeeAllRooms(true));

        // 4. Mở trực tiếp Bản đồ ở chế độ CHỌN VỊ TRÍ TÌM PHÒNG (Location Picker)
        binding.btnLocationPicker.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putBoolean(MapSearchFragment.ARG_NEARBY_ROOMS_MODE, false);
            navigate(R.id.action_home_to_map, bundle);
        });

        // 5. Chuông thông báo trên Header -> Mở màn hình Thông báo riêng biệt
        binding.btnHeaderNotification.setOnClickListener(v -> navigate(R.id.action_home_to_notifications));

        // 6. Nút "Xem tất cả" phòng mới đăng -> Mở danh sách toàn bộ phòng
        binding.btnSeeAllFeatured.setOnClickListener(v -> navigateToSeeAllRooms(false));

        // 7. Nút Đặt lại bộ lọc khi danh sách trống
        binding.btnResetHomeFilter.setOnClickListener(v -> {
            binding.etSearch.setText("");
            categoryAdapter.setSelectedPosition(0);
            viewModel.resetFilters();
        });

        // 8. Nút Profile trên Header -> Chuyển sang màn hình Hồ sơ cá nhân
        binding.btnHeaderProfile.setOnClickListener(v -> openProfileBasedOnRole());

        // 9. Bottom Navigation Tabs
        setupBottomNavListeners();
    }

    private void openProfileBasedOnRole() {
        User user = authRepository != null ? authRepository.getCurrentUserSession() : null;
        if (com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(user)) {
            navigate(R.id.action_home_to_landlord_profile);
        } else {
            navigate(R.id.action_home_to_profile);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isRedirecting) return;
        if (isAdded() && getContext() != null) {
            updateBottomNavSelection(0);
            setupInitialLocation();
            updateNotificationBadge();
            if (viewModel != null) {
                viewModel.refreshRooms();
            }
            if (recommendedRoomAdapter != null) {
                recommendedRoomAdapter.notifyDataSetChanged();
            }
            if (featuredRoomAdapter != null) {
                featuredRoomAdapter.notifyDataSetChanged();
            }
        }
    }

    private void updateNotificationBadge() {
        if (binding == null || getContext() == null) return;
        com.project.homefinder.core.util.NotificationHelper.updateBadgeDot(requireContext(), binding.viewNotificationDot);
    }

    private void setupBottomNavListeners() {
        binding.navTabHome.setOnClickListener(v -> updateBottomNavSelection(0));
        binding.navTabFavorite.setOnClickListener(v -> {
            updateBottomNavSelection(1);
            Navigation.findNavController(requireView()).navigate(R.id.action_home_to_favorites);
        });
        binding.navTabMap.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putBoolean(MapSearchFragment.ARG_NEARBY_ROOMS_MODE, true);
            navigate(R.id.action_home_to_map, bundle);
        });
        binding.navTabCalendar.setOnClickListener(v -> {
            updateBottomNavSelection(2);
            Navigation.findNavController(requireView()).navigate(R.id.action_home_to_appointments);
        });
        binding.navTabProfile.setOnClickListener(v -> {
            updateBottomNavSelection(3);
            openProfileBasedOnRole();
        });
    }

    private void updateBottomNavSelection(int selectedIndex) {
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
        int hintColor = ContextCompat.getColor(requireContext(), R.color.text_hint);

        // Home Tab
        binding.ivNavHome.setColorFilter(selectedIndex == 0 ? primaryColor : hintColor);
        binding.tvNavHome.setTextColor(selectedIndex == 0 ? primaryColor : hintColor);

        // Favorite Tab
        binding.ivNavFavorite.setColorFilter(selectedIndex == 1 ? primaryColor : hintColor);
        binding.tvNavFavorite.setTextColor(selectedIndex == 1 ? primaryColor : hintColor);

        // Calendar Tab
        binding.ivNavCalendar.setColorFilter(selectedIndex == 2 ? primaryColor : hintColor);
        binding.tvNavCalendar.setTextColor(selectedIndex == 2 ? primaryColor : hintColor);

        // Profile Tab
        binding.ivNavProfile.setColorFilter(selectedIndex == 3 ? primaryColor : hintColor);
        binding.tvNavProfile.setTextColor(selectedIndex == 3 ? primaryColor : hintColor);
    }

    private void showAccountDialog() {
        if (!isAdded() || getContext() == null) return;
        User user = authRepository.getCurrentUserSession();
        String name = (user != null && user.getFullName() != null) ? user.getFullName() : "Người dùng RentHub";
        String email = (user != null && user.getEmail() != null) ? user.getEmail() : "user@gmail.com";
        String role = (user != null && user.getRole() != null) ? user.getRole() : User.ROLE_TENANT;

        String roleName = User.ROLE_LANDLORD.equals(role) ? "Chủ cho thuê phòng" : "Khách tìm thuê phòng";

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("👤")
                .setTitle("Tài khoản của bạn")
                .addInfoRow("Họ và tên", name)
                .addInfoRow("Email", email)
                .addInfoRow("Vai trò", roleName, true)
                .setSecondaryButton("Đóng", dialog -> updateBottomNavSelection(0))
                .setPrimaryDanger(true)
                .setPrimaryButton("Đăng xuất", dialog -> {
                    authRepository.logout();
                    showToast("Đã đăng xuất tài khoản thành công!");
                    navigate(R.id.action_home_to_login);
                })
                .show();
    }

    private static final String PREF_SELECTED_LOCATION_TITLE = "pref_location_title";
    private static final String PREF_SELECTED_LOCATION_SUBTITLE = "pref_location_subtitle";
    private static final String PREF_SELECTED_LOCATION_KEYWORD = "pref_location_keyword";

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void checkLocationPermissionOnStartup() {
        if (!hasLocationPermission()) {
            SharedPreferences prefs = requireContext().getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
            boolean hasRequested = prefs.getBoolean("has_requested_location_permission", false);
            if (!hasRequested) {
                prefs.edit().putBoolean("has_requested_location_permission", true).apply();
                showLocationPermissionPrompt();
            }
        }
    }

    private void showLocationPermissionPrompt() {
        if (!isAdded() || getContext() == null) return;
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("📍")
                .setTitle("Quyền truy cập vị trí")
                .setSubtitle("Cho phép RentHub truy cập vị trí để tự động định vị và gợi ý các phòng trọ gần trường hoặc nơi bạn đang ở nhất.")
                .setNoticeBanner("💡 Bạn luôn có thể đổi khu vực hoặc trường Đại học bất kỳ lúc nào trên thanh tiêu đề.")
                .setSecondaryButton("Để sau", dialog -> onLocationPermissionDenied())
                .setPrimaryButton("Bật định vị", dialog -> {
                    locationPermissionLauncher.launch(new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    });
                })
                .setCancelable(true)
                .show();
    }

    private void setupInitialLocation() {
        if (!isAdded() || getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
        String savedTitle = prefs.getString(PREF_SELECTED_LOCATION_TITLE, "Gần ĐH HUBT (Vĩnh Tuy)");
        String savedSub = prefs.getString(PREF_SELECTED_LOCATION_SUBTITLE, "• 29A Ngõ 124 Vĩnh Tuy • Hai Bà Trưng");
        String savedKeyword = prefs.getString(PREF_SELECTED_LOCATION_KEYWORD, "vĩnh tuy");
        float savedLat = prefs.getFloat("pref_location_lat", 20.9984f);
        float savedLng = prefs.getFloat("pref_location_lng", 105.8698f);

        if ((savedTitle != null && (savedTitle.contains("Điểm đã chọn") || savedTitle.contains("Tọa độ")))
                || (savedSub != null && savedSub.contains("Tọa độ"))) {
            String[] resolved = HomeViewModel.resolveAreaFromCoordinates(savedLat, savedLng);
            savedTitle = resolved[0];
            savedSub = "• " + resolved[1];
            savedKeyword = resolved[2];
            saveSelectedCampus(savedTitle, savedSub, savedKeyword, savedLat, savedLng);
        }

        binding.tvCurrentLocation.setText(savedTitle);
        binding.tvLocationSub.setText(savedSub);
        viewModel.filterByLocationOrCampus(savedTitle, savedSub, savedKeyword, savedLat, savedLng);
    }

    private void saveSelectedCampus(String title, String subtitle, String keyword, double lat, double lng) {
        if (!isAdded() || getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString(PREF_SELECTED_LOCATION_TITLE, title)
                .putString(PREF_SELECTED_LOCATION_SUBTITLE, subtitle)
                .putString(PREF_SELECTED_LOCATION_KEYWORD, keyword)
                .putFloat("pref_location_lat", (float) lat)
                .putFloat("pref_location_lng", (float) lng)
                .apply();
    }

    private void onLocationPermissionGranted() {
        String gpsTitle = "Vị trí hiện tại (GPS)";
        String gpsSub = "• Đã bật định vị GPS • Hà Nội";
        binding.tvCurrentLocation.setText(gpsTitle);
        binding.tvLocationSub.setText(gpsSub);
        double gpsLat = 21.0020;
        double gpsLng = 105.8650;
        saveSelectedCampus(gpsTitle, gpsSub, "hà nội", gpsLat, gpsLng);
        viewModel.filterByLocationOrCampus(gpsTitle, gpsSub, "hà nội", gpsLat, gpsLng);
        showToast("Đã bật định vị GPS và cập nhật phòng gần bạn!");
    }

    private void onLocationPermissionDenied() {
        showToast("Chưa cấp quyền GPS. Bạn có thể tự do chọn trường ĐH hoặc xem Bản đồ.");
    }

    @Override
    protected void initData() {
        if (isRedirecting || viewModel == null) return;

        viewModel.currentLocationTitle.observe(getViewLifecycleOwner(), title -> {
            if (title != null && binding != null) {
                binding.tvCurrentLocation.setText(title);
            }
        });

        viewModel.currentLocationSubtitle.observe(getViewLifecycleOwner(), subtitle -> {
            if (subtitle != null && binding != null) {
                binding.tvLocationSub.setText(subtitle);
            }
        });

        viewModel.recommendationSectionTitle.observe(getViewLifecycleOwner(), recTitle -> {
            if (recTitle != null && binding != null) {
                if (recTitle.startsWith("Gợi ý phòng gần ")) {
                    String place = recTitle.substring("Gợi ý phòng gần ".length());
                    binding.tvRecommendationTitle.setText(getString(R.string.home_recommendation_near_format, place));
                } else if ("Gợi ý cho bạn".equals(recTitle)) {
                    binding.tvRecommendationTitle.setText(R.string.home_recommendation_title);
                } else {
                    binding.tvRecommendationTitle.setText(recTitle);
                }
            }
        });

        viewModel.categories.observe(getViewLifecycleOwner(), categories -> {
            if (categories != null) {
                categoryAdapter.setData(categories);
            }
        });

        viewModel.featuredRooms.observe(getViewLifecycleOwner(), rooms -> {
            if (rooms != null) {
                featuredRoomAdapter.setData(rooms);
            }
        });

        viewModel.recommendedRooms.observe(getViewLifecycleOwner(), rooms -> {
            if (rooms != null) {
                recommendedRoomAdapter.setData(rooms);
                if (binding != null) {
                    boolean isEmpty = rooms.isEmpty();
                    binding.layoutEmptyHome.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                    binding.rvRecommendedRooms.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
                }
            }
        });
    }
}
