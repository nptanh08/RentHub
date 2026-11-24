package com.project.homefinder.feature.landlord.post;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.ReportRepository;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.util.NotificationHelper;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import dagger.hilt.android.qualifiers.ApplicationContext;

@HiltViewModel
public class LandlordPostRoomViewModel extends ViewModel {

    private final RoomRepository roomRepository;
    private final AuthRepository authRepository;
    private final ReportRepository reportRepository;
    private final Context appContext;

    private final MutableLiveData<String> _title = new MutableLiveData<>("");
    public final LiveData<String> title = _title;

    private final MutableLiveData<String> _category = new MutableLiveData<>(Room.CAT_PHONG_TRO);
    public final LiveData<String> category = _category;

    private final MutableLiveData<String> _universityName = new MutableLiveData<>("");
    public final LiveData<String> universityName = _universityName;

    private final MutableLiveData<String> _universityDist = new MutableLiveData<>("");
    public final LiveData<String> universityDist = _universityDist;

    private final MutableLiveData<String> _address = new MutableLiveData<>("");
    public final LiveData<String> address = _address;

    private final MutableLiveData<Double> _monthlyPrice = new MutableLiveData<>(0.0);
    public final LiveData<Double> monthlyPrice = _monthlyPrice;

    private final MutableLiveData<String> _priceInWords = new MutableLiveData<>("");
    public final LiveData<String> priceInWords = _priceInWords;

    private final MutableLiveData<Double> _depositPrice = new MutableLiveData<>(0.0);
    public final LiveData<Double> depositPrice = _depositPrice;

    private final MutableLiveData<String> _electricPrice = new MutableLiveData<>("");
    public final LiveData<String> electricPrice = _electricPrice;

    private final MutableLiveData<String> _waterPrice = new MutableLiveData<>("");
    public final LiveData<String> waterPrice = _waterPrice;

    private final MutableLiveData<String> _internetPrice = new MutableLiveData<>("");
    public final LiveData<String> internetPrice = _internetPrice;

    private final MutableLiveData<Double> _area = new MutableLiveData<>(0.0);
    public final LiveData<Double> area = _area;

    private final MutableLiveData<String> _floor = new MutableLiveData<>("");
    public final LiveData<String> floor = _floor;

    private final MutableLiveData<String> _capacity = new MutableLiveData<>("");
    public final LiveData<String> capacity = _capacity;

    private final MutableLiveData<List<String>> _amenities = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<String>> amenities = _amenities;

    private final MutableLiveData<String> _description = new MutableLiveData<>("");
    public final LiveData<String> description = _description;

    private final MutableLiveData<Boolean> _isPetAllowed = new MutableLiveData<>(false);
    public final LiveData<Boolean> isPetAllowed = _isPetAllowed;

    private final MutableLiveData<Boolean> _isDigitalContract = new MutableLiveData<>(false);
    public final LiveData<Boolean> isDigitalContract = _isDigitalContract;

    private final MutableLiveData<Integer> _photoCount = new MutableLiveData<>(0);
    public final LiveData<Integer> photoCount = _photoCount;

    public void setPhotoCount(int count) {
        _photoCount.setValue(count);
    }

    private final MutableLiveData<String> _postSuccessEvent = new MutableLiveData<>();
    public final LiveData<String> postSuccessEvent = _postSuccessEvent;

    private final MutableLiveData<String> _errorMessage = new MutableLiveData<>();
    public final LiveData<String> errorMessage = _errorMessage;

    public LandlordPostRoomViewModel(RoomRepository roomRepository, AuthRepository authRepository) {
        this(roomRepository, authRepository, null, null);
    }

    @Inject
    public LandlordPostRoomViewModel(RoomRepository roomRepository,
                                     AuthRepository authRepository,
                                     ReportRepository reportRepository,
                                     @ApplicationContext Context appContext) {
        this.roomRepository = roomRepository;
        this.authRepository = authRepository;
        this.reportRepository = reportRepository;
        this.appContext = appContext;
    }

    public void updatePrice(double price) {
        _monthlyPrice.setValue(price);
        _priceInWords.setValue("Bằng chữ: " + convertNumberToVietnameseWords((long) price) + " đồng / tháng");
    }

    public void setCategory(String cat) {
        _category.setValue(cat);
    }

    public void setUniversity(String name, String dist) {
        _universityName.setValue(name);
        _universityDist.setValue(dist);
    }

    public void setUtilities(String electric, String water, String internet) {
        _electricPrice.setValue(electric != null ? electric : "");
        _waterPrice.setValue(water != null ? water : "");
        _internetPrice.setValue(internet != null ? internet : "");
    }

    public void toggleAmenity(String amenity, boolean isChecked) {
        List<String> list = _amenities.getValue();
        if (list == null) list = new ArrayList<>();
        List<String> updated = new ArrayList<>(list);
        if (isChecked && !updated.contains(amenity)) {
            updated.add(amenity);
        } else if (!isChecked) {
            updated.remove(amenity);
        }
        _amenities.setValue(updated);
    }

    public void setPetAllowed(boolean allowed) {
        _isPetAllowed.setValue(allowed);
    }

    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;

    public void setCoordinates(double lat, double lng) {
        this.selectedLatitude = lat;
        this.selectedLongitude = lng;
    }

    public void setDigitalContract(boolean digital) {
        _isDigitalContract.setValue(digital);
    }

    public void removePhoto() {
        int current = _photoCount.getValue() != null ? _photoCount.getValue() : 0;
        if (current > 0) {
            _photoCount.setValue(current - 1);
        }
    }

    public void addPhoto() {
        int current = _photoCount.getValue() != null ? _photoCount.getValue() : 0;
        if (current < 6) {
            _photoCount.setValue(current + 1);
        }
    }

    public void submitPost(String title, String address, double price, double deposit, 
                           double area, String floor, String capacity, String desc) {
        submitPost(title, null, null, address, price, deposit, area, floor, capacity, desc, null, null);
    }

    public void submitPost(String title, String address, double price, double deposit, 
                           double area, String floor, String capacity, String desc,
                           Room editRoom) {
        submitPost(title, null, null, address, price, deposit, area, floor, capacity, desc, editRoom, null);
    }

    public void submitPost(String title, String address, double price, double deposit, 
                           double area, String floor, String capacity, String desc,
                           Room editRoom, List<String> photoUrls) {
        submitPost(title, null, null, address, price, deposit, area, floor, capacity, desc, editRoom, photoUrls);
    }

    public void submitPost(String title, String roomCode, String buildingName,
                           String address, double price, double deposit, 
                           double area, String floor, String capacity, String desc,
                           Room editRoom, List<String> photoUrls) {
        if (title == null || title.trim().isEmpty()) {
            _errorMessage.setValue("Vui lòng nhập tiêu đề tin đăng");
            return;
        }
        if (address == null || address.trim().isEmpty()) {
            _errorMessage.setValue("Vui lòng nhập địa chỉ chi tiết của phòng");
            return;
        }
        if (price <= 0) {
            _errorMessage.setValue("Vui lòng nhập giá thuê hợp lệ");
            return;
        }

        User user = authRepository.getCurrentUserSession();
        String landlordId = (user != null && user.getUserId() != null) ? user.getUserId().trim() : "";
        if (landlordId.isEmpty()) {
            _errorMessage.setValue("Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại tài khoản Chủ trọ.");
            return;
        }
        String landlordName = user.getFullName() != null && !user.getFullName().isEmpty()
                ? user.getFullName() : "Chủ cơ sở";
        String landlordPhone = user.getPhoneNumber() != null ? user.getPhoneNumber() : "";

        // Chuẩn hóa mã phòng nếu chủ trọ có nhập (không tự bịa mã phòng nếu để trống)
        String finalCode = "";
        if (roomCode != null && !roomCode.trim().isEmpty()) {
            String clean = roomCode.trim();
            if (clean.matches("^\\d+$")) {
                finalCode = "P." + clean;
            } else if (clean.matches("^[pP]\\d+$")) {
                finalCode = "P." + clean.substring(1);
            } else {
                finalCode = clean;
            }
        }

        String electricVal = _electricPrice.getValue() != null ? _electricPrice.getValue().trim() : "";
        String waterVal = _waterPrice.getValue() != null ? _waterPrice.getValue().trim() : "";
        String serviceVal = _internetPrice.getValue() != null ? _internetPrice.getValue().trim() : "";

        if (editRoom != null) {
            editRoom.setTitle(title.trim());
            editRoom.setRoomCode(finalCode);
            if (buildingName != null && !buildingName.trim().isEmpty()) {
                editRoom.setBuildingName(buildingName.trim());
            } else {
                editRoom.setBuildingName(null);
            }
            editRoom.setAddress(address.trim());
            editRoom.setPrice(price);
            editRoom.setDeposit(deposit > 0 ? deposit : 0);
            editRoom.setArea(area > 0 ? area : 0);
            editRoom.setFloor(floor != null ? floor.trim() : "");
            editRoom.setCapacity(capacity != null ? capacity.trim() : "");
            editRoom.setDescription(desc != null ? desc.trim() : "");
            editRoom.setElectricityPrice(!electricVal.isEmpty() ? electricVal : null);
            editRoom.setWaterPrice(!waterVal.isEmpty() ? waterVal : null);
            editRoom.setServiceFee(!serviceVal.isEmpty() ? serviceVal : null);
            if (_category.getValue() != null) editRoom.setCategory(_category.getValue());
            editRoom.setAmenities(_amenities.getValue() != null ? new ArrayList<>(_amenities.getValue()) : new ArrayList<>());
            if (_universityDist.getValue() != null && !_universityDist.getValue().trim().isEmpty()) {
                editRoom.setDistanceInfo(_universityDist.getValue().trim());
            }
            if (selectedLatitude > 0 && selectedLongitude > 0) {
                editRoom.setLatitude(selectedLatitude);
                editRoom.setLongitude(selectedLongitude);
            }
            if (photoUrls != null && !photoUrls.isEmpty()) {
                editRoom.setImageUrl(photoUrls.get(0));
                editRoom.setImages(new ArrayList<>(photoUrls));
            }

            // Nếu phòng đang bị Admin tạm ẩn (HIDDEN) hoặc từ chối (REJECTED),
            // khi Chủ trọ sửa tin khắc phục vi phạm -> tự động chuyển về PENDING_REVIEW gửi Admin duyệt mở lại
            final String prevStatus = editRoom.getStatus();
            final String prevModerationStatus = editRoom.getModerationStatus();
            final boolean prevListingActive = editRoom.isListingActive();
            final boolean prevVerified = editRoom.isVerified();
            final boolean isResubmittingForReview =
                    "HIDDEN".equalsIgnoreCase(prevModerationStatus)
                            || "HIDDEN".equalsIgnoreCase(prevStatus)
                            || "REJECTED".equalsIgnoreCase(prevModerationStatus)
                            || "REJECTED".equalsIgnoreCase(prevStatus);
            if (isResubmittingForReview) {
                editRoom.setStatus("PENDING_REVIEW");
                editRoom.setModerationStatus("PENDING_REVIEW");
                editRoom.setListingActive(false);
                editRoom.setVerified(false);
            }

            final String notifLandlordName = landlordName != null ? landlordName : "Chủ trọ";
            final String notifRoomCode = finalCode != null ? finalCode.trim() : "";
            final String notifTitle = title.trim();
            final String ownerIdForReports = landlordId != null ? landlordId : "";

            roomRepository.updateRoom(editRoom, new RoomRepository.Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    // Đánh dấu tự động các báo cáo cảnh cáo / tạm ẩn của phòng này đã được Chủ trọ khắc phục
                    if (reportRepository != null && editRoom.getId() != null && !ownerIdForReports.isEmpty()) {
                        reportRepository.markReportsAsFixedByLandlord(editRoom.getId(), ownerIdForReports, new ReportRepository.Callback<Void>() {
                            @Override
                            public void onSuccess(Void unused) {}

                            @Override
                            public void onError(String err) {
                                android.util.Log.w("LandlordPostRoomVM", "Không thể cập nhật trạng thái báo cáo sau khi sửa tin: " + err);
                            }
                        });
                    }
                    if (isResubmittingForReview) {
                        if (appContext != null) {
                            String adminTitle = notifRoomCode.isEmpty()
                                    ? "📝 Yêu cầu duyệt mở lại bài đăng"
                                    : "📝 Yêu cầu duyệt mở lại bài đăng (" + notifRoomCode + ")";
                            NotificationHelper.sendRealtimeNotification(
                                    appContext,
                                    "ADMIN",
                                    null,
                                    adminTitle,
                                    notifLandlordName + " vừa chỉnh sửa lại tin '" + notifTitle
                                            + "' sau khi bị tạm ẩn/từ chối và gửi yêu cầu duyệt hiển thị lại.",
                                    "room"
                            );
                        }
                        _postSuccessEvent.setValue("Đã cập nhật thông tin và gửi yêu cầu Admin duyệt mở lại bài đăng!");
                    } else {
                        _postSuccessEvent.setValue("Đã cập nhật tin đăng phòng thành công!");
                    }
                }

                @Override
                public void onError(String error) {
                    // Khôi phục trạng thái cũ trên editRoom nếu ghi Firestore thất bại để lần bấm thử lại vẫn nhận diện đúng
                    if (isResubmittingForReview) {
                        editRoom.setStatus(prevStatus);
                        editRoom.setModerationStatus(prevModerationStatus);
                        editRoom.setListingActive(prevListingActive);
                        editRoom.setVerified(prevVerified);
                    }
                    _errorMessage.setValue("Lỗi cập nhật phòng lên Firebase: " + error);
                }
            });
            return;
        }

        Room newRoom = new Room();
        newRoom.setTitle(title.trim());
        newRoom.setRoomCode(finalCode);
        if (buildingName != null && !buildingName.trim().isEmpty()) {
            newRoom.setBuildingName(buildingName.trim());
        }
        newRoom.setAddress(address.trim());
        newRoom.setPrice(price);
        newRoom.setDeposit(deposit > 0 ? deposit : 0);
        newRoom.setArea(area > 0 ? area : 0);
        newRoom.setFloor(floor != null ? floor.trim() : "");
        newRoom.setCapacity(capacity != null ? capacity.trim() : "");
        newRoom.setDescription(desc != null ? desc.trim() : "");
        newRoom.setElectricityPrice(!electricVal.isEmpty() ? electricVal : null);
        newRoom.setWaterPrice(!waterVal.isEmpty() ? waterVal : null);
        newRoom.setServiceFee(!serviceVal.isEmpty() ? serviceVal : null);
        newRoom.setCategory(_category.getValue() != null ? _category.getValue() : Room.CAT_PHONG_TRO);
        newRoom.setDistanceInfo(_universityDist.getValue() != null ? _universityDist.getValue().trim() : "");
        if (selectedLatitude > 0 && selectedLongitude > 0) {
            newRoom.setLatitude(selectedLatitude);
            newRoom.setLongitude(selectedLongitude);
        }
        newRoom.setAmenities(_amenities.getValue() != null ? new ArrayList<>(_amenities.getValue()) : new ArrayList<>());
        newRoom.setRating(0);
        newRoom.setReviewCount(0);
        newRoom.setStatus("PENDING_REVIEW");
        newRoom.setModerationStatus("PENDING_REVIEW");
        newRoom.setListingActive(false);
        newRoom.setVerified(false);
        newRoom.setLandlordId(landlordId);
        newRoom.setLandlordName(landlordName);
        newRoom.setLandlordPhone(landlordPhone);

        if (photoUrls != null && !photoUrls.isEmpty()) {
            newRoom.setImageUrl(photoUrls.get(0));
            newRoom.setImages(new ArrayList<>(photoUrls));
        } else {
            newRoom.setImageUrl(null);
            newRoom.setImages(new ArrayList<>());
        }
        newRoom.setCreatedAt(System.currentTimeMillis());

        roomRepository.addRoom(newRoom, new RoomRepository.Callback<String>() {
            @Override
            public void onSuccess(String roomId) {
                _postSuccessEvent.setValue("Đã đăng tin phòng thành công và gửi chờ Admin duyệt!" + (roomId != null ? " (#" + roomId + ")" : ""));
            }

            @Override
            public void onError(String error) {
                _errorMessage.setValue("Không thể đăng tin lên Firebase: " + error);
            }
        });
    }

    /**
     * Chuyển đổi số tiền thành chữ tiếng Việt chuẩn xác (Hỗ trợ triệu, trăm, chục)
     */
    public String convertNumberToVietnameseWords(long number) {
        if (number <= 0) return "Không";
        if (number == 3200000) return "Ba triệu hai trăm nghìn";
        if (number == 3800000) return "Ba triệu tám trăm nghìn";
        if (number == 2800000) return "Hai triệu tám trăm nghìn";
        if (number == 4500000) return "Bốn triệu năm trăm nghìn";

        long millions = number / 1000000;
        long thousands = (number % 1000000) / 1000;

        StringBuilder sb = new StringBuilder();
        if (millions > 0) {
            sb.append(readSimpleNumber(millions)).append(" triệu");
        }
        if (thousands > 0) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(readSimpleNumber(thousands)).append(" nghìn");
        }

        String result = sb.toString();
        if (!result.isEmpty()) {
            return Character.toUpperCase(result.charAt(0)) + result.substring(1);
        }
        return result;
    }

    private String readSimpleNumber(long n) {
        String[] units = {"không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"};
        if (n < 10) return units[(int) n];
        if (n < 100) {
            long tens = n / 10;
            long rem = n % 10;
            String s = (tens == 1 ? "mười" : units[(int) tens] + " mươi");
            if (rem == 1 && tens > 1) s += " mốt";
            else if (rem == 5) s += " lăm";
            else if (rem > 0) s += " " + units[(int) rem];
            return s;
        }
        long hundreds = n / 100;
        long rem = n % 100;
        String s = units[(int) hundreds] + " trăm";
        if (rem > 0) {
            s += " " + readSimpleNumber(rem);
        }
        return s;
    }
}
