package com.project.homefinder;

import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.feature.landlord.appointments.LandlordConfirmAppointmentBottomSheet;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test kiểm thử logic nghiệp vụ của BottomSheet Xác nhận Lịch xem phòng (LandlordConfirmAppointmentBottomSheet).
 */
public class LandlordConfirmAppointmentTest {

    @Test
    public void testComputeTenantInitials() {
        assertEquals("TA", LandlordConfirmAppointmentBottomSheet.computeInitials("Trần Thùy An"));
        assertEquals("NH", LandlordConfirmAppointmentBottomSheet.computeInitials("Nguyễn Văn Hoàng"));
        assertEquals("LT", LandlordConfirmAppointmentBottomSheet.computeInitials("Lê Thu Trang"));
        assertEquals("AN", LandlordConfirmAppointmentBottomSheet.computeInitials("An"));
        assertEquals("KH", LandlordConfirmAppointmentBottomSheet.computeInitials(null));
        assertEquals("KH", LandlordConfirmAppointmentBottomSheet.computeInitials("   "));
    }

    @Test
    public void testPresetChipsAddAndRemove() {
        String phrase1 = "Chủ nhà sẽ đón bạn tại tầng 1";
        String phrase2 = "Vui lòng gọi trước khi đến 10 phút";

        // Bắt đầu với chuỗi rỗng và thêm phrase 1
        String note = LandlordConfirmAppointmentBottomSheet.togglePhraseInNote("", phrase1, true, 150);
        assertEquals("Chủ nhà sẽ đón bạn tại tầng 1", note);

        // Thêm phrase 2
        note = LandlordConfirmAppointmentBottomSheet.togglePhraseInNote(note, phrase2, true, 150);
        assertEquals("Chủ nhà sẽ đón bạn tại tầng 1. Vui lòng gọi trước khi đến 10 phút", note);

        // Bỏ chọn phrase 1
        note = LandlordConfirmAppointmentBottomSheet.togglePhraseInNote(note, phrase1, false, 150);
        assertEquals("Vui lòng gọi trước khi đến 10 phút", note);

        // Bỏ chọn phrase 2
        note = LandlordConfirmAppointmentBottomSheet.togglePhraseInNote(note, phrase2, false, 150);
        assertEquals("", note);
    }

    @Test
    public void testNoteMaxLengthEnforcement() {
        String base = "Đoạn văn bản ghi chú tương đối dài nhằm kiểm thử giới hạn ký tự tối đa cho ô nhập dặn dò sinh viên khi qua xem phòng trọ.";
        String longPhrase = "Đây là một câu dặn dò quá dài sẽ khiến cho tổng số lượng ký tự vượt quá ngưỡng cho phép 150 ký tự của ứng dụng RentHub.";

        String note = LandlordConfirmAppointmentBottomSheet.togglePhraseInNote(base, longPhrase, true, 150);
        // Không được phép nối thêm nếu vượt quá 150 ký tự
        assertTrue("Độ dài phải nhỏ hơn hoặc bằng 150", note.length() <= 150);
        assertEquals(base, note);
    }

    @Test
    public void testRoomBellPresetPhraseFormat() {
        String roomCode = "P.201";
        String bellPhrase = "Tới nơi bạn bấm chuông " + roomCode + " nhé";
        assertEquals("Tới nơi bạn bấm chuông P.201 nhé", bellPhrase);

        String note = LandlordConfirmAppointmentBottomSheet.togglePhraseInNote("", bellPhrase, true, 150);
        assertTrue(note.contains("P.201"));
    }

    @Test
    public void testAppointmentDataForBottomSheet() {
        Appointment apt = new Appointment();
        apt.setRoomTitle("Phòng khép kín có gác xép ngõ 124 Vĩnh Tuy");
        apt.setRoomCode("P.201");
        apt.setRoomPriceText("3.2 triệu/tháng");
        apt.setTenantName("Trần Thùy An");
        apt.setTenantSchool("SV ĐH Ngoại Thương Hà Nội");
        apt.setDateTimeFormatted("15:30 - Thứ Năm, 12/11/2026");
        apt.setTimeSlotTag("Chiều mai");

        assertNotNull(apt.getRoomTitle());
        assertEquals("P.201", apt.getRoomCode());
        assertEquals("3.2 triệu/tháng", apt.getRoomPriceText());
        assertEquals("Trần Thùy An", apt.getTenantName());
        assertEquals("TA", LandlordConfirmAppointmentBottomSheet.computeInitials(apt.getTenantName()));
        assertEquals("SV ĐH Ngoại Thương Hà Nội", apt.getTenantSchool());
        assertEquals("15:30 - Thứ Năm, 12/11/2026", apt.getDateTimeFormatted());
        assertEquals("Chiều mai", apt.getTimeSlotTag());
    }
}
