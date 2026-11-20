package com.project.homefinder.feature.tenant.map;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * HanoiMapCanvasView - Bản đồ giao thông vector chi tiết khu vực Vĩnh Tuy - ĐH HUBT - Hai Bà Trưng.
 * Vẽ chi tiết toàn bộ mạng lưới đường phố (Minh Khai Vành đai 2, Cầu Vĩnh Tuy, Phố Vĩnh Tuy,
 * Ngõ 124 Vĩnh Tuy vào cổng trường ĐH HUBT, Lạc Trung, Lĩnh Nam, Sông Hồng, Sông Kim Ngưu,
 * KĐT Times City, CV Tuổi Trẻ) và lộ trình đi bộ trực quan từ ĐH HUBT đến phòng trọ.
 */
public class HanoiMapCanvasView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rectF = new RectF();

    private boolean isSatelliteMode = false;
    private float density = 1.0f;

    public HanoiMapCanvasView(Context context) {
        super(context);
        init();
    }

    public HanoiMapCanvasView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public HanoiMapCanvasView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        density = getResources().getDisplayMetrics().density;
    }

    public void setSatelliteMode(boolean satelliteMode) {
        this.isSatelliteMode = satelliteMode;
        invalidate();
    }

    public boolean isSatelliteMode() {
        return isSatelliteMode;
    }

    private float dp(float value) {
        return value * density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        // 1. NỀN BẢN ĐỒ CHÍNH (Map Land Base)
        drawBackground(canvas, width, height);

        // 2. CÁC KHỐI Ô PHỐ ĐÔ THỊ & KHU DÂN CƯ (Urban Footprints / Residential Blocks)
        drawUrbanBlocks(canvas);

        // 3. THỦY HỆ: SÔNG HỒNG & SÔNG KIM NGƯU (Rivers & Canals)
        drawNaturalWaters(canvas, width, height);

        // 4. MẢNG XANH CÔNG VIÊN (Parks & Green Spaces)
        drawParkAreas(canvas);

        // 5. KHU ĐÔ THỊ TIMES CITY (Vinhomes Times City 458 Minh Khai)
        drawTimesCityComplex(canvas);

        // 6. KHUÔN VIÊN TRƯỜNG ĐH KINH DOANH & CÔNG NGHỆ (ĐH HUBT) & ĐH BÁCH KHOA
        drawUniversityCampuses(canvas);

        // 7. MẠNG LƯỚI ĐƯỜNG PHỐ & NGÕ NGÁCH (Road Network & Street Grid)
        drawRoadNetwork(canvas, width);

        // 8. CẦU VĨNH TUY BẮC QUA SÔNG HỒNG (Vinh Tuy Bridge)
        drawVinhTuyBridge(canvas, width);

        // 9. LỘ TRÌNH ĐI BỘ CHỈ DẪN TỪ CỔNG ĐH HUBT ĐẾN PHÒNG TRỌ (Walking Trail)
        drawWalkingRoute(canvas);

        // 10. TÊN CÁC TUYẾN ĐƯỜNG & ĐỊA DANH (Street Names & Landmarks Typography)
        drawStreetLabels(canvas);
    }

    /**
     * 1. Nền bản đồ tự nhiên
     */
    private void drawBackground(Canvas canvas, int width, int height) {
        canvas.drawColor(isSatelliteMode ? 0xFF1E2832 : 0xFFF6F4EF);
    }

    /**
     * 2. Các khối nhà đô thị, khu dân cư tạo cảm giác bản đồ dày dặn, sống động
     */
    private void drawUrbanBlocks(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(isSatelliteMode ? 0xFF273543 : 0xFFEAE6DF);

        // Hàng chục khối nhà dân cư xung quanh các trục đường
        drawBlock(canvas, 18, 75, 130, 85);
        drawBlock(canvas, 155, 80, 80, 75);
        drawBlock(canvas, 245, 85, 120, 70);
        drawBlock(canvas, 375, 95, 80, 65);

        drawBlock(canvas, 18, 175, 120, 80);
        drawBlock(canvas, 150, 170, 75, 65);
        drawBlock(canvas, 240, 170, 75, 65);
        drawBlock(canvas, 330, 180, 85, 70);

        drawBlock(canvas, 18, 275, 115, 85);
        drawBlock(canvas, 340, 270, 75, 75);

        drawBlock(canvas, 18, 380, 110, 85);
        drawBlock(canvas, 140, 350, 85, 60);

        // Khối dân cư ngõ 124 Vĩnh Tuy & Dương Văn Bé
        drawBlock(canvas, 335, 450, 75, 75);
        drawBlock(canvas, 335, 545, 80, 85);
        drawBlock(canvas, 335, 650, 85, 80);
        drawBlock(canvas, 335, 750, 90, 85);

        drawBlock(canvas, 18, 690, 120, 80);
        drawBlock(canvas, 150, 700, 70, 70);
        drawBlock(canvas, 230, 710, 80, 75);

        drawBlock(canvas, 18, 790, 125, 90);
        drawBlock(canvas, 155, 800, 75, 85);
        drawBlock(canvas, 245, 805, 75, 80);
    }

    private void drawBlock(Canvas canvas, float x, float y, float w, float h) {
        rectF.set(dp(x), dp(y), dp(x + w), dp(y + h));
        canvas.drawRoundRect(rectF, dp(6), dp(6), paint);
    }

    /**
     * 3. Sông Hồng uốn lượn và Sông Kim Ngưu
     */
    private void drawNaturalWaters(Canvas canvas, int width, int height) {
        // --- Sông Hồng (Bên phải phía Đông) ---
        path.reset();
        float riverStartX = dp(450);
        float riverEndX = dp(490);
        path.moveTo(riverStartX, dp(-10));
        // Đường cong Bézier uốn lượn tự nhiên của Sông Hồng
        path.cubicTo(dp(440), dp(180), dp(410), dp(360), dp(430), dp(520));
        path.cubicTo(dp(445), dp(650), dp(480), dp(800), riverEndX, dp(960));
        path.lineTo(width + dp(20), dp(960));
        path.lineTo(width + dp(20), dp(-10));
        path.close();

        paint.setStyle(Paint.Style.FILL);
        int waterStartColor = isSatelliteMode ? 0xFF142C44 : 0xFFB6DAF8;
        int waterEndColor = isSatelliteMode ? 0xFF0D1E30 : 0xFF9FCBF3;
        paint.setShader(new LinearGradient(dp(420), 0, width, height, waterStartColor, waterEndColor, Shader.TileMode.CLAMP));
        canvas.drawPath(path, paint);
        paint.setShader(null);

        // Bờ cát bãi bồi phù sa ven sông
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setColor(isSatelliteMode ? 0xFF2A425A : 0xFFE2D6C3);
        canvas.drawPath(path, paint);

        // Gợn sóng nước trang trí
        paint.setColor(isSatelliteMode ? 0x40FFFFFF : 0x400288D1);
        paint.setStrokeWidth(dp(1.5f));
        path.reset();
        path.moveTo(dp(480), dp(220));
        path.cubicTo(dp(490), dp(250), dp(475), dp(300), dp(485), dp(350));
        canvas.drawPath(path, paint);

        // --- Sông Kim Ngưu (Kênh nước phía Tây) ---
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(7));
        paint.setColor(isSatelliteMode ? 0xFF1A3854 : 0xFFA0CCF3);
        path.reset();
        path.moveTo(dp(125), dp(-10));
        path.lineTo(dp(125), dp(960));
        canvas.drawPath(path, paint);
    }

    /**
     * 4. Mảng xanh Công viên Tuổi Trẻ Thủ Đô
     */
    private void drawParkAreas(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(isSatelliteMode ? 0xFF1E3A28 : 0xFFD2EBD0);

        rectF.set(dp(155), dp(215), dp(255), dp(310));
        canvas.drawRoundRect(rectF, dp(14), dp(14), paint);

        // Hồ nước Tuổi Trẻ ở giữa công viên
        paint.setColor(isSatelliteMode ? 0xFF133246 : 0xFF9ED1F5);
        rectF.set(dp(180), dp(245), dp(230), dp(285));
        canvas.drawRoundRect(rectF, dp(12), dp(12), paint);

        // Nhãn Công viên Tuổi Trẻ
        paint.setColor(isSatelliteMode ? 0xFF81C784 : 0xFF388E3C);
        paint.setTextSize(dp(8.5f));
        paint.setFakeBoldText(true);
        canvas.drawText("CV TUỔI TRẺ", dp(172), dp(235), paint);
    }

    /**
     * 5. Khu đô thị Vinhomes Times City (458 Minh Khai)
     */
    private void drawTimesCityComplex(Canvas canvas) {
        // Khuôn viên KĐT Times City
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(isSatelliteMode ? 0xFF243340 : 0xFFE8ECF0);
        rectF.set(dp(140), dp(480), dp(245), dp(670));
        canvas.drawRoundRect(rectF, dp(12), dp(12), paint);

        // Viền KĐT
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1.2f));
        paint.setColor(isSatelliteMode ? 0xFF374D60 : 0xFFCED7DF);
        canvas.drawRoundRect(rectF, dp(12), dp(12), paint);

        // Các khối căn hộ cao tầng Park Hill (T1-T11)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(isSatelliteMode ? 0xFF2F4252 : 0xFFDDE3E8);
        drawBlock(canvas, 150, 495, 38, 26);
        drawBlock(canvas, 195, 495, 38, 26);
        drawBlock(canvas, 150, 535, 38, 26);
        drawBlock(canvas, 195, 535, 38, 26);
        drawBlock(canvas, 150, 620, 38, 26);
        drawBlock(canvas, 195, 620, 38, 26);

        // Quảng trường & Hồ nhạc nước Times City
        paint.setColor(isSatelliteMode ? 0xFF163750 : 0xFFB3E5FC);
        rectF.set(dp(165), dp(575), dp(220), dp(605));
        canvas.drawRoundRect(rectF, dp(8), dp(8), paint);

        // Nhãn Times City
        paint.setColor(isSatelliteMode ? 0xFF90A4AE : 0xFF546E7A);
        paint.setTextSize(dp(8.5f));
        paint.setFakeBoldText(true);
        canvas.drawText("KĐT TIMES CITY", dp(152), dp(490), paint);
        paint.setFakeBoldText(false);
        paint.setTextSize(dp(7));
        canvas.drawText("458 Minh Khai", dp(165), dp(616), paint);
    }

    /**
     * 6. Khuôn viên Trường ĐH HUBT (Kinh doanh & Công nghệ) & ĐH Bách Khoa
     */
    private void drawUniversityCampuses(Canvas canvas) {
        // --- ĐH BÁCH KHOA (Phía Tây) ---
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(isSatelliteMode ? 0xFF352B24 : 0xFFF2E7DC);
        rectF.set(dp(0), dp(210), dp(90), dp(330));
        canvas.drawRoundRect(rectF, dp(10), dp(10), paint);

        paint.setColor(isSatelliteMode ? 0xFFBCAAA4 : 0xFF8D6E63);
        paint.setTextSize(dp(8.5f));
        paint.setFakeBoldText(true);
        canvas.drawText("ĐH BÁCH KHOA", dp(10), dp(270), paint);

        // --- ĐẠI HỌC KINH DOANH & CÔNG NGHỆ (ĐH HUBT HÀ NỘI) ---
        // Nằm sát phía Đông Phố Vĩnh Tuy và Ngõ 124 Vĩnh Tuy
        rectF.set(dp(305), dp(445), dp(415), dp(535));
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(isSatelliteMode ? 0xFF3D271E : 0xFFFDECE7);
        canvas.drawRoundRect(rectF, dp(10), dp(10), paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1.5f));
        paint.setColor(isSatelliteMode ? 0xFF6D3B2B : 0xFFFFCCBC);
        canvas.drawRoundRect(rectF, dp(10), dp(10), paint);

        // Tòa nhà hiệu bộ & Giảng đường HUBT (Nhà A, B)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(isSatelliteMode ? 0xFF4E3125 : 0xFFF8D8CE);
        drawBlock(canvas, 315, 455, 42, 28);
        drawBlock(canvas, 365, 455, 42, 28);

        // Sân trường / Sân thể thao
        paint.setColor(isSatelliteMode ? 0xFF2A3D2A : 0xFFDCEFD8);
        rectF.set(dp(315), dp(490), dp(355), dp(520));
        canvas.drawRoundRect(rectF, dp(4), dp(4), paint);

        // Nhãn trường HUBT
        paint.setColor(isSatelliteMode ? 0xFFFF8A65 : 0xFFBF360C);
        paint.setTextSize(dp(9.0f));
        paint.setFakeBoldText(true);
        canvas.drawText("ĐH HUBT HÀ NỘI", dp(318), dp(508), paint);
        paint.setTextSize(dp(6.5f));
        paint.setFakeBoldText(false);
        canvas.drawText("(Kinh doanh & Công nghệ)", dp(312), dp(520), paint);
    }

    /**
     * 7. Mạng lưới đường phố (Đường đôi Minh Khai, Phố Vĩnh Tuy, Lạc Trung, Lĩnh Nam, Ngõ 124...)
     */
    private void drawRoadNetwork(Canvas canvas, int width) {
        // --- A. BỜ KÊNH SÔNG KIM NGƯU (2 đường ven sông) ---
        drawSingleRoad(canvas, dp(115), dp(-10), dp(115), dp(960), dp(3.5f), 0xFFFFFFFF, 0xFFE0DDD5);
        drawSingleRoad(canvas, dp(135), dp(-10), dp(135), dp(960), dp(3.5f), 0xFFFFFFFF, 0xFFE0DDD5);

        // --- B. ĐƯỜNG NGUYỄN KHOÁI (Đê Sông Hồng) ---
        path.reset();
        path.moveTo(dp(440), dp(-10));
        path.cubicTo(dp(430), dp(180), dp(400), dp(360), dp(410), dp(520));
        path.cubicTo(dp(425), dp(650), dp(430), dp(800), dp(410), dp(960));
        drawCurvedRoad(canvas, path, dp(8), 0xFFFBE49F, 0xFFFFFFFF);

        // --- C. PHỐ LẠC TRUNG ---
        path.reset();
        path.moveTo(dp(115), dp(310));
        path.cubicTo(dp(160), dp(320), dp(220), dp(330), dp(295), dp(395));
        drawCurvedRoad(canvas, path, dp(7), 0xFFFFFFFF, 0xFFD7D2C7);

        // --- D. PHỐ LĨNH NAM ---
        path.reset();
        path.moveTo(dp(295), dp(680));
        path.cubicTo(dp(305), dp(750), dp(320), dp(840), dp(340), dp(960));
        drawCurvedRoad(canvas, path, dp(9), 0xFFFBE49F, 0xFFFFFFFF);

        // --- E. PHỐ DƯƠNG VĂN BÉ ---
        path.reset();
        path.moveTo(dp(295), dp(640));
        path.cubicTo(dp(260), dp(645), dp(230), dp(660), dp(190), dp(675));
        drawCurvedRoad(canvas, path, dp(6.5f), 0xFFFFFFFF, 0xFFD7D2C7);

        // --- F. ĐẠI LỘ MINH KHAI (VÀNH ĐAI 2 - Trục huyết mạch chính) ---
        path.reset();
        path.moveTo(dp(-20), dp(465));
        path.lineTo(dp(305), dp(400));
        // Lớp 1: Viền đường trắng
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(dp(16));
        paint.setColor(isSatelliteMode ? 0xFF455A64 : 0xFFFFFFFF);
        canvas.drawPath(path, paint);
        // Lớp 2: Mặt đường vàng
        paint.setStrokeWidth(dp(12));
        paint.setColor(isSatelliteMode ? 0xFF37474F : 0xFFFBE49F);
        canvas.drawPath(path, paint);
        // Lớp 3: Tuyến đường trên cao Vành đai 2 (Cầu cạn cao tốc)
        paint.setStrokeWidth(dp(3.5f));
        paint.setColor(0xFFF58025);
        canvas.drawPath(path, paint);

        // --- G. PHỐ VĨNH TUY ---
        path.reset();
        path.moveTo(dp(295), dp(395));
        path.lineTo(dp(295), dp(720));
        // Viền trắng
        paint.setStrokeWidth(dp(11));
        paint.setColor(isSatelliteMode ? 0xFF455A64 : 0xFFFFFFFF);
        canvas.drawPath(path, paint);
        // Mặt đường vàng
        paint.setStrokeWidth(dp(8));
        paint.setColor(isSatelliteMode ? 0xFF37474F : 0xFFFBE49F);
        canvas.drawPath(path, paint);

        // --- H. NGÕ 124 VĨNH TUY (Ngõ vào cổng trường ĐH HUBT & Phòng trọ 3.2tr) ---
        path.reset();
        path.moveTo(dp(295), dp(530)); // Rẽ từ Phố Vĩnh Tuy
        path.lineTo(dp(235), dp(545)); // Chạy qua cổng trường HUBT
        path.lineTo(dp(205), dp(585)); // Đi thẳng vào ngõ dẫn tới phòng trọ
        drawCurvedRoad(canvas, path, dp(6), 0xFFFFFFFF, 0xFFC7C2B6);

        // --- I. CÁC NGÕ NHÁNH KHÁC ---
        // Ngõ 28 Vĩnh Tuy (Dẫn vào Studio Duplex)
        path.reset();
        path.moveTo(dp(295), dp(440));
        path.lineTo(dp(350), dp(445));
        drawCurvedRoad(canvas, path, dp(4.5f), 0xFFFFFFFF, 0xFFD0CBC1);

        // Ngõ 622 Minh Khai (thông sang Times City)
        path.reset();
        path.moveTo(dp(170), dp(445));
        path.lineTo(dp(170), dp(485));
        drawCurvedRoad(canvas, path, dp(5), 0xFFFFFFFF, 0xFFD0CBC1);

        // Phố Tạ Quang Bửu (Khu Bách Khoa)
        path.reset();
        path.moveTo(dp(-10), dp(260));
        path.lineTo(dp(90), dp(260));
        drawCurvedRoad(canvas, path, dp(6), 0xFFFFFFFF, 0xFFD0CBC1);
    }

    private void drawSingleRoad(Canvas canvas, float x1, float y1, float x2, float y2, float widthDp, int fillColor, int borderColor) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.SQUARE);

        paint.setStrokeWidth(dp(widthDp + 2));
        paint.setColor(isSatelliteMode ? 0xFF37474F : borderColor);
        canvas.drawLine(x1, y1, x2, y2, paint);

        paint.setStrokeWidth(dp(widthDp));
        paint.setColor(isSatelliteMode ? 0xFF263238 : fillColor);
        canvas.drawLine(x1, y1, x2, y2, paint);
    }

    private void drawCurvedRoad(Canvas canvas, Path roadPath, float widthDp, int fillColor, int borderColor) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        paint.setStrokeWidth(dp(widthDp + 2.5f));
        paint.setColor(isSatelliteMode ? 0xFF455A64 : borderColor);
        canvas.drawPath(roadPath, paint);

        paint.setStrokeWidth(dp(widthDp));
        paint.setColor(isSatelliteMode ? 0xFF2E3D49 : fillColor);
        canvas.drawPath(roadPath, paint);
    }

    /**
     * 8. Cầu Vĩnh Tuy bắc qua Sông Hồng
     */
    private void drawVinhTuyBridge(Canvas canvas, int width) {
        path.reset();
        path.moveTo(dp(290), dp(395));
        path.lineTo(width + dp(20), dp(340));

        // 1. Lan can bê tông xám
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(dp(14));
        paint.setColor(isSatelliteMode ? 0xFF546E7A : 0xFFB0BEC5);
        canvas.drawPath(path, paint);

        // 2. Mặt cầu nhựa đường trắng
        paint.setStrokeWidth(dp(10));
        paint.setColor(isSatelliteMode ? 0xFF37474F : 0xFFFFFFFF);
        canvas.drawPath(path, paint);

        // 3. Dải phân cách đặc trưng màu đỏ cam của Cầu Vĩnh Tuy
        paint.setStrokeWidth(dp(2));
        paint.setColor(0xFFE06253);
        paint.setPathEffect(new DashPathEffect(new float[]{dp(6), dp(4)}, 0));
        canvas.drawPath(path, paint);
        paint.setPathEffect(null);
    }

    /**
     * 9. Lộ trình đi bộ chỉ dẫn từ cổng ĐH HUBT đến thẳng phòng trọ (350m - 5 phút bộ)
     */
    private void drawWalkingRoute(Canvas canvas) {
        path.reset();
        float startX = dp(240);
        float startY = dp(535); // Cổng trường HUBT
        float midX = dp(230);
        float midY = dp(548);
        float endX = dp(205);   // Vị trí phòng trọ 3.2tr (Pin 1)
        float endY = dp(585);

        path.moveTo(startX, startY);
        path.lineTo(midX, midY);
        path.lineTo(endX, endY);

        // Đường chỉ dẫn nét đứt màu xanh dương rực rỡ
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(dp(3.5f));
        paint.setColor(0xFF005EA4);
        paint.setPathEffect(new DashPathEffect(new float[]{dp(5), dp(4)}, 0));
        canvas.drawPath(path, paint);
        paint.setPathEffect(null);

        // Điểm xuất phát tại Cổng ĐH HUBT (chấm tròn xanh có viền trắng)
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(startX, startY, dp(5), paint);
        paint.setColor(0xFF005EA4);
        canvas.drawCircle(startX, startY, dp(3), paint);

        // Huy hiệu chỉ dẫn đi bộ: "🚶 350m (5p)"
        rectF.set(dp(208), dp(540), dp(270), dp(558));
        paint.setColor(0xFFFFFFFF);
        canvas.drawRoundRect(rectF, dp(9), dp(9), paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(0xFF005EA4);
        canvas.drawRoundRect(rectF, dp(9), dp(9), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF005EA4);
        paint.setTextSize(dp(8f));
        paint.setFakeBoldText(true);
        canvas.drawText("🚶 350m (5p)", dp(212), dp(552), paint);
    }

    /**
     * 10. Chữ tên các tuyến phố, sông, cầu sắc nét, xoay đúng góc theo hướng đường
     */
    private void drawStreetLabels(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);

        // --- ĐƯỜNG MINH KHAI (VÀNH ĐAI 2) ---
        canvas.save();
        canvas.translate(dp(45), dp(445));
        canvas.rotate(-11.5f);
        paint.setColor(isSatelliteMode ? 0xFFFFD54F : 0xFF4E342E);
        paint.setTextSize(dp(8.5f));
        paint.setFakeBoldText(true);
        canvas.drawText("ĐƯỜNG MINH KHAI (VÀNH ĐAI 2)", 0, 0, paint);
        canvas.restore();

        // --- CẦU VĨNH TUY ---
        canvas.save();
        canvas.translate(dp(340), dp(365));
        canvas.rotate(-8f);
        paint.setColor(isSatelliteMode ? 0xFFFF8A80 : 0xFFC62828);
        paint.setTextSize(dp(9));
        paint.setFakeBoldText(true);
        canvas.drawText("CẦU VĨNH TUY", 0, 0, paint);
        canvas.restore();

        // --- SÔNG HỒNG ---
        canvas.save();
        canvas.translate(dp(470), dp(280));
        canvas.rotate(75f);
        paint.setColor(isSatelliteMode ? 0xFF81D4FA : 0xFF0277BD);
        paint.setTextSize(dp(11));
        paint.setFakeBoldText(true);
        paint.setLetterSpacing(0.12f);
        canvas.drawText("SÔNG HỒNG", 0, 0, paint);
        paint.setLetterSpacing(0);
        canvas.restore();

        // --- SÔNG KIM NGƯU ---
        canvas.save();
        canvas.translate(dp(110), dp(460));
        canvas.rotate(-90f);
        paint.setColor(isSatelliteMode ? 0xFF81D4FA : 0xFF0288D1);
        paint.setTextSize(dp(8));
        paint.setFakeBoldText(true);
        canvas.drawText("Sông Kim Ngưu", 0, 0, paint);
        canvas.restore();

        // --- PHỐ VĨNH TUY ---
        canvas.save();
        canvas.translate(dp(310), dp(580));
        canvas.rotate(90f);
        paint.setColor(isSatelliteMode ? 0xFFFFD54F : 0xFF5D4037);
        paint.setTextSize(dp(8.5f));
        paint.setFakeBoldText(true);
        canvas.drawText("Phố Vĩnh Tuy", 0, 0, paint);
        canvas.restore();

        // --- NGÕ 124 VĨNH TUY ---
        paint.setColor(isSatelliteMode ? 0xFFCFD8DC : 0xFF616161);
        paint.setTextSize(dp(7.5f));
        paint.setFakeBoldText(true);
        canvas.drawText("Ngõ 124 Vĩnh Tuy (Cổng HUBT)", dp(175), dp(542), paint);

        // --- PHỐ LẠC TRUNG ---
        canvas.save();
        canvas.translate(dp(160), dp(322));
        canvas.rotate(9f);
        paint.setColor(isSatelliteMode ? 0xFFB0BEC5 : 0xFF616161);
        paint.setTextSize(dp(7.5f));
        paint.setFakeBoldText(false);
        canvas.drawText("Phố Lạc Trung", 0, 0, paint);
        canvas.restore();

        // --- PHỐ LĨNH NAM ---
        canvas.save();
        canvas.translate(dp(325), dp(780));
        canvas.rotate(75f);
        paint.setColor(isSatelliteMode ? 0xFFFFD54F : 0xFF5D4037);
        paint.setTextSize(dp(8));
        paint.setFakeBoldText(true);
        canvas.drawText("Phố Lĩnh Nam", 0, 0, paint);
        canvas.restore();

        // --- PHỐ DƯƠNG VĂN BÉ ---
        canvas.save();
        canvas.translate(dp(210), dp(660));
        canvas.rotate(12f);
        paint.setColor(isSatelliteMode ? 0xFFB0BEC5 : 0xFF616161);
        paint.setTextSize(dp(7));
        paint.setFakeBoldText(false);
        canvas.drawText("Phố Dương Văn Bé", 0, 0, paint);
        canvas.restore();

        // --- ĐƯỜNG NGUYỄN KHOÁI ---
        canvas.save();
        canvas.translate(dp(418), dp(470));
        canvas.rotate(78f);
        paint.setColor(isSatelliteMode ? 0xFFFFD54F : 0xFF6D4C41);
        paint.setTextSize(dp(7.5f));
        paint.setFakeBoldText(true);
        canvas.drawText("Đ. Nguyễn Khoái (Đê)", 0, 0, paint);
        canvas.restore();
    }
}
