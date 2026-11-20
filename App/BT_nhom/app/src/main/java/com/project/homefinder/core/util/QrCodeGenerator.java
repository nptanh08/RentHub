package com.project.homefinder.core.util;

import android.graphics.Bitmap;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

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
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter writer = new QRCodeWriter();
            com.google.zxing.common.BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

            int darkColor = 0xFF005691; // RentHub Primary Deep Blue
            int lightColor = 0xFFFFFFFF; // White

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? darkColor : lightColor);
                }
            }
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }
}
