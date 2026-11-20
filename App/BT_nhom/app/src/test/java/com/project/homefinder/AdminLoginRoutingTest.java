package com.project.homefinder;

import com.project.homefinder.core.data.model.User;
import com.project.homefinder.feature.auth.login.LoginFragment;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử logic phân quyền vai trò (Role-Based Routing)
 * khi người dùng Đăng nhập thành công và điều hướng sang Admin Dashboard.
 */
public class AdminLoginRoutingTest {

    @Test
    public void testAdminRoleIdentification() {
        assertTrue("ADMIN phải được nhận diện là Admin", LoginFragment.isAdmin(User.ROLE_ADMIN));
        assertTrue("ROLE_ADMIN phải được nhận diện là Admin", LoginFragment.isAdmin("ROLE_ADMIN"));
        assertTrue("admin (chữ thường) phải được nhận diện là Admin", LoginFragment.isAdmin("admin"));
        assertTrue("role_admin (chữ thường) phải được nhận diện là Admin", LoginFragment.isAdmin("role_admin"));

        assertFalse("LANDLORD không được là Admin", LoginFragment.isAdmin(User.ROLE_LANDLORD));
        assertFalse("TENANT không được là Admin", LoginFragment.isAdmin(User.ROLE_TENANT));
    }

    @Test
    public void testLandlordRoleIdentification() {
        assertTrue("LANDLORD phải được nhận diện là Landlord", LoginFragment.isLandlord(User.ROLE_LANDLORD));
        assertTrue("ROLE_LANDLORD phải được nhận diện là Landlord", LoginFragment.isLandlord("ROLE_LANDLORD"));
        assertTrue("landlord (chữ thường) phải được nhận diện là Landlord", LoginFragment.isLandlord("landlord"));

        assertFalse("ADMIN không được là Landlord", LoginFragment.isLandlord(User.ROLE_ADMIN));
        assertFalse("TENANT không được là Landlord", LoginFragment.isLandlord(User.ROLE_TENANT));
    }

    @Test
    public void testTenantRoleFallback() {
        String role = User.ROLE_TENANT;
        assertFalse(LoginFragment.isAdmin(role));
        assertFalse(LoginFragment.isLandlord(role));
    }

    @Test
    public void testNullAndEmptyRoleSafety() {
        assertFalse("Role null không được coi là Admin", LoginFragment.isAdmin(null));
        assertFalse("Role null không được coi là Landlord", LoginFragment.isLandlord(null));

        assertFalse("Role rỗng không được coi là Admin", LoginFragment.isAdmin(""));
        assertFalse("Role rỗng không được coi là Landlord", LoginFragment.isLandlord(""));

        assertFalse("Role không xác định không được coi là Admin", LoginFragment.isAdmin("UNKNOWN_ROLE"));
    }

    @Test
    public void testAdminUserSessionIntegrity() {
        User adminUser = new User(
                "admin_001",
                "admin@renthub.com",
                "Quản Trị Viên Hệ Thống",
                "0900000001",
                User.ROLE_ADMIN,
                ""
        );

        assertNotNull(adminUser);
        assertEquals("admin_001", adminUser.getUserId());
        assertEquals("admin@renthub.com", adminUser.getEmail());
        assertEquals(User.ROLE_ADMIN, adminUser.getRole());
        assertTrue("adminUser phải thỏa mãn điều kiện isAdmin", LoginFragment.isAdmin(adminUser.getRole()));
    }

    @Test
    public void testLandlordRoleVietnameseVariantsAndNoEmailEscalation() {
        assertTrue(LoginFragment.isLandlord("CHỦ TRỌ"));
        assertTrue(LoginFragment.isLandlord("CHỦ NHÀ"));
        assertTrue(LoginFragment.isLandlord("CHỦ CHO THUÊ"));
        assertTrue(LoginFragment.isLandlord("OWNER"));

        User landlordByRole = new User("u1", "abc@gmail.com", "Chủ Trọ A", "0912345678", User.ROLE_LANDLORD, "");
        assertTrue("User có role LANDLORD phải nhận diện là Landlord", LoginFragment.isLandlordUser(landlordByRole));

        User tenantWithChutroEmail = new User("u2", "chutro.hanoi@gmail.com", "Khách thuê", "0912345678", User.ROLE_TENANT, "");
        assertFalse("Email chứa 'chutro' KHÔNG được phép leo thang quyền khi role là TENANT", LoginFragment.isLandlordUser(tenantWithChutroEmail));

        User nullRoleWithLandlordEmail = new User("u3", "bac.landlord@gmail.com", "User", "0912345678", null, "");
        assertFalse("Role null KHÔNG được suy đoán quyền Landlord từ email", LoginFragment.isLandlordUser(nullRoleWithLandlordEmail));

        assertFalse("User null không phải là Landlord", LoginFragment.isLandlordUser(null));
    }
}

