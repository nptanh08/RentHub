package com.project.homefinder.core.util;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.project.homefinder.R;
import com.project.homefinder.core.data.model.MonthlyBill;
import com.project.homefinder.core.data.repository.MonthlyBillRepository;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Tiện ích sinh chuỗi & mã QR thanh toán VietQR chuẩn EMVCo / NAPAS 247 (chạy 100% Offline bằng ZXing).
 * Quét trực tiếp bằng mọi ứng dụng ngân hàng Việt Nam (MB, Vietcombank, Techcombank, BIDV, VietinBank, ACB, MoMo...)
 * và tự động điền sẵn ngân hàng, số tài khoản, đúng số tiền cần đóng và nội dung chuyển khoản.
 */
public final class VietQrGenerator {

    private static final String NAPAS_GUID = "A000000727";
    private static final String SERVICE_CODE_TO_ACCOUNT = "QRIBFTTA";
    private static final String CURRENCY_VND = "704";

    private VietQrGenerator() {}

    public static final class BankOption {
        public final String bin;
        public final String shortName;
        public final String fullName;

        public BankOption(String bin, String shortName, String fullName) {
            this.bin = bin;
            this.shortName = shortName;
            this.fullName = fullName;
        }

        public String getDisplayLabel() {
            return shortName + " — " + fullName;
        }
    }

    /** Danh sách ngân hàng phổ biến tại Việt Nam với mã BIN NAPAS 247 chính thức. */
    public static final List<BankOption> SUPPORTED_BANKS = Collections.unmodifiableList(Arrays.asList(
            new BankOption("970422", "MB Bank", "Ngân hàng TMCP Quân Đội"),
            new BankOption("970436", "Vietcombank", "Ngân hàng Ngoại thương Việt Nam"),
            new BankOption("970407", "Techcombank", "Ngân hàng Kỹ thương Việt Nam"),
            new BankOption("970418", "BIDV", "Ngân hàng Đầu tư & Phát triển VN"),
            new BankOption("970415", "VietinBank", "Ngân hàng Công thương Việt Nam"),
            new BankOption("970416", "ACB", "Ngân hàng Á Châu"),
            new BankOption("970432", "VPBank", "Ngân hàng Việt Nam Thịnh Vượng"),
            new BankOption("970423", "TPBank", "Ngân hàng Tiên Phong"),
            new BankOption("970405", "Agribank", "Ngân hàng Nông nghiệp & PTNT"),
            new BankOption("970403", "Sacombank", "Ngân hàng Sài Gòn Thương Tín"),
            new BankOption("970437", "HDBank", "Ngân hàng Phát triển TP.HCM"),
            new BankOption("970441", "VIB", "Ngân hàng Quốc tế Việt Nam"),
            new BankOption("970448", "OCB", "Ngân hàng Phương Đông"),
            new BankOption("970426", "MSB", "Ngân hàng Hàng Hải Việt Nam"),
            new BankOption("970443", "SHB", "Ngân hàng Sài Gòn - Hà Nội")
    ));

    public static BankOption findBankByBin(String bin) {
        if (bin == null) return null;
        String trimmed = bin.trim();
        for (BankOption b : SUPPORTED_BANKS) {
            if (b.bin.equals(trimmed)) return b;
        }
        return null;
    }

    public static String sanitizeAccountNumber(String raw) {
        if (raw == null) return "";
        return raw.trim().replaceAll("[^a-zA-Z0-9]", "");
    }

    public static boolean isValidBankBin(String bankBin) {
        return bankBin != null && bankBin.trim().matches("\\d{6}");
    }

    public static String stripVietnameseAccents(String input) {
        if (input == null || input.trim().isEmpty()) return "";
        String normalized = Normalizer.normalize(input.trim(), Normalizer.Form.NFD);
        normalized = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        normalized = normalized.replace('đ', 'd').replace('Đ', 'D');
        return normalized.replaceAll("[^a-zA-Z0-9 ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    public static String buildDefaultTransferNote(MonthlyBill bill) {
        if (bill == null) return "RENTHUB TIEN PHONG";
        String room = stripVietnameseAccents(bill.getRoomCode()).toUpperCase(Locale.US).replace(" ", "");
        if (room.isEmpty()) room = "PHONG";
        String month = bill.getBillingMonth() != null ? bill.getBillingMonth().replaceAll("[^0-9]", "") : "";
        String raw = month.isEmpty()
                ? ("RENTHUB " + room)
                : ("RENTHUB " + room + " T" + month);
        return raw.length() > 50 ? raw.substring(0, 50) : raw;
    }

    /**
     * Sinh chuỗi VietQR chuẩn EMVCo + NAPAS 247 + CRC-16/CCITT-FALSE.
     * Trả về "" nếu thiếu mã BIN hợp lệ (6 số) hoặc số tài khoản hợp lệ (>= 6 ký tự).
     */
    public static String buildVietQrPayload(String bankBin, String accountNumber, double amountVnd, String transferContent) {
        if (!isValidBankBin(bankBin)) return "";
        String cleanAcc = sanitizeAccountNumber(accountNumber);
        if (cleanAcc.length() < 6 || cleanAcc.length() > 25) return "";

        String cleanBin = bankBin.trim();
        long roundedAmount = (Double.isFinite(amountVnd) && amountVnd > 0.0) ? Math.round(amountVnd) : 0L;

        String beneficiaryInfo = tlv("00", cleanBin) + tlv("01", cleanAcc);
        String merchantAccountInfo = tlv("00", NAPAS_GUID)
                + tlv("01", beneficiaryInfo)
                + tlv("02", SERVICE_CODE_TO_ACCOUNT);

        StringBuilder payload = new StringBuilder();
        payload.append(tlv("00", "01")); // Payload Format Indicator
        payload.append(tlv("01", roundedAmount > 0 ? "12" : "11")); // 12 = Dynamic (có sẵn số tiền), 11 = Static
        payload.append(tlv("38", merchantAccountInfo));
        payload.append(tlv("53", CURRENCY_VND)); // 704 = VND
        if (roundedAmount > 0) {
            payload.append(tlv("54", String.valueOf(roundedAmount)));
        }
        payload.append(tlv("58", "VN"));

        String cleanNote = stripVietnameseAccents(transferContent);
        if (cleanNote.length() > 50) {
            cleanNote = cleanNote.substring(0, 50).trim();
        }
        if (!cleanNote.isEmpty()) {
            payload.append(tlv("62", tlv("08", cleanNote)));
        }

        payload.append("6304");
        String crc = crc16CcittFalse(payload.toString());
        payload.append(crc);
        return payload.toString();
    }

    /**
     * CRC-16/CCITT-FALSE (poly=0x1021, init=0xFFFF, không đảo bit, không XOR cuối) theo chuẩn EMVCo.
     */
    public static String crc16CcittFalse(String input) {
        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        int crc = 0xFFFF;
        for (byte b : bytes) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                if ((crc & 0x8000) != 0) {
                    crc = ((crc << 1) ^ 0x1021) & 0xFFFF;
                } else {
                    crc = (crc << 1) & 0xFFFF;
                }
            }
        }
        return String.format(Locale.US, "%04X", crc & 0xFFFF);
    }

    private static String tlv(String id, String value) {
        int byteLen = value.getBytes(StandardCharsets.UTF_8).length;
        return id + String.format(Locale.US, "%02d", byteLen) + value;
    }

    /**
     * Tạo thẻ Mã QR chuyển khoản VietQR gắn trực tiếp vào hộp thoại Chi tiết Hóa đơn hàng tháng.
     * - Nếu Chủ trọ đã cấu hình STK: hiện mã VietQR quét thật trên mọi app ngân hàng + nút phóng to + sao chép STK.
     * - Nếu Chủ trọ chưa cấu hình STK: hiện khung hướng dẫn ngắn gọn (tuyệt đối không giả mạo STK).
     */
    public static View createVietQrPaymentCardView(Context context, MonthlyBill bill) {
        float density = context.getResources().getDisplayMetrics().density;

        if (bill == null || !bill.hasBankTransferInfo()) {
            TextView tvNotice = new TextView(context);
            tvNotice.setText("ℹ️ Chủ trọ chưa gắn số tài khoản ngân hàng cho hóa đơn này. Bạn có thể thanh toán tiền mặt hoặc bấm Gọi chủ trọ để lấy STK.");
            tvNotice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            tvNotice.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            tvNotice.setLineSpacing(0f, 1.25f);
            int padH = Math.round(12 * density);
            int padV = Math.round(10 * density);
            tvNotice.setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(12 * density);
            bg.setColor(ContextCompat.getColor(context, R.color.surface_container_low));
            bg.setStroke(Math.round(1 * density), ContextCompat.getColor(context, R.color.border));
            tvNotice.setBackground(bg);
            return tvNotice;
        }

        String transferNote = !bill.getTransferContent().isEmpty()
                ? bill.getTransferContent()
                : buildDefaultTransferNote(bill);
        String payload = buildVietQrPayload(
                bill.getBankBin(),
                bill.getBankAccountNumber(),
                bill.getTotalAmount(),
                transferNote
        );

        String bankLabel = !bill.getBankName().isEmpty()
                ? bill.getBankName()
                : (findBankByBin(bill.getBankBin()) != null ? findBankByBin(bill.getBankBin()).shortName : "Ngân hàng");
        String accNum = sanitizeAccountNumber(bill.getBankAccountNumber());
        String accName = !bill.getBankAccountName().isEmpty()
                ? bill.getBankAccountName().toUpperCase(Locale.US)
                : stripVietnameseAccents(bill.getLandlordName()).toUpperCase(Locale.US);

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int pad = Math.round(12 * density);
        card.setPadding(pad, pad, pad, pad);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setShape(GradientDrawable.RECTANGLE);
        cardBg.setCornerRadius(14 * density);
        cardBg.setColor(ContextCompat.getColor(context, R.color.surface_container_low));
        cardBg.setStroke(Math.round(1.2f * density), Color.parseColor("#BFDDF5"));
        card.setBackground(cardBg);

        int qrBoxPx = Math.round(98 * density);
        Bitmap qrBitmap = QrCodeGenerator.generateQrBitmap(payload, Math.max(260, qrBoxPx));

        CardView qrFrame = new CardView(context);
        qrFrame.setRadius(10 * density);
        qrFrame.setCardElevation(2 * density);
        qrFrame.setCardBackgroundColor(Color.WHITE);
        qrFrame.setUseCompatPadding(false);
        int framePad = Math.round(4 * density);
        qrFrame.setContentPadding(framePad, framePad, framePad, framePad);

        ImageView ivQr = new ImageView(context);
        ivQr.setLayoutParams(new ViewGroup.LayoutParams(qrBoxPx, qrBoxPx));
        ivQr.setScaleType(ImageView.ScaleType.FIT_CENTER);
        ivQr.setContentDescription("Mã VietQR thanh toán hóa đơn tháng " + bill.getBillingMonth());
        if (qrBitmap != null) {
            ivQr.setImageBitmap(qrBitmap);
        }
        qrFrame.addView(ivQr);
        qrFrame.setClickable(true);
        qrFrame.setFocusable(true);
        qrFrame.setOnClickListener(v -> showZoomedVietQrDialog(context, bill, bankLabel, accNum, accName, transferNote, payload));
        card.addView(qrFrame);

        LinearLayout infoCol = new LinearLayout(context);
        infoCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoLp.leftMargin = Math.round(12 * density);
        infoCol.setLayoutParams(infoLp);

        TextView tvTitle = new TextView(context);
        tvTitle.setText("VietQR • " + bankLabel);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(ContextCompat.getColor(context, R.color.primary));
        infoCol.addView(tvTitle);

        TextView tvAcc = new TextView(context);
        tvAcc.setText(accNum + (accName.isEmpty() ? "" : ("\n" + accName)));
        tvAcc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tvAcc.setTypeface(null, Typeface.BOLD);
        tvAcc.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
        tvAcc.setLineSpacing(0f, 1.15f);
        LinearLayout.LayoutParams accLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        accLp.topMargin = Math.round(2 * density);
        tvAcc.setLayoutParams(accLp);
        infoCol.addView(tvAcc);

        TextView tvNote = new TextView(context);
        tvNote.setText("ND: " + transferNote);
        tvNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        tvNote.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        tvNote.setSingleLine(true);
        tvNote.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteLp.topMargin = Math.round(2 * density);
        tvNote.setLayoutParams(noteLp);
        infoCol.addView(tvNote);

        // Hàng nút Copy STK + Phóng to
        LinearLayout actionRow = new LinearLayout(context);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = Math.round(6 * density);
        actionRow.setLayoutParams(rowLp);

        TextView btnCopy = createMiniActionPill(context, "📋 Chép STK", true, density);
        btnCopy.setOnClickListener(v -> copyToClipboard(context, "Số tài khoản", accNum));
        actionRow.addView(btnCopy);

        TextView btnZoom = createMiniActionPill(context, "🔍 Phóng to", false, density);
        LinearLayout.LayoutParams zoomLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        zoomLp.leftMargin = Math.round(6 * density);
        btnZoom.setLayoutParams(zoomLp);
        btnZoom.setOnClickListener(v -> showZoomedVietQrDialog(context, bill, bankLabel, accNum, accName, transferNote, payload));
        actionRow.addView(btnZoom);

        infoCol.addView(actionRow);
        card.addView(infoCol);

        card.setOnClickListener(v -> showZoomedVietQrDialog(context, bill, bankLabel, accNum, accName, transferNote, payload));
        return card;
    }

    private static TextView createMiniActionPill(Context context, String text, boolean primaryStyle, float density) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(primaryStyle
                ? ContextCompat.getColor(context, R.color.primary)
                : ContextCompat.getColor(context, R.color.text_primary));
        int h = Math.round(8 * density);
        int v = Math.round(4 * density);
        tv.setPadding(h, v, h, v);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(8 * density);
        bg.setColor(primaryStyle ? Color.parseColor("#E3F2FD") : Color.parseColor("#EEF2F6"));
        tv.setBackground(bg);
        return tv;
    }

    private static void showZoomedVietQrDialog(Context context, MonthlyBill bill,
                                               String bankLabel, String accNum, String accName,
                                               String transferNote, String payload) {
        Activity activity = findActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        float density = context.getResources().getDisplayMetrics().density;
        int qrSizePx = Math.round(220 * density);
        Bitmap largeQr = QrCodeGenerator.generateQrBitmap(payload, Math.max(460, qrSizePx));

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        int pad = Math.round(6 * density);
        container.setPadding(pad, 0, pad, pad);

        CardView frame = new CardView(context);
        frame.setRadius(16 * density);
        frame.setCardElevation(3 * density);
        frame.setCardBackgroundColor(Color.WHITE);
        frame.setUseCompatPadding(true);
        int innerPad = Math.round(10 * density);
        frame.setContentPadding(innerPad, innerPad, innerPad, innerPad);

        ImageView ivLarge = new ImageView(context);
        ivLarge.setLayoutParams(new ViewGroup.LayoutParams(qrSizePx, qrSizePx));
        ivLarge.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if (largeQr != null) {
            ivLarge.setImageBitmap(largeQr);
        }
        frame.addView(ivLarge);
        container.addView(frame);

        RentHubDialog.builder(context)
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🏦")
                .setTitle("Quét VietQR thanh toán")
                .setSubtitle("Mở app Ngân hàng bất kỳ (VCB, MB, Techcombank, BIDV, MoMo...) quét mã — tự động điền đúng số tiền & nội dung.")
                .addInfoRow("Ngân hàng", bankLabel)
                .addInfoRow("Số tài khoản", accNum, true)
                .addInfoRow("Chủ tài khoản", accName.isEmpty() ? bill.getLandlordName() : accName)
                .addInfoRow("Số tiền", MonthlyBillRepository.formatCurrency(bill.getTotalAmount()), true)
                .addInfoRow("Nội dung CK", transferNote)
                .setCustomView(container)
                .setPrimaryButton("📋 Sao chép STK", d -> copyToClipboard(context, "Số tài khoản", accNum))
                .setNeutralButton("📋 Sao chép nội dung CK", d -> copyToClipboard(context, "Nội dung chuyển khoản", transferNote))
                .setSecondaryButton("Đóng", null)
                .show();
    }

    private static void copyToClipboard(Context context, String label, String value) {
        if (context == null || value == null || value.isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, value));
                Toast.makeText(context, "Đã sao chép " + label + ": " + value, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception ignored) {}
    }

    private static Activity findActivity(Context context) {
        Context cur = context;
        while (cur instanceof ContextWrapper) {
            if (cur instanceof Activity) {
                return (Activity) cur;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return null;
    }
}
