package com.project.homefinder.feature.landlord.rooms;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.project.homefinder.core.data.model.Room;
import com.project.homefinder.databinding.BottomSheetLandlordDuplicateRoomBinding;

import java.text.DecimalFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LandlordDuplicateRoomBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_ROOM = "arg_source_room";

    public interface OnRoomDuplicatedListener {
        void onRoomDuplicated(Room sourceRoom, String newRoomCode, String newFloor, double newArea, double newPrice);
    }

    private BottomSheetLandlordDuplicateRoomBinding binding;
    private Room sourceRoom;
    private OnRoomDuplicatedListener listener;

    public static LandlordDuplicateRoomBottomSheet newInstance(Room sourceRoom) {
        LandlordDuplicateRoomBottomSheet sheet = new LandlordDuplicateRoomBottomSheet();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ROOM, sourceRoom);
        sheet.setArguments(args);
        return sheet;
    }

    public void setOnRoomDuplicatedListener(OnRoomDuplicatedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            sourceRoom = (Room) getArguments().getSerializable(ARG_ROOM);
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(d -> {
            View sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (sheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(sheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetLandlordDuplicateRoomBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int maxFloors = 5;
        int currentFloor = 1;
        double currentArea = 25.0;

        if (sourceRoom != null) {
            String srcCode = sourceRoom.getRoomCode() != null ? sourceRoom.getRoomCode() : "P.101";
            binding.tvDuplicateSubtitle.setText("Sao chép từ " + srcCode + " • " + (sourceRoom.getAddress() != null ? sourceRoom.getAddress() : "Hà Nội"));

            // Gợi ý mã phòng tiếp theo
            binding.etNewRoomCode.setText(generateNextRoomCode(srcCode));

            maxFloors = extractMaxFloors(sourceRoom.getFloor());
            currentFloor = extractCurrentFloor(sourceRoom.getFloor());
            currentArea = sourceRoom.getArea() > 0 ? sourceRoom.getArea() : 25.0;

            binding.tvFloorLimitInfo.setText("(Tối đa tầng " + maxFloors + ")");
            binding.etNewFloor.setText(String.valueOf(currentFloor));
            binding.etNewArea.setText(String.valueOf((int) currentArea));

            DecimalFormat df = new DecimalFormat("#");
            binding.etNewPrice.setText(df.format(sourceRoom.getPrice() > 0 ? sourceRoom.getPrice() : 3200000));
        }

        final int finalMaxFloors = maxFloors;

        binding.btnCloseDuplicate.setOnClickListener(v -> dismiss());
        binding.btnCancelDuplicate.setOnClickListener(v -> dismiss());

        binding.btnSubmitDuplicate.setOnClickListener(v -> {
            String code = binding.etNewRoomCode.getText() != null ? binding.etNewRoomCode.getText().toString().trim() : "";
            String floorStr = binding.etNewFloor.getText() != null ? binding.etNewFloor.getText().toString().trim() : "";
            String areaStr = binding.etNewArea.getText() != null ? binding.etNewArea.getText().toString().trim() : "";
            String priceStr = binding.etNewPrice.getText() != null ? binding.etNewPrice.getText().toString().replaceAll("[^0-9]", "") : "";

            if (code.isEmpty()) {
                binding.etNewRoomCode.setError("Vui lòng nhập mã phòng mới");
                binding.etNewRoomCode.requestFocus();
                return;
            }

            if (!code.startsWith("P.") && !code.startsWith("p.")) {
                code = "P." + code;
            }

            int floorNum;
            if (floorStr.isEmpty()) {
                binding.etNewFloor.setError("Vui lòng nhập vị trí tầng");
                binding.etNewFloor.requestFocus();
                return;
            }
            try {
                floorNum = Integer.parseInt(floorStr);
            } catch (Exception e) {
                binding.etNewFloor.setError("Vị trí tầng không hợp lệ");
                binding.etNewFloor.requestFocus();
                return;
            }

            if (floorNum < 1) {
                binding.etNewFloor.setError("Vị trí tầng phải từ tầng 1 trở lên");
                binding.etNewFloor.requestFocus();
                return;
            }

            if (floorNum > finalMaxFloors) {
                binding.etNewFloor.setError("Vị trí tầng không được vượt quá số tầng tòa nhà (Tối đa tầng " + finalMaxFloors + ")");
                binding.etNewFloor.requestFocus();
                return;
            }

            double area;
            if (areaStr.isEmpty()) {
                binding.etNewArea.setError("Vui lòng nhập diện tích phòng");
                binding.etNewArea.requestFocus();
                return;
            }
            try {
                area = Double.parseDouble(areaStr);
            } catch (Exception e) {
                binding.etNewArea.setError("Diện tích không hợp lệ");
                binding.etNewArea.requestFocus();
                return;
            }

            if (area <= 0) {
                binding.etNewArea.setError("Diện tích phòng phải lớn hơn 0");
                binding.etNewArea.requestFocus();
                return;
            }

            double price = priceStr.isEmpty() ? (sourceRoom != null ? sourceRoom.getPrice() : 3200000) : Double.parseDouble(priceStr);

            String newFloor = "Tầng " + floorNum + " / " + finalMaxFloors;

            if (listener != null && sourceRoom != null) {
                listener.onRoomDuplicated(sourceRoom, code, newFloor, area, price);
            }
            dismiss();
        });
    }

    private int extractMaxFloors(String floorStr) {
        if (floorStr == null || floorStr.isEmpty()) return 5;
        Matcher matcher = Pattern.compile("/\\s*(\\d+)").matcher(floorStr);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (Exception ignored) {}
        }
        return 5;
    }

    private int extractCurrentFloor(String floorStr) {
        if (floorStr == null || floorStr.isEmpty()) return 1;
        Matcher matcher = Pattern.compile("(?:Tầng|tầng)?\\s*(\\d+)").matcher(floorStr);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (Exception ignored) {}
        }
        return 1;
    }

    private String generateNextRoomCode(String currentCode) {
        if (currentCode == null || currentCode.isEmpty()) return "P.102";
        try {
            String digits = currentCode.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                int num = Integer.parseInt(digits) + 1;
                return "P." + num;
            }
        } catch (Exception ignored) {}
        return "P." + (int) (100 + Math.random() * 899);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
