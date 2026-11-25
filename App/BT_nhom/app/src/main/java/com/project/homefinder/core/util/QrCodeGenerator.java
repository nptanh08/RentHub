package com.project.homefinder.core.util;

import android.app.Activity;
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

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.RentalRecord;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * Tiện ích sinh hình ảnh mã QR Code chuẩn nét phục vụ định danh Chủ trọ và Hợp đồng RentHub.
 */
public class QrCodeGenerator {

    public static Bitmap generateQrBitmap(String content, int size) {
        if (content == null || content.trim().isEmpty()) {
            content = "RENTHUB_DEFAULT";
        }
        int safeSize = Math.max(64, size);
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter writer = new QRCodeWriter();
            com.google.zxing.common.BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, safeSize, safeSize, hints);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            int[] pixels = new int[width * height];

            int darkColor = 0xFF005691; // RentHub Primary Deep Blue
            int lightColor = 0xFFFFFFFF; // White

            for (int y = 0; y < height; y++) {
                int rowOffset = y * width;
                for (int x = 0; x < width; x++) {
                    pixels[rowOffset + x] = bitMatrix.get(x, y) ? darkColor : lightColor;
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Tạo nội dung mã QR định danh & đối chiếu hợp đồng điện tử RentHub (quét được trực tiếp bằng camera / Zalo / Google Lens).
     */
    public static String buildContractQrContent(RentalRecord record) {
        if (record == null) {
            return "RENTHUB | HOP DONG DIEN TU";
        }
        DecimalFormat df = new DecimalFormat("#,###");
        String code = safeText(record.getId(), "HD_RENTHUB");
        String room = safeText(record.getRoomCode(), "Phong tro");
        String roomTitle = safeText(record.getRoomTitle(), "");
        String roomFull = roomTitle.isEmpty() ? room : (room + " - " + roomTitle);
        String address = safeText(record.getBuildingName(), "Co so RentHub");
        String landlord = safeText(record.getLandlordName(), "Chu nha tro");
        String landlordPhone = safeText(record.getLandlordPhone(), "");
        String tenant = safeText(record.getTenantName(), "Khach thue");
        String start = safeText(record.getStartDate(), "--");
        String end = safeText(record.getLeaseEndDate(), "--");
        String priceStr = record.getMonthlyPrice() > 0 ? (df.format(Math.round(record.getMonthlyPrice())) + " d/thang") : "Theo thoa thuan";
        String depositStr = record.getDepositAmount() > 0 ? (df.format(Math.round(record.getDepositAmount())) + " d") : "0 d";
        String statusLabel = safeText(record.getStatusDisplayLabel(), "Dang hieu luc");

        StringBuilder sb = new StringBuilder();
        sb.append("RENTHUB - HOP DONG DIEN TU\n");
        sb.append("Ma HD: #").append(code).append('\n');
        sb.append("Phong: ").append(roomFull).append('\n');
        sb.append("Dia chi: ").append(address).append('\n');
        sb.append("Chu tro: ").append(landlord);
        if (!landlordPhone.isEmpty()) {
            sb.append(" (").append(landlordPhone).append(')');
        }
        sb.append('\n');
        sb.append("Khach thue: ").append(tenant).append('\n');
        sb.append("Gia thue: ").append(priceStr).append(" | Coc: ").append(depositStr).append('\n');
        sb.append("Thoi han: ").append(start).append(" -> ").append(end).append('\n');
        sb.append("Trang thai: ").append(statusLabel);
        return sb.toString();
    }

    /**
     * Tạo thẻ hiển thị Mã QR hợp đồng gọn gàng để gắn trực tiếp vào Dialog chi tiết hợp đồng.
     * Chạm vào thẻ để phóng to mã QR giúp quét dễ dàng bằng điện thoại khác.
     */
    public static View createContractQrCardView(Context context, RentalRecord record) {
        float density = context.getResources().getDisplayMetrics().density;
        String code = record != null && record.getId() != null && !record.getId().trim().isEmpty()
                ? record.getId().trim() : "HD_RENTHUB";
        String qrContent = buildContractQrContent(record);

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int pad = Math.round(12 * density);
        card.setPadding(pad, pad, pad, pad);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setShape(GradientDrawable.RECTANGLE);
        cardBg.setCornerRadius(14 * density);
        cardBg.setColor(ContextCompat.getColor(context, R.color.surface_container_low));
        cardBg.setStroke(Math.round(1 * density), ContextCompat.getColor(context, R.color.border));
        card.setBackground(cardBg);

        int qrBoxPx = Math.round(92 * density);
        Bitmap qrBitmap = generateQrBitmap(qrContent, Math.max(220, qrBoxPx));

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
        ivQr.setContentDescription("Mã QR hợp đồng " + code);
        if (qrBitmap != null) {
            ivQr.setImageBitmap(qrBitmap);
        }
        qrFrame.addView(ivQr);
        card.addView(qrFrame);

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.leftMargin = Math.round(12 * density);
        textCol.setLayoutParams(textLp);

        TextView tvTitle = new TextView(context);
        tvTitle.setText("Mã QR hợp đồng điện tử");
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(ContextCompat.getColor(context, R.color.primary));
        textCol.addView(tvTitle);

        TextView tvCode = new TextView(context);
        tvCode.setText("#" + code);
        tvCode.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tvCode.setTypeface(null, Typeface.BOLD);
        tvCode.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
        tvCode.setSingleLine(true);
        tvCode.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        LinearLayout.LayoutParams codeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        codeLp.topMargin = Math.round(3 * density);
        tvCode.setLayoutParams(codeLp);
        textCol.addView(tvCode);

        TextView tvHint = new TextView(context);
        tvHint.setText("Quét mã để đối chiếu thông tin hợp đồng RentHub • Chạm để phóng to");
        tvHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        tvHint.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        tvHint.setLineSpacing(0f, 1.2f);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = Math.round(4 * density);
        tvHint.setLayoutParams(hintLp);
        textCol.addView(tvHint);

        card.addView(textCol);

        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> showZoomedContractQrDialog(context, code, qrContent));
        return card;
    }

    private static void showZoomedContractQrDialog(Context context, String code, String qrContent) {
        Activity activity = findActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        float density = context.getResources().getDisplayMetrics().density;
        int qrSizePx = Math.round(210 * density);
        Bitmap largeQr = generateQrBitmap(qrContent, Math.max(420, qrSizePx));

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        int pad = Math.round(8 * density);
        container.setPadding(pad, 0, pad, pad);

        CardView frame = new CardView(context);
        frame.setRadius(16 * density);
        frame.setCardElevation(3 * density);
        frame.setCardBackgroundColor(Color.WHITE);
        frame.setUseCompatPadding(true);
        int innerPad = Math.round(8 * density);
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
                .setIcon("📲")
                .setTitle("Mã QR Hợp đồng")
                .setSubtitle("Mã #" + code + " • Dùng camera điện thoại quét để xem thông tin hợp đồng điện tử.")
                .setCustomView(container)
                .setPrimaryButton("Đóng", null)
                .show();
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

    private static String safeText(String val, String fallback) {
        return (val != null && !val.trim().isEmpty()) ? val.trim() : fallback;
    }
}
