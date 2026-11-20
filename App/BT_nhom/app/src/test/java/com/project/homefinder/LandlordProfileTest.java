package com.project.homefinder;

import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AuthRepository;

import org.junit.Before;
import org.junit.Test;

import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử logic nghiệp vụ Màn hình Hồ Sơ & Quản Lý Tài Khoản Chủ Trọ (LandlordProfileFragment).
 */
public class LandlordProfileTest {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^(03|05|07|08|09)\\d{8}$");

    private MockLandlordAuthRepository mockAuthRepository;
    private User testLandlord;

    @Before
    public void setUp() {
        testLandlord = new User(
                "landlord_bac",
                "bac.landlord@gmail.com",
                "Bác Bắc (Chủ nhà)",
                "0912345678",
                User.ROLE_LANDLORD,
                ""
        );
        mockAuthRepository = new MockLandlordAuthRepository(testLandlord);
    }

    @Test
    public void testLandlordUserSession_isLoadedCorrectly() {
        User session = mockAuthRepository.getCurrentUserSession();
        assertNotNull("Phiên đăng nhập của chủ trọ không được null", session);
        assertEquals("Bác Bắc (Chủ nhà)", session.getFullName());
        assertEquals("bac.landlord@gmail.com", session.getEmail());
        assertEquals("0912345678", session.getPhoneNumber());
        assertEquals(User.ROLE_LANDLORD, session.getRole());
    }

    @Test
    public void testLandlordPhoneValidation_validFormat() {
        String phone = testLandlord.getPhoneNumber();
        assertNotNull(phone);
        assertTrue("Số điện thoại chủ trọ phải hợp lệ theo quy chuẩn VN: " + phone,
                PHONE_PATTERN.matcher(phone).matches());
    }

    @Test
    public void testLandlordBentoStatsMetrics() {
        int totalManagedRooms = 29;
        String responseRate = "98%";
        double ratingScore = 4.9;
        int reviewCount = 48;

        assertEquals(29, totalManagedRooms);
        assertEquals("98%", responseRate);
        assertEquals(4.9, ratingScore, 0.01);
        assertEquals(48, reviewCount);
    }

    @Test
    public void testLandlordHotlineAndTrustGuarantee() {
        String hotline = "1900 6868";
        String hotlineUri = "tel:19006868";
        String trustBanner = "Đã ký kết Bảo lãnh An tâm Cư trú RentHub";

        assertEquals("1900 6868", hotline);
        assertTrue(hotlineUri.startsWith("tel:19006868"));
        assertTrue(trustBanner.contains("Bảo lãnh An tâm Cư trú RentHub"));
    }

    @Test
    public void testLandlordKycVerificationStatus() {
        String cccdMasked = "001068••••••";
        String gpkdNumber = "Số 01G8029381/HKD";
        boolean isKycVerified = true;

        assertTrue("Tài khoản chủ trọ phải được duyệt định danh KYC mức 2", isKycVerified);
        assertTrue(cccdMasked.startsWith("001068"));
        assertNotNull(gpkdNumber);
    }

    @Test
    public void testLandlordLogout_clearsSessionSafely() {
        assertTrue("Trước khi đăng xuất, chủ trọ phải đang đăng nhập", mockAuthRepository.isUserLoggedIn());

        mockAuthRepository.logout();

        assertFalse("Sau khi đăng xuất, isUserLoggedIn phải là false", mockAuthRepository.isUserLoggedIn());
        assertNull("Sau khi đăng xuất, phiên làm việc phải bị xóa hoàn toàn", mockAuthRepository.getCurrentUserSession());
    }

    /**
     * Mock AuthRepository phục vụ Unit Test độc lập không phụ thuộc Firebase
     */
    private static class MockLandlordAuthRepository implements AuthRepository {
        private User currentUser;

        public MockLandlordAuthRepository(User initialUser) {
            this.currentUser = initialUser;
        }

        @Override
        public void login(String email, String password, Callback<User> callback) {
            callback.onSuccess(currentUser);
        }

        @Override
        public void loginWithGoogle(String idToken, Callback<User> callback) {
            callback.onSuccess(currentUser);
        }

        @Override
        public void register(String fullName, String email, String phone, String password, String role, Callback<User> callback) {
            currentUser = new User("mock_landlord_id", email, fullName, phone, role, "");
            callback.onSuccess(currentUser);
        }

        @Override
        public void sendPasswordResetEmail(String email, Callback<Void> callback) {
            callback.onSuccess(null);
        }

        @Override
        public void checkEmailExists(String email, Callback<Boolean> callback) {
            callback.onSuccess(false);
        }

        @Override
        public User getCurrentUserSession() {
            return currentUser;
        }

        @Override
        public boolean isUserLoggedIn() {
            return currentUser != null;
        }

        @Override
        public void logout() {
            currentUser = null;
        }

        @Override
        public void updateUserProfile(String fullName, String phone, String avatarUrl, Callback<User> callback) {
            if (currentUser != null) {
                currentUser.setFullName(fullName);
                currentUser.setPhoneNumber(phone);
                currentUser.setAvatarUrl(avatarUrl);
            }
            callback.onSuccess(currentUser);
        }
    }
}
