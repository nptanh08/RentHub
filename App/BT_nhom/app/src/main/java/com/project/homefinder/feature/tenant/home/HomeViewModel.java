package com.project.homefinder.feature.tenant.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.ListenerRegistration;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseViewModel;
import com.project.homefinder.core.data.model.Category;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.RoomRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class HomeViewModel extends BaseViewModel {

    private final AuthRepository authRepository;
    private final RoomRepository roomRepository;

    private final MutableLiveData<List<Category>> _categories = new MutableLiveData<>();
    public LiveData<List<Category>> categories = _categories;

    private final MutableLiveData<List<Room>> _featuredRooms = new MutableLiveData<>();
    public LiveData<List<Room>> featuredRooms = _featuredRooms;

    private final MutableLiveData<List<Room>> _recommendedRooms = new MutableLiveData<>();
    public LiveData<List<Room>> recommendedRooms = _recommendedRooms;

    private final MutableLiveData<String> _currentLocationTitle = new MutableLiveData<>("Gần ĐH HUBT (Vĩnh Tuy)");
    public LiveData<String> currentLocationTitle = _currentLocationTitle;

    private final MutableLiveData<String> _currentLocationSubtitle = new MutableLiveData<>("• 29A Ngõ 124 Vĩnh Tuy • Hai Bà Trưng");
    public LiveData<String> currentLocationSubtitle = _currentLocationSubtitle;

    private final MutableLiveData<String> _recommendationSectionTitle = new MutableLiveData<>("Gợi ý phòng gần ĐH HUBT (< 1km)");
    public LiveData<String> recommendationSectionTitle = _recommendationSectionTitle;

    private List<Room> allFeaturedList = new ArrayList<>();
    private List<Room> allRecommendedList = new ArrayList<>();
    private String currentSelectedCategoryId = "all";
    private String searchKeyword = "";
    private String activeLocationKeyword = "vĩnh tuy";

    private double targetLat = 20.9984;
    private double targetLng = 105.8698;
    private String targetLocationName = "ĐH HUBT";
    private ListenerRegistration roomsListenerRegistration;

    @Inject
    public HomeViewModel(AuthRepository authRepository, RoomRepository roomRepository) {
        this.authRepository = authRepository;
        this.roomRepository = roomRepository;
        loadHomeData();
        observeRoomsRealtime();
    }

    public void loadHomeData() {
        setLoading(true);

        // 1. Khởi tạo danh mục phòng
        List<Category> categoryList = new ArrayList<>();
        categoryList.add(new Category("all", R.string.cat_all, R.drawable.ic_sparkle, true));
        categoryList.add(new Category(Room.CAT_PHONG_TRO, R.string.cat_phong_tro, R.drawable.ic_cottage, false));
        categoryList.add(new Category(Room.CAT_CHUNG_CU_MINI, R.string.cat_chung_cu_mini, R.drawable.ic_apartment, false));
        categoryList.add(new Category(Room.CAT_CAN_HO, R.string.cat_can_ho, R.drawable.ic_domain, false));
        categoryList.add(new Category(Room.CAT_O_GHEP, R.string.cat_o_ghep, R.drawable.ic_groups, false));
        _categories.setValue(categoryList);

        // 2. Tải dữ liệu phòng trọ từ Firebase Firestore
        refreshRooms();
    }

    public void refreshRooms() {
        roomRepository.getAllRooms(new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                setLoading(false);
                updateRoomsList(result);
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                setErrorMessage(errorMessage);
            }
        });
    }

    private void observeRoomsRealtime() {
        if (roomsListenerRegistration != null) {
            roomsListenerRegistration.remove();
            roomsListenerRegistration = null;
        }
        roomsListenerRegistration = roomRepository.observeAllRooms(new RoomRepository.Callback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                updateRoomsList(result);
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    private void updateRoomsList(List<Room> result) {
        allRecommendedList = new ArrayList<>();
        allFeaturedList = new ArrayList<>();
        if (result != null) {
            for (Room r : result) {
                if (!r.isPubliclyVisibleForTenant()) {
                    continue;
                }
                allRecommendedList.add(r);
                if (r.isVerified() || (r.getReviewCount() > 0 && r.getRating() >= 4.5)) {
                    allFeaturedList.add(r);
                }
            }
            if (allFeaturedList.isEmpty() && !allRecommendedList.isEmpty()) {
                allFeaturedList.addAll(allRecommendedList.subList(0, Math.min(3, allRecommendedList.size())));
            }
        }
        applyAllFilters();
    }

    public void toggleFavorite(Room room) {
        if (room == null || room.getId() == null) return;
        roomRepository.toggleFavorite(room.getId(), null);
    }

    public void filterByLocationOrCampus(String title, String subtitle, String keyword, double lat, double lng) {
        String resolvedTitle = title;
        String resolvedSubtitle = subtitle;
        String resolvedKeyword = keyword;

        boolean hasRawCoordText = (title != null && (title.contains("Điểm đã chọn") || title.contains("Tọa độ")))
                || (subtitle != null && subtitle.contains("Tọa độ"));

        if (hasRawCoordText && lat > 0 && lng > 0) {
            String[] areaInfo = resolveAreaFromCoordinates(lat, lng);
            resolvedTitle = areaInfo[0];
            resolvedSubtitle = "• " + areaInfo[1];
            resolvedKeyword = areaInfo[2];
        }

        if (resolvedTitle != null && !resolvedTitle.isEmpty()) {
            _currentLocationTitle.setValue(resolvedTitle);
        }
        if (resolvedSubtitle != null && !resolvedSubtitle.isEmpty()) {
            _currentLocationSubtitle.setValue(resolvedSubtitle);
        }
        this.activeLocationKeyword = (resolvedKeyword != null) ? resolvedKeyword.trim().toLowerCase() : "";
        this.targetLocationName = (resolvedTitle != null && !resolvedTitle.isEmpty()) ? resolvedTitle : "vị trí của bạn";

        if (lat > 0 && lng > 0) {
            this.targetLat = lat;
            this.targetLng = lng;
        } else {
            double[] knownCoords = getKnownCoordinates(resolvedTitle, resolvedKeyword);
            if (knownCoords != null) {
                this.targetLat = knownCoords[0];
                this.targetLng = knownCoords[1];
            } else {
                this.targetLat = 20.9984;
                this.targetLng = 105.8698;
            }
        }

        if (resolvedTitle != null && resolvedTitle.contains("HUBT")) {
            _recommendationSectionTitle.setValue("Gợi ý phòng gần ĐH HUBT (< 1km)");
        } else if (resolvedTitle != null && (resolvedTitle.contains("Bách Khoa") || resolvedTitle.contains("HUST"))) {
            _recommendationSectionTitle.setValue("Gợi ý phòng gần ĐH Bách Khoa");
        } else if (resolvedTitle != null && (resolvedTitle.contains("Kinh Tế") || resolvedTitle.contains("NEU"))) {
            _recommendationSectionTitle.setValue("Gợi ý phòng gần ĐH Kinh Tế Quốc Dân");
        } else if (resolvedTitle != null && (resolvedTitle.contains("Ngoại Giao") || resolvedTitle.contains("DAV"))) {
            _recommendationSectionTitle.setValue("Gợi ý phòng gần Học viện Ngoại Giao (DAV)");
        } else if (resolvedTitle != null && (resolvedTitle.contains("Ngoại Thương") || resolvedTitle.contains("FTU"))) {
            _recommendationSectionTitle.setValue("Gợi ý phòng gần ĐH Ngoại Thương (FTU)");
        } else if (resolvedTitle != null && (resolvedTitle.contains("Quốc Gia") || resolvedTitle.contains("VNU"))) {
            _recommendationSectionTitle.setValue("Gợi ý phòng gần ĐH Quốc Gia Hà Nội");
        } else if (resolvedTitle != null && (resolvedTitle.contains("Sư Phạm") || resolvedTitle.contains("HNUE"))) {
            _recommendationSectionTitle.setValue("Gợi ý phòng gần ĐH Sư Phạm Hà Nội");
        } else if (resolvedTitle != null && !resolvedTitle.isEmpty()) {
            String cleanHeader = resolvedTitle.startsWith("Gần ") ? resolvedTitle : "gần " + resolvedTitle;
            _recommendationSectionTitle.setValue("Gợi ý phòng " + cleanHeader);
        } else {
            _recommendationSectionTitle.setValue("Gợi ý cho bạn");
        }

        applyAllFilters();
    }

    /**
     * Phân giải tọa độ GPS sang tên khu vực/đường phố thực tế tại Hà Nội
     */
    public static String[] resolveAreaFromCoordinates(double lat, double lng) {
        Object[][] areas = new Object[][]{
            {20.9984, 105.8698, "Khu vực ĐH HUBT - Vĩnh Tuy", "P. Vĩnh Tuy, Q. Hai Bà Trưng", "vĩnh tuy"},
            {21.0015, 105.8705, "Khu vực Minh Khai - Vĩnh Tuy", "Đường Minh Khai, Q. Hai Bà Trưng", "minh khai"},
            {20.9950, 105.8680, "KĐT Times City - Minh Khai", "458 Minh Khai, Q. Hai Bà Trưng", "minh khai"},
            {20.9945, 105.8745, "Phố Dương Văn Bé - Vĩnh Tuy", "P. Vĩnh Tuy, Q. Hai Bà Trưng", "vĩnh tuy"},
            {21.0045, 105.8715, "Đường Nguyễn Khoái", "P. Thanh Lương, Q. Hai Bà Trưng", "hai bà trưng"},
            {20.9980, 105.8655, "Khu vực Minh Khai - Mai Động", "Ngõ 254 Minh Khai, Q. Hoàng Mai", "minh khai"},
            {20.9910, 105.8650, "Khu vực Phố Tam Trinh", "P. Mai Động, Q. Hoàng Mai", "hoàng mai"},
            {20.9875, 105.8740, "Khu vực Phố Lĩnh Nam", "P. Vĩnh Hưng, Q. Hoàng Mai", "lĩnh nam"},
            {21.0035, 105.8610, "Khu vực Phố Lạc Trung", "P. Thanh Lương, Q. Hai Bà Trưng", "lạc trung"},
            {20.9995, 105.8580, "Khu vực Phố Kim Ngưu", "P. Thanh Lương, Q. Hai Bà Trưng", "kim ngưu"},
            {21.0050, 105.8430, "Khu vực Bách Khoa - Đại Cồ Việt", "P. Bách Khoa, Q. Hai Bà Trưng", "bách khoa"},
            {20.9970, 105.8420, "Khu vực Giải Phóng - Đồng Tâm", "P. Đồng Tâm, Q. Hai Bà Trưng", "giải phóng"},
            {21.0238, 105.8042, "Khu vực Chùa Láng", "P. Láng Thượng, Q. Đống Đa", "chùa láng"},
            {21.0090, 105.8290, "Khu vực Chùa Bộc - Tây Sơn", "P. Quang Trung, Q. Đống Đa", "đống đa"},
            {21.0368, 105.7818, "Khu vực Xuân Thủy - Cầu Giấy", "P. Dịch Vọng Hậu, Q. Cầu Giấy", "cầu giấy"},
            {21.0360, 105.7725, "Khu vực Hồ Tùng Mậu - Mai Dịch", "P. Mai Dịch, Q. Cầu Giấy", "thương mại"},
            {20.9850, 105.7960, "Khu vực Nguyễn Trãi - Thanh Xuân", "Q. Thanh Xuân, Hà Nội", "thanh xuân"},
            {20.9805, 105.7875, "Khu vực Trần Phú - Hà Đông", "Q. Hà Đông, Hà Nội", "hà đông"}
        };

        double minDist = Double.MAX_VALUE;
        int bestIdx = 0;
        for (int i = 0; i < areas.length; i++) {
            double aLat = (double) areas[i][0];
            double aLng = (double) areas[i][1];
            double d = (lat - aLat) * (lat - aLat) + (lng - aLng) * (lng - aLng);
            if (d < minDist) {
                minDist = d;
                bestIdx = i;
            }
        }
        return new String[]{
            (String) areas[bestIdx][2],
            (String) areas[bestIdx][3],
            (String) areas[bestIdx][4]
        };
    }

    public void filterByLocationOrCampus(String title, String subtitle, String keyword) {
        filterByLocationOrCampus(title, subtitle, keyword, 0, 0);
    }

    /**
     * Tra cứu tọa độ GPS chuẩn xác 100% của các trường ĐH và địa danh trọng điểm tại Hà Nội
     */
    private double[] getKnownCoordinates(String title, String keyword) {
        String combined = ((title != null ? title : "") + " " + (keyword != null ? keyword : "")).toLowerCase();

        if (combined.contains("ngoại giao") || combined.contains("dav") || combined.contains("chùa láng")) {
            return new double[]{21.0238, 105.8042}; // Học viện Ngoại Giao - 69 Chùa Láng
        }
        if (combined.contains("ngoại thương") || combined.contains("ftu")) {
            return new double[]{21.0232, 105.8035}; // ĐH Ngoại Thương - 91 Chùa Láng
        }
        if (combined.contains("hubt") || combined.contains("vĩnh tuy") || combined.contains("kinh doanh")) {
            return new double[]{20.9984, 105.8698}; // ĐH HUBT - 29A Ngõ 124 Vĩnh Tuy
        }
        if (combined.contains("bách khoa") || combined.contains("hust") || combined.contains("đại cồ việt")) {
            return new double[]{21.0050, 105.8430}; // ĐH Bách Khoa - 1 Đại Cồ Việt
        }
        if (combined.contains("kinh tế") || combined.contains("neu") || combined.contains("giải phóng")) {
            return new double[]{20.9970, 105.8420}; // ĐH Kinh Tế Quốc Dân - 207 Giải Phóng
        }
        if (combined.contains("xây dựng") || combined.contains("nuce")) {
            return new double[]{20.9995, 105.8425}; // ĐH Xây Dựng - 55 Giải Phóng
        }
        if (combined.contains("quốc gia") || combined.contains("sư phạm") || combined.contains("vnu") || combined.contains("xuân thủy") || combined.contains("cầu giấy")) {
            return new double[]{21.0368, 105.7818}; // ĐH Quốc Gia & Sư Phạm - 144 Xuân Thủy
        }
        if (combined.contains("thương mại") || combined.contains("tmu") || combined.contains("hồ tùng mậu")) {
            return new double[]{21.0360, 105.7725}; // ĐH Thương Mại - 79 Hồ Tùng Mậu
        }
        if (combined.contains("đh hà nội") || combined.contains("đại học hà nội") || combined.contains("hanu")) {
            return new double[]{20.9850, 105.7960}; // ĐH Hà Nội - Km 9 Nguyễn Trãi
        }
        if (combined.contains("kiến trúc") || combined.contains("hau") || combined.contains("bưu chính") || combined.contains("ptit") || combined.contains("trần phú")) {
            return new double[]{20.9805, 105.7875}; // Học viện Bưu Chính & Kiến Trúc
        }
        if (combined.contains("y hà nội") || combined.contains("hmu") || combined.contains("tôn thất tùng")) {
            return new double[]{21.0028, 105.8315}; // ĐH Y Hà Nội - 1 Tôn Thất Tùng
        }
        if (combined.contains("thủy lợi") || combined.contains("tlu") || combined.contains("tây sơn")) {
            return new double[]{21.0078, 105.8240}; // ĐH Thủy Lợi - 175 Tây Sơn
        }
        if (combined.contains("hoàng mai") || combined.contains("lĩnh nam")) {
            return new double[]{20.9880, 105.8740}; // Hoàng Mai / Lĩnh Nam
        }
        if (combined.contains("đống đa")) {
            return new double[]{21.0180, 105.8280}; // Quận Đống Đa
        }
        if (combined.contains("thanh xuân")) {
            return new double[]{20.9930, 105.8080}; // Quận Thanh Xuân
        }

        return null;
    }

    public void filterByCategory(String categoryId) {
        this.currentSelectedCategoryId = (categoryId != null) ? categoryId : "all";
        applyAllFilters();
    }

    public void filterByKeyword(String query) {
        this.searchKeyword = (query != null) ? query.trim().toLowerCase() : "";
        applyAllFilters();
    }

    /**
     * Tính khoảng cách di chuyển thực tế theo đường bộ (đô thị Hà Nội)
     * Khoảng cách chim bay nhân với hệ số uốn lượn đường phố ~1.18 để khớp với Google Maps
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        if (lat1 == 0 || lon1 == 0 || lat2 == 0 || lon2 == 0) return 999999;
        final int R = 6371000; // Bán kính Trái Đất (mét)
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double haversineMeters = R * c;

        // Nhân hệ số uốn lượn đường đi thực tế đô thị (Urban routing factor 1.18)
        return haversineMeters * 1.18;
    }

    /**
     * Tự động xác định tọa độ ước lượng của phòng theo địa chỉ nếu phòng chưa có tọa độ GPS
     */
    private double[] resolveRoomCoordinates(Room r) {
        if (r.getLatitude() > 0 && r.getLongitude() > 0) {
            return new double[]{r.getLatitude(), r.getLongitude()};
        }
        String text = ((r.getAddress() != null ? r.getAddress() : "") + " " + (r.getTitle() != null ? r.getTitle() : "")).toLowerCase();
        if (text.contains("minh khai")) return new double[]{20.9990, 105.8657};
        if (text.contains("vĩnh tuy") || text.contains("hubt")) return new double[]{20.9984, 105.8698};
        if (text.contains("chùa láng") || text.contains("ngoại giao") || text.contains("ngoại thương")) return new double[]{21.0238, 105.8042};
        if (text.contains("tạ quang bửu") || text.contains("bách khoa") || text.contains("đại cồ việt")) return new double[]{21.0040, 105.8450};
        if (text.contains("giải phóng") || text.contains("đồng tâm") || text.contains("neu")) return new double[]{20.9975, 105.8423};
        if (text.contains("xuân thủy") || text.contains("cầu giấy")) return new double[]{21.0372, 105.7825};
        if (text.contains("triều khúc") || text.contains("thanh xuân")) return new double[]{20.9850, 105.7960};
        if (text.contains("lĩnh nam")) return new double[]{20.9880, 105.8740};
        if (text.contains("kim ngưu")) return new double[]{20.9995, 105.8580};
        if (text.contains("lạc trung")) return new double[]{21.0010, 105.8600};
        return new double[]{20.9984, 105.8698};
    }

    private String extractShortLocationName(String title) {
        if (title == null || title.isEmpty()) return "bạn";
        if (title.contains("GPS") || title.contains("hiện tại")) return "bạn";
        if (title.contains("bản đồ") || title.contains("Điểm đã chọn") || title.contains("Tọa độ")) return "bạn";
        if (title.contains("DAV") || title.contains("Ngoại Giao")) return "DAV";
        if (title.contains("FTU") || title.contains("Ngoại Thương")) return "FTU";
        if (title.contains("HUBT")) return "HUBT";
        if (title.contains("HUST") || title.contains("Bách Khoa")) return "Bách Khoa";
        if (title.contains("NEU") || title.contains("Kinh Tế")) return "NEU";
        if (title.contains("NUCE") || title.contains("Xây Dựng")) return "Xây Dựng";
        if (title.contains("VNU") || title.contains("Quốc Gia")) return "ĐH Quốc Gia";
        if (title.contains("Sư Phạm")) return "Sư Phạm";
        if (title.contains("Thương Mại") || title.contains("TMU")) return "Thương Mại";
        if (title.contains("ĐH Hà Nội") || title.contains("HANU")) return "ĐH Hà Nội";
        if (title.contains("Kiến Trúc")) return "Kiến Trúc";
        if (title.contains("Bưu Chính") || title.contains("PTIT")) return "PTIT";
        String cleaned = title.replace("Gần ", "").replace("Khu vực ", "").trim();
        if (cleaned.contains(",")) {
            cleaned = cleaned.substring(0, cleaned.indexOf(",")).trim();
        }
        if (cleaned.contains(" - ")) {
            cleaned = cleaned.substring(0, cleaned.indexOf(" - ")).trim();
        }
        return cleaned.isEmpty() ? "bạn" : cleaned;
    }

    private void applyAllFilters() {
        // 1. Tính khoảng cách thực tế và cập nhật nhãn khoảng cách cho toàn bộ phòng theo vị trí đã chọn
        String shortName = extractShortLocationName(targetLocationName);
        List<Room> recommendedFiltered = new ArrayList<>();

        for (Room orig : allRecommendedList) {
            if (!orig.isListingActive() || "RENTED".equalsIgnoreCase(orig.getStatus())) {
                continue;
            }
            if (!isCategoryMatch(orig, currentSelectedCategoryId)) {
                continue;
            }
            if (!searchKeyword.isEmpty() && !isQueryMatch(orig, searchKeyword)) {
                continue;
            }

            // Tự động phân giải tọa độ phòng
            double[] roomCoords = resolveRoomCoordinates(orig);
            double distMeters = calculateDistance(targetLat, targetLng, roomCoords[0], roomCoords[1]);
            orig.setDistanceMeters(distMeters);

            if (distMeters < 1000) {
                if ("bạn".equalsIgnoreCase(shortName)) {
                    orig.setDistanceInfo(String.format(Locale.US, "Cách bạn %dm (đi bộ)", (int) distMeters));
                } else {
                    orig.setDistanceInfo(String.format(Locale.US, "Cách %s %dm (đi bộ)", shortName, (int) distMeters));
                }
                orig.setCommuteType("walk");
            } else {
                if ("bạn".equalsIgnoreCase(shortName)) {
                    orig.setDistanceInfo(String.format(Locale.US, "Cách bạn %.1f km", distMeters / 1000.0));
                } else {
                    orig.setDistanceInfo(String.format(Locale.US, "Cách %s %.1f km", shortName, distMeters / 1000.0));
                }
                orig.setCommuteType("bike");
            }

            recommendedFiltered.add(orig);
        }

        // Sắp xếp danh sách phòng Gợi ý: Phòng gần vị trí chọn nhất lên đầu tiên
        Collections.sort(recommendedFiltered, (r1, r2) -> Double.compare(r1.getDistanceMeters(), r2.getDistanceMeters()));
        _recommendedRooms.setValue(recommendedFiltered);

        // 2. Cập nhật và sắp xếp danh sách Phòng mới đăng ưu tiên gần vị trí chọn
        List<Room> filteredFeatured = new ArrayList<>();
        for (Room r : allFeaturedList) {
            if (!r.isListingActive() || "RENTED".equalsIgnoreCase(r.getStatus())) {
                continue;
            }
            if (isCategoryMatch(r, currentSelectedCategoryId) && isQueryMatch(r, searchKeyword)) {
                filteredFeatured.add(r);
            }
        }
        Collections.sort(filteredFeatured, (r1, r2) -> Double.compare(r1.getDistanceMeters(), r2.getDistanceMeters()));
        _featuredRooms.setValue(filteredFeatured.isEmpty() && searchKeyword.isEmpty() && "all".equalsIgnoreCase(currentSelectedCategoryId)
                ? allFeaturedList : filteredFeatured);
    }

    public void resetFilters() {
        this.currentSelectedCategoryId = "all";
        this.searchKeyword = "";
        List<Category> currentCats = _categories.getValue();
        if (currentCats != null) {
            for (Category c : currentCats) {
                c.setSelected("all".equalsIgnoreCase(c.getId()));
            }
            _categories.setValue(new ArrayList<>(currentCats));
        }
        applyAllFilters();
    }

    private boolean isCategoryMatch(Room r, String categoryId) {
        if (categoryId == null || "all".equalsIgnoreCase(categoryId)) return true;
        if (r == null) return false;
        String cat = r.getCategory() != null ? r.getCategory().trim() : "";
        if (categoryId.equalsIgnoreCase(cat)) return true;

        String combined = (cat + " " + (r.getTitle() != null ? r.getTitle() : "")).toLowerCase();
        if (Room.CAT_PHONG_TRO.equalsIgnoreCase(categoryId)) {
            return combined.contains("phòng trọ") || combined.contains("khép kín");
        }
        if (Room.CAT_CHUNG_CU_MINI.equalsIgnoreCase(categoryId)) {
            return combined.contains("chung cư mini") || combined.contains("ccmn") || combined.contains("studio") || combined.contains("duplex");
        }
        if (Room.CAT_CAN_HO.equalsIgnoreCase(categoryId)) {
            return combined.contains("căn hộ") || combined.contains("studio") || combined.contains("1 ngủ");
        }
        if (Room.CAT_O_GHEP.equalsIgnoreCase(categoryId)) {
            return combined.contains("ở ghép") || combined.contains("share") || combined.contains("ký túc") || combined.contains("sleepbox");
        }
        return false;
    }

    private boolean isQueryMatch(Room r, String query) {
        if (query == null || query.isEmpty()) return true;
        if (r == null) return false;
        if (r.getTitle() != null && r.getTitle().toLowerCase().contains(query)) return true;
        if (r.getAddress() != null && r.getAddress().toLowerCase().contains(query)) return true;
        if (r.getDistanceInfo() != null && r.getDistanceInfo().toLowerCase().contains(query)) return true;
        return false;
    }

    @Override
    protected void onCleared() {
        if (roomsListenerRegistration != null) {
            roomsListenerRegistration.remove();
            roomsListenerRegistration = null;
        }
        super.onCleared();
    }
}
