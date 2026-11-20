package com.project.homefinder.feature.landlord.market;

import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.text.HtmlCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.MarketInsights;
import com.project.homefinder.core.data.model.MarketRoomItem;
import com.project.homefinder.core.util.NotificationHelper;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentLandlordMarketBenchmarkingBinding;
import com.project.homefinder.feature.tenant.map.MapSearchFragment;

import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LandlordMarketBenchmarkingFragment extends Fragment {

    private FragmentLandlordMarketBenchmarkingBinding binding;
    private LandlordMarketBenchmarkingViewModel viewModel;
    private MarketCompetitorRoomsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLandlordMarketBenchmarkingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(LandlordMarketBenchmarkingViewModel.class);

        setupRecyclerView();
        setupFilterChips();
        setupActionListeners();
        observeViewModel();
    }

    private void setupRecyclerView() {
        adapter = new MarketCompetitorRoomsAdapter();
        adapter.setOnMarketRoomActionListener(new MarketCompetitorRoomsAdapter.OnMarketRoomActionListener() {
            @Override
            public void onRoomClick(MarketRoomItem item) {
                if (item.isLandlordOwnRoom()) {
                    showOwnRoomPerformanceDialog(item);
                } else {
                    showCompetitorDetailDialog(item);
                }
            }

            @Override
            public void onEditPriceClick(MarketRoomItem item) {
                showEditPriceDialog(item);
            }
        });

        binding.rvCompetitorRooms.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCompetitorRooms.setAdapter(adapter);
    }

    private void setupFilterChips() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipFilterAll) {
                viewModel.setCategory("all");
            } else if (checkedId == R.id.chipFilterSelfContained) {
                viewModel.setCategory("phong_tro");
            } else if (checkedId == R.id.chipFilterStudio) {
                viewModel.setCategory("studio");
            } else if (checkedId == R.id.chipFilterShared) {
                viewModel.setCategory("o_ghep");
            }
        });
    }

    private void setupActionListeners() {
        // Back button
        binding.btnBack.setOnClickListener(v -> navigateBack());

        // Location & Radius Selector
        binding.llLocationSelector.setOnClickListener(v -> showCampusLocationPickerDialog());

        // Price Map action (Mở bản đồ trực quan xem phòng & giá khu vực)
        binding.btnPriceMap.setOnClickListener(v -> openPriceMap());

        // Sort button
        binding.btnSort.setOnClickListener(v -> showSortOptionsDialog());

        // Compare button
        binding.btnCompareRooms.setOnClickListener(v -> showComprehensiveComparisonDialog());

        // Apply suggested price button
        binding.btnApplySuggestedPrice.setOnClickListener(v -> showApplyPriceConfirmDialog());
    }

    private void showCampusLocationPickerDialog() {
        String[] campuses = new String[]{
                "ĐH Kinh doanh & Công nghệ (HUBT) - Hai Bà Trưng",
                "ĐH Bách Khoa Hà Nội (HUST) - Hai Bà Trưng",
                "ĐH Kinh Tế Quốc Dân (NEU) - Hai Bà Trưng",
                "ĐH Xây Dựng Hà Nội (HUCE) - Hai Bà Trưng",
                "ĐH Ngoại Thương Hà Nội (FTU) - Đống Đa",
                "Học viện Ngoại Giao (DAV) - Đống Đa",
                "Học viện Ngân Hàng (BA) - Đống Đa",
                "ĐH Giao Thông Vận Tải (UTC) - Cầu Giấy",
                "ĐH Quốc Gia & Sư Phạm (VNU) - Cầu Giấy",
                "Học viện Tài Chính & Mỏ Địa Chất (AOF) - Bắc Từ Liêm"
        };
        String[] campusCodes = new String[]{"HUBT", "HUST", "NEU", "HUCE", "FTU", "DAV", "BA", "UTC", "VNU", "AOF"};
        String currentCampus = viewModel.getSelectedCampus().getValue();
        int selectedIndex = 0;
        for (int i = 0; i < campusCodes.length; i++) {
            if (campusCodes[i].equalsIgnoreCase(currentCampus)) {
                selectedIndex = i;
                break;
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chọn trường Đại học / Địa điểm khảo sát")
                .setSingleChoiceItems(campuses, selectedIndex, (dialog, which) -> {
                    dialog.dismiss();
                    String selectedCode = campusCodes[which];
                    String selectedName = campuses[which];
                    viewModel.changeCampusLocation(selectedCode, "500m");
                    Toast.makeText(requireContext(), "Đang phân tích thị trường: " + selectedName, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showSortOptionsDialog() {
        String[] options = new String[]{
                "💰 Giá: Thấp đến cao",
                "💎 Giá: Cao đến thấp",
                "🚶 Khoảng cách: Gần trường nhất",
                "🔥 Lượt quan tâm nhiều nhất"
        };
        int currentSort = viewModel.getCurrentSortMode().getValue() != null ? viewModel.getCurrentSortMode().getValue() : 0;

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Sắp xếp danh sách phòng")
                .setSingleChoiceItems(options, currentSort, (dialog, which) -> {
                    dialog.dismiss();
                    viewModel.sortCompetitors(which);
                    String label = "Sắp xếp";
                    if (which == LandlordMarketBenchmarkingViewModel.SORT_PRICE_ASC) label = "Giá: Thấp -> Cao";
                    else if (which == LandlordMarketBenchmarkingViewModel.SORT_PRICE_DESC) label = "Giá: Cao -> Thấp";
                    else if (which == LandlordMarketBenchmarkingViewModel.SORT_DISTANCE) label = "Gần nhất";
                    else if (which == LandlordMarketBenchmarkingViewModel.SORT_POPULARITY) label = "Hot nhất";
                    binding.tvSortLabel.setText(label);
                    Toast.makeText(requireContext(), "Đã sắp xếp: " + options[which], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void showEditPriceDialog(MarketRoomItem item) {
        EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        long currentPrice = (long) item.getPrice();
        input.setText(String.valueOf(currentPrice));
        input.setHint("Nhập giá tiền (VNĐ/tháng)");
        input.setPadding(48, 36, 48, 36);

        String roomCode = item.getRoomCode() != null && !item.getRoomCode().isEmpty() ? item.getRoomCode() : "của bạn";
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chỉnh sửa giá phòng " + roomCode)
                .setMessage("Giá đề xuất AI hiện tại là 3.200.000 đ/tháng (đạt tỷ lệ chốt thuê 94%). Bạn có thể điều chỉnh mức giá mong muốn:")
                .setView(input)
                .setPositiveButton("Lưu giá mới", (dialog, which) -> {
                    String val = input.getText().toString().trim();
                    if (!val.isEmpty()) {
                        try {
                            double newPrice = Double.parseDouble(val);
                            if (newPrice > 0) {
                                viewModel.setCustomRoomPrice(roomCode, newPrice);
                                NotificationHelper.addNotification(
                                        requireContext(),
                                        "💰 Cập nhật giá phòng thành công",
                                        "Phòng " + roomCode + " đã được cập nhật giá mới: " + String.format(Locale.getDefault(), "%,.0f đ/tháng", newPrice) + ". Tin đăng đã có hiệu lực ngay!",
                                        true
                                );
                            }
                        } catch (NumberFormatException e) {
                            Toast.makeText(requireContext(), "Mức giá không hợp lệ", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNeutralButton("Đặt 3.2tr (Gợi ý AI)", (dialog, which) -> {
                    viewModel.applySuggestedPrice();
                    NotificationHelper.addNotification(
                            requireContext(),
                            "💡 Áp dụng giá AI thành công",
                            "Phòng " + roomCode + " đã áp dụng mức giá gợi ý tối ưu 3.200.000 đ/tháng",
                            true
                    );
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showOwnRoomPerformanceDialog(MarketRoomItem item) {
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🚀")
                .setTitle(item.getTitle())
                .setSubtitle("Phòng chính chủ đang được dùng làm mốc so sánh với thị trường")
                .addInfoRow("Mã phòng", item.getRoomCode())
                .addInfoRow("Giá niêm yết", item.getFormattedPrice() + " / tháng")
                .addInfoRow("Hiệu suất", "48 lượt xem trong 24h • 14 người lưu tin")
                .addInfoRow("Vị trí", item.getAddress() + " (" + item.getDistanceToCampus() + ")")
                .setPrimaryButton("Chỉnh sửa giá", dialog -> showEditPriceDialog(item))
                .setSecondaryButton("Đổi phòng khảo sát", dialog -> showSelectBenchmarkRoomDialog())
                .show();
    }

    private void showSelectBenchmarkRoomDialog() {
        List<com.project.homefinder.core.data.model.Room> rooms = viewModel.getLandlordOwnRooms().getValue();
        if (rooms == null || rooms.isEmpty()) {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("🏢")
                    .setTitle("Chưa có phòng để đối chiếu")
                    .setSubtitle("Bạn chưa đăng bài phòng trọ nào trên hệ thống. Hãy đăng phòng đầu tiên để bắt đầu đối chiếu giá với thị trường!")
                    .setPrimaryButton("Đăng phòng ngay", dialog -> {
                        NavController navController = Navigation.findNavController(requireView());
                        navController.navigate(R.id.action_market_to_post_room);
                    })
                    .setSecondaryButton("Đóng", null)
                    .show();
            return;
        }

        String[] roomTitles = new String[rooms.size()];
        int selectedIndex = 0;
        com.project.homefinder.core.data.model.Room current = viewModel.getCurrentBenchmarkRoom().getValue();
        for (int i = 0; i < rooms.size(); i++) {
            com.project.homefinder.core.data.model.Room r = rooms.get(i);
            String code = r.getRoomCode() != null ? r.getRoomCode() : ("Căn " + (i + 1));
            String title = r.getTitle() != null ? r.getTitle() : r.getAddress();
            String priceStr = String.format(Locale.getDefault(), "%,.0f đ/tháng", r.getPrice());
            roomTitles[i] = code + " - " + priceStr + "\n" + title;
            if (current != null && r.getId() != null && r.getId().equals(current.getId())) {
                selectedIndex = i;
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chọn phòng của bạn để đối chiếu giá")
                .setSingleChoiceItems(roomTitles, selectedIndex, (dialog, which) -> {
                    dialog.dismiss();
                    com.project.homefinder.core.data.model.Room picked = rooms.get(which);
                    viewModel.selectBenchmarkRoom(picked);
                    Toast.makeText(requireContext(), "Đang phân tích thị trường cho phòng " + picked.getRoomCode(), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showCompetitorDetailDialog(MarketRoomItem item) {
        com.project.homefinder.core.data.model.Room benchmark = viewModel.getCurrentBenchmarkRoom().getValue();
        String targetRoom = (benchmark != null && benchmark.getRoomCode() != null && !benchmark.getRoomCode().isEmpty())
                ? ("phòng " + benchmark.getRoomCode() + " của bạn")
                : "mặt bằng chung";

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🏢")
                .setTitle(item.getTitle())
                .setSubtitle(item.getComparisonBadge() + " so với " + targetRoom)
                .addInfoRow("Mức giá", item.getFormattedPrice() + " / tháng")
                .addInfoRow("Vị trí", item.getAddress())
                .addInfoRow("Khoảng cách", item.getDistanceToCampus() + " • Diện tích " + item.getArea())
                .addInfoRow("Tiện ích", (item.getAmenities() != null && !item.getAmenities().isEmpty()) ? TextUtils.join(", ", item.getAmenities()) : "Tiêu chuẩn")
                .addInfoRow("Hiệu suất tin", item.getSocialProof())
                .setPrimaryButton("Đóng", null)
                .show();
    }

    private void showComprehensiveComparisonDialog() {
        MarketInsights insights = viewModel.getInsights().getValue();
        String avgRange = insights != null && insights.getFormattedAveragePrice() != null && !insights.getFormattedAveragePrice().trim().isEmpty()
                ? insights.getFormattedAveragePrice() : "Chưa có dữ liệu";
        com.project.homefinder.core.data.model.Room benchmark = viewModel.getCurrentBenchmarkRoom().getValue();
        String roomLabel = benchmark != null ? ("Phòng của bạn (" + (benchmark.getRoomCode() != null && !benchmark.getRoomCode().isEmpty() ? benchmark.getRoomCode() : "đang đăng") + ")") : "Phòng của bạn";
        String roomDesc = benchmark != null
                ? (String.format(Locale.getDefault(), "%,.0f đ", benchmark.getPrice()) + " • " + (int) benchmark.getArea() + "m²")
                : "Chưa có phòng mốc (Đăng phòng để so sánh)";
        String verdictSummary = (insights != null && insights.getVerdictHighlight() != null && !insights.getVerdictHighlight().isEmpty())
                ? insights.getVerdictHighlight()
                : "Chưa đủ dữ liệu";

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("📊")
                .setTitle("So sánh toàn diện thị trường")
                .setSubtitle(benchmark != null ? ("Đối chiếu phòng " + benchmark.getRoomCode() + " với mặt bằng chung cùng khu vực:") : "Mặt bằng chung giá thuê thực tế trên hệ thống:")
                .addInfoRow(roomLabel, roomDesc)
                .addInfoRow("Mặt bằng giá chung", avgRange)
                .addInfoRow("Đánh giá cạnh tranh", verdictSummary)
                .addInfoRow("Số tin cùng khu vực", insights != null ? (insights.getTotalListingsCount() + " tin đang mở") : "0 tin")
                .setPrimaryButton("Đóng", null)
                .show();
    }

    private void showApplyPriceConfirmDialog() {
        com.project.homefinder.core.data.model.Room benchmark = viewModel.getCurrentBenchmarkRoom().getValue();
        if (benchmark == null) {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("💡")
                    .setTitle("Chưa có bài đăng phòng")
                    .setSubtitle("Bạn chưa có bài đăng phòng trọ nào trên hệ thống. Hãy đăng phòng đầu tiên để áp dụng công nghệ gợi ý giá AI!")
                    .setPrimaryButton("Đăng phòng ngay", dialog -> {
                        NavController navController = Navigation.findNavController(requireView());
                        navController.navigate(R.id.action_market_to_post_room);
                    })
                    .setSecondaryButton("Đóng", null)
                    .show();
            return;
        }

        MarketInsights currentInsights = viewModel.getInsights().getValue();
        String priceStr = currentInsights != null ? currentInsights.getFormattedSuggestedPrice() : "3.200.000 đ/tháng";
        String roomCode = benchmark.getRoomCode() != null ? benchmark.getRoomCode() : "của bạn";
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("💡")
                .setTitle("Áp dụng định giá AI")
                .setSubtitle("Bạn có muốn tự động áp dụng mức giá gợi ý tối ưu (" + priceStr + ") cho phòng " + roomCode + " không? Tin đăng sẽ được cập nhật giá mới ngay lập tức.")
                .addInfoRow("Phòng cập nhật", roomCode)
                .addInfoRow("Mức giá đề xuất", priceStr)
                .addInfoRow("Tỷ lệ hỏi thuê dự kiến", "94% (Cực kỳ cạnh tranh)")
                .setPrimaryButton("Đồng ý áp dụng", dialog -> {
                    viewModel.applySuggestedPrice();
                    NotificationHelper.addNotification(
                            requireContext(),
                            "💡 Áp dụng giá AI thành công",
                            "Đã tự động cập nhật mức giá " + priceStr + " cho phòng " + roomCode + "!",
                            true
                    );
                })
                .setSecondaryButton("Hủy bỏ", null)
                .show();
    }

    private void openPriceMap() {
        try {
            String campus = viewModel.getSelectedCampus().getValue();
            String kw = "vĩnh tuy";
            if ("HUST".equals(campus) || "NEU".equals(campus)) {
                kw = "đại cồ việt";
            } else if ("FTU".equals(campus)) {
                kw = "chùa láng";
            } else if ("UTC".equals(campus)) {
                kw = "cầu giấy";
            }
            Bundle args = new Bundle();
            args.putString(MapSearchFragment.ARG_KEYWORD, kw);
            args.putBoolean(MapSearchFragment.ARG_NEARBY_ROOMS_MODE, true);
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.action_market_to_map, args);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Không thể mở bản đồ giá", Toast.LENGTH_SHORT).show();
        }
    }

    private void observeViewModel() {
        viewModel.getInsights().observe(getViewLifecycleOwner(), this::bindInsights);

        viewModel.getCompetitorRooms().observe(getViewLifecycleOwner(), this::bindRooms);

        viewModel.getPriceAppliedEvent().observe(getViewLifecycleOwner(), applied -> {
            if (Boolean.TRUE.equals(applied)) {
                Toast.makeText(requireContext(), "Đã cập nhật giá phòng mới lên Firebase thành công!", Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getToastMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindInsights(MarketInsights insights) {
        if (insights == null) return;

        // Dynamic counts on category chips
        binding.chipFilterAll.setText(getString(R.string.landlord_market_filter_all_plain, insights.getTotalListingsCount()));
        binding.chipFilterSelfContained.setText(getString(R.string.landlord_market_filter_self_contained, insights.getPhongTroCount()));
        binding.chipFilterStudio.setText(getString(R.string.landlord_market_filter_studio, insights.getStudioCount()));
        binding.chipFilterShared.setText(getString(R.string.landlord_market_filter_shared, insights.getOGhepCount()));

        binding.tvSurveyLocationName.setText(insights.getSurveyLocation());
        binding.tvSurveyRadius.setText(insights.getRadiusText());
        binding.tvInsightTitle.setText("Phân tích giá thị trường " + (viewModel.getSelectedCampus().getValue() != null ? viewModel.getSelectedCampus().getValue() : "HUBT"));

        binding.tvAvgPriceRange.setText(insights.getFormattedAveragePrice());
        binding.tvLowestPrice.setText(insights.getLowestPrice());
        binding.tvPopularPrice.setText(insights.getPopularPrice());
        binding.tvHighestPrice.setText(insights.getHighestPrice());

        // Format HTML verdict text
        binding.tvVerdict.setText(HtmlCompat.fromHtml(
                insights.getComparativeVerdict(),
                HtmlCompat.FROM_HTML_MODE_LEGACY
        ));
        if (binding.tvAiAdvisoryText != null && insights.getAiAdvisoryNote() != null) {
            binding.tvAiAdvisoryText.setText(insights.getAiAdvisoryNote());
        }
    }

    private void bindRooms(List<MarketRoomItem> rooms) {
        if (rooms != null) {
            adapter.submitList(rooms);
            binding.tvRoomCount.setText(getString(R.string.landlord_market_count_format, rooms.size()));
        }
    }

    private void navigateBack() {
        NavController navController = Navigation.findNavController(requireView());
        if (!navController.popBackStack()) {
            requireActivity().onBackPressed();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
