package com.project.homefinder;

import com.project.homefinder.core.util.VietnameseTextUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử chuẩn hóa tìm kiếm tiếng Việt không dấu cho bản đồ & tìm phòng toàn Hà Nội (Cầu Giấy, Đống Đa, Hai Bà Trưng...).
 */
public class VietnameseTextUtilsTest {

    @Test
    public void testNormalize_stripsAccentsAndDStroke() {
        assertEquals("quan cau giay", VietnameseTextUtils.normalize("Quận Cầu Giấy"));
        assertEquals("pho tran thai tong, dich vong", VietnameseTextUtils.normalize("  Phố   Trần Thái Tông,  Dịch Vọng "));
        assertEquals("duong hoang quoc viet", VietnameseTextUtils.normalize("Đường Hoàng Quốc Việt"));
        assertEquals("dh bach khoa ha noi", VietnameseTextUtils.normalize("ĐH Bách Khoa Hà Nội"));
        assertEquals("", VietnameseTextUtils.normalize(null));
        assertEquals("", VietnameseTextUtils.normalize("   "));
    }

    @Test
    public void testContainsIgnoreAccent_matchesCauGiayWithoutDiacritics() {
        assertTrue(VietnameseTextUtils.containsIgnoreAccent("144 Xuân Thủy, P. Dịch Vọng Hậu, Q. Cầu Giấy", "cau giay"));
        assertTrue(VietnameseTextUtils.containsIgnoreAccent("144 Xuân Thủy, P. Dịch Vọng Hậu, Q. Cầu Giấy", "xuan thuy"));
        assertTrue(VietnameseTextUtils.containsIgnoreAccent("Phố Trần Thái Tông, Dịch Vọng, Cầu Giấy", "tran thai tong"));
        assertTrue(VietnameseTextUtils.containsIgnoreAccent("Đường Hoàng Quốc Việt, Nghĩa Đô, Cầu Giấy", "hoang quoc viet"));
        assertTrue(VietnameseTextUtils.containsIgnoreAccent("Học viện Báo chí & Tuyên truyền (AJC)", "bao chi"));
        assertTrue(VietnameseTextUtils.containsIgnoreAccent("Đường Đê La Thành", "de la thanh"));
        assertFalse(VietnameseTextUtils.containsIgnoreAccent("29A Ngõ 124 Vĩnh Tuy, Hai Bà Trưng", "cau giay"));
    }
}
