package com.project.homefinder.core.util;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

import com.project.homefinder.core.data.model.RentalRecord;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Tiện ích xuất Hợp đồng thuê phòng điện tử RentHub ra file PDF thật (dùng Android PdfDocument + StaticLayout).
 * - Chạy I/O trên luồng nền (không block Main Thread).
 * - Tự động ngắt dòng tiếng Việt chuẩn theo chiều rộng trang A4 (không cắt ký tự hay vỡ emoji).
 * - API 29+ dùng MediaStore.Downloads với IS_PENDING=1 -> 0 và tự dọn URI nếu lỗi.
 * - API 26-28 kiểm tra null an toàn và xóa file dở nếu ghi thất bại.
 */
public final class ContractPdfExporter {

    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final float MARGIN_X = 48f;
    private static final int CONTENT_WIDTH = (int) (PAGE_WIDTH - MARGIN_X * 2);

    private static final ExecutorService PDF_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private ContractPdfExporter() {}

    public interface ExportCallback {
        void onComplete(ExportResult result);
    }

    public static final class ExportResult {
        public final boolean success;
        public final String displayPath;
        public final String errorMessage;

        private ExportResult(boolean success, String displayPath, String errorMessage) {
            this.success = success;
            this.displayPath = displayPath;
            this.errorMessage = errorMessage;
        }
    }

    /**
     * Xuất PDF bất đồng bộ trên luồng nền và trả kết quả về Main Thread.
     */
    public static void exportContractPdfAsync(Context context, RentalRecord record, ExportCallback callback) {
        if (context == null || record == null) {
            if (callback != null) {
                MAIN_HANDLER.post(() -> callback.onComplete(new ExportResult(false, "", "Dữ liệu hợp đồng không hợp lệ")));
            }
            return;
        }
        final Context appContext = context.getApplicationContext();
        PDF_EXECUTOR.execute(() -> {
            ExportResult res = exportContractPdfSync(appContext, record);
            if (callback != null) {
                MAIN_HANDLER.post(() -> callback.onComplete(res));
            }
        });
    }

    private static ExportResult exportContractPdfSync(Context context, RentalRecord record) {
        PdfDocument document = new PdfDocument();
        try {
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            titlePaint.setColor(Color.parseColor("#1A237E"));
            titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            titlePaint.setTextSize(17f);
            titlePaint.setTextAlign(Paint.Align.CENTER);

            Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            subPaint.setColor(Color.DKGRAY);
            subPaint.setTextSize(11f);
            subPaint.setTextAlign(Paint.Align.CENTER);

            Paint sectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            sectionPaint.setColor(Color.parseColor("#0D47A1"));
            sectionPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            sectionPaint.setTextSize(12.5f);

            TextPaint bodyPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            bodyPaint.setColor(Color.BLACK);
            bodyPaint.setTextSize(11f);

            TextPaint signTitlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            signTitlePaint.setColor(Color.BLACK);
            signTitlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            signTitlePaint.setTextSize(11f);

            Paint linePaint = new Paint();
            linePaint.setColor(Color.LTGRAY);
            linePaint.setStrokeWidth(1f);

            float centerX = PAGE_WIDTH / 2f;
            float y = 52f;

            canvas.drawText("CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM", centerX, y, subPaint);
            y += 17f;
            canvas.drawText("Độc lập - Tự do - Hạnh phúc", centerX, y, subPaint);
            y += 28f;
            canvas.drawText("HỢP ĐỒNG THUÊ PHÒNG TRỌ ĐIỆN TỬ", centerX, y, titlePaint);
            y += 18f;

            String code = record.getId() != null && !record.getId().trim().isEmpty() ? record.getId().trim() : "HD_RENTHUB";
            canvas.drawText("Mã hợp đồng: #" + code + "  |  Trạng thái: " + record.getStatusDisplayLabel(), centerX, y, subPaint);
            y += 14f;
            canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint);
            y += 22f;

            DecimalFormat df = new DecimalFormat("#,###");

            // 1. Bên A
            canvas.drawText("1. BÊN CHO THUÊ (BÊN A - CHỦ TRỌ)", MARGIN_X, y, sectionPaint);
            y += 12f;
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "Họ và tên: " + safe(record.getLandlordName(), "Chủ cơ sở RentHub"));
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "Số điện thoại: " + safe(record.getLandlordPhone(), "Chưa cập nhật"));
            y += 10f;

            // 2. Bên B
            canvas.drawText("2. BÊN THUÊ PHÒNG (BÊN B - KHÁCH THUÊ)", MARGIN_X, y, sectionPaint);
            y += 12f;
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "Họ và tên: " + safe(record.getTenantName(), "Khách thuê"));
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "Số điện thoại: " + safe(record.getTenantPhone(), "Chưa cập nhật"));
            y += 10f;

            // 3. Thông tin phòng & tài chính
            canvas.drawText("3. THÔNG TIN PHÒNG TRỌ & ĐIỀU KHOẢN TÀI CHÍNH", MARGIN_X, y, sectionPaint);
            y += 12f;
            String roomLabel = safe(record.getRoomCode(), "Phòng trọ")
                    + (record.getRoomTitle() != null && !record.getRoomTitle().trim().isEmpty()
                    ? (" - " + record.getRoomTitle().trim()) : "");
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH, "Phòng thuê: " + roomLabel);
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "Địa chỉ / Cơ sở: " + safe(record.getBuildingName(), "Cơ sở RentHub"));
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "Giá thuê hàng tháng: " + (record.getMonthlyPrice() > 0 ? df.format(record.getMonthlyPrice()) + " VNĐ/tháng" : "Theo thỏa thuận"));
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "Tiền đặt cọc: " + (record.getDepositAmount() > 0 ? df.format(record.getDepositAmount()) + " VNĐ" : "0 VNĐ"));
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "Điện / Nước / Dịch vụ: " + safe(record.getUtilitiesInfo(), "Theo thỏa thuận thực tế"));
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "Thời hạn thuê: " + safe(record.getStartDate(), "--") + " đến " + safe(record.getLeaseEndDate(), "--"));
            if (record.getActualEndDate() != null && !record.getActualEndDate().trim().isEmpty()) {
                y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                        "Ngày thanh lý thực tế: " + record.getActualEndDate().trim());
            }
            if (record.getNote() != null && !record.getNote().trim().isEmpty()) {
                y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                        "Ghi chú: " + record.getNote().trim());
            }
            y += 12f;

            // 4. Cam kết chung
            canvas.drawText("4. CAM KẾT THỰC HIỆN", MARGIN_X, y, sectionPaint);
            y += 12f;
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "- Hai bên cam kết thực hiện đúng giá thuê, tiền cọc và thời hạn ghi trong hợp đồng.");
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "- Khi cần gia hạn hoặc trả phòng trước hạn, Bên B gửi yêu cầu trên ứng dụng RentHub để Bên A xác nhận.");
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH,
                    "- Hợp đồng điện tử được đồng bộ và xác nhận 2 chiều trực tiếp trên hệ thống RentHub.");
            y += 18f;

            String exportedDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(new Date());
            y = drawWrappedText(canvas, bodyPaint, MARGIN_X, y, CONTENT_WIDTH, "Ngày xuất bản sao: " + exportedDate);
            y += 12f;

            // Vẽ Mã QR đối chiếu hợp đồng điện tử trên bản PDF (nếu đủ không gian trước phần chữ ký)
            float qrDrawSize = 72f;
            if (y + qrDrawSize + 18f < PAGE_HEIGHT - 105f) {
                android.graphics.Bitmap qrBitmap = QrCodeGenerator.generateQrBitmap(
                        QrCodeGenerator.buildContractQrContent(record), 240);
                if (qrBitmap != null) {
                    android.graphics.RectF qrDest = new android.graphics.RectF(
                            MARGIN_X, y, MARGIN_X + qrDrawSize, y + qrDrawSize);
                    canvas.drawBitmap(qrBitmap, null, qrDest, null);
                    qrBitmap.recycle();

                    float qrTextX = MARGIN_X + qrDrawSize + 14f;
                    int qrTextWidth = (int) (PAGE_WIDTH - MARGIN_X - qrTextX);
                    drawWrappedText(canvas, signTitlePaint, qrTextX, y + 12f, qrTextWidth,
                            "MÃ QR ĐỐI CHIẾU HỢP ĐỒNG ĐIỆN TỬ");
                    drawWrappedText(canvas, bodyPaint, qrTextX, y + 30f, qrTextWidth,
                            "Mã #" + code + "\nQuét mã QR bằng điện thoại để xác thực nhanh thông tin hợp đồng thuê phòng trên hệ thống RentHub.");
                    y += qrDrawSize + 16f;
                }
            } else {
                y += 10f;
            }

            int colWidth = (CONTENT_WIDTH - 24) / 2;
            float rightColX = MARGIN_X + colWidth + 24f;
            float signTopY = Math.min(y, PAGE_HEIGHT - 110f);

            drawWrappedText(canvas, signTitlePaint, MARGIN_X, signTopY, colWidth, "ĐẠI DIỆN BÊN A (CHỦ TRỌ)");
            drawWrappedText(canvas, signTitlePaint, rightColX, signTopY, colWidth, "ĐẠI DIỆN BÊN B (KHÁCH THUÊ)");

            String tenantSign = record.isPendingConfirm()
                    ? "(Chờ khách xác nhận)"
                    : safe(record.getTenantName(), "Đã ký điện tử");
            drawWrappedText(canvas, bodyPaint, MARGIN_X, signTopY + 18f, colWidth,
                    safe(record.getLandlordName(), "Đã xác nhận điện tử"));
            drawWrappedText(canvas, bodyPaint, rightColX, signTopY + 18f, colWidth, tenantSign);

            document.finishPage(page);

            String safeFileCode = code.replaceAll("[^a-zA-Z0-9_-]", "_");
            String fileName = "HopDong_RentHub_" + safeFileCode + ".pdf";

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return saveViaMediaStore(context, document, fileName);
            } else {
                return saveToLegacyDocuments(context, document, fileName);
            }
        } catch (Exception e) {
            return new ExportResult(false, "", e.getMessage() != null ? e.getMessage() : "Lỗi xuất PDF");
        } finally {
            document.close();
        }
    }

    private static ExportResult saveViaMediaStore(Context context, PdfDocument document, String fileName) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
        values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
        values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/RentHub");
        values.put(MediaStore.Downloads.IS_PENDING, 1);

        Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            return new ExportResult(false, "", "Không thể tạo file PDF trong thư mục Downloads");
        }
        try {
            try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                if (out == null) {
                    throw new IllegalStateException("Không thể mở luồng ghi PDF");
                }
                document.writeTo(out);
                out.flush();
            }
            ContentValues doneValues = new ContentValues();
            doneValues.put(MediaStore.Downloads.IS_PENDING, 0);
            context.getContentResolver().update(uri, doneValues, null, null);

            String actualName = queryDisplayName(context, uri, fileName);
            return new ExportResult(true, "Downloads/RentHub/" + actualName, null);
        } catch (Exception e) {
            // Dọn bản ghi MediaStore hỏng nếu ghi lỗi
            try {
                context.getContentResolver().delete(uri, null, null);
            } catch (Exception ignored) {}
            return new ExportResult(false, "", e.getMessage() != null ? e.getMessage() : "Lỗi ghi file PDF");
        }
    }

    private static ExportResult saveToLegacyDocuments(Context context, PdfDocument document, String fileName) {
        File baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (baseDir == null) {
            baseDir = context.getFilesDir();
        }
        File dir = new File(baseDir, "RentHub");
        if (!dir.exists() && !dir.mkdirs()) {
            return new ExportResult(false, "", "Không thể tạo thư mục lưu hợp đồng PDF");
        }
        File outFile = new File(dir, fileName);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            document.writeTo(fos);
            fos.flush();
            return new ExportResult(true, outFile.getAbsolutePath(), null);
        } catch (Exception e) {
            // Xóa file ghi dở nếu có lỗi
            if (outFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                outFile.delete();
            }
            return new ExportResult(false, "", e.getMessage() != null ? e.getMessage() : "Lỗi lưu file PDF");
        }
    }

    private static String queryDisplayName(Context context, Uri uri, String fallback) {
        try (Cursor cursor = context.getContentResolver().query(
                uri, new String[]{MediaStore.Downloads.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                if (name != null && !name.trim().isEmpty()) {
                    return name.trim();
                }
            }
        } catch (Exception ignored) {}
        return fallback;
    }

    private static float drawWrappedText(Canvas canvas, TextPaint paint, float x, float y, int maxWidth, String text) {
        StaticLayout layout = StaticLayout.Builder
                .obtain(text, 0, text.length(), paint, Math.max(1, maxWidth))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.0f)
                .setIncludePad(false)
                .build();
        canvas.save();
        canvas.translate(x, y);
        layout.draw(canvas);
        canvas.restore();
        return y + layout.getHeight() + 5f;
    }

    private static String safe(String s, String fallback) {
        return (s != null && !s.trim().isEmpty()) ? s.trim() : fallback;
    }
}
