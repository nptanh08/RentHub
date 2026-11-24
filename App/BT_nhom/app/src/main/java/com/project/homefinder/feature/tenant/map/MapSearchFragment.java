package com.project.homefinder.feature.tenant.map;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.core.data.model.FilterCriteria;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.UniversityLocation;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.util.NotificationHelper;
import com.project.homefinder.core.util.VietnameseTextUtils;
import com.project.homefinder.databinding.FragmentMapSearchBinding;
import com.project.homefinder.feature.tenant.detail.RoomDetailFragment;
import com.project.homefinder.feature.tenant.search.FilterBottomSheetDialogFragment;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MapSearchFragment extends BaseFragment<FragmentMapSearchBinding> {

    public static final String ARG_KEYWORD = "arg_keyword";
    public static final String ARG_FOCUS_LOCATION = "arg_focus_location";
    public static final String ARG_NEARBY_ROOMS_MODE = "arg_nearby_rooms_mode";
    public static final String ARG_IS_LOCATION_PICKER = "arg_is_location_picker";

    @Inject
    RoomRepository roomRepository;

    private final List<Room> allRoomsList = new ArrayList<>();
    private final List<Room> mapRooms = new ArrayList<>();
    private Room currentSelectedRoom;
    private int selectedIndex = -1;
    private float currentZoomLevel = 1.0f;
    private boolean isSatelliteMode = false;
    private boolean isNearbyRoomsMode = false;
    private boolean isLocationPickerMode = false;
    private boolean isWebViewLoaded = false;
    private String activeQuickChip = "none";
    private final FilterCriteria mapCriteria = new FilterCriteria();

    private String currentSelectedPlaceName = "ĐH HUBT (Vĩnh Tuy)";
    private String currentSelectedPlaceSubtitle = "29A Ngõ 124 Vĩnh Tuy, Q. Hai Bà Trưng";
    private String currentSelectedPlaceKeyword = "vĩnh tuy";
    private double currentSelectedPlaceLat = 20.9984;
    private double currentSelectedPlaceLng = 105.8698;

    private MapLocationSuggestionAdapter suggestionAdapter;
    private final List<UniversityLocation> allSuggestions = new ArrayList<>();
    private final List<UniversityLocation> lastLocalSuggestions = new ArrayList<>();
    private boolean isSelectingSuggestion = false;
    private boolean suppressNextLocationToast = false;
    private final android.os.Handler searchDebounceHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable pendingOnlineSuggestRunnable;
    private String pendingInitialSearchQuery = null;

    // Biến phục vụ cử chỉ kéo rê bản đồ (Touch Pan/Drag)
    private float dX = 0f, dY = 0f;
    private float lastTouchX = 0f, lastTouchY = 0f;
    private com.google.firebase.firestore.ListenerRegistration mapRoomsListenerRegistration;

    @Override
    protected FragmentMapSearchBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentMapSearchBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        if (getArguments() != null) {
            isLocationPickerMode = getArguments().getBoolean(ARG_IS_LOCATION_PICKER, false);
            isNearbyRoomsMode = getArguments().getBoolean(ARG_NEARBY_ROOMS_MODE, false);
            String kw = getArguments().getString(ARG_KEYWORD);
            if (kw != null && !kw.trim().isEmpty() && !isLocationPickerMode) {
                isNearbyRoomsMode = true;
            }
        }
        setupMapWebView();
        setupMapPanGesture();
        setupSuggestions();
        updateQuickChipsVisual();
        applyModeUiState();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (currentSelectedRoom != null && currentSelectedRoom.getId() != null && roomRepository != null) {
            boolean isFav = roomRepository.isFavorite(currentSelectedRoom.getId());
            currentSelectedRoom.setFavorite(isFav);
            updateFavoriteIcon(isFav);
        }
    }

    private void applyModeUiState() {
        if (binding == null) return;
        if (isLocationPickerMode) {
            // Chế độ CHỌN VỊ TRÍ cho bài đăng tin của Chủ trọ
            binding.mapChipScrollView.setVisibility(View.GONE);
            binding.btnMapFilter.setVisibility(View.GONE);
            binding.bottomPreviewContainer.setVisibility(View.GONE);
            binding.layoutSetLocationBottomBar.setVisibility(View.VISIBLE);
            binding.btnConfirmSetLocation.setText("✓ Xác nhận vị trí này");
            binding.btnSearchOtherLocation.setText("🔍 Tìm vị trí khác");
            binding.etMapSearch.setHint("Nhập địa chỉ nhà trọ, tên đường...");
        } else if (isNearbyRoomsMode) {
            binding.mapChipScrollView.setVisibility(View.VISIBLE);
            binding.btnMapFilter.setVisibility(View.VISIBLE);
            binding.layoutSetLocationBottomBar.setVisibility(View.GONE);
            binding.etMapSearch.setHint("Tìm địa chỉ phòng trọ, trường ĐH gần bạn...");
        } else {
            binding.mapChipScrollView.setVisibility(View.GONE);
            binding.btnMapFilter.setVisibility(View.GONE);
            binding.bottomPreviewContainer.setVisibility(View.GONE);
            binding.layoutSetLocationBottomBar.setVisibility(View.VISIBLE);
            binding.etMapSearch.setHint("Tìm trường ĐH, quận, đường phố...");
        }
    }

    private void setupMapWebView() {
        WebSettings webSettings = binding.mapWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setLoadsImagesAutomatically(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setUserAgentString(webSettings.getUserAgentString() + " RentHub-Android/1.0");
        binding.mapWebView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void onRoomSelected(int index, String roomId) {
                if (!isNearbyRoomsMode || getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    if (!isAdded() || binding == null) return;
                    Room target = null;
                    if (roomId != null && !roomId.isEmpty()) {
                        for (Room r : allRoomsList) {
                            if (roomId.equals(r.getId())) {
                                target = r;
                                break;
                            }
                        }
                    }
                    if (target == null && index >= 0 && index < allRoomsList.size()) {
                        target = allRoomsList.get(index);
                    }
                    if (target == null) return;
                    selectedIndex = allRoomsList.indexOf(target);
                    currentSelectedRoom = target;
                    binding.cardSearchSuggestions.setVisibility(View.GONE);
                    binding.layoutSetLocationBottomBar.setVisibility(View.GONE);
                    binding.bottomPreviewContainer.setVisibility(View.VISIBLE);
                    bindPreviewCard(currentSelectedRoom);
                });
            }

            @JavascriptInterface
            public void onDeselectRoom() {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (binding != null) {
                            binding.cardSearchSuggestions.setVisibility(View.GONE);
                        }
                    });
                }
            }

            @JavascriptInterface
            public void onMapLocationChanged(String name, String subtitle, String keyword, double lat, double lng) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (!isAdded() || binding == null) return;
                        updateSelectedMapLocation(name, subtitle, keyword, lat, lng);
                        binding.cardSearchSuggestions.setVisibility(View.GONE);
                        if (!isNearbyRoomsMode && getContext() != null) {
                            SharedPreferences prefs = requireContext().getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
                            prefs.edit()
                                    .putString("pref_location_title", name)
                                    .putString("pref_location_subtitle", "• " + subtitle)
                                    .putString("pref_location_keyword", keyword)
                                    .putFloat("pref_location_lat", (float) lat)
                                    .putFloat("pref_location_lng", (float) lng)
                                    .apply();
                        } else if (isNearbyRoomsMode) {
                            // Cập nhật danh sách phòng theo tọa độ mới (chỉ hiện toast khi người dùng chủ động tìm/chọn địa điểm)
                            boolean shouldNotify = !suppressNextLocationToast;
                            suppressNextLocationToast = false;
                            mapCriteria.setKeyword("");
                            applyCriteriaToMap(false);
                            selectNearestRoomTo(lat, lng, 5.0);
                            if (shouldNotify) {
                                notifyAreaRoomsStatus(name, lat, lng);
                            }
                        }
                    });
                }
            }

            @JavascriptInterface
            public void onOnlineSuggestions(String jsonPayloadStr) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    if (!isAdded() || binding == null || suggestionAdapter == null || isSelectingSuggestion) return;
                    String currentText = binding.etMapSearch.getText() != null
                            ? binding.etMapSearch.getText().toString().trim() : "";
                    if (currentText.length() < 2) return;
                    try {
                        org.json.JSONObject payload = new org.json.JSONObject(jsonPayloadStr);
                        String respQuery = payload.optString("query", "");
                        if (!VietnameseTextUtils.normalize(respQuery).equals(VietnameseTextUtils.normalize(currentText))) {
                            return; // Bỏ qua phản hồi cũ không còn khớp từ khóa hiện tại
                        }
                        org.json.JSONArray arr = payload.optJSONArray("items");
                        if (arr == null) return;
                        List<UniversityLocation> merged = new ArrayList<>(lastLocalSuggestions);
                        for (int i = 0; i < arr.length(); i++) {
                            org.json.JSONObject obj = arr.getJSONObject(i);
                            String name = obj.optString("name", "").trim();
                            String subtitle = obj.optString("subtitle", "").trim();
                            String district = obj.optString("district", "Việt Nam").trim();
                            String keyword = obj.optString("keyword", "").trim();
                            double lat = obj.optDouble("lat", 0);
                            double lng = obj.optDouble("lng", 0);
                            if (name.isEmpty() || lat == 0 || lng == 0) continue;

                            boolean duplicate = false;
                            String normName = VietnameseTextUtils.normalize(name);
                            for (UniversityLocation existing : merged) {
                                if (VietnameseTextUtils.normalize(existing.getName()).equals(normName)) {
                                    duplicate = true;
                                    break;
                                }
                            }
                            if (!duplicate) {
                                merged.add(new UniversityLocation(
                                        "online_" + i + "_" + Math.abs(name.hashCode()),
                                        "Bản đồ",
                                        name,
                                        subtitle.isEmpty() ? district : subtitle,
                                        district,
                                        district.isEmpty() ? "Địa điểm bản đồ" : district,
                                        keyword,
                                        lat,
                                        lng
                                ));
                            }
                        }
                        suggestionAdapter.setData(merged);
                        if (!merged.isEmpty() && binding.etMapSearch.hasFocus()) {
                            binding.cardSearchSuggestions.setVisibility(View.VISIBLE);
                        }
                    } catch (Exception ignored) {}
                });
            }

            @JavascriptInterface
            public void onSearchNotFound(String query) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    if (isAdded() && binding != null) {
                        showToast("Không tìm thấy địa điểm \"" + query + "\". Hãy thử nhập kèm tên quận (vd: Trần Thái Tông, Cầu Giấy).");
                    }
                });
            }
        }, "AndroidBridge");

        binding.mapWebView.setWebViewClient(new android.webkit.WebViewClient() {
            @Override
            public void onPageFinished(android.webkit.WebView view, String url) {
                super.onPageFinished(view, url);
                if (!isAdded() || binding == null || binding.mapWebView == null) return;
                if (url == null || url.startsWith("about:blank")) return;
                isWebViewLoaded = true;
                binding.mapWebView.evaluateJavascript("setNearbyRoomsMode(" + isNearbyRoomsMode + ")", null);
                if (pendingInitialSearchQuery != null && !pendingInitialSearchQuery.trim().isEmpty()) {
                    String q = pendingInitialSearchQuery;
                    pendingInitialSearchQuery = null;
                    dispatchSearchToMapHtml(q);
                } else if (currentSelectedPlaceLat > 0 && currentSelectedPlaceLng > 0) {
                    suppressNextLocationToast = true;
                    int initZoom = isNearbyRoomsMode ? 15 : 16;
                    String js = String.format(Locale.US, "focusCoordinates(%.6f, %.6f, %d, %s, %s, %s)",
                            currentSelectedPlaceLat, currentSelectedPlaceLng, initZoom,
                            org.json.JSONObject.quote(currentSelectedPlaceName != null ? currentSelectedPlaceName : ""),
                            org.json.JSONObject.quote(currentSelectedPlaceSubtitle != null ? currentSelectedPlaceSubtitle : ""),
                            org.json.JSONObject.quote(currentSelectedPlaceKeyword != null ? currentSelectedPlaceKeyword : ""));
                    binding.mapWebView.evaluateJavascript(js, null);
                }
                if (isNearbyRoomsMode) {
                    syncRoomsToWebView();
                }
            }
        });

        isWebViewLoaded = false;
        binding.mapWebView.loadUrl("file:///android_asset/map_search.html");
        this.selectedIndex = -1;
    }

    @Override
    protected void initListener() {
        setupTopBarListeners();
        setupFilterChips();
        setupMapControls();
        setupPreviewCardActions();
        setupCampusClickListener();
        setupLocationBarActions();
    }

    @Override
    protected void initData() {
        if (getContext() != null) {
            SharedPreferences prefs = requireContext().getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
            String savedTitle = prefs.getString("pref_location_title", "ĐH HUBT (Vĩnh Tuy)");
            String savedSub = prefs.getString("pref_location_subtitle", "29A Ngõ 124 Vĩnh Tuy, Q. Hai Bà Trưng");
            String savedKeyword = prefs.getString("pref_location_keyword", "vĩnh tuy");
            float savedLat = prefs.getFloat("pref_location_lat", 20.9984f);
            float savedLng = prefs.getFloat("pref_location_lng", 105.8698f);
            updateSelectedMapLocation(savedTitle, savedSub.replace("• ", ""), savedKeyword, savedLat, savedLng);
        }

        if (getArguments() != null) {
            String initialKeyword = getArguments().getString(ARG_KEYWORD);
            if (initialKeyword != null && !initialKeyword.isEmpty()) {
                isSelectingSuggestion = true;
                binding.etMapSearch.setText(initialKeyword);
                isSelectingSuggestion = false;
                binding.btnClearSearch.setVisibility(View.VISIBLE);
                mapCriteria.setKeyword(initialKeyword);
                if (isWebViewLoaded) {
                    dispatchSearchToMapHtml(initialKeyword);
                } else {
                    pendingInitialSearchQuery = initialKeyword;
                }
            }
        }
        loadMapRooms();
    }

    /**
     * Cử chỉ kéo rê bản đồ được xử lý trực tiếp bởi Leaflet WebView
     */
    private void setupMapPanGesture() {
        // Không gắn OnTouchListener chặn mapViewport để WebView nhận trọn vẹn thao tác kéo/chạm
    }

    private void setupTopBarListeners() {
        binding.btnBack.setOnClickListener(v -> {
            if (!getNavController().popBackStack()) {
                navigate(R.id.action_map_to_home);
            }
        });

        // Nút Xóa từ khóa tìm kiếm
        binding.btnClearSearch.setOnClickListener(v -> {
            binding.etMapSearch.setText("");
            mapCriteria.setKeyword("");
            applyCriteriaToMap();
            filterSuggestions("");
            binding.cardSearchSuggestions.setVisibility(View.VISIBLE);
        });

        // Xử lý tìm kiếm thời gian thực theo từ khóa & hiển thị danh sách gợi ý (cục bộ + trực tuyến toàn Hà Nội)
        binding.etMapSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isSelectingSuggestion) return;
                String query = s != null ? s.toString().trim() : "";
                binding.btnClearSearch.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);

                if (pendingOnlineSuggestRunnable != null) {
                    searchDebounceHandler.removeCallbacks(pendingOnlineSuggestRunnable);
                }

                filterSuggestions(query);
                if (!query.isEmpty()) {
                    binding.cardSearchSuggestions.setVisibility(View.VISIBLE);
                    if (query.length() >= 3 && lastLocalSuggestions.size() < 5) {
                        pendingOnlineSuggestRunnable = () -> dispatchOnlineSuggestionsToMapHtml(query);
                        searchDebounceHandler.postDelayed(pendingOnlineSuggestRunnable, 600);
                    }
                } else {
                    mapCriteria.setKeyword("");
                    applyCriteriaToMap();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.etMapSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard();
                binding.cardSearchSuggestions.setVisibility(View.GONE);
                String query = binding.etMapSearch.getText() != null ? binding.etMapSearch.getText().toString().trim() : "";
                if (!query.isEmpty()) {
                    dispatchSearchToMapHtml(query);
                } else {
                    mapCriteria.setKeyword("");
                    applyCriteriaToMap();
                }
                return true;
            }
            return false;
        });

        binding.etMapSearch.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && !isSelectingSuggestion) {
                String currentText = binding.etMapSearch.getText() != null ? binding.etMapSearch.getText().toString().trim() : "";
                filterSuggestions(currentText);
                binding.cardSearchSuggestions.setVisibility(View.VISIBLE);
            }
        });

        binding.etMapSearch.setOnClickListener(v -> {
            if (!isSelectingSuggestion) {
                String currentText = binding.etMapSearch.getText() != null ? binding.etMapSearch.getText().toString().trim() : "";
                filterSuggestions(currentText);
                binding.cardSearchSuggestions.setVisibility(View.VISIBLE);
            }
        });

        // Nút mở Bộ lọc nâng cao
        binding.btnMapFilter.setOnClickListener(v -> {
            FilterBottomSheetDialogFragment filterDialog = FilterBottomSheetDialogFragment.newInstance(mapCriteria);
            filterDialog.setOnFilterAppliedListener(criteria -> {
                this.mapCriteria.setMinPrice(criteria.getMinPrice());
                this.mapCriteria.setMaxPrice(criteria.getMaxPrice());
                this.mapCriteria.setDistrict(criteria.getDistrict());
                this.mapCriteria.setCategory(criteria.getCategory());
                this.mapCriteria.setSelectedAmenities(criteria.getSelectedAmenities());
                applyCriteriaToMap();
                showToast("Đã áp dụng bộ lọc tùy chỉnh trên bản đồ");
            });
            filterDialog.show(getChildFragmentManager(), "FilterBottomSheet");
        });
    }

    private void setupFilterChips() {
        binding.mapChipNearHubt.setOnClickListener(v -> {
            activeQuickChip = "hubt".equals(activeQuickChip) ? "none" : "hubt";
            updateQuickChipsVisual();
            applyCriteriaToMap();
        });

        binding.mapChipUnder35.setOnClickListener(v -> {
            activeQuickChip = "under35".equals(activeQuickChip) ? "none" : "under35";
            updateQuickChipsVisual();
            applyCriteriaToMap();
        });

        binding.mapChipMezzanine.setOnClickListener(v -> {
            activeQuickChip = "mezzanine".equals(activeQuickChip) ? "none" : "mezzanine";
            updateQuickChipsVisual();
            applyCriteriaToMap();
        });

        binding.mapChipApartment.setOnClickListener(v -> {
            activeQuickChip = "apartment".equals(activeQuickChip) ? "none" : "apartment";
            updateQuickChipsVisual();
            applyCriteriaToMap();
        });
    }

    private void updateQuickChipsVisual() {
        int primaryBg = ContextCompat.getColor(requireContext(), R.color.primary);
        int whiteText = ContextCompat.getColor(requireContext(), R.color.white);
        int defaultBg = ContextCompat.getColor(requireContext(), R.color.surface_container_lowest);
        int defaultText = ContextCompat.getColor(requireContext(), R.color.on_surface);

        styleChip(binding.mapChipNearHubt, "hubt".equals(activeQuickChip), "✓ Gần bạn (<2km)", "Gần bạn (<2km)", primaryBg, whiteText, defaultBg, defaultText);
        styleChip(binding.mapChipUnder35, "under35".equals(activeQuickChip), "✓ Dưới 3.5 tr", "Dưới 3.5 tr ▾", primaryBg, whiteText, defaultBg, defaultText);
        styleChip(binding.mapChipMezzanine, "mezzanine".equals(activeQuickChip), "✓ Có gác lửng", "Có gác lửng", primaryBg, whiteText, defaultBg, defaultText);
        styleChip(binding.mapChipApartment, "apartment".equals(activeQuickChip), "✓ Chung cư mini", "Chung cư mini", primaryBg, whiteText, defaultBg, defaultText);
    }

    private void styleChip(TextView chip, boolean isActive, String activeTitle, String inactiveTitle,
                           int activeBg, int activeText, int inactiveBg, int inactiveText) {
        chip.setText(isActive ? activeTitle : inactiveTitle);
        chip.setBackgroundTintList(ColorStateList.valueOf(isActive ? activeBg : inactiveBg));
        chip.setTextColor(isActive ? activeText : inactiveText);
        chip.setTypeface(null, isActive ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }

    private void setupMapControls() {
        // Phóng to bản đồ (+)
        binding.btnMapZoomIn.setOnClickListener(v -> {
            binding.mapWebView.evaluateJavascript("zoomIn()", null);
        });

        // Thu nhỏ bản đồ (-)
        binding.btnMapZoomOut.setOnClickListener(v -> {
            binding.mapWebView.evaluateJavascript("zoomOut()", null);
        });

        // Định vị vị trí hiện tại / GPS
        binding.btnMapMyLocation.setOnClickListener(v -> {
            suppressNextLocationToast = true;
            binding.mapWebView.evaluateJavascript("focusMyLocation()", null);
            showToast("Đã định vị vị trí hiện tại của bạn");
        });

        // Nút La bàn (Căn chỉnh về hướng Bắc 0 độ)
        binding.btnMapCompass.setOnClickListener(v -> {
            binding.mapWebView.evaluateJavascript("resetNorth()", null);
            showToast("Đã căn chỉnh hướng Bắc chuẩn xác");
        });

        // Đổi chế độ bản đồ (Bình thường / Vệ tinh tương phản)
        binding.btnMapLayer.setOnClickListener(v -> {
            isSatelliteMode = !isSatelliteMode;
            binding.mapWebView.evaluateJavascript("toggleSatellite()", null);
            showToast(isSatelliteMode ? "Đã chuyển sang chế độ bản đồ vệ tinh" : "Đã chuyển sang chế độ bản đồ Google Maps tiêu chuẩn");
        });
    }

    private void setupLocationBarActions() {
        binding.btnCloseSuggestions.setOnClickListener(v -> {
            binding.cardSearchSuggestions.setVisibility(View.GONE);
        });

        binding.btnSearchOtherLocation.setOnClickListener(v -> {
            filterSuggestions("");
            binding.cardSearchSuggestions.setVisibility(View.VISIBLE);
            binding.etMapSearch.requestFocus();
            showKeyboard(binding.etMapSearch);
        });

        binding.btnConfirmSetLocation.setOnClickListener(v -> {
            if (!isAdded() || getContext() == null) return;
            SharedPreferences prefs = requireContext().getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
            prefs.edit()
                    .putString("pref_location_title", currentSelectedPlaceName)
                    .putString("pref_location_subtitle", "• " + currentSelectedPlaceSubtitle)
                    .putString("pref_location_keyword", currentSelectedPlaceKeyword)
                    .putFloat("pref_location_lat", (float) currentSelectedPlaceLat)
                    .putFloat("pref_location_lng", (float) currentSelectedPlaceLng)
                    .apply();

            if (getNavController().getPreviousBackStackEntry() != null) {
                String fullAddress = (currentSelectedPlaceSubtitle != null && !currentSelectedPlaceSubtitle.isEmpty())
                        ? currentSelectedPlaceSubtitle : currentSelectedPlaceName;
                getNavController().getPreviousBackStackEntry().getSavedStateHandle().set("picked_address", fullAddress);
                getNavController().getPreviousBackStackEntry().getSavedStateHandle().set("picked_place_name", currentSelectedPlaceName);
                getNavController().getPreviousBackStackEntry().getSavedStateHandle().set("picked_lat", currentSelectedPlaceLat);
                getNavController().getPreviousBackStackEntry().getSavedStateHandle().set("picked_lng", currentSelectedPlaceLng);
            }

            showToast("Đã chọn vị trí: " + currentSelectedPlaceName);
            if (!getNavController().popBackStack()) {
                navigate(R.id.action_map_to_home);
            }
        });
    }

    private void setupSuggestions() {
        suggestionAdapter = new MapLocationSuggestionAdapter();
        binding.rvSearchSuggestions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSearchSuggestions.setAdapter(suggestionAdapter);

        populateSuggestionsList();
        suggestionAdapter.setData(new ArrayList<>(allSuggestions));

        suggestionAdapter.setOnLocationClickListener(item -> {
            if (item == null || !isAdded()) return;
            isSelectingSuggestion = true;
            binding.cardSearchSuggestions.setVisibility(View.GONE);
            hideKeyboard();
            binding.etMapSearch.setText(item.getName());
            binding.btnClearSearch.setVisibility(View.VISIBLE);
            binding.etMapSearch.clearFocus();
            isSelectingSuggestion = false;

            if ("gps".equalsIgnoreCase(item.getSearchKeyword())) {
                binding.mapWebView.evaluateJavascript("focusMyLocation()", null);
            } else if (item.getLatitude() > 0 && item.getLongitude() > 0) {
                String js = String.format(Locale.US, "focusCoordinates(%.6f, %.6f, 16, %s, %s, %s)",
                        item.getLatitude(),
                        item.getLongitude(),
                        org.json.JSONObject.quote(item.getName() != null ? item.getName() : ""),
                        org.json.JSONObject.quote(item.getAddress() != null ? item.getAddress() : ""),
                        org.json.JSONObject.quote(item.getSearchKeyword() != null ? item.getSearchKeyword() : ""));
                binding.mapWebView.evaluateJavascript(js, null);
            } else {
                dispatchSearchToMapHtml(item.getName());
            }

            updateSelectedMapLocation(item.getName(), item.getAddress(), item.getSearchKeyword(), item.getLatitude(), item.getLongitude());

            if (!isNearbyRoomsMode && getContext() != null) {
                // Lưu trực tiếp vào SharedPreferences ngay khi chọn ở chế độ Chọn vị trí
                SharedPreferences prefs = requireContext().getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);
                prefs.edit()
                        .putString("pref_location_title", item.getName())
                        .putString("pref_location_subtitle", "• " + item.getAddress())
                        .putString("pref_location_keyword", item.getSearchKeyword())
                        .putFloat("pref_location_lat", (float) item.getLatitude())
                        .putFloat("pref_location_lng", (float) item.getLongitude())
                        .apply();
                showToast("Đã chọn vị trí: " + item.getName());
            } else if (isNearbyRoomsMode && (item.getLatitude() <= 0 || item.getLongitude() <= 0)
                    && !"gps".equalsIgnoreCase(item.getSearchKeyword())) {
                // Nếu item chưa có tọa độ sẵn, searchAndFocus sẽ kích hoạt onMapLocationChanged
                mapCriteria.setKeyword("");
                applyCriteriaToMap();
            }
        });
    }

    private void populateSuggestionsList() {
        allSuggestions.clear();
        allSuggestions.add(new UniversityLocation("gps", "GPS", "Vị trí hiện tại của bạn (GPS)", "Tọa độ GPS thực tế • Bật quét phòng trọ gần bạn", "Hà Nội", "Định vị", "gps", 20.9992, 105.8665));
        allSuggestions.add(new UniversityLocation("hubt", "HUBT", "ĐH HUBT HÀ NỘI", "29A Ngõ 124 Vĩnh Tuy, Q. Hai Bà Trưng", "Hai Bà Trưng", "Khu vực trường ĐH", "vĩnh tuy", 20.9984, 105.8698));
        allSuggestions.add(new UniversityLocation("hust", "HUST", "ĐH Bách Khoa Hà Nội (HUST)", "1 Đại Cồ Việt, P. Bách Khoa, Q. Hai Bà Trưng", "Hai Bà Trưng", "Khu vực trường ĐH", "bách khoa", 21.0050, 105.8430));
        allSuggestions.add(new UniversityLocation("neu", "NEU", "ĐH Kinh Tế Quốc Dân (NEU)", "207 Giải Phóng, P. Đồng Tâm, Q. Hai Bà Trưng", "Hai Bà Trưng", "Khu vực trường ĐH", "giải phóng", 20.9970, 105.8420));
        allSuggestions.add(new UniversityLocation("nuce", "NUCE", "ĐH Xây Dựng Hà Nội (NUCE)", "55 Giải Phóng, P. Đồng Tâm, Q. Hai Bà Trưng", "Hai Bà Trưng", "Khu vực trường ĐH", "xây dựng", 20.9995, 105.8425));
        allSuggestions.add(new UniversityLocation("ftu", "FTU", "ĐH Ngoại Thương Hà Nội (FTU)", "91 Chùa Láng, P. Láng Thượng, Q. Đống Đa", "Đống Đa", "Khu vực trường ĐH", "ngoại thương", 21.0232, 105.8035));
        allSuggestions.add(new UniversityLocation("dav", "DAV", "Học viện Ngoại Giao (DAV)", "69 Chùa Láng, P. Láng Thượng, Q. Đống Đa", "Đống Đa", "Khu vực trường ĐH", "chùa láng", 21.0238, 105.8042));
        allSuggestions.add(new UniversityLocation("vnu", "VNU", "ĐH Quốc Gia Hà Nội (VNU)", "144 Xuân Thủy, P. Dịch Vọng Hậu, Q. Cầu Giấy", "Cầu Giấy", "Khu vực trường ĐH", "cầu giấy", 21.0368, 105.7818));
        allSuggestions.add(new UniversityLocation("hnue", "HNUE", "ĐH Sư Phạm Hà Nội (HNUE)", "136 Xuân Thủy, P. Dịch Vọng Hậu, Q. Cầu Giấy", "Cầu Giấy", "Khu vực trường ĐH", "sư phạm", 21.0368, 105.7818));
        allSuggestions.add(new UniversityLocation("ajc", "AJC", "Học viện Báo chí & Tuyên truyền (AJC)", "36 Xuân Thủy, P. Dịch Vọng Hậu, Q. Cầu Giấy", "Cầu Giấy", "Khu vực trường ĐH", "báo chí", 21.0369, 105.7885));
        allSuggestions.add(new UniversityLocation("tmu", "TMU", "ĐH Thương Mại (TMU)", "79 Hồ Tùng Mậu, P. Mai Dịch, Q. Cầu Giấy", "Cầu Giấy", "Khu vực trường ĐH", "thương mại", 21.0360, 105.7725));
        allSuggestions.add(new UniversityLocation("epu", "EPU", "ĐH Điện Lực - Hoàng Quốc Việt", "235 Hoàng Quốc Việt, Cổ Nhuế / Q. Cầu Giấy", "Cầu Giấy", "Khu vực trường ĐH", "hoàng quốc việt", 21.0466, 105.7847));
        allSuggestions.add(new UniversityLocation("utc", "UTC", "ĐH Giao Thông Vận Tải (UTC)", "Số 3 Cầu Giấy, P. Láng Thượng, Q. Đống Đa", "Đống Đa", "Khu vực trường ĐH", "giao thông", 21.0285, 105.8030));
        allSuggestions.add(new UniversityLocation("hmu", "HMU", "ĐH Y Hà Nội (HMU)", "Số 1 Tôn Thất Tùng, P. Trung Tự, Q. Đống Đa", "Đống Đa", "Khu vực trường ĐH", "y hà nội", 21.0028, 105.8315));
        allSuggestions.add(new UniversityLocation("tlu", "TLU", "ĐH Thủy Lợi (TLU)", "175 Tây Sơn, P. Trung Liệt, Q. Đống Đa", "Đống Đa", "Khu vực trường ĐH", "thủy lợi", 21.0078, 105.8240));
        allSuggestions.add(new UniversityLocation("ba", "BA", "Học viện Ngân Hàng (BA)", "12 Chùa Bộc, P. Quang Trung, Q. Đống Đa", "Đống Đa", "Khu vực trường ĐH", "chùa bộc", 21.0090, 105.8290));
        allSuggestions.add(new UniversityLocation("hau", "HAU", "ĐH Kiến Trúc Hà Nội (HAU)", "Km 10 Đường Nguyễn Trãi, Q. Thanh Xuân", "Thanh Xuân", "Khu vực trường ĐH", "kiến trúc", 20.9820, 105.7895));
        allSuggestions.add(new UniversityLocation("ptit", "PTIT", "Học viện Bưu Chính Viễn Thông (PTIT)", "Km 10 Đường Trần Phú, Q. Hà Đông", "Hà Đông", "Khu vực trường ĐH", "bưu chính", 20.9805, 105.7875));
        allSuggestions.add(new UniversityLocation("haui", "HaUI", "ĐH Công Nghiệp Hà Nội (HaUI)", "298 Cầu Diễn, P. Minh Khai, Q. Bắc Từ Liêm", "Bắc Từ Liêm", "Khu vực trường ĐH", "công nghiệp", 21.0535, 105.7350));
        allSuggestions.add(new UniversityLocation("aof", "AOF", "Học viện Tài Chính (AOF)", "58 Lê Văn Hiến, P. Đức Thắng, Q. Bắc Từ Liêm", "Bắc Từ Liêm", "Khu vực trường ĐH", "tài chính", 21.0770, 105.7760));
        // Các tuyến phố & phường trọng điểm Quận Cầu Giấy
        allSuggestions.add(new UniversityLocation("cg", "CG", "Khu vực Q. Cầu Giấy", "Trung tâm Q. Cầu Giấy, Hà Nội", "Cầu Giấy", "Quận trung tâm", "cầu giấy", 21.0333, 105.7940));
        allSuggestions.add(new UniversityLocation("cg_ttt", "Trần Thái Tông", "Phố Trần Thái Tông (Dịch Vọng)", "P. Dịch Vọng, Q. Cầu Giấy, Hà Nội", "Cầu Giấy", "Tuyến phố Cầu Giấy", "trần thái tông", 21.0320, 105.7887));
        allSuggestions.add(new UniversityLocation("cg_dt", "Duy Tân", "Phố Duy Tân - Tôn Thất Thuyết", "P. Dịch Vọng Hậu, Q. Cầu Giấy, Hà Nội", "Cầu Giấy", "Tuyến phố Cầu Giấy", "duy tân", 21.0310, 105.7830));
        allSuggestions.add(new UniversityLocation("cg_tk", "Trung Kính", "Phố Trung Kính - Yên Hòa", "P. Yên Hòa, Q. Cầu Giấy, Hà Nội", "Cầu Giấy", "Tuyến phố Cầu Giấy", "trung kính", 21.0185, 105.7928));
        allSuggestions.add(new UniversityLocation("cg_tdh", "Trần Duy Hưng", "Đường Trần Duy Hưng - Trung Hòa", "P. Trung Hòa, Q. Cầu Giấy, Hà Nội", "Cầu Giấy", "Tuyến phố Cầu Giấy", "trần duy hưng", 21.0085, 105.7945));
        allSuggestions.add(new UniversityLocation("cg_hqv", "Hoàng Quốc Việt", "Đường Hoàng Quốc Việt - Nghĩa Đô", "P. Nghĩa Đô / Nghĩa Tân, Q. Cầu Giấy", "Cầu Giấy", "Tuyến phố Cầu Giấy", "hoàng quốc việt", 21.0468, 105.7923));
        allSuggestions.add(new UniversityLocation("cg_nps", "Nguyễn Phong Sắc", "Phố Nguyễn Phong Sắc - Nghĩa Tân", "P. Nghĩa Tân / Dịch Vọng, Q. Cầu Giấy", "Cầu Giấy", "Tuyến phố Cầu Giấy", "nguyễn phong sắc", 21.0402, 105.7897));
        allSuggestions.add(new UniversityLocation("cg_qh", "Quan Hoa", "Phường Quan Hoa - Nguyễn Khang", "P. Quan Hoa, Q. Cầu Giấy, Hà Nội", "Cầu Giấy", "Tuyến phố Cầu Giấy", "quan hoa", 21.0308, 105.8005));
        allSuggestions.add(new UniversityLocation("cg_tqh", "Trần Quốc Hoàn", "Phố Trần Quốc Hoàn - Mai Dịch", "P. Dịch Vọng Hậu / Mai Dịch, Q. Cầu Giấy", "Cầu Giấy", "Tuyến phố Cầu Giấy", "trần quốc hoàn", 21.0414, 105.7852));
        allSuggestions.add(new UniversityLocation("cg_cv", "CV Cầu Giấy", "Công viên Cầu Giấy - Chùa Hà", "P. Dịch Vọng, Q. Cầu Giấy, Hà Nội", "Cầu Giấy", "Địa điểm Cầu Giấy", "công viên cầu giấy", 21.0285, 105.7905));
        allSuggestions.add(new UniversityLocation("cg_keangnam", "Keangnam", "Khu vực Keangnam - Phạm Hùng", "Phạm Hùng, giáp Q. Cầu Giấy / Nam Từ Liêm", "Cầu Giấy", "Khu đô thị", "phạm hùng", 21.0170, 105.7840));
        // Các quận nội thành khác tại Hà Nội
        allSuggestions.add(new UniversityLocation("hbt", "HBT", "Khu vực Q. Hai Bà Trưng", "Trung tâm Q. Hai Bà Trưng, Hà Nội", "Hai Bà Trưng", "Quận trung tâm", "hai bà trưng", 21.0060, 105.8550));
        allSuggestions.add(new UniversityLocation("dd", "ĐĐ", "Khu vực Q. Đống Đa", "Trung tâm Q. Đống Đa, Hà Nội", "Đống Đa", "Quận trung tâm", "đống đa", 21.0180, 105.8280));
        allSuggestions.add(new UniversityLocation("tx", "TX", "Khu vực Q. Thanh Xuân", "Trung tâm Q. Thanh Xuân, Hà Nội", "Thanh Xuân", "Quận trung tâm", "thanh xuân", 20.9930, 105.8080));
        allSuggestions.add(new UniversityLocation("bd", "BĐ", "Khu vực Q. Ba Đình", "Trung tâm Q. Ba Đình, Hà Nội", "Ba Đình", "Quận trung tâm", "ba đình", 21.0340, 105.8250));
        allSuggestions.add(new UniversityLocation("th", "TH", "Khu vực Q. Tây Hồ", "Khu vực Hồ Tây, Q. Tây Hồ, Hà Nội", "Tây Hồ", "Quận trung tâm", "tây hồ", 21.0680, 105.8180));
        allSuggestions.add(new UniversityLocation("hk", "HK", "Khu vực Q. Hoàn Kiếm", "Trung tâm Q. Hoàn Kiếm, Hà Nội", "Hoàn Kiếm", "Quận trung tâm", "hoàn kiếm", 21.0285, 105.8542));
        allSuggestions.add(new UniversityLocation("ntl", "NTL", "Khu vực Mỹ Đình - Nam Từ Liêm", "Mỹ Đình, Q. Nam Từ Liêm, Hà Nội", "Nam Từ Liêm", "Khu vực nội thành", "mỹ đình", 21.0280, 105.7680));
        allSuggestions.add(new UniversityLocation("hd", "HĐ", "Khu vực Q. Hà Đông", "Trung tâm Q. Hà Đông, Hà Nội", "Hà Đông", "Khu vực nội thành", "hà đông", 20.9720, 105.7780));
        allSuggestions.add(new UniversityLocation("lb", "LB", "Khu vực Q. Long Biên", "Nguyễn Văn Cừ / Cổ Linh, Q. Long Biên", "Long Biên", "Khu vực nội thành", "long biên", 21.0365, 105.8930));
        allSuggestions.add(new UniversityLocation("hm", "HM", "Khu vực Q. Hoàng Mai", "Khu vực Q. Hoàng Mai, Hà Nội", "Hoàng Mai", "Khu vực nội thành", "hoàng mai", 20.9750, 105.8450));
        allSuggestions.add(new UniversityLocation("times", "Times", "KĐT Times City (Minh Khai)", "458 Minh Khai, P. Vĩnh Tuy, Q. Hai Bà Trưng", "Hai Bà Trưng", "Khu đô thị", "minh khai", 20.9950, 105.8680));
        allSuggestions.add(new UniversityLocation("namdu", "Nam Dư", "Phố Nam Dư (Lĩnh Nam)", "Số 5 Nam Dư, P. Lĩnh Nam, Q. Hoàng Mai", "Hoàng Mai", "Khu vực dân cư", "nam dư", 20.9785, 105.8855));
        allSuggestions.add(new UniversityLocation("linhnam", "Lĩnh Nam", "Phố Lĩnh Nam", "Đường Lĩnh Nam, Q. Hoàng Mai", "Hoàng Mai", "Khu vực dân cư", "lĩnh nam", 20.9850, 105.8810));
    }

    private void filterSuggestions(String query) {
        if (suggestionAdapter == null) return;
        lastLocalSuggestions.clear();
        if (query == null || query.trim().isEmpty()) {
            lastLocalSuggestions.addAll(allSuggestions);
            suggestionAdapter.setData(new ArrayList<>(allSuggestions));
            return;
        }
        String normQuery = VietnameseTextUtils.normalize(query);
        List<UniversityLocation> filtered = new ArrayList<>();
        for (UniversityLocation item : allSuggestions) {
            boolean matchName = VietnameseTextUtils.containsIgnoreAccent(item.getName(), normQuery);
            boolean matchShort = VietnameseTextUtils.containsIgnoreAccent(item.getShortName(), normQuery);
            boolean matchAddress = VietnameseTextUtils.containsIgnoreAccent(item.getAddress(), normQuery);
            boolean matchDistrict = VietnameseTextUtils.containsIgnoreAccent(item.getDistrict(), normQuery);
            boolean matchKeyword = VietnameseTextUtils.containsIgnoreAccent(item.getSearchKeyword(), normQuery);
            if (matchName || matchShort || matchAddress || matchDistrict || matchKeyword) {
                filtered.add(item);
            }
        }
        lastLocalSuggestions.addAll(filtered);
        suggestionAdapter.setData(filtered);
    }

    private void showKeyboard(View view) {
        if (view == null || getActivity() == null) return;
        view.requestFocus();
        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void updateSelectedMapLocation(String name, String subtitle, String keyword, double lat, double lng) {
        this.currentSelectedPlaceName = (name != null && !name.isEmpty()) ? name : "Vị trí đã chọn";
        this.currentSelectedPlaceSubtitle = (subtitle != null && !subtitle.isEmpty()) ? subtitle : "Khu vực Hà Nội";
        this.currentSelectedPlaceKeyword = (keyword != null && !keyword.isEmpty()) ? keyword : "";
        if (lat > 0 && lng > 0) {
            this.currentSelectedPlaceLat = lat;
            this.currentSelectedPlaceLng = lng;
        }

        if (binding != null) {
            binding.tvSelectedMapPlaceName.setText(this.currentSelectedPlaceName);
            binding.tvSelectedMapPlaceSubtitle.setText(this.currentSelectedPlaceSubtitle);
        }
    }

    private void animateMapZoom(float targetScale) {
        binding.mapCanvasContainer.animate()
                .scaleX(targetScale)
                .scaleY(targetScale)
                .setDuration(250)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    private void setupCampusClickListener() {
        binding.campusHubt.setOnClickListener(v -> {
            // Tự động chọn phòng trọ ngõ 124 Vĩnh Tuy gần cổng trường HUBT nhất (350m)
            suppressNextLocationToast = true;
            selectRoomFromAllIndex(0);
            binding.mapWebView.evaluateJavascript("focusHubt(); selectRoom(0);", null);
            showToast("Đang xem phòng trọ cạnh cổng trường ĐH HUBT");
        });
    }

    private void setupPreviewCardActions() {
        // Nút Chỉ đường
        binding.layoutRoomPreview.btnDirections.setOnClickListener(v -> {
            if (currentSelectedRoom == null) return;
            openNavigationDirections(currentSelectedRoom);
        });

        // Nút Chi tiết phòng
        binding.layoutRoomPreview.btnViewDetail.setOnClickListener(v -> {
            if (currentSelectedRoom == null) return;
            openRoomDetail(currentSelectedRoom);
        });

        // Chạm vào toàn bộ thẻ để xem chi tiết
        binding.layoutRoomPreview.cardPreviewContainer.setOnClickListener(v -> {
            if (currentSelectedRoom == null) return;
            openRoomDetail(currentSelectedRoom);
        });

        // Nút Gọi điện
        binding.layoutRoomPreview.btnCallPreview.setOnClickListener(v -> {
            if (currentSelectedRoom == null) return;
            makePhoneCall(currentSelectedRoom.getLandlordPhone());
        });

        // Nút Yêu thích (Role Tenant)
        binding.layoutRoomPreview.ivPreviewFavorite.setOnClickListener(v -> {
            if (currentSelectedRoom == null) return;

            // Hiệu ứng nảy tim sống động (Heart Bounce Animation)
            v.animate()
                    .scaleX(1.35f)
                    .scaleY(1.35f)
                    .setDuration(120)
                    .withEndAction(() -> v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start())
                    .start();

            boolean newState = !currentSelectedRoom.isFavorite();
            currentSelectedRoom.setFavorite(newState);

            // Cập nhật tất cả các bản ghi cùng phòng trong allRoomsList
            for (Room r : allRoomsList) {
                if (r != null && r.getId() != null && r.getId().equals(currentSelectedRoom.getId())) {
                    r.setFavorite(newState);
                }
            }

            // Đồng bộ dữ liệu tầng Repository & Firestore
            roomRepository.toggleFavorite(currentSelectedRoom.getId(), null);

            // Cập nhật trực quan giao diện icon
            updateFavoriteIcon(newState);

            // Thông báo cục bộ và Toast phản hồi
            if (newState && isAdded() && getContext() != null) {
                NotificationHelper.addNotification(
                        requireContext(),
                        "❤️ Đã lưu phòng yêu thích",
                        "Bạn vừa lưu '" + currentSelectedRoom.getTitle() + "' vào danh sách Yêu thích."
                );
            }
            showToast(newState ? "Đã lưu vào danh sách yêu thích" : "Đã hủy lưu phòng trọ");
        });

        // Nút Đóng thẻ xem trước (X)
        binding.layoutRoomPreview.btnClosePreview.setOnClickListener(v -> hidePreviewCard());
    }

    private void hidePreviewCard() {
        if (selectedIndex == -1 && currentSelectedRoom == null) {
            return;
        }
        selectedIndex = -1;
        currentSelectedRoom = null;
        hideKeyboard();
        if (binding != null) {
            binding.bottomPreviewContainer.setVisibility(View.GONE);
            binding.layoutSetLocationBottomBar.setVisibility(isNearbyRoomsMode ? View.GONE : View.VISIBLE);
            binding.cardSearchSuggestions.setVisibility(View.GONE);
        }
        updatePinVisualStates();
        if (binding != null && binding.mapWebView != null) {
            binding.mapWebView.evaluateJavascript("deselectAll(false)", null);
        }
    }

    private void loadMapRooms() {
        allRoomsList.clear();
        setupPinsClickListeners();
        applyCriteriaToMap();

        roomRepository.getAllRooms(new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> rooms) {
                if (!isAdded() || binding == null) return;
                allRoomsList.clear();
                if (rooms != null) {
                    for (Room r : rooms) {
                        if (r != null && r.isPubliclyVisibleForTenant()) {
                            allRoomsList.add(r);
                        }
                    }
                }
                applyCriteriaToMap();
                syncRoomsToWebView();
                if (currentSelectedRoom != null) {
                    Room matched = null;
                    for (Room r : allRoomsList) {
                        if (currentSelectedRoom.getId() != null && currentSelectedRoom.getId().equals(r.getId())) {
                            matched = r;
                            break;
                        }
                    }
                    if (matched != null) {
                        currentSelectedRoom = matched;
                        updateFavoriteIcon(currentSelectedRoom.isFavorite());
                        bindPreviewCard(currentSelectedRoom);
                    }
                }
            }

            @Override
            public void onError(String errorMessage) {}
        });

        if (mapRoomsListenerRegistration == null && roomRepository != null) {
            mapRoomsListenerRegistration = roomRepository.observeAllRooms(new RoomRepository.Callback<List<Room>>() {
                @Override
                public void onSuccess(List<Room> rooms) {
                    if (isAdded() && binding != null) {
                        allRoomsList.clear();
                        if (rooms != null) {
                            for (Room r : rooms) {
                                if (r != null && r.isPubliclyVisibleForTenant()) {
                                    allRoomsList.add(r);
                                }
                            }
                        }
                        applyCriteriaToMap();
                        syncRoomsToWebView();
                    }
                }

                @Override
                public void onError(String errorMessage) {}
            });
        }
    }

    private void applyCriteriaToMap() {
        applyCriteriaToMap(true);
    }

    private void applyCriteriaToMap(boolean autoSelectNearest) {
        mapRooms.clear();
        String keyword = mapCriteria.getKeyword() != null ? mapCriteria.getKeyword().trim().toLowerCase() : "";

        for (Room r : allRoomsList) {
            // 0. Chỉ hiển thị các phòng đã được duyệt công khai (APPROVED), đang mở tin và chưa cho thuê
            if (!r.isPubliclyVisibleForTenant()) {
                continue;
            }

            // 1. Lọc theo từ khóa tìm kiếm không dấu trên toàn Hà Nội (Cầu Giấy, Đống Đa, Hai Bà Trưng, Thanh Xuân...)
            if (!keyword.isEmpty()) {
                String normKw = VietnameseTextUtils.normalize(keyword);
                String normAddr = VietnameseTextUtils.normalize(r.getAddress());
                boolean matchTitle = VietnameseTextUtils.containsIgnoreAccent(r.getTitle(), normKw);
                boolean matchAddress = normAddr.contains(normKw);
                boolean matchDistance = VietnameseTextUtils.containsIgnoreAccent(r.getDistanceInfo(), normKw);
                boolean matchBuilding = VietnameseTextUtils.containsIgnoreAccent(r.getBuildingName(), normKw);
                boolean matchHubt = (normKw.contains("kinh doanh") || normKw.contains("hubt")) && normAddr.contains("vinh tuy");
                boolean matchHaiBaTrung = (normKw.contains("hai ba trung") || normKw.contains("hbt")) && normAddr.contains("hai ba trung");
                boolean matchBachKhoa = (normKw.contains("bach khoa") || normKw.contains("hust"))
                        && (normAddr.contains("hai ba trung") || normAddr.contains("bach khoa") || normAddr.contains("minh khai"));
                boolean matchNeu = (normKw.contains("kinh te") || normKw.contains("neu") || normKw.contains("giai phong"))
                        && (normAddr.contains("hai ba trung") || normAddr.contains("giai phong") || normAddr.contains("kim nguu"));
                boolean matchCauGiay = (normKw.contains("cau giay") || normKw.contains("xuan thuy") || normKw.contains("duy tan")
                        || normKw.contains("tran thai tong") || normKw.contains("trung kinh") || normKw.contains("yen hoa")
                        || normKw.contains("hoang quoc viet") || normKw.contains("nguyen phong sac") || normKw.contains("nghia tan")
                        || normKw.contains("quan hoa") || normKw.contains("mai dich") || normKw.contains("ho tung mau")
                        || normKw.contains("quoc gia") || normKw.contains("vnu") || normKw.contains("su pham") || normKw.contains("hnue")
                        || normKw.contains("thuong mai") || normKw.contains("tmu") || normKw.contains("bao chi") || normKw.contains("ajc"))
                        && normAddr.contains("cau giay");

                if (!matchTitle && !matchAddress && !matchDistance && !matchBuilding
                        && !matchHubt && !matchHaiBaTrung && !matchBachKhoa && !matchNeu && !matchCauGiay) {
                    continue;
                }
            }

            // 2. Lọc theo Quick Chips
            if ("hubt".equals(activeQuickChip)) {
                if (r.getLatitude() > 0 && r.getLongitude() > 0 && currentSelectedPlaceLat > 0 && currentSelectedPlaceLng > 0) {
                    double distKm = calculateRoadDistanceKm(
                            currentSelectedPlaceLat, currentSelectedPlaceLng, r.getLatitude(), r.getLongitude());
                    if (distKm > 2.5) {
                        continue;
                    }
                }
            } else if ("under35".equals(activeQuickChip)) {
                if (r.getPrice() > 3500000) {
                    continue;
                }
            } else if ("mezzanine".equals(activeQuickChip)) {
                boolean hasMezzanine = false;
                if (r.getAmenities() != null) {
                    for (String am : r.getAmenities()) {
                        if (am.toLowerCase().contains("gác")) {
                            hasMezzanine = true;
                            break;
                        }
                    }
                }
                if (!hasMezzanine && (r.getTitle() == null || !r.getTitle().toLowerCase().contains("gác"))) {
                    continue;
                }
            } else if ("apartment".equals(activeQuickChip)) {
                if (!Room.CAT_CHUNG_CU_MINI.equalsIgnoreCase(r.getCategory())) {
                    continue;
                }
            }

            // 3. Lọc theo bộ lọc nâng cao từ BottomSheet (nếu có)
            if (mapCriteria.isFiltered()) {
                if (r.getPrice() < mapCriteria.getMinPrice() || r.getPrice() > mapCriteria.getMaxPrice()) {
                    continue;
                }
                String district = mapCriteria.getDistrict();
                if (district != null && !district.isEmpty() && !"all".equalsIgnoreCase(district)) {
                    if (!VietnameseTextUtils.containsIgnoreAccent(r.getAddress(), district)) {
                        continue;
                    }
                }
                String category = mapCriteria.getCategory();
                if (category != null && !category.isEmpty() && !Room.CAT_ALL.equalsIgnoreCase(category)) {
                    if (!category.equalsIgnoreCase(r.getCategory())) {
                        continue;
                    }
                }
            }

            mapRooms.add(r);
        }

        updatePinVisibilityForFilteredList();

        if (isNearbyRoomsMode) {
            if (!mapRooms.isEmpty()) {
                if (autoSelectNearest && (currentSelectedRoom == null || !mapRooms.contains(currentSelectedRoom))) {
                    selectNearestRoomTo(currentSelectedPlaceLat, currentSelectedPlaceLng, 5.0);
                } else {
                    syncRoomsToWebView();
                }
            } else {
                selectedIndex = -1;
                currentSelectedRoom = null;
                if (binding != null) {
                    binding.bottomPreviewContainer.setVisibility(View.GONE);
                }
                syncRoomsToWebView();
            }
        } else if (binding != null) {
            binding.bottomPreviewContainer.setVisibility(View.GONE);
            binding.layoutSetLocationBottomBar.setVisibility(View.VISIBLE);
        }
    }

    private void selectNearestRoomTo(double targetLat, double targetLng) {
        selectNearestRoomTo(targetLat, targetLng, 0);
    }

    private void selectNearestRoomTo(double targetLat, double targetLng, double maxDistanceKm) {
        if (mapRooms.isEmpty()) return;
        Room bestRoom = null;
        double minDistance = Double.MAX_VALUE;
        for (Room r : mapRooms) {
            if (r.getLatitude() > 0 && r.getLongitude() > 0 && targetLat > 0 && targetLng > 0) {
                double d = calculateRoadDistanceKm(
                        targetLat, targetLng, r.getLatitude(), r.getLongitude());
                if (d < minDistance) {
                    minDistance = d;
                    bestRoom = r;
                }
            }
        }
        if (bestRoom == null || (maxDistanceKm > 0 && minDistance > maxDistanceKm)) {
            selectedIndex = -1;
            currentSelectedRoom = null;
            if (binding != null && isNearbyRoomsMode) {
                binding.bottomPreviewContainer.setVisibility(View.GONE);
            }
            syncRoomsToWebView();
            return;
        }
        currentSelectedRoom = bestRoom;
        selectedIndex = allRoomsList.indexOf(bestRoom);
        if (binding != null && isNearbyRoomsMode) {
            binding.layoutSetLocationBottomBar.setVisibility(View.GONE);
            binding.bottomPreviewContainer.setVisibility(View.VISIBLE);
            bindPreviewCard(currentSelectedRoom);
        }
        syncRoomsToWebView();
    }

    private double calculateRoadDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        if (lat1 == 0 || lon1 == 0 || lat2 == 0 || lon2 == 0) return 999.0;
        final double R = 6371.0; // Bán kính Trái Đất (km)
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c * 1.18;
    }

    private String formatDistanceBadge(Room room) {
        if (room == null || room.getLatitude() <= 0 || room.getLongitude() <= 0
                || currentSelectedPlaceLat <= 0 || currentSelectedPlaceLng <= 0) {
            return room != null ? room.getDistanceInfo() : "";
        }
        double distKm = calculateRoadDistanceKm(
                currentSelectedPlaceLat, currentSelectedPlaceLng, room.getLatitude(), room.getLongitude());
        int meters = (int) Math.round(distKm * 1000);
        String label = (currentSelectedPlaceName != null && !currentSelectedPlaceName.isEmpty())
                ? currentSelectedPlaceName : "bạn";
        if (label.length() > 22) {
            label = "bạn";
        }
        if (meters < 1000) {
            return String.format(Locale.US, "Cách %s %dm (đi bộ)", label, Math.max(50, meters));
        } else {
            return String.format(Locale.US, "Cách %s %.1f km", label, distKm);
        }
    }

    private void syncRoomsToWebView() {
        if (!isNearbyRoomsMode || !isWebViewLoaded || binding == null || binding.mapWebView == null) {
            return;
        }
        try {
            org.json.JSONArray arr = new org.json.JSONArray();
            DecimalFormat df = new DecimalFormat("#.#");
            for (Room r : mapRooms) {
                if (r.getLatitude() <= 0 || r.getLongitude() <= 0) continue;
                org.json.JSONObject obj = new org.json.JSONObject();
                obj.put("allIndex", allRoomsList.indexOf(r));
                obj.put("id", r.getId() != null ? r.getId() : "");
                obj.put("priceText", df.format(r.getPrice() / 1_000_000.0) + " tr");
                obj.put("lat", r.getLatitude());
                obj.put("lng", r.getLongitude());
                arr.put(obj);
            }
            String js = "renderRoomMarkers(" + arr.toString() + ", " + selectedIndex + ")";
            binding.mapWebView.evaluateJavascript(js, null);
        } catch (Exception ignored) {
        }
    }

    private void updatePinVisibilityForFilteredList() {
        binding.pinRoom1.setVisibility(allRoomsList.size() > 0 && mapRooms.contains(allRoomsList.get(0)) ? View.VISIBLE : View.GONE);
        binding.pinRoom2.setVisibility(allRoomsList.size() > 1 && mapRooms.contains(allRoomsList.get(1)) ? View.VISIBLE : View.GONE);
        binding.pinRoom3.setVisibility(allRoomsList.size() > 2 && mapRooms.contains(allRoomsList.get(2)) ? View.VISIBLE : View.GONE);
        binding.pinRoom4.setVisibility(allRoomsList.size() > 3 && mapRooms.contains(allRoomsList.get(3)) ? View.VISIBLE : View.GONE);
        binding.pinRoom5.setVisibility(allRoomsList.size() > 4 && mapRooms.contains(allRoomsList.get(4)) ? View.VISIBLE : View.GONE);
        binding.pinRoom6.setVisibility(allRoomsList.size() > 5 && mapRooms.contains(allRoomsList.get(5)) ? View.VISIBLE : View.GONE);
    }

    private void setupPinsClickListeners() {
        binding.pinRoom1.setOnClickListener(v -> selectRoomFromAllIndex(0));
        binding.pinRoom2.setOnClickListener(v -> selectRoomFromAllIndex(1));
        binding.pinRoom3.setOnClickListener(v -> selectRoomFromAllIndex(2));
        binding.pinRoom4.setOnClickListener(v -> selectRoomFromAllIndex(3));
        binding.pinRoom5.setOnClickListener(v -> selectRoomFromAllIndex(4));
        binding.pinRoom6.setOnClickListener(v -> selectRoomFromAllIndex(5));
    }

    private void selectRoomFromAllIndex(int allIndex) {
        if (allIndex >= 0 && allIndex < allRoomsList.size()) {
            this.selectedIndex = allIndex;
            this.currentSelectedRoom = allRoomsList.get(allIndex);
            if (binding != null) {
                if (isNearbyRoomsMode) {
                    binding.bottomPreviewContainer.setVisibility(View.VISIBLE);
                    binding.layoutSetLocationBottomBar.setVisibility(View.GONE);
                    bindPreviewCard(currentSelectedRoom);
                } else {
                    binding.bottomPreviewContainer.setVisibility(View.GONE);
                    binding.layoutSetLocationBottomBar.setVisibility(View.VISIBLE);
                }
                binding.cardSearchSuggestions.setVisibility(View.GONE);
            }
            updatePinVisualStates();
            if (binding != null && binding.mapWebView != null) {
                binding.mapWebView.evaluateJavascript("selectRoom(" + selectedIndex + ", false)", null);
            }
        }
    }

    private void selectRoomAt(int index) {
        if (mapRooms.isEmpty()) return;
        this.currentSelectedRoom = mapRooms.get(Math.min(index, mapRooms.size() - 1));
        this.selectedIndex = allRoomsList.indexOf(currentSelectedRoom);
        if (selectedIndex < 0) selectedIndex = 0;

        if (binding != null) {
            if (isNearbyRoomsMode) {
                binding.bottomPreviewContainer.setVisibility(View.VISIBLE);
                binding.layoutSetLocationBottomBar.setVisibility(View.GONE);
                bindPreviewCard(currentSelectedRoom);
            } else {
                binding.bottomPreviewContainer.setVisibility(View.GONE);
                binding.layoutSetLocationBottomBar.setVisibility(View.VISIBLE);
            }
            binding.cardSearchSuggestions.setVisibility(View.GONE);
        }
        updatePinVisualStates();
        if (binding != null && binding.mapWebView != null) {
            binding.mapWebView.evaluateJavascript("selectRoom(" + selectedIndex + ", false)", null);
        }
    }

    private void notifyAreaRoomsStatus(String placeName, double targetLat, double targetLng) {
        if (!isAdded() || placeName == null || placeName.trim().isEmpty()) return;
        int nearbyCount = 0;
        for (Room r : mapRooms) {
            if (r != null && r.getLatitude() > 0 && r.getLongitude() > 0 && targetLat > 0 && targetLng > 0) {
                double distKm = calculateRoadDistanceKm(targetLat, targetLng, r.getLatitude(), r.getLongitude());
                if (distKm <= 5.0) {
                    nearbyCount++;
                }
            }
        }
        if (nearbyCount > 0) {
            showToast("Tìm thấy " + nearbyCount + " phòng trọ quanh " + placeName);
        } else {
            showToast("Đã di chuyển tới " + placeName + " (chưa có phòng trọ đăng trong bán kính 5km)");
        }
    }

    private void dispatchSearchToMapHtml(String query) {
        if (binding != null && binding.mapWebView != null && query != null && !query.trim().isEmpty()) {
            if (!isWebViewLoaded) {
                pendingInitialSearchQuery = query.trim();
                return;
            }
            binding.mapWebView.evaluateJavascript("searchAndFocus(" + org.json.JSONObject.quote(query.trim()) + ")", null);
        }
    }

    private void dispatchOnlineSuggestionsToMapHtml(String query) {
        if (binding != null && binding.mapWebView != null && isWebViewLoaded && query != null && query.trim().length() >= 2) {
            binding.mapWebView.evaluateJavascript("searchSuggestionsOnline(" + org.json.JSONObject.quote(query.trim()) + ")", null);
        }
    }

    private void updatePinVisualStates() {
        String p0 = allRoomsList.size() > 0 ? allRoomsList.get(0).getFormattedPrice().replace("/tháng", "") : "";
        String p1 = allRoomsList.size() > 1 ? allRoomsList.get(1).getFormattedPrice().replace("/tháng", "") : "";
        String p2 = allRoomsList.size() > 2 ? allRoomsList.get(2).getFormattedPrice().replace("/tháng", "") : "";
        String p3 = allRoomsList.size() > 3 ? allRoomsList.get(3).getFormattedPrice().replace("/tháng", "") : "";
        String p4 = allRoomsList.size() > 4 ? allRoomsList.get(4).getFormattedPrice().replace("/tháng", "") : "";
        String p5 = allRoomsList.size() > 5 ? allRoomsList.get(5).getFormattedPrice().replace("/tháng", "") : "";

        resetPinStyle(binding.pinRoom1, binding.llPin1Content, binding.ivPin1Icon, binding.tvPin1Price, p0, selectedIndex == 0);
        resetRegularPin(binding.tvPin2Price, p1, selectedIndex == 1);
        resetRegularPin(binding.tvPin3Price, p2, selectedIndex == 2);
        resetRegularPin(binding.tvPin4Price, p3, selectedIndex == 3);
        resetRegularPin(binding.tvPin5Price, p4, selectedIndex == 4);
        resetRegularPin(binding.tvPin6Price, p5, selectedIndex == 5);

        binding.haloActivePin.setVisibility(selectedIndex == 0 && !allRoomsList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void resetPinStyle(FrameLayout container, View content, ImageView icon, TextView priceText, String price, boolean isActive) {
        if (isActive) {
            content.setBackgroundResource(R.drawable.bg_map_pin_active);
            icon.setVisibility(View.VISIBLE);
            priceText.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            container.setElevation(10f);
        } else {
            content.setBackgroundResource(R.drawable.bg_map_pin_regular);
            icon.setVisibility(View.GONE);
            priceText.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
            container.setElevation(4f);
        }
        priceText.setText(price);
    }

    private void resetRegularPin(TextView pinText, String price, boolean isActive) {
        if (isActive) {
            pinText.setBackgroundResource(R.drawable.bg_map_pin_active);
            pinText.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            pinText.setText("🏠 " + price);
            ((View) pinText.getParent()).setElevation(10f);
        } else {
            pinText.setBackgroundResource(R.drawable.bg_map_pin_regular);
            pinText.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
            pinText.setText(price);
            ((View) pinText.getParent()).setElevation(4f);
        }
    }

    private void playPinPulseAnimation() {
        View activeView = binding.pinRoom1;
        switch (selectedIndex) {
            case 1: activeView = binding.pinRoom2; break;
            case 2: activeView = binding.pinRoom3; break;
            case 3: activeView = binding.pinRoom4; break;
            case 4: activeView = binding.pinRoom5; break;
            case 5: activeView = binding.pinRoom6; break;
        }

        ObjectAnimator scaleAnim = ObjectAnimator.ofPropertyValuesHolder(
                activeView,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1.0f, 1.25f, 1.0f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.0f, 1.25f, 1.0f)
        );
        scaleAnim.setDuration(350);
        scaleAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleAnim.start();
    }

    private void bindPreviewCard(Room room) {
        if (room == null || !isAdded()) return;

        String imgUrl = room.getImageUrl();
        if (room.getImages() != null && !room.getImages().isEmpty()) {
            imgUrl = room.getImages().get(0);
        }
        Glide.with(requireContext())
                .load(imgUrl)
                .transform(new CenterCrop(), new RoundedCorners(24))
                .placeholder(R.drawable.placeholder_room)
                .error(R.drawable.placeholder_room)
                .into(binding.layoutRoomPreview.ivPreviewRoom);

        binding.layoutRoomPreview.tvPreviewVerified.setVisibility(room.isVerified() ? View.VISIBLE : View.GONE);
        int photoCount = room.getFullImageGallery().size();
        if (photoCount > 0) {
            binding.layoutRoomPreview.tvPreviewPhotoCount.setVisibility(View.VISIBLE);
            binding.layoutRoomPreview.tvPreviewPhotoCount.setText("1/" + photoCount);
        } else {
            binding.layoutRoomPreview.tvPreviewPhotoCount.setVisibility(View.GONE);
        }

        double inMillions = room.getPrice() / 1_000_000.0;
        DecimalFormat df = new DecimalFormat("#.#");
        binding.layoutRoomPreview.tvPreviewPrice.setText(df.format(inMillions) + " tr /tháng");

        binding.layoutRoomPreview.tvPreviewTitle.setText(room.getTitle());

        String dist = formatDistanceBadge(room);
        if (dist == null || dist.isEmpty()) {
            dist = room.getDistanceInfo() != null ? room.getDistanceInfo() : "";
        }
        binding.layoutRoomPreview.tvPreviewDistance.setText(dist);

        if (room.getArea() > 0) {
            binding.layoutRoomPreview.tvPreviewTag1.setVisibility(View.VISIBLE);
            binding.layoutRoomPreview.tvPreviewTag1.setText(room.getFormattedArea());
        } else {
            binding.layoutRoomPreview.tvPreviewTag1.setVisibility(View.GONE);
        }

        List<String> displayAmenities = new ArrayList<>();
        if (room.getAmenities() != null) {
            for (String a : room.getAmenities()) {
                if (a != null && !a.contains("m²") && !a.contains("m2")) {
                    displayAmenities.add(a);
                }
            }
        }

        if (displayAmenities.size() > 0) {
            binding.layoutRoomPreview.tvPreviewTag2.setText(displayAmenities.get(0));
            binding.layoutRoomPreview.tvPreviewTag2.setVisibility(View.VISIBLE);
        } else {
            binding.layoutRoomPreview.tvPreviewTag2.setVisibility(View.GONE);
        }

        if (displayAmenities.size() > 1) {
            binding.layoutRoomPreview.tvPreviewTag3.setText(displayAmenities.get(1));
            binding.layoutRoomPreview.tvPreviewTag3.setVisibility(View.VISIBLE);
        } else {
            binding.layoutRoomPreview.tvPreviewTag3.setVisibility(View.GONE);
        }

        updateFavoriteIcon(room.isFavorite());

        binding.layoutRoomPreview.cardPreviewContainer.animate()
                .alpha(1.0f)
                .translationY(0)
                .setDuration(200)
                .start();
    }

    private void updateFavoriteIcon(boolean isFav) {
        if (binding == null || getContext() == null) return;
        binding.layoutRoomPreview.ivPreviewFavorite.setImageResource(
                isFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
        );
        int color = ContextCompat.getColor(requireContext(), isFav ? R.color.favorite_red : R.color.text_hint);
        binding.layoutRoomPreview.ivPreviewFavorite.setImageTintList(ColorStateList.valueOf(color));
    }

    private void openNavigationDirections(Room room) {
        if (room == null || getContext() == null) return;
        try {
            String uriStr = "google.navigation:q=" + Uri.encode(room.getAddress());
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(requireContext().getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Intent webIntent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode(room.getAddress())));
                startActivity(webIntent);
            }
        } catch (Exception e) {
            try {
                Intent webIntent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode(room.getAddress())));
                startActivity(webIntent);
            } catch (Exception ex) {
                showToast("Không thể mở ứng dụng chỉ đường");
            }
        }
    }

    private void openRoomDetail(Room room) {
        if (room == null) return;
        try {
            Bundle bundle = new Bundle();
            bundle.putSerializable(RoomDetailFragment.ARG_ROOM, room);
            navigate(R.id.action_map_to_room_detail, bundle);
        } catch (Exception e) {
            showToast("Đang mở chi tiết phòng: " + room.getTitle());
        }
    }

    private void makePhoneCall(String phone) {
        if (phone == null || phone.isEmpty()) {
            showToast("Số điện thoại chủ nhà đang cập nhật");
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phone));
            startActivity(intent);
        } catch (Exception e) {
            showToast("Không thể mở ứng dụng cuộc gọi");
        }
    }

    @Override
    public void onDestroyView() {
        searchDebounceHandler.removeCallbacksAndMessages(null);
        pendingOnlineSuggestRunnable = null;
        if (mapRoomsListenerRegistration != null) {
            mapRoomsListenerRegistration.remove();
            mapRoomsListenerRegistration = null;
        }
        isWebViewLoaded = false;
        if (binding != null && binding.mapWebView != null) {
            try {
                binding.mapWebView.setWebViewClient(null);
                binding.mapWebView.removeJavascriptInterface("AndroidBridge");
                binding.mapWebView.stopLoading();
                binding.mapWebView.loadUrl("about:blank");
            } catch (Exception ignored) {}
        }
        super.onDestroyView();
    }
}
