package com.project.homefinder.core.data.repository;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.project.homefinder.core.data.model.MarketInsights;
import com.project.homefinder.core.data.model.MarketRoomItem;
import com.project.homefinder.core.data.model.Room;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Repository khảo sát thị trường lấy 100% dữ liệu phòng thực tế từ Firebase Cloud Firestore.
 */
@Singleton
public class MarketRepositoryImpl implements MarketRepository {

    private static final String TAG = "MarketRepositoryImpl";
    private static final String COLLECTION_ROOMS = "rooms";

    private final FirebaseFirestore firestore;
    private double currentOwnerRoomPrice = 0.0;
    private String currentOwnerRoomCode = null;
    private Room currentOwnerBenchmarkRoom = null;

    @Inject
    public MarketRepositoryImpl(FirebaseFirestore firestore) {
        this.firestore = firestore;
    }

    public MarketRepositoryImpl() {
        this(null);
    }

    @Override
    public void clearSessionCache() {
        this.currentOwnerBenchmarkRoom = null;
        this.currentOwnerRoomPrice = 0.0;
        this.currentOwnerRoomCode = null;
    }

    private static String formatVnd(double price) {
        if (price <= 0) return "0 đ";
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,### đ", symbols);
        return df.format((long) price);
    }

    private static String formatMillions(double price) {
        return String.format(Locale.US, "%.1f", price / 1_000_000.0);
    }

    private String getCampusFullName(String code) {
        switch (code) {
            case "HUST": return "ĐH Bách Khoa Hà Nội (HUST)";
            case "NEU": return "ĐH Kinh Tế Quốc Dân (NEU)";
            case "HUCE": return "ĐH Xây Dựng Hà Nội (HUCE)";
            case "FTU": return "ĐH Ngoại Thương Hà Nội (FTU)";
            case "DAV": return "Học viện Ngoại Giao (DAV)";
            case "BA": return "Học viện Ngân Hàng (BA)";
            case "UTC": return "ĐH Giao Thông Vận Tải (UTC)";
            case "VNU": return "ĐH Quốc Gia & Sư Phạm (VNU)";
            case "AOF": return "Học viện Tài Chính & Mỏ Địa Chất (AOF)";
            case "HUBT":
            default:
                return "ĐH Kinh doanh & Công nghệ (HUBT)";
        }
    }

    private String normalizeCampusCode(String query) {
        if (query == null) return "HUBT";
        String upper = query.toUpperCase(Locale.ROOT);
        if (upper.contains("HUST") || upper.contains("BÁCH KHOA") || upper.contains("BACH KHOA")) return "HUST";
        if (upper.contains("NEU") || upper.contains("KINH TẾ QUỐC DÂN") || upper.contains("KINH TE QUOC DAN")) return "NEU";
        if (upper.contains("HUCE") || upper.contains("XÂY DỰNG") || upper.contains("XAY DUNG")) return "HUCE";
        if (upper.contains("FTU") || upper.contains("NGOẠI THƯƠNG") || upper.contains("NGOAI THUONG")) return "FTU";
        if (upper.contains("DAV") || upper.contains("NGOẠI GIAO") || upper.contains("NGOAI GIAO")) return "DAV";
        if (upper.contains("BA") || upper.contains("NGÂN HÀNG") || upper.contains("NGAN HANG")) return "BA";
        if (upper.contains("UTC") || upper.contains("GIAO THÔNG") || upper.contains("GIAO THONG")) return "UTC";
        if (upper.contains("VNU") || upper.contains("QUỐC GIA") || upper.contains("SƯ PHẠM") || upper.contains("SU PHAM")) return "VNU";
        if (upper.contains("AOF") || upper.contains("TÀI CHÍNH") || upper.contains("TAI CHINH") || upper.contains("MỎ") || upper.contains("MO")) return "AOF";
        return "HUBT";
    }

    private String mapCategory(String cat) {
        if (cat == null) return "phong_tro";
        String lower = cat.toLowerCase(Locale.ROOT);
        if (lower.contains("chung_cu") || lower.contains("can_ho") || lower.contains("studio")) {
            return "studio";
        }
        if (lower.contains("o_ghep") || lower.contains("ghep")) {
            return "o_ghep";
        }
        return "phong_tro";
    }

    private boolean isRoomNearCampus(Room r, String campusCode) {
        if (r == null) return false;
        String addr = (r.getAddress() != null ? r.getAddress() : "") + " " +
                (r.getDistanceInfo() != null ? r.getDistanceInfo() : "") + " " +
                (r.getTitle() != null ? r.getTitle() : "");
        addr = addr.toLowerCase(Locale.ROOT);

        switch (campusCode) {
            case "HUST":
            case "NEU":
            case "HUCE":
                return addr.contains("bách khoa") || addr.contains("bach khoa") ||
                        addr.contains("kinh tế") || addr.contains("kinh te") ||
                        addr.contains("xây dựng") || addr.contains("xay dung") ||
                        addr.contains("tạ quang bửu") || addr.contains("ta quang buu") ||
                        addr.contains("trần đại nghĩa") || addr.contains("tran dai nghia") ||
                        addr.contains("giải phóng") || addr.contains("giai phong") ||
                        addr.contains("lê thanh nghị") || addr.contains("le thanh nghi") ||
                        addr.contains("hai bà trưng") || addr.contains("hai ba trung");
            case "FTU":
            case "DAV":
            case "BA":
                return addr.contains("chùa bộc") || addr.contains("chua boc") ||
                        addr.contains("chùa láng") || addr.contains("chua lang") ||
                        addr.contains("đống đa") || addr.contains("dong da") ||
                        addr.contains("ngoại thương") || addr.contains("ngoai thuong") ||
                        addr.contains("ngoại giao") || addr.contains("ngoai giao") ||
                        addr.contains("ngân hàng") || addr.contains("ngan hang");
            case "UTC":
            case "VNU":
                return addr.contains("cầu giấy") || addr.contains("cau giay") ||
                        addr.contains("dịch vọng") || addr.contains("dich vong") ||
                        addr.contains("xuân thủy") || addr.contains("xuan thuy") ||
                        addr.contains("hồ tùng mậu") || addr.contains("ho tung mau") ||
                        addr.contains("quốc gia") || addr.contains("quoc gia") ||
                        addr.contains("sư phạm") || addr.contains("su pham") ||
                        addr.contains("giao thông") || addr.contains("giao thong");
            case "AOF":
                return addr.contains("lê văn hiến") || addr.contains("le van hien") ||
                        addr.contains("bắc từ liêm") || addr.contains("bac tu liem") ||
                        addr.contains("đức thắng") || addr.contains("duc thang") ||
                        addr.contains("cổ nhuế") || addr.contains("co nhue") ||
                        addr.contains("tài chính") || addr.contains("tai chinh") ||
                        addr.contains("mỏ") || addr.contains("mo");
            case "HUBT":
            default:
                return addr.contains("vĩnh tuy") || addr.contains("vinh tuy") ||
                        addr.contains("lạc trung") || addr.contains("lac trung") ||
                        addr.contains("lĩnh nam") || addr.contains("linh nam") ||
                        addr.contains("minh khai") || addr.contains("kim ngưu") ||
                        addr.contains("hubt") || addr.contains("kinh doanh") ||
                        addr.contains("hai bà trưng") || addr.contains("hai ba trung");
        }
    }

    private MarketRoomItem convertRoomToMarketItem(Room r, double ownerPrice) {
        double price = r.getPrice();
        String formattedPrice = formatVnd(price);
        String subLocation = r.getAddress() != null ? r.getAddress() : "";
        String distanceText = r.getDistanceInfo() != null ? r.getDistanceInfo() : "";
        String areaText = r.getArea() > 0 ? ((int) r.getArea() + "m²") : "";
        String category = mapCategory(r.getCategory());
        String imageUrl = r.getImageUrl() != null ? r.getImageUrl() : "";

        int comparisonBadgeType = MarketRoomItem.TYPE_RIVAL;
        String comparisonBadgeText = "";
        if (ownerPrice > 0) {
            double diff = price - ownerPrice;
            if (Math.abs(diff) < 50000) {
                comparisonBadgeType = MarketRoomItem.TYPE_RIVAL;
                comparisonBadgeText = "Đối thủ trực tiếp";
            } else if (diff > 0) {
                comparisonBadgeType = MarketRoomItem.TYPE_HIGHER;
                int diffK = (int) Math.round(diff / 1000.0);
                comparisonBadgeText = "Cao hơn bạn " + (diffK >= 1000 ? String.format(Locale.US, "%.1ftr", diffK / 1000.0) : diffK + "k");
            } else {
                comparisonBadgeType = MarketRoomItem.TYPE_CHEAPER;
                int diffK = (int) Math.round(Math.abs(diff) / 1000.0);
                comparisonBadgeText = "Rẻ hơn bạn " + (diffK >= 1000 ? String.format(Locale.US, "%.1ftr", diffK / 1000.0) : diffK + "k");
            }
        }

        List<String> amenities = r.getAmenities() != null ? new ArrayList<>(r.getAmenities()) : new ArrayList<>();
        String postTime = "Đang hiển thị";
        String socialProof = r.getReviewCount() > 0
                ? String.format(Locale.US, "★ %.1f (%d đánh giá)", r.getRating(), r.getReviewCount())
                : "Chưa có đánh giá";

        return new MarketRoomItem(
                r.getId() != null ? r.getId() : "",
                r.getTitle() != null ? r.getTitle() : "",
                price,
                formattedPrice,
                subLocation,
                distanceText,
                areaText,
                category,
                imageUrl,
                false,
                r.getRoomCode() != null ? r.getRoomCode() : "",
                comparisonBadgeText,
                comparisonBadgeType,
                amenities,
                postTime,
                socialProof
        );
    }

    private MarketRoomItem buildOwnerRoomItem() {
        if (currentOwnerBenchmarkRoom == null) return null;
        String code = currentOwnerBenchmarkRoom.getRoomCode() != null && !currentOwnerBenchmarkRoom.getRoomCode().isEmpty()
                ? currentOwnerBenchmarkRoom.getRoomCode() : "";
        String title = currentOwnerBenchmarkRoom.getTitle() != null ? currentOwnerBenchmarkRoom.getTitle() : "";
        String address = currentOwnerBenchmarkRoom.getAddress() != null ? currentOwnerBenchmarkRoom.getAddress() : "";
        String area = currentOwnerBenchmarkRoom.getArea() > 0 ? ((int) currentOwnerBenchmarkRoom.getArea() + "m²") : "";
        String img = currentOwnerBenchmarkRoom.getImageUrl() != null ? currentOwnerBenchmarkRoom.getImageUrl() : "";
        if (img.isEmpty() && currentOwnerBenchmarkRoom.getImages() != null && !currentOwnerBenchmarkRoom.getImages().isEmpty()) {
            img = currentOwnerBenchmarkRoom.getImages().get(0);
        }
        List<String> amenities = currentOwnerBenchmarkRoom.getAmenities() != null
                ? new ArrayList<>(currentOwnerBenchmarkRoom.getAmenities()) : new ArrayList<>();

        return new MarketRoomItem(
                "own_" + (currentOwnerBenchmarkRoom.getId() != null ? currentOwnerBenchmarkRoom.getId() : ""),
                title,
                currentOwnerBenchmarkRoom.getPrice(),
                formatVnd(currentOwnerBenchmarkRoom.getPrice()),
                address,
                currentOwnerBenchmarkRoom.getDistanceInfo() != null ? currentOwnerBenchmarkRoom.getDistanceInfo() : "",
                area,
                mapCategory(currentOwnerBenchmarkRoom.getCategory()),
                img,
                true,
                code,
                "Phòng đang đối chiếu",
                MarketRoomItem.TYPE_OWN,
                amenities,
                "Phòng của bạn",
                currentOwnerBenchmarkRoom.getReviewCount() > 0
                        ? String.format(Locale.US, "★ %.1f (%d đánh giá)", currentOwnerBenchmarkRoom.getRating(), currentOwnerBenchmarkRoom.getReviewCount())
                        : "Chưa có đánh giá"
        );
    }

    private List<MarketRoomItem> filterByCategory(List<MarketRoomItem> rooms, String category) {
        if (rooms == null) return Collections.emptyList();
        if (category == null || "all".equalsIgnoreCase(category)) {
            return new ArrayList<>(rooms);
        }
        List<MarketRoomItem> filtered = new ArrayList<>();
        for (MarketRoomItem item : rooms) {
            if (item.isLandlordOwnRoom() || category.equalsIgnoreCase(item.getCategory())) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    private MarketInsights buildDynamicInsights(String code, String radius, List<Room> liveRooms) {
        MarketInsights insights = new MarketInsights();
        insights.setSurveyLocation(getCampusFullName(code));
        insights.setRadiusText(radius != null && !radius.isEmpty() ? radius : "Toàn khu vực");

        int total = liveRooms != null ? liveRooms.size() : 0;
        int phongTro = 0;
        int studio = 0;
        int oGhep = 0;
        List<Double> prices = new ArrayList<>();

        if (liveRooms != null) {
            for (Room r : liveRooms) {
                if (r.getPrice() > 0) {
                    prices.add(r.getPrice());
                }
                String cat = mapCategory(r.getCategory());
                if ("studio".equals(cat)) studio++;
                else if ("o_ghep".equals(cat)) oGhep++;
                else phongTro++;
            }
        }

        insights.setTotalListingsCount(total);
        insights.setPhongTroCount(phongTro);
        insights.setStudioCount(studio);
        insights.setOGhepCount(oGhep);

        if (prices.isEmpty()) {
            insights.setAveragePriceRange("--");
            insights.setLowestPrice("--");
            insights.setPopularPrice("--");
            insights.setHighestPrice("--");
            insights.setSuggestedPrice(0);
            insights.setVerdictRoomInfo("Khu vực " + code);
            insights.setVerdictHighlight("CHƯA CÓ DỮ LIỆU");
            insights.setVerdictDescription("Chưa có tin đăng phòng trọ đã duyệt quanh khu vực này trên hệ thống.");
            insights.setAiAdvisoryNote("Chưa đủ dữ liệu thị trường để đề xuất mức giá.");
            return insights;
        }

        Collections.sort(prices);
        double minPrice = prices.get(0);
        double maxPrice = prices.get(prices.size() - 1);
        double sum = 0;
        for (double p : prices) sum += p;
        double avgPrice = sum / prices.size();
        double p25 = prices.get((int) Math.floor((prices.size() - 1) * 0.25));
        double p75 = prices.get((int) Math.floor((prices.size() - 1) * 0.75));
        double suggested = Math.round(avgPrice / 100000.0) * 100000.0;

        insights.setAveragePriceRange(formatMillions(p25) + " - " + formatMillions(p75));
        insights.setLowestPrice(formatMillions(minPrice) + " tr");
        insights.setPopularPrice(formatMillions(p25) + " - " + formatMillions(p75) + " tr");
        insights.setHighestPrice(formatMillions(maxPrice) + " tr");
        insights.setSuggestedPrice(suggested);

        if (currentOwnerBenchmarkRoom == null || currentOwnerRoomPrice <= 0) {
            insights.setVerdictRoomInfo("Thị trường khu vực " + code + " (" + total + " phòng)");
            insights.setVerdictHighlight("MẶT BẰNG THỰC TẾ");
            insights.setVerdictDescription("Giá thuê trung bình thực tế từ " + insights.getPopularPrice() + " dựa trên " + total + " phòng đang hiển thị.");
            insights.setAiAdvisoryNote("Đăng phòng để so sánh trực tiếp với mặt bằng giá khu vực.");
            return insights;
        }

        String roomLabel = currentOwnerRoomCode != null && !currentOwnerRoomCode.isEmpty()
                ? currentOwnerRoomCode : currentOwnerBenchmarkRoom.getTitle();
        insights.setVerdictRoomInfo("Phòng của bạn (" + roomLabel + " - " + formatMillions(currentOwnerRoomPrice) + " tr)");

        if (currentOwnerRoomPrice < avgPrice * 0.95) {
            int diffPercent = (int) Math.round(((avgPrice - currentOwnerRoomPrice) / avgPrice) * 100);
            insights.setVerdictHighlight("CẠNH TRANH TỐT");
            insights.setVerdictDescription("Thấp hơn " + diffPercent + "% so với mức giá trung bình (" + formatMillions(avgPrice) + " tr) của " + total + " phòng quanh khu vực.");
            insights.setAiAdvisoryNote("Mức giá hiện tại cạnh tranh so với mặt bằng chung.");
        } else if (currentOwnerRoomPrice <= avgPrice * 1.05) {
            insights.setVerdictHighlight("CÂN BẰNG THỊ TRƯỜNG");
            insights.setVerdictDescription("Tương đương mức giá trung bình (" + formatMillions(avgPrice) + " tr) của " + total + " phòng quanh khu vực.");
            insights.setAiAdvisoryNote("Mức giá phù hợp mặt bằng chung khu vực.");
        } else {
            int diffPercent = (int) Math.round(((currentOwnerRoomPrice - avgPrice) / avgPrice) * 100);
            insights.setVerdictHighlight("PHÂN KHÚC CAO HƠN TRUNG BÌNH");
            insights.setVerdictDescription("Cao hơn " + diffPercent + "% so với mức giá trung bình (" + formatMillions(avgPrice) + " tr) của " + total + " phòng quanh khu vực.");
            insights.setAiAdvisoryNote("Có thể tham khảo mức trung bình " + formatMillions(suggested) + " tr.");
        }

        return insights;
    }

    @Override
    public void getMarketInsights(String locationQuery, Callback<MarketInsights> callback) {
        getMarketInsights(locationQuery, null, callback);
    }

    @Override
    public void getMarketInsights(String locationQuery, String radius, Callback<MarketInsights> callback) {
        String code = normalizeCampusCode(locationQuery);
        if (firestore == null) {
            if (callback != null) callback.onSuccess(buildDynamicInsights(code, radius, Collections.emptyList()));
            return;
        }

        firestore.collection(COLLECTION_ROOMS)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Room> campusRooms = new ArrayList<>();
                    if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            try {
                                Room r = doc.toObject(Room.class);
                                if (r != null) {
                                    r.setId(doc.getId());
                                    if (r.isPubliclyVisibleForTenant() && isRoomNearCampus(r, code)) {
                                        campusRooms.add(r);
                                    }
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                    if (callback != null) callback.onSuccess(buildDynamicInsights(code, radius, campusRooms));
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi truy vấn insights từ Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void getMarketCompetitorRooms(String category, Callback<List<MarketRoomItem>> callback) {
        getMarketCompetitorRooms("HUBT", category, callback);
    }

    @Override
    public void getMarketCompetitorRooms(String locationQuery, String category, Callback<List<MarketRoomItem>> callback) {
        String code = normalizeCampusCode(locationQuery);
        if (firestore == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }

        firestore.collection(COLLECTION_ROOMS)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<MarketRoomItem> realCompetitors = new ArrayList<>();
                    String ownRoomId = currentOwnerBenchmarkRoom != null ? currentOwnerBenchmarkRoom.getId() : null;
                    String ownLandlordId = currentOwnerBenchmarkRoom != null ? currentOwnerBenchmarkRoom.getLandlordId() : null;

                    if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            try {
                                Room r = doc.toObject(Room.class);
                                if (r != null) {
                                    r.setId(doc.getId());
                                    if (!r.isPubliclyVisibleForTenant()) continue;
                                    // Chỉ bỏ qua đúng phòng của chủ trọ đang đối chiếu (theo roomId hoặc cùng landlordId)
                                    if (ownRoomId != null && ownRoomId.equals(r.getId())) continue;
                                    if (ownLandlordId != null && ownLandlordId.equals(r.getLandlordId())) continue;
                                    if (isRoomNearCampus(r, code)) {
                                        realCompetitors.add(convertRoomToMarketItem(r, currentOwnerRoomPrice));
                                    }
                                }
                            } catch (Exception ex) {
                                Log.e(TAG, "Lỗi parse doc phòng: " + doc.getId(), ex);
                            }
                        }
                    }

                    List<MarketRoomItem> combined = new ArrayList<>();
                    MarketRoomItem ownerItem = buildOwnerRoomItem();
                    if (ownerItem != null) {
                        combined.add(ownerItem);
                    }
                    combined.addAll(realCompetitors);

                    if (callback != null) callback.onSuccess(filterByCategory(combined, category));
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Lỗi truy vấn phòng đối thủ từ Firestore: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    @Override
    public void applySuggestedPrice(String roomCode, double newPrice, Callback<Void> callback) {
        updateRoomPrice(roomCode, newPrice, callback);
    }

    @Override
    public void updateRoomPrice(String roomCode, double newPrice, Callback<Void> callback) {
        if (newPrice <= 0) {
            if (callback != null) callback.onError("Giá phòng không hợp lệ");
            return;
        }
        if (firestore == null) {
            if (callback != null) callback.onError("Chưa kết nối Firebase Firestore");
            return;
        }

        // Chỉ cập nhật ĐÚNG document của phòng hiện tại (theo roomId) để không bao giờ ghi đè sang chủ trọ khác!
        if (currentOwnerBenchmarkRoom != null && currentOwnerBenchmarkRoom.getId() != null && !currentOwnerBenchmarkRoom.getId().isEmpty()) {
            firestore.collection(COLLECTION_ROOMS)
                    .document(currentOwnerBenchmarkRoom.getId())
                    .update("price", newPrice)
                    .addOnSuccessListener(unused -> {
                        currentOwnerRoomPrice = newPrice;
                        if (currentOwnerBenchmarkRoom != null) {
                            currentOwnerBenchmarkRoom.setPrice(newPrice);
                        }
                        if (callback != null) callback.onSuccess(null);
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getMessage());
                    });
            return;
        }

        if (callback != null) {
            callback.onError("Chưa chọn phòng cụ thể của bạn để cập nhật giá");
        }
    }

    @Override
    public void setCurrentBenchmarkRoom(Room room) {
        this.currentOwnerBenchmarkRoom = room;
        if (room != null) {
            this.currentOwnerRoomPrice = room.getPrice();
            this.currentOwnerRoomCode = room.getRoomCode();
        } else {
            this.currentOwnerRoomPrice = 0.0;
            this.currentOwnerRoomCode = null;
        }
    }
}
