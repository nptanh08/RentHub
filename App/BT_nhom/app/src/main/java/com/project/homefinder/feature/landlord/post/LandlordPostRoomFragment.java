package com.project.homefinder.feature.landlord.post;

import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.core.util.AppUtils;
import com.project.homefinder.core.util.CloudinaryHelper;
import com.project.homefinder.core.util.RentHubDialog;
import com.project.homefinder.databinding.FragmentLandlordPostRoomBinding;
import com.project.homefinder.feature.tenant.home.LocationSelectBottomSheetFragment;
import com.project.homefinder.feature.tenant.map.MapSearchFragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import android.app.ProgressDialog;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LandlordPostRoomFragment extends Fragment {

    private FragmentLandlordPostRoomBinding binding;
    private LandlordPostRoomViewModel viewModel;
    private Room editRoom = null;
    private final List<Uri> selectedPhotoUris = new ArrayList<>();
    /** Dialog tiến trình upload — giữ ở field để dismiss trong onDestroyView, tránh WindowLeaked. */
    private android.app.ProgressDialog uploadDialog;
    /** Tăng mỗi lần bắt đầu upload / destroy view để vô hiệu hóa callback cũ (main thread only). */
    private int uploadSession = 0;
    private ActivityResultLauncher<String> galleryLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        galleryLauncher = registerForActivityResult(new ActivityResultContracts.GetMultipleContents(), uris -> {
            if (uris != null && !uris.isEmpty()) {
                List<Uri> persistentUris = new ArrayList<>();
                for (Uri uri : uris) {
                    Uri localUri = copyUriToInternalStorage(uri);
                    if (localUri != null) {
                        persistentUris.add(localUri);
                    }
                }
                if (!persistentUris.isEmpty()) {
                    selectedPhotoUris.addAll(persistentUris);
                    updatePhotoCards();
                    Toast.makeText(requireContext(), "Đã chọn " + persistentUris.size() + " ảnh từ thư viện!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private Uri copyUriToInternalStorage(Uri uri) {
        if (uri == null || getContext() == null) return null;
        try {
            File photosDir = new File(requireContext().getFilesDir(), "room_photos");
            if (!photosDir.exists()) {
                photosDir.mkdirs();
            }
            String fileName = "photo_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg";
            File destFile = new File(photosDir, fileName);
            try (InputStream in = requireContext().getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(destFile)) {
                if (in == null) return uri;
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush();
            }
            return Uri.fromFile(destFile);
        } catch (Exception e) {
            return uri;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLandlordPostRoomBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(LandlordPostRoomViewModel.class);

        if (getArguments() != null && getArguments().containsKey("arg_room")) {
            try {
                editRoom = (Room) getArguments().getSerializable("arg_room");
            } catch (Exception ignored) {}
        }

        initViews();
        updatePhotoCards();
        populateEditDataIfAny();
        initObservers();
    }

    private void applySelectedLocation(String address, double lat, double lng) {
        if (binding == null) return;
        if (address != null && !address.trim().isEmpty()) {
            binding.etAddress.setText(address.trim());
        }
        binding.ivCoordsStatus.setImageResource(R.drawable.ic_verified);
        binding.ivCoordsStatus.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.status_available)));
        binding.tvCoordsStatus.setText(String.format(Locale.getDefault(), "Tọa độ: %.4f, %.4f (Đã định vị)", lat, lng));
        binding.tvCoordsStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_available));

        AppUtils.UniversityInfo uni = AppUtils.getNearestUniversity(lat, lng);
        binding.tvUniversityName.setText(uni.getName());
        binding.tvUniversityDist.setText(uni.getDistanceFormatted());
        viewModel.setUniversity(uni.getName(), uni.getDistanceFormatted());
        viewModel.setCoordinates(lat, lng);
    }

    private void updatePhotoCards() {
        if (binding == null) return;
        int count = selectedPhotoUris.size();
        if (viewModel != null) {
            viewModel.setPhotoCount(count);
        }
        binding.tvPhotoCounter.setText(count + "/6 ảnh");

        if (count >= 1) {
            binding.cardPhoto1.setVisibility(View.VISIBLE);
            Glide.with(this).load(selectedPhotoUris.get(0))
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop().into(binding.ivPhoto1);
        } else {
            binding.cardPhoto1.setVisibility(View.GONE);
        }

        if (count >= 2) {
            binding.cardPhoto2.setVisibility(View.VISIBLE);
            Glide.with(this).load(selectedPhotoUris.get(1))
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop().into(binding.ivPhoto2);
        } else {
            binding.cardPhoto2.setVisibility(View.GONE);
        }

        if (count >= 3) {
            binding.cardPhoto3.setVisibility(View.VISIBLE);
            Glide.with(this).load(selectedPhotoUris.get(2))
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop().into(binding.ivPhoto3);
        } else {
            binding.cardPhoto3.setVisibility(View.GONE);
        }
    }

    private void populateEditDataIfAny() {
        if (editRoom == null) return;
        binding.tvHeaderTitle.setText("Chỉnh Sửa Tin Đăng");
        binding.btnSubmitPost.setText("LƯU CẬP NHẬT TIN");
        if (editRoom.getTitle() != null) {
            binding.etPostTitle.setText(editRoom.getTitle());
        }
        if (editRoom.getRoomCode() != null) {
            binding.etRoomCode.setText(editRoom.getRoomCode());
        }
        if (editRoom.getBuildingName() != null) {
            binding.etBuildingName.setText(editRoom.getBuildingName());
        }
        if (editRoom.getAddress() != null) {
            binding.etAddress.setText(editRoom.getAddress());
        }
        if (editRoom.getPrice() > 0) {
            binding.etMonthlyPrice.setText(String.valueOf((long) editRoom.getPrice()));
        }
        if (editRoom.getDeposit() > 0) {
            binding.etDepositPrice.setText(String.valueOf((long) editRoom.getDeposit()));
        }
        if (editRoom.getArea() > 0) {
            binding.etArea.setText(String.valueOf((int) editRoom.getArea()));
        }
        if (editRoom.getFloor() != null) {
            binding.etFloor.setText(editRoom.getFloor());
        }
        if (editRoom.getCapacity() != null) {
            binding.etCapacity.setText(editRoom.getCapacity());
        }
        if (editRoom.getElectricityPrice() != null) {
            binding.etElectricPrice.setText(editRoom.getElectricityPrice().replaceAll("[^0-9]", ""));
        }
        if (editRoom.getWaterPrice() != null) {
            binding.etWaterPrice.setText(editRoom.getWaterPrice().replaceAll("[^0-9]", ""));
        }
        if (editRoom.getServiceFee() != null) {
            binding.etInternetPrice.setText(editRoom.getServiceFee().replaceAll("[^0-9]", ""));
        }
        if (editRoom.getDescription() != null) {
            binding.etDescription.setText(editRoom.getDescription());
        }
        selectedPhotoUris.clear();
        List<String> existingGallery = editRoom.getResolvedImages();
        for (String imgStr : existingGallery) {
            if (imgStr == null || imgStr.trim().isEmpty()) continue;
            String trimmed = imgStr.trim();
            if (CloudinaryHelper.isRemoteUrl(trimmed)) {
                selectedPhotoUris.add(Uri.parse(trimmed));
            } else if (trimmed.startsWith("file://") && !trimmed.startsWith("file:///android_asset/")) {
                try {
                    String path = Uri.parse(trimmed).getPath();
                    if (path != null && new File(path).exists()) {
                        selectedPhotoUris.add(Uri.parse(trimmed));
                    }
                } catch (Exception ignored) {}
            }
        }
        updatePhotoCards();
        if (editRoom.getDistanceInfo() != null) {
            binding.tvUniversityDist.setText(editRoom.getDistanceInfo());
        }
        if (editRoom.getLatitude() > 0 && editRoom.getLongitude() > 0) {
            viewModel.setCoordinates(editRoom.getLatitude(), editRoom.getLongitude());
        }
        if (editRoom.getAmenities() != null) {
            for (int i = 0; i < binding.chipGroupAmenities.getChildCount(); i++) {
                View child = binding.chipGroupAmenities.getChildAt(i);
                if (child instanceof Chip) {
                    Chip chip = (Chip) child;
                    String chipName = chip.getText().toString().toLowerCase();
                    for (String a : editRoom.getAmenities()) {
                        if (chipName.contains(a.toLowerCase())) {
                            chip.setChecked(true);
                            break;
                        }
                    }
                }
            }
        }
    }

    private void initViews() {
        NavController navController = Navigation.findNavController(requireView());

        // 1. Header & Điều hướng quay lại
        binding.btnBack.setOnClickListener(v -> navController.popBackStack());

        // Quan sát kết quả chọn vị trí từ MapSearchFragment
        if (navController.getCurrentBackStackEntry() != null) {
            navController.getCurrentBackStackEntry().getSavedStateHandle().<String>getLiveData("picked_address")
                    .observe(getViewLifecycleOwner(), addr -> {
                        if (addr != null && !addr.isEmpty() && binding != null) {
                            Double lat = navController.getCurrentBackStackEntry().getSavedStateHandle().get("picked_lat");
                            Double lng = navController.getCurrentBackStackEntry().getSavedStateHandle().get("picked_lng");
                            applySelectedLocation(addr, lat != null ? lat : 20.9984, lng != null ? lng : 105.8698);
                            Toast.makeText(requireContext(), "Đã cập nhật vị trí bản đồ & trường gần nhất!", Toast.LENGTH_SHORT).show();
                        }
                    });
        }

        binding.btnPostingRules.setOnClickListener(v -> {
            RentHubDialog.builder(requireContext())
                    .setTheme(RentHubDialog.THEME_PRIMARY)
                    .setIcon("📜")
                    .setTitle("Quy định đăng tin RentHub")
                    .setSubtitle("Để đảm bảo tin đăng được duyệt nhanh và tiếp cận tối đa sinh viên:")
                    .addInfoRow("Hình ảnh", "Chụp rõ nét, không chèn watermark số điện thoại đè ảnh")
                    .addInfoRow("Giá cả", "Minh bạch tiền điện, nước, cọc, không ẩn phí phát sinh")
                    .addInfoRow("Chính chủ", "Tin đăng được xác minh với huy hiệu tín nhiệm")
                    .setPrimaryButton("Đã hiểu", null)
                    .show();
        });

        // 2. Section 1: Quản lý Ảnh phòng thực tế từ Gallery
        binding.btnDeletePhoto1.setOnClickListener(v -> {
            if (!selectedPhotoUris.isEmpty()) {
                selectedPhotoUris.remove(0);
                updatePhotoCards();
                Toast.makeText(requireContext(), "Đã xóa ảnh bìa", Toast.LENGTH_SHORT).show();
            } else {
                binding.cardPhoto1.setVisibility(View.GONE);
            }
        });
        binding.btnDeletePhoto2.setOnClickListener(v -> {
            if (selectedPhotoUris.size() > 1) {
                selectedPhotoUris.remove(1);
                updatePhotoCards();
                Toast.makeText(requireContext(), "Đã xóa ảnh góc học tập", Toast.LENGTH_SHORT).show();
            } else {
                binding.cardPhoto2.setVisibility(View.GONE);
            }
        });
        binding.btnDeletePhoto3.setOnClickListener(v -> {
            if (selectedPhotoUris.size() > 2) {
                selectedPhotoUris.remove(2);
                updatePhotoCards();
                Toast.makeText(requireContext(), "Đã xóa ảnh nhà vệ sinh", Toast.LENGTH_SHORT).show();
            } else {
                binding.cardPhoto3.setVisibility(View.GONE);
            }
        });

        binding.btnAddPhotoSlot.setOnClickListener(v -> {
            try {
                galleryLauncher.launch("image/*");
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Không thể mở thư viện ảnh", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. Section 2: Tiêu đề & Bộ đếm ký tự
        binding.etPostTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int len = s != null ? s.length() : 0;
                binding.tvTitleCounter.setText(len + "/100");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 4. Chọn loại phòng (Category)
        setupCategorySelection();

        // 5. Chọn trường ĐH gần nhất & gợi ý
        binding.cardSelectUniversity.setOnClickListener(v -> showUniversityPicker());

        binding.chipUnivHust.setOnClickListener(v -> {
            viewModel.setUniversity("ĐH Bách Khoa Hà Nội (HUST)", "Khoảng cách ~1.8km (7 phút xe máy)");
            binding.tvUniversityName.setText("ĐH Bách Khoa Hà Nội (HUST)");
            binding.tvUniversityDist.setText("Khoảng cách ~1.8km (7 phút xe máy)");
        });

        binding.chipUnivNeu.setOnClickListener(v -> {
            viewModel.setUniversity("ĐH Kinh tế Quốc dân (NEU)", "Khoảng cách ~2.0km (8 phút xe máy)");
            binding.tvUniversityName.setText("ĐH Kinh tế Quốc dân (NEU)");
            binding.tvUniversityDist.setText("Khoảng cách ~2.0km (8 phút xe máy)");
        });

        binding.chipUnivHou.setOnClickListener(v -> {
            viewModel.setUniversity("Viện ĐH Mở Hà Nội (HOU)", "Khoảng cách ~1.5km (5 phút xe máy)");
            binding.tvUniversityName.setText("Viện ĐH Mở Hà Nội (HOU)");
            binding.tvUniversityDist.setText("Khoảng cách ~1.5km (5 phút xe máy)");
        });

        // Tự động nhận diện trường gần nhất và tọa độ khi nhập địa chỉ
        binding.etAddress.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s != null ? s.toString().trim() : "";
                if (text.isEmpty()) {
                    binding.ivCoordsStatus.setImageResource(R.drawable.ic_location_pin);
                    binding.ivCoordsStatus.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.text_hint)));
                    binding.tvCoordsStatus.setText("Chưa định vị tọa độ (Nhập địa chỉ hoặc Ghim bản đồ)");
                    binding.tvCoordsStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_hint));

                    binding.tvUniversityName.setText("Chưa xác định trường gần nhất");
                    binding.tvUniversityDist.setText("Nhập địa chỉ hoặc ghim bản đồ để tự động quét");
                    return;
                }

                double lat = 0;
                double lng = 0;
                String lower = text.toLowerCase();
                if (lower.contains("vĩnh tuy") || lower.contains("minh khai") || lower.contains("lạc trung") || lower.contains("hubt")) {
                    lat = 20.9984;
                    lng = 105.8698;
                } else if (lower.contains("bách khoa") || lower.contains("đại cồ việt") || lower.contains("tạ quang bửu")) {
                    lat = 21.0050;
                    lng = 105.8430;
                } else if (lower.contains("kinh tế") || lower.contains("giải phóng") || lower.contains("trần đại nghĩa") || lower.contains("neu")) {
                    lat = 20.9970;
                    lng = 105.8420;
                } else if (lower.contains("cầu giấy") || lower.contains("xuân thủy") || lower.contains("quốc gia")) {
                    lat = 21.0333;
                    lng = 105.7940;
                } else if (lower.contains("thanh xuân") || lower.contains("nguyễn trãi")) {
                    lat = 20.9930;
                    lng = 105.8080;
                }

                if (lat == 0 && lng == 0) {
                    binding.ivCoordsStatus.setImageResource(R.drawable.ic_location_pin);
                    binding.ivCoordsStatus.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.text_hint)));
                    binding.tvCoordsStatus.setText("Chưa có tọa độ tự động (Bấm Ghim bản đồ để chọn chính xác)");
                    binding.tvCoordsStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_hint));
                    return;
                }

                binding.ivCoordsStatus.setImageResource(R.drawable.ic_verified);
                binding.ivCoordsStatus.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.status_available)));
                binding.tvCoordsStatus.setText(String.format(Locale.getDefault(), "Tọa độ: %.4f, %.4f (Tự động quét)", lat, lng));
                binding.tvCoordsStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_available));

                AppUtils.UniversityInfo uni = AppUtils.getNearestUniversity(lat, lng);
                binding.tvUniversityName.setText(uni.getName());
                binding.tvUniversityDist.setText(uni.getDistanceFormatted());
                viewModel.setUniversity(uni.getName(), uni.getDistanceFormatted());
                viewModel.setCoordinates(lat, lng);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Mở Bản đồ trực quan ghim vị trí như bên Tenant
        binding.btnPinMap.setOnClickListener(v -> {
            try {
                Bundle args = new Bundle();
                String addr = binding.etAddress.getText() != null ? binding.etAddress.getText().toString().trim() : "";
                args.putString(MapSearchFragment.ARG_KEYWORD, !addr.isEmpty() ? addr : "vĩnh tuy");
                args.putBoolean(MapSearchFragment.ARG_NEARBY_ROOMS_MODE, false);
                args.putBoolean(MapSearchFragment.ARG_IS_LOCATION_PICKER, true);
                navController.navigate(R.id.action_post_to_map, args);
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Không thể mở bản đồ", Toast.LENGTH_SHORT).show();
            }
        });

        // 6. Section 3: Giá thuê & Chuyển đổi thành chữ
        binding.etMonthlyPrice.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s != null && s.length() > 0) {
                    try {
                        String clean = s.toString().replaceAll("[^0-9]", "");
                        if (!clean.isEmpty()) {
                            double p = Double.parseDouble(clean);
                            viewModel.updatePrice(p);
                        }
                    } catch (Exception ignored) {}
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 7. Section 4: Tiện ích phòng
        setupAmenitiesChips();

        // 8. Section 5: Switches quy định
        binding.switchPets.setOnCheckedChangeListener((btn, isChecked) -> viewModel.setPetAllowed(isChecked));
        binding.switchDigitalContract.setOnCheckedChangeListener((btn, isChecked) -> viewModel.setDigitalContract(isChecked));

        // 9. Sticky Action Bar: Xem trước & Xác nhận đăng
        binding.btnPreview.setOnClickListener(v -> showPreviewDialog());

        binding.btnSubmitPost.setOnClickListener(v -> {
            if (getContext() == null) return;
            if (!com.project.homefinder.core.util.NetworkMonitor.isNetworkAvailable(requireContext())) {
                com.project.homefinder.core.util.RentHubDialog.showNoInternet(requireContext(), () -> {
                    if (binding != null) binding.btnSubmitPost.performClick();
                });
                return;
            }
            String title = binding.etPostTitle.getText().toString();
            String roomCode = binding.etRoomCode.getText().toString();
            String buildingName = binding.etBuildingName.getText().toString();
            String address = binding.etAddress.getText().toString();
            String priceStr = binding.etMonthlyPrice.getText().toString().replaceAll("[^0-9]", "");
            double price = priceStr.isEmpty() ? 0 : Double.parseDouble(priceStr);
            String depositStr = binding.etDepositPrice.getText().toString().replaceAll("[^0-9]", "");
            double deposit = depositStr.isEmpty() ? 0 : Double.parseDouble(depositStr);
            String areaStr = binding.etArea.getText().toString().replaceAll("[^0-9]", "");
            double area = areaStr.isEmpty() ? 0 : Double.parseDouble(areaStr);
            String floor = binding.etFloor.getText().toString();
            String capacity = binding.etCapacity.getText().toString();
            String desc = binding.etDescription.getText().toString();

            String elecStr = binding.etElectricPrice.getText().toString().trim();
            String waterStr = binding.etWaterPrice.getText().toString().trim();
            String netStr = binding.etInternetPrice.getText().toString().trim();
            viewModel.setUtilities(
                    elecStr.isEmpty() ? "" : (elecStr.contains("đ") ? elecStr : elecStr + " đ/kWh"),
                    waterStr.isEmpty() ? "" : (waterStr.contains("đ") ? waterStr : waterStr + " đ/khối"),
                    netStr.isEmpty() ? "" : (netStr.contains("đ") ? netStr : netStr + " đ/tháng")
            );

            // Lọc các URI ảnh đã chọn (cả file:// nội bộ lẫn content://)
            List<Uri> photosToUpload = new ArrayList<>(selectedPhotoUris);

            // Phân loại: ảnh đã là URL công khai http(s) thì giữ nguyên,
            // chỉ upload các ảnh local (file:// / content://) lên Cloudinary.
            List<String> alreadyOnlineUrls = new ArrayList<>();
            List<Uri> localUrisToUpload = new ArrayList<>();
            for (Uri u : photosToUpload) {
                if (u != null) {
                    String s = u.toString();
                    if (CloudinaryHelper.isRemoteUrl(s)) {
                        if (!alreadyOnlineUrls.contains(s)) alreadyOnlineUrls.add(s);
                    } else {
                        localUrisToUpload.add(u);
                    }
                }
            }

            if (localUrisToUpload.isEmpty()) {
                // Không có ảnh mới cần upload → đăng bài ngay
                viewModel.submitPost(title, roomCode, buildingName, address, price, deposit, area, floor, capacity, desc, editRoom, alreadyOnlineUrls);
                return;
            }

            // Hiện hộp thoại loading trong khi upload ảnh lên Cloudinary (field để dismiss trong onDestroyView)
            dismissUploadDialog();
            uploadDialog = new android.app.ProgressDialog(requireContext());
            uploadDialog.setTitle("Đang tải ảnh lên...");
            uploadDialog.setMessage("Vui lòng chờ, đang tải " + localUrisToUpload.size() + " ảnh lên Cloudinary.");
            uploadDialog.setProgressStyle(android.app.ProgressDialog.STYLE_HORIZONTAL);
            uploadDialog.setMax(localUrisToUpload.size());
            uploadDialog.setCancelable(false);
            uploadDialog.show();

            binding.btnSubmitPost.setEnabled(false);

            final int totalToUpload = localUrisToUpload.size();
            // Giữ đúng thứ tự ảnh người dùng chọn (ảnh bìa = ảnh đầu tiên)
            final String[] uploadedByIndex = new String[totalToUpload];
            final java.util.concurrent.atomic.AtomicInteger doneCount = new java.util.concurrent.atomic.AtomicInteger(0);
            final java.util.concurrent.atomic.AtomicInteger errorCount = new java.util.concurrent.atomic.AtomicInteger(0);
            final java.util.concurrent.atomic.AtomicBoolean submitted = new java.util.concurrent.atomic.AtomicBoolean(false);
            final int session = ++uploadSession;

            final String capturedTitle = title;
            final String capturedRoomCode = roomCode;
            final String capturedBuildingName = buildingName;
            final String capturedAddress = address;
            final double capturedPrice = price;
            final double capturedDeposit = deposit;
            final double capturedArea = area;
            final String capturedFloor = floor;
            final String capturedCapacity = capacity;
            final String capturedDesc = desc;
            final Room capturedEditRoom = editRoom;
            final List<String> capturedOnlineUrls = new ArrayList<>(alreadyOnlineUrls);

            for (int i = 0; i < totalToUpload; i++) {
                final int index = i;
                // Callback của CloudinaryHelper luôn chạy trên main thread và chỉ bắn một lần
                CloudinaryHelper.uploadImage(localUrisToUpload.get(i), new CloudinaryHelper.UploadListener() {
                    @Override
                    public void onSuccess(String imageUrl) {
                        uploadedByIndex[index] = imageUrl;
                        onOneUploadFinished();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        errorCount.incrementAndGet();
                        android.content.Context ctx = getContext();
                        if (ctx != null && session == uploadSession) {
                            Toast.makeText(ctx, "Lỗi upload ảnh: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                        onOneUploadFinished();
                    }

                    private void onOneUploadFinished() {
                        int done = doneCount.incrementAndGet();
                        if (uploadDialog != null && uploadDialog.isShowing() && session == uploadSession) {
                            uploadDialog.setProgress(done);
                        }
                        if (done < totalToUpload || !submitted.compareAndSet(false, true)) return;

                        List<String> finalUrls = new ArrayList<>(capturedOnlineUrls);
                        for (String u : uploadedByIndex) {
                            if (u != null) finalUrls.add(u);
                        }
                        checkAndSubmit(session, errorCount.get(), totalToUpload, finalUrls,
                                capturedTitle, capturedRoomCode, capturedBuildingName, capturedAddress,
                                capturedPrice, capturedDeposit, capturedArea, capturedFloor,
                                capturedCapacity, capturedDesc, capturedEditRoom);
                    }
                });
            }
        });
    }

    private void initObservers() {
        viewModel.priceInWords.observe(getViewLifecycleOwner(), words -> {
            if (words != null && binding != null) {
                binding.tvPriceInWords.setText(words);
            }
        });

        viewModel.photoCount.observe(getViewLifecycleOwner(), count -> {
            if (count != null && binding != null) {
                binding.tvPhotoCounter.setText(getString(R.string.landlord_post_photos_count, count));
            }
        });

        viewModel.amenities.observe(getViewLifecycleOwner(), list -> {
            if (list != null && binding != null) {
                binding.tvAmenitiesHeader.setText(getString(R.string.landlord_post_amenities_label, list.size()));
            }
        });

        viewModel.postSuccessEvent.observe(getViewLifecycleOwner(), message -> {
            if (message != null) {
                String successTitle = editRoom != null ? "Cập nhật tin thành công!" : "Đăng tin thành công!";
                String bName = binding != null ? binding.etBuildingName.getText().toString().trim() : "";
                if (bName.isEmpty() && binding != null) {
                    bName = binding.etAddress.getText().toString().trim();
                }
                if (bName.isEmpty()) bName = "Cơ sở RentHub";

                RentHubDialog.builder(requireContext())
                        .setTheme(RentHubDialog.THEME_SUCCESS)
                        .setIcon("🎉")
                        .setTitle(successTitle)
                        .setSubtitle(message)
                        .addInfoRow("Cơ sở / Tòa nhà", bName)
                        .addInfoRow("Trạng thái duyệt", editRoom != null ? "Đã cập nhật lên Firebase" : "Chờ Admin kiểm duyệt")
                        .setPrimaryButton("Quản lý danh sách phòng", dialog -> {
                            NavController navController = Navigation.findNavController(requireView());
                            navController.popBackStack();
                        })
                        .show();
            }
        });

        viewModel.errorMessage.observe(getViewLifecycleOwner(), err -> {
            if (err != null && !err.isEmpty()) {
                Toast.makeText(requireContext(), err, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupCategorySelection() {
        binding.chipCatPhongTro.setOnClickListener(v -> selectCategoryChip(Room.CAT_PHONG_TRO, binding.chipCatPhongTro));
        binding.chipCatChungCuMini.setOnClickListener(v -> selectCategoryChip(Room.CAT_CHUNG_CU_MINI, binding.chipCatChungCuMini));
        binding.chipCatCanHo.setOnClickListener(v -> selectCategoryChip(Room.CAT_CAN_HO, binding.chipCatCanHo));
        binding.chipCatOGhep.setOnClickListener(v -> selectCategoryChip(Room.CAT_O_GHEP, binding.chipCatOGhep));
    }

    private void selectCategoryChip(String cat, MaterialButton selectedBtn) {
        viewModel.setCategory(cat);
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
        int surfaceContainer = ContextCompat.getColor(requireContext(), R.color.surface_container);
        int white = ContextCompat.getColor(requireContext(), R.color.white);
        int textSecondary = ContextCompat.getColor(requireContext(), R.color.text_secondary);

        MaterialButton[] buttons = {
                binding.chipCatPhongTro,
                binding.chipCatChungCuMini,
                binding.chipCatCanHo,
                binding.chipCatOGhep
        };

        for (MaterialButton btn : buttons) {
            boolean isSelected = (btn == selectedBtn);
            btn.setBackgroundTintList(ColorStateList.valueOf(isSelected ? primaryColor : surfaceContainer));
            btn.setTextColor(isSelected ? white : textSecondary);
            if (isSelected) {
                btn.setIconResource(R.drawable.ic_done);
                btn.setIconTint(ColorStateList.valueOf(white));
            } else {
                btn.setIcon(null);
            }
        }
    }

    private void setupAmenitiesChips() {
        for (int i = 0; i < binding.chipGroupAmenities.getChildCount(); i++) {
            View child = binding.chipGroupAmenities.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    viewModel.toggleAmenity(chip.getText().toString(), isChecked);
                });
            }
        }

        binding.btnSelectAllAmenities.setOnClickListener(v -> {
            for (int i = 0; i < binding.chipGroupAmenities.getChildCount(); i++) {
                View child = binding.chipGroupAmenities.getChildAt(i);
                if (child instanceof Chip) {
                    ((Chip) child).setChecked(true);
                }
            }
            Toast.makeText(requireContext(), "Đã chọn toàn bộ 10 tiện ích", Toast.LENGTH_SHORT).show();
        });
    }

    private void showUniversityPicker() {
        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("🎓")
                .setTitle("Chọn trường Đại học lân cận")
                .setSubtitle("Bấm vào các nút gợi ý (HUST, NEU, HOU) bên dưới hoặc ghim bản đồ để tính khoảng cách chính xác:")
                .addInfoRow("HUBT", "ĐH Kinh doanh & Công nghệ")
                .addInfoRow("HUST", "ĐH Bách Khoa Hà Nội")
                .addInfoRow("NEU", "ĐH Kinh tế Quốc dân")
                .addInfoRow("HOU", "Viện ĐH Mở Hà Nội")
                .setPrimaryButton("Đóng", null)
                .show();
    }

    private void showPreviewDialog() {
        String title = binding.etPostTitle.getText().toString();
        String roomCode = binding.etRoomCode.getText().toString().trim();
        String buildingName = binding.etBuildingName.getText().toString().trim();
        String price = binding.etMonthlyPrice.getText().toString();
        String address = binding.etAddress.getText().toString();

        RentHubDialog.builder(requireContext())
                .setTheme(RentHubDialog.THEME_PRIMARY)
                .setIcon("👁️")
                .setTitle("Xem trước tin đăng")
                .setSubtitle(title)
                .addInfoRow("Mã phòng", !roomCode.isEmpty() ? roomCode : "(Tự sinh theo tầng)")
                .addInfoRow("Tòa nhà / Cơ sở", !buildingName.isEmpty() ? buildingName : "(Theo tên đường phố)")
                .addInfoRow("Giá thuê", price + " đ/tháng")
                .addInfoRow("Địa chỉ", address)
                .addInfoRow("Điện / Nước", binding.etElectricPrice.getText() + " đ / " + binding.etWaterPrice.getText() + " đ")
                .addInfoRow("Hợp đồng", binding.switchDigitalContract.isChecked() ? "Hợp đồng online RentHub" : "Thỏa thuận riêng")
                .setPrimaryButton("Đóng xem trước", null)
                .show();
    }

    /**
     * Được gọi đúng một lần sau khi toàn bộ ảnh đã xử lý xong (thành công hoặc lỗi) → đăng bài lên Firestore.
     * Chạy trên main thread (CloudinaryHelper đảm bảo), mọi truy cập UI đều kiểm tra fragment còn gắn.
     */
    private void checkAndSubmit(int session, int errors, int total, List<String> finalUrls,
                                String title, String roomCode, String buildingName, String address,
                                double price, double deposit, double area, String floor,
                                String capacity, String desc, Room capturedEditRoom) {
        boolean uiAlive = isAdded() && binding != null && session == uploadSession;
        if (session == uploadSession) dismissUploadDialog();
        if (uiAlive) binding.btnSubmitPost.setEnabled(true);
        android.content.Context ctx = getContext();

        if (finalUrls.isEmpty() && errors > 0) {
            // Không còn ảnh hợp lệ nào (toàn bộ ảnh mới lỗi và không có ảnh online cũ)
            if (uiAlive && ctx != null) {
                Toast.makeText(ctx,
                        "Không thể tải ảnh lên Cloudinary. Vui lòng kiểm tra kết nối mạng và thử lại.",
                        Toast.LENGTH_LONG).show();
            }
            return;
        }

        if (errors > 0 && uiAlive && ctx != null) {
            Toast.makeText(ctx,
                    errors + " ảnh không tải được, " + (total - errors) + " ảnh tải thành công. Tiến hành đăng tin với ảnh đã upload.",
                    Toast.LENGTH_SHORT).show();
        }

        // Gửi bài đăng lên Firestore với danh sách HTTPS URL thực (đúng thứ tự người dùng chọn)
        if (viewModel != null) {
            viewModel.submitPost(title, roomCode, buildingName, address, price, deposit, area, floor, capacity, desc, capturedEditRoom, finalUrls);
        }
    }

    private void dismissUploadDialog() {
        if (uploadDialog != null) {
            try {
                if (uploadDialog.isShowing()) uploadDialog.dismiss();
            } catch (Exception ignored) {
                // Window đã bị detach
            }
            uploadDialog = null;
        }
    }

    @Override
    public void onDestroyView() {
        dismissUploadDialog();
        uploadSession++; // Vô hiệu hóa cập nhật UI từ các callback upload còn treo
        super.onDestroyView();
        binding = null;
    }
}
