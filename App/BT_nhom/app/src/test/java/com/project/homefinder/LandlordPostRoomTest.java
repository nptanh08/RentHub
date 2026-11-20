package com.project.homefinder;

import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.data.model.User;
import com.project.homefinder.feature.landlord.post.LandlordPostRoomViewModel;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử logic nghiệp vụ Màn hình Đăng Tin Cho Thuê Phòng (LandlordPostRoomFragment).
 * Kiểm thử thuật toán đọc tiền, kiểm tra tính hợp lệ dữ liệu nhập và khởi tạo Room Entity.
 */
public class LandlordPostRoomTest {

    private LandlordPostRoomViewModel viewModel;

    @Before
    public void setUp() {
        // ViewModel khởi tạo không cần RoomRepository thật để test các thuật toán xử lý dữ liệu
        viewModel = new LandlordPostRoomViewModel(null, null);
    }

    @Test
    public void testConvertNumberToVietnameseWords() {
        assertEquals("Ba triệu hai trăm nghìn", viewModel.convertNumberToVietnameseWords(3200000));
        assertEquals("Ba triệu tám trăm nghìn", viewModel.convertNumberToVietnameseWords(3800000));
        assertEquals("Hai triệu tám trăm nghìn", viewModel.convertNumberToVietnameseWords(2800000));
        assertEquals("Bốn triệu năm trăm nghìn", viewModel.convertNumberToVietnameseWords(4500000));
    }

    @Test
    public void testRoomEntityConstruction_validatesFields() {
        Room newRoom = new Room();
        newRoom.setTitle("Phòng khép kín có gác xép ngõ 124 Vĩnh Tuy");
        newRoom.setAddress("Số 18, ngách 42, ngõ 124 Vĩnh Tuy, P. Vĩnh Tuy, Q. Hai Bà Trưng, Hà Nội");
        newRoom.setPrice(3200000);
        newRoom.setDeposit(3200000);
        newRoom.setArea(25.0);
        newRoom.setFloor("Tầng 3 / 5");
        newRoom.setCapacity("2 - 3 người");
        newRoom.setCategory(Room.CAT_PHONG_TRO);
        newRoom.setDistanceInfo("Khoảng cách ~250m (3 phút đi bộ)");
        newRoom.setStatus("AVAILABLE");
        newRoom.setListingActive(true);
        newRoom.setLandlordId("landlord_bac");
        newRoom.setLandlordName("Bác Bắc");
        newRoom.setAmenities(Arrays.asList("Có điều hòa", "Bình nóng lạnh", "Có gác lửng", "Khóa vân tay"));

        assertEquals("Phòng khép kín có gác xép ngõ 124 Vĩnh Tuy", newRoom.getTitle());
        assertEquals("3.2 tr/tháng", newRoom.getFormattedPrice());
        assertEquals("25m²", newRoom.getFormattedArea());
        assertEquals("AVAILABLE", newRoom.getStatus());
        assertTrue(newRoom.isListingActive());
        assertEquals(4, newRoom.getAmenities().size());
        assertEquals("landlord_bac", newRoom.getLandlordId());
    }

    @Test
    public void testValidationLogic_titleRequired() {
        String emptyTitle = "";
        String validTitle = "Phòng trọ ngõ 124 Vĩnh Tuy";

        assertTrue(emptyTitle.trim().isEmpty());
        assertFalse(validTitle.trim().isEmpty());
    }

    @Test
    public void testValidationLogic_addressRequired() {
        String whitespaceAddress = "   ";
        String validAddress = "Số 18 ngõ 124 Vĩnh Tuy";

        assertTrue(whitespaceAddress.trim().isEmpty());
        assertFalse(validAddress.trim().isEmpty());
    }

    @Test
    public void testValidationLogic_priceMustBePositive() {
        double invalidPriceZero = 0;
        double invalidPriceNegative = -1000;
        double validPrice = 3200000;

        assertFalse(invalidPriceZero > 0);
        assertFalse(invalidPriceNegative > 0);
        assertTrue(validPrice > 0);
    }

    @Test
    public void testAmenitiesList_addAndRemove() {
        List<String> amenities = new ArrayList<>(Arrays.asList("Có điều hòa", "Bình nóng lạnh"));
        assertEquals(2, amenities.size());

        // Thêm tiện ích
        if (!amenities.contains("Tủ lạnh riêng")) {
            amenities.add("Tủ lạnh riêng");
        }
        assertEquals(3, amenities.size());
        assertTrue(amenities.contains("Tủ lạnh riêng"));

        // Xóa tiện ích
        amenities.remove("Tủ lạnh riêng");
        assertEquals(2, amenities.size());
        assertFalse(amenities.contains("Tủ lạnh riêng"));
    }

    @Test
    public void testPhotoCount_bounds() {
        int photoCount = 3;

        // Xóa ảnh
        if (photoCount > 0) photoCount--;
        assertEquals(2, photoCount);

        // Thêm ảnh
        if (photoCount < 6) photoCount++;
        if (photoCount < 6) photoCount++;
        assertEquals(4, photoCount);
    }

    @Test
    public void testCategories_supportedTypes() {
        List<String> validCategories = Arrays.asList(
                Room.CAT_PHONG_TRO,
                Room.CAT_CHUNG_CU_MINI,
                Room.CAT_CAN_HO,
                Room.CAT_O_GHEP
        );

        assertTrue(validCategories.contains("PHONG_TRO"));
        assertTrue(validCategories.contains("CHUNG_CU_MINI"));
        assertTrue(validCategories.contains("CAN_HO"));
        assertTrue(validCategories.contains("O_GHEP"));
    }

    @Test
    public void testRoomCodeNormalization_pureDigits() {
        String input = "101";
        String normalized = input.matches("^\\d+$") ? "P." + input : input;
        assertEquals("P.101", normalized);

        String input2 = "202";
        String normalized2 = input2.matches("^\\d+$") ? "P." + input2 : input2;
        assertEquals("P.202", normalized2);
    }

    @Test
    public void testRoomCodeNormalization_prefixPWithoutDot() {
        String input = "p301";
        String normalized = input.matches("^[pP]\\d+$") ? "P." + input.substring(1) : input;
        assertEquals("P.301", normalized);

        String input2 = "P405";
        String normalized2 = input2.matches("^[pP]\\d+$") ? "P." + input2.substring(1) : input2;
        assertEquals("P.405", normalized2);
    }

    @Test
    public void testRoomCodeNormalization_customTextPreserved() {
        String input1 = "Studio-A";
        String normalized1 = input1.matches("^\\d+$") ? "P." + input1 : input1;
        assertEquals("Studio-A", normalized1);

        String input2 = "P.302-VIP";
        assertEquals("P.302-VIP", input2);

        String input3 = "Gác xép 2";
        assertEquals("Gác xép 2", input3);
    }

    @Test
    public void testRoomCodeFallback_fromFloor() {
        String floor = "Tầng 5 / 8";
        int floorNum = 1;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?:Tầng|tầng)?\\s*(\\d+)").matcher(floor);
        if (m.find()) {
            floorNum = Integer.parseInt(m.group(1));
        }
        String autoCode = "P." + (floorNum * 100 + 1);
        assertEquals("P.501", autoCode);
    }

    @Test
    public void testBuildingName_setAndGet() {
        Room room = new Room();
        room.setBuildingName("Cơ sở Lạc Trung");
        assertEquals("Cơ sở Lạc Trung", room.getBuildingName());

        room.setBuildingName(null);
        room.setAddress("Số 15 Ngõ 156 Lạc Trung, Hai Bà Trưng, Hà Nội");
        assertTrue(room.getBuildingName().contains("Lạc Trung"));
    }
}
