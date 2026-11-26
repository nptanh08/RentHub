package com.project.homefinder.core.data.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Model đại diện cho Hóa đơn tiền phòng & điện nước hàng tháng (Monthly Bill).
 * Vòng đời 2 chiều:
 *   UNPAID (Chờ khách thanh toán)
 *     -> PAID_PENDING_CONFIRM (Khách báo đã thanh toán -> chờ chủ trọ xác nhận)
 *     -> PAID (Đã thanh toán / Chủ trọ đã xác nhận thu đủ).
 */
@IgnoreExtraProperties
public class MonthlyBill implements Serializable {

    public static final String STATUS_UNPAID = "UNPAID";
    public static final String STATUS_PAID_PENDING_CONFIRM = "PAID_PENDING_CONFIRM";
    public static final String STATUS_PAID = "PAID";

    /** Tự động nhắc đóng tiền trước hạn 24 giờ và khi đến/quá hạn (tối đa 1 lần/20 giờ). */
    public static final long REMINDER_LEAD_MILLIS = 24L * 60L * 60L * 1000L;
    public static final long REMINDER_COOLDOWN_MILLIS = 20L * 60L * 60L * 1000L;

    private static final Pattern BILLING_MONTH_PATTERN = Pattern.compile("^(\\d{1,2})/(\\d{4})$");

    private String id;
    private String contractId;
    private String roomId;
    private String roomCode;
    private String roomTitle;
    private String buildingName;

    private String landlordId;
    private String landlordName;
    private String landlordPhone;

    private String tenantId;
    private String tenantName;
    private String tenantPhone;

    private String billingMonth;       // Chuẩn MM/yyyy, VD: "11/2026"
    private int dueDayOfMonth;         // Ngày hạn đóng (0 = hôm nay, 1..28)
    private String dueDateStr;         // VD: "05/12/2026"
    private long dueTimestampMillis;   // Mốc đầu ngày đến hạn (00:00:00)

    private double roomPrice;
    private int electricOld;
    private int electricNew;
    private double electricUnitPrice;
    private double electricCost;

    private int waterUnits;            // Số khối hoặc số người
    private double waterUnitPrice;
    private double waterCost;

    private double serviceFee;
    private double totalAmount;

    private String status;             // UNPAID, PAID_PENDING_CONFIRM, PAID
    private String note;
    private String bankBin;            // Mã BIN NAPAS 6 số (VD: 970422 = MB Bank)
    private String bankName;           // Tên ngân hàng hiển thị (VD: MB Bank)
    private String bankAccountNumber;  // Số tài khoản nhận tiền của chủ trọ
    private String bankAccountName;    // Tên chủ tài khoản
    private String transferContent;    // Nội dung chuyển khoản gợi ý (VD: RENTHUB P202 T112026)
    private boolean reminderSent;
    private long lastReminderAt;
    private long tenantReportedPaidAt;
    private long landlordConfirmedPaidAt;
    private long createdAt;

    public MonthlyBill() {
        this.status = STATUS_UNPAID;
        this.createdAt = System.currentTimeMillis();
    }

    @Exclude
    public MonthlyBill copyForWrite() {
        MonthlyBill c = new MonthlyBill();
        c.id = this.id;
        c.contractId = this.contractId;
        c.roomId = this.roomId;
        c.roomCode = this.roomCode;
        c.roomTitle = this.roomTitle;
        c.buildingName = this.buildingName;
        c.landlordId = this.landlordId;
        c.landlordName = this.landlordName;
        c.landlordPhone = this.landlordPhone;
        c.tenantId = this.tenantId;
        c.tenantName = this.tenantName;
        c.tenantPhone = this.tenantPhone;
        c.billingMonth = this.billingMonth;
        c.dueDayOfMonth = this.dueDayOfMonth;
        c.dueDateStr = this.dueDateStr;
        c.dueTimestampMillis = this.dueTimestampMillis;
        c.roomPrice = this.roomPrice;
        c.electricOld = this.electricOld;
        c.electricNew = this.electricNew;
        c.electricUnitPrice = this.electricUnitPrice;
        c.electricCost = this.electricCost;
        c.waterUnits = this.waterUnits;
        c.waterUnitPrice = this.waterUnitPrice;
        c.waterCost = this.waterCost;
        c.serviceFee = this.serviceFee;
        c.totalAmount = this.totalAmount;
        c.status = this.status;
        c.note = this.note;
        c.bankBin = this.bankBin;
        c.bankName = this.bankName;
        c.bankAccountNumber = this.bankAccountNumber;
        c.bankAccountName = this.bankAccountName;
        c.transferContent = this.transferContent;
        c.reminderSent = this.reminderSent;
        c.lastReminderAt = this.lastReminderAt;
        c.tenantReportedPaidAt = this.tenantReportedPaidAt;
        c.landlordConfirmedPaidAt = this.landlordConfirmedPaidAt;
        c.createdAt = this.createdAt;
        return c;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getContractId() { return contractId; }
    public void setContractId(String contractId) { this.contractId = contractId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomCode() { return roomCode != null ? roomCode : ""; }
    public void setRoomCode(String roomCode) { this.roomCode = roomCode; }

    public String getRoomTitle() { return roomTitle != null ? roomTitle : ""; }
    public void setRoomTitle(String roomTitle) { this.roomTitle = roomTitle; }

    public String getBuildingName() { return buildingName != null ? buildingName : ""; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }

    public String getLandlordId() { return landlordId != null ? landlordId : ""; }
    public void setLandlordId(String landlordId) { this.landlordId = landlordId; }

    public String getLandlordName() { return landlordName != null ? landlordName : ""; }
    public void setLandlordName(String landlordName) { this.landlordName = landlordName; }

    public String getLandlordPhone() { return landlordPhone != null ? landlordPhone : ""; }
    public void setLandlordPhone(String landlordPhone) { this.landlordPhone = landlordPhone; }

    public String getTenantId() { return tenantId != null ? tenantId : ""; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getTenantName() { return tenantName != null ? tenantName : ""; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }

    public String getTenantPhone() { return tenantPhone != null ? tenantPhone : ""; }
    public void setTenantPhone(String tenantPhone) { this.tenantPhone = tenantPhone; }

    public String getBillingMonth() { return billingMonth != null ? billingMonth : ""; }
    public void setBillingMonth(String billingMonth) { this.billingMonth = billingMonth; }

    public int getDueDayOfMonth() { return dueDayOfMonth; }
    public void setDueDayOfMonth(int dueDayOfMonth) { this.dueDayOfMonth = dueDayOfMonth; }

    public String getDueDateStr() { return dueDateStr != null ? dueDateStr : ""; }
    public void setDueDateStr(String dueDateStr) { this.dueDateStr = dueDateStr; }

    public long getDueTimestampMillis() { return dueTimestampMillis; }
    public void setDueTimestampMillis(long dueTimestampMillis) { this.dueTimestampMillis = dueTimestampMillis; }

    public double getRoomPrice() { return roomPrice; }
    public void setRoomPrice(double roomPrice) { this.roomPrice = roomPrice; }

    public int getElectricOld() { return electricOld; }
    public void setElectricOld(int electricOld) { this.electricOld = electricOld; }

    public int getElectricNew() { return electricNew; }
    public void setElectricNew(int electricNew) { this.electricNew = electricNew; }

    public double getElectricUnitPrice() { return electricUnitPrice; }
    public void setElectricUnitPrice(double electricUnitPrice) { this.electricUnitPrice = electricUnitPrice; }

    public double getElectricCost() { return electricCost; }
    public void setElectricCost(double electricCost) { this.electricCost = electricCost; }

    public int getWaterUnits() { return waterUnits; }
    public void setWaterUnits(int waterUnits) { this.waterUnits = waterUnits; }

    public double getWaterUnitPrice() { return waterUnitPrice; }
    public void setWaterUnitPrice(double waterUnitPrice) { this.waterUnitPrice = waterUnitPrice; }

    public double getWaterCost() { return waterCost; }
    public void setWaterCost(double waterCost) { this.waterCost = waterCost; }

    public double getServiceFee() { return serviceFee; }
    public void setServiceFee(double serviceFee) { this.serviceFee = serviceFee; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status != null ? status : STATUS_UNPAID; }
    public void setStatus(String status) { this.status = status; }

    public String getNote() { return note != null ? note : ""; }
    public void setNote(String note) { this.note = note; }

    public String getBankBin() { return bankBin != null ? bankBin : ""; }
    public void setBankBin(String bankBin) { this.bankBin = bankBin; }

    public String getBankName() { return bankName != null ? bankName : ""; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getBankAccountNumber() { return bankAccountNumber != null ? bankAccountNumber : ""; }
    public void setBankAccountNumber(String bankAccountNumber) { this.bankAccountNumber = bankAccountNumber; }

    public String getBankAccountName() { return bankAccountName != null ? bankAccountName : ""; }
    public void setBankAccountName(String bankAccountName) { this.bankAccountName = bankAccountName; }

    public String getTransferContent() { return transferContent != null ? transferContent : ""; }
    public void setTransferContent(String transferContent) { this.transferContent = transferContent; }

    @Exclude
    public boolean hasBankTransferInfo() {
        String bin = getBankBin().trim();
        String acc = getBankAccountNumber().trim().replaceAll("[^a-zA-Z0-9]", "");
        return bin.matches("\\d{6}") && acc.length() >= 6 && acc.length() <= 25;
    }

    public boolean isReminderSent() { return reminderSent; }
    public void setReminderSent(boolean reminderSent) { this.reminderSent = reminderSent; }

    public long getLastReminderAt() { return lastReminderAt; }
    public void setLastReminderAt(long lastReminderAt) { this.lastReminderAt = lastReminderAt; }

    public long getTenantReportedPaidAt() { return tenantReportedPaidAt; }
    public void setTenantReportedPaidAt(long tenantReportedPaidAt) { this.tenantReportedPaidAt = tenantReportedPaidAt; }

    public long getLandlordConfirmedPaidAt() { return landlordConfirmedPaidAt; }
    public void setLandlordConfirmedPaidAt(long landlordConfirmedPaidAt) { this.landlordConfirmedPaidAt = landlordConfirmedPaidAt; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    // --- Pure Calculation & State Helpers ---

    @Exclude
    public static double sanitizeNonNegative(double value) {
        return (Double.isFinite(value) && value > 0.0) ? value : 0.0;
    }

    @Exclude
    public static double calculateElectricCost(int oldReading, int newReading, double unitPrice) {
        long used = Math.max(0L, (long) newReading - (long) oldReading);
        return used * sanitizeNonNegative(unitPrice);
    }

    @Exclude
    public static double calculateWaterCost(int units, double unitPrice) {
        long safeUnits = Math.max(0L, units);
        return safeUnits * sanitizeNonNegative(unitPrice);
    }

    @Exclude
    public static double calculateTotal(double roomPrice, double elecCost, double waterCost, double serviceFee) {
        return sanitizeNonNegative(roomPrice)
                + sanitizeNonNegative(elecCost)
                + sanitizeNonNegative(waterCost)
                + sanitizeNonNegative(serviceFee);
    }

    @Exclude
    public void recalculateTotals() {
        this.roomPrice = sanitizeNonNegative(this.roomPrice);
        this.electricUnitPrice = sanitizeNonNegative(this.electricUnitPrice);
        this.waterUnitPrice = sanitizeNonNegative(this.waterUnitPrice);
        this.serviceFee = sanitizeNonNegative(this.serviceFee);
        this.electricCost = calculateElectricCost(electricOld, electricNew, electricUnitPrice);
        this.waterCost = calculateWaterCost(waterUnits, waterUnitPrice);
        this.totalAmount = calculateTotal(roomPrice, electricCost, waterCost, serviceFee);
    }

    @Exclude
    public long getElectricUsed() {
        return Math.max(0L, (long) electricNew - (long) electricOld);
    }

    @Exclude
    public boolean isUnpaid() {
        return STATUS_UNPAID.equalsIgnoreCase(getStatus());
    }

    @Exclude
    public boolean isPaidPendingConfirm() {
        return STATUS_PAID_PENDING_CONFIRM.equalsIgnoreCase(getStatus());
    }

    @Exclude
    public boolean isPaid() {
        return STATUS_PAID.equalsIgnoreCase(getStatus());
    }

    @Exclude
    public boolean isOverdue(long nowMillis) {
        return isUnpaid() && dueTimestampMillis > 0L && nowMillis > (dueTimestampMillis + REMINDER_LEAD_MILLIS - 1L);
    }

    @Exclude
    public boolean isReminderSentRecently(long nowMillis) {
        return lastReminderAt > 0L && (nowMillis - lastReminderAt) < REMINDER_COOLDOWN_MILLIS;
    }

    /**
     * Trả về true khi hóa đơn chưa thanh toán, đã bước vào khung nhắc (trước hạn <= 24h hoặc đến/quá hạn)
     * và chưa gửi nhắc nhở trong chu kỳ 20 giờ gần nhất.
     */
    @Exclude
    public boolean isDueForReminder(long nowMillis) {
        if (!isUnpaid() || dueTimestampMillis <= 0L) return false;
        long triggerAt = dueTimestampMillis - REMINDER_LEAD_MILLIS;
        return nowMillis >= triggerAt && !isReminderSentRecently(nowMillis);
    }

    @Exclude
    public long getMillisUntilNextReminder(long nowMillis) {
        if (!isUnpaid() || dueTimestampMillis <= 0L) return -1L;
        long triggerAt = dueTimestampMillis - REMINDER_LEAD_MILLIS;
        if (nowMillis < triggerAt) {
            return triggerAt - nowMillis;
        }
        if (isReminderSentRecently(nowMillis)) {
            return Math.max(0L, (lastReminderAt + REMINDER_COOLDOWN_MILLIS) - nowMillis);
        }
        return 0L;
    }

    @Exclude
    public String getStatusDisplayLabel() {
        if (isPaid()) return "Đã thanh toán ✓";
        if (isPaidPendingConfirm()) return "Chờ chủ trọ xác nhận thu";
        return "Chờ thanh toán";
    }

    @Exclude
    public String getFormattedTotal() {
        return new DecimalFormat("#,###").format(Math.round(sanitizeNonNegative(totalAmount))) + " đ";
    }

    /**
     * Kiểm tra và chuẩn hóa kỳ hóa đơn về đúng định dạng 2 chữ số tháng MM/yyyy (tháng 01..12, năm 2000..2100).
     * Trả về chuỗi rỗng "" nếu sai định dạng hoặc tháng/năm không hợp lệ.
     */
    @Exclude
    public static String normalizeBillingMonth(String raw) {
        if (raw == null) return "";
        Matcher m = BILLING_MONTH_PATTERN.matcher(raw.trim());
        if (!m.matches()) return "";
        try {
            int month = Integer.parseInt(m.group(1));
            int year = Integer.parseInt(m.group(2));
            if (month < 1 || month > 12 || year < 2000 || year > 2100) {
                return "";
            }
            return String.format(Locale.US, "%02d/%04d", month, year);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Tạo mã hóa đơn xác định theo (roomId, normalizedBillingMonth) để chống trùng lặp ("1/2026" == "01/2026").
     */
    @Exclude
    public static String buildDocId(String roomId, String billingMonth) {
        String safeRoom = (roomId != null ? roomId.trim() : "ROOM").replaceAll("[^a-zA-Z0-9_-]", "_");
        String normalizedMonth = normalizeBillingMonth(billingMonth);
        String monthKey = !normalizedMonth.isEmpty()
                ? normalizedMonth.replace("/", "_")
                : (billingMonth != null ? billingMonth.trim() : "00_0000").replaceAll("[^0-9]", "_");
        return "BILL_" + safeRoom + "_" + monthKey;
    }

    /**
     * Tách số tiền VNĐ từ chuỗi giá như "3.800 đ/kWh", "100.000đ/tháng", "3500" -> double.
     */
    @Exclude
    public static double parsePriceDigits(String raw, double fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return fallback;
        try {
            double val = Double.parseDouble(digits);
            return (Double.isFinite(val) && val > 0) ? val : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    /**
     * Tính mốc 00:00:00 của ngày hạn đóng tiền (dd/MM/yyyy).
     */
    @Exclude
    public static long parseDateStartMillis(String ddMMyyyy) {
        if (ddMMyyyy == null || ddMMyyyy.trim().isEmpty()) return 0L;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
            sdf.setLenient(false);
            Date parsed = sdf.parse(ddMMyyyy.trim());
            if (parsed == null) return 0L;
            Calendar cal = Calendar.getInstance();
            cal.setTime(parsed);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTimeInMillis();
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * Tạo ngày hạn đóng tiền tiếp theo theo ngày trong tháng (1..28),
     * hoặc trả về hôm nay nếu dueDay <= 0.
     */
    @Exclude
    public static String computeDueDateString(int dueDayOfMonth, long nowMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(nowMillis);
        if (dueDayOfMonth > 0) {
            int clampedDay = Math.min(28, dueDayOfMonth);
            int todayDay = cal.get(Calendar.DAY_OF_MONTH);
            if (clampedDay < todayDay) {
                cal.add(Calendar.MONTH, 1);
            }
            cal.set(Calendar.DAY_OF_MONTH, clampedDay);
        }
        return new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(cal.getTime());
    }
}
