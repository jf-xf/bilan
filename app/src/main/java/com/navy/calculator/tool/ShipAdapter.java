package com.navy.calculator.tool;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ShipAdapter extends RecyclerView.Adapter<ShipAdapter.ShipViewHolder> {
    private List<ShipData> shipDataList;
    private DatabaseHelper databaseHelper;
    private OnDataChangeListener dataChangeListener;

    public interface OnDataChangeListener {
        void onDataChanged();
    }

    // 将接口移到外部类级别
    interface PlaneSelectionListener {
        void onPlaneSelected(String planeName);
    }

    interface ValueChangeListener {
        void onValueChanged(double value);
    }

    public ShipAdapter(List<ShipData> shipDataList, DatabaseHelper databaseHelper, OnDataChangeListener listener) {
        this.shipDataList = shipDataList;
        this.databaseHelper = databaseHelper;
        this.dataChangeListener = listener;
    }

    @Override
    public ShipViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ship, parent, false);
        return new ShipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ShipViewHolder holder, int position) {
        ShipData data = shipDataList.get(position);
        holder.bind(data, position);
    }

    @Override
    public int getItemCount() {
        return shipDataList.size();
    }

    public class ShipViewHolder extends RecyclerView.ViewHolder {
        private Spinner spinnerType, spinnerShip, spinnerAffection, spinnerAxis;
        private EditText editLevel, editReload, editBuff1Value, editBuff2Value, editCat1Value, editCat2Value;
        private Spinner spinnerBuff1Type, spinnerBuff2Type, spinnerCat1Type, spinnerCat2Type;
        private Spinner spinnerPlane1, spinnerPlane2, spinnerPlane3, spinnerMainGun;
        private TextView textDisplayTime, textActualTime, textResult;
        private LinearLayout layoutPlanes, layoutMainGun;
        private LinearLayout layoutSlot1, layoutSlot2, layoutSlot3;

        public ShipViewHolder(View itemView) {
            super(itemView);

            // 初始化所有视图
            spinnerType = itemView.findViewById(R.id.spinner_type);
            spinnerShip = itemView.findViewById(R.id.spinner_ship);
            spinnerAffection = itemView.findViewById(R.id.spinner_affection);
            spinnerAxis = itemView.findViewById(R.id.spinner_axis);

            editLevel = itemView.findViewById(R.id.edit_level);
            editReload = itemView.findViewById(R.id.edit_reload);
            editBuff1Value = itemView.findViewById(R.id.edit_buff1_value);
            editBuff2Value = itemView.findViewById(R.id.edit_buff2_value);
            editCat1Value = itemView.findViewById(R.id.edit_cat1_value);
            editCat2Value = itemView.findViewById(R.id.edit_cat2_value);

            spinnerBuff1Type = itemView.findViewById(R.id.spinner_buff1_type);
            spinnerBuff2Type = itemView.findViewById(R.id.spinner_buff2_type);
            spinnerCat1Type = itemView.findViewById(R.id.spinner_cat1_type);
            spinnerCat2Type = itemView.findViewById(R.id.spinner_cat2_type);

            spinnerPlane1 = itemView.findViewById(R.id.spinner_plane1);
            spinnerPlane2 = itemView.findViewById(R.id.spinner_plane2);
            spinnerPlane3 = itemView.findViewById(R.id.spinner_plane3);
            spinnerMainGun = itemView.findViewById(R.id.spinner_main_gun);

            textDisplayTime = itemView.findViewById(R.id.text_display_time);
            textActualTime = itemView.findViewById(R.id.text_actual_time);
            textResult = itemView.findViewById(R.id.text_result);

            layoutPlanes = itemView.findViewById(R.id.layout_planes);
            layoutMainGun = itemView.findViewById(R.id.layout_main_gun);

            layoutSlot1 = itemView.findViewById(R.id.layout_slot1);
            layoutSlot2 = itemView.findViewById(R.id.layout_slot2);
            layoutSlot3 = itemView.findViewById(R.id.layout_slot3);
        }

        public void bind(ShipData data, int position) {
            // 设置类型选择监听
            ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(
                    itemView.getContext(), R.array.ship_types, android.R.layout.simple_spinner_item);
            typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerType.setAdapter(typeAdapter);

            // 设置好感选择
            ArrayAdapter<CharSequence> affectionAdapter = ArrayAdapter.createFromResource(
                    itemView.getContext(), R.array.affection_levels, android.R.layout.simple_spinner_item);
            affectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerAffection.setAdapter(affectionAdapter);

            // 设置轴选择
            ArrayAdapter<CharSequence> axisAdapter = ArrayAdapter.createFromResource(
                    itemView.getContext(), R.array.axis_types, android.R.layout.simple_spinner_item);
            axisAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerAxis.setAdapter(axisAdapter);

            // 设置Buff类型选择
            ArrayAdapter<CharSequence> buffAdapter = ArrayAdapter.createFromResource(
                    itemView.getContext(), R.array.buff_types, android.R.layout.simple_spinner_item);
            buffAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerBuff1Type.setAdapter(buffAdapter);
            spinnerBuff2Type.setAdapter(buffAdapter);

            // 设置猫类型选择
            ArrayAdapter<CharSequence> catAdapter = ArrayAdapter.createFromResource(
                    itemView.getContext(), R.array.cat_types, android.R.layout.simple_spinner_item);
            catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCat1Type.setAdapter(catAdapter);
            spinnerCat2Type.setAdapter(catAdapter);

            // 设置当前值
            setSpinnerSelection(spinnerType, data.shipType);
            setSpinnerSelection(spinnerAffection, data.affection);
            setSpinnerSelection(spinnerAxis, data.axis);

            editLevel.setText(String.valueOf(data.level));
            editReload.setText(String.valueOf(data.reload));

            // 初始化船列表
            updateShipList(data.shipType);

            // 类型选择监听
            spinnerType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    String selectedType = parent.getItemAtPosition(pos).toString();
                    data.shipType = selectedType;
                    updateShipList(selectedType);
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            // 船选择监听
            spinnerShip.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    if (pos > 0) {
                        String selectedShip = parent.getItemAtPosition(pos).toString();
                        data.shipName = selectedShip;
                        updateReloadValue(data);
                        updateEquipmentForShip(selectedShip);
                    }
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            // 等级输入监听
            editLevel.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    try {
                        data.level = Integer.parseInt(editLevel.getText().toString());
                        updateReloadValue(data);
                        dataChangeListener.onDataChanged();
                    } catch (NumberFormatException e) {
                        data.level = 1;
                    }
                }
            });

            // 装填输入监听
            editReload.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    try {
                        data.reload = Double.parseDouble(editReload.getText().toString());
                        dataChangeListener.onDataChanged();
                    } catch (NumberFormatException e) {
                        data.reload = 0;
                    }
                }
            });

            // 好感选择监听
            spinnerAffection.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    data.affection = parent.getItemAtPosition(pos).toString();
                    updateReloadValue(data);
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            // 轴选择监听
            spinnerAxis.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    data.axis = parent.getItemAtPosition(pos).toString();
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            // 舰载机选择监听
            setupPlaneSpinnerListener(spinnerPlane1, planeName -> data.plane1 = planeName);
            setupPlaneSpinnerListener(spinnerPlane2, planeName -> data.plane2 = planeName);
            setupPlaneSpinnerListener(spinnerPlane3, planeName -> data.plane3 = planeName);

            // 主炮选择监听
            spinnerMainGun.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    if (pos > 0) {
                        data.mainGun = parent.getItemAtPosition(pos).toString();
                    }
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            // Buff和猫的输入监听
            setupValueEditTextListener(editBuff1Value, value -> data.buff1Value = value);
            setupValueEditTextListener(editBuff2Value, value -> data.buff2Value = value);
            setupValueEditTextListener(editCat1Value, value -> data.cat1Value = value);
            setupValueEditTextListener(editCat2Value, value -> data.cat2Value = value);

            // Buff类型选择监听
            spinnerBuff1Type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    data.buff1Type = parent.getItemAtPosition(pos).toString();
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            spinnerBuff2Type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    data.buff2Type = parent.getItemAtPosition(pos).toString();
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            // 猫类型选择监听
            spinnerCat1Type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    data.cat1Type = parent.getItemAtPosition(pos).toString();
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            spinnerCat2Type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    data.cat2Type = parent.getItemAtPosition(pos).toString();
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            // 初始化显示时间和结果
            textDisplayTime.setText(String.format("%.1f", data.displayTime));
            textActualTime.setText(String.format("%.1f", data.actualTime));
            textResult.setText(String.format("%.1f", data.result));
        }

        private void setupPlaneSpinnerListener(Spinner spinner, PlaneSelectionListener listener) {
            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    if (pos > 0) {
                        listener.onPlaneSelected(parent.getItemAtPosition(pos).toString());
                    }
                    dataChangeListener.onDataChanged();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        private void setupValueEditTextListener(EditText editText, ValueChangeListener listener) {
            editText.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    try {
                        double value = Double.parseDouble(editText.getText().toString());
                        listener.onValueChanged(value);
                    } catch (NumberFormatException e) {
                        listener.onValueChanged(0);
                    }
                    dataChangeListener.onDataChanged();
                }
            });
        }

        private void setSpinnerSelection(Spinner spinner, String value) {
            for (int i = 0; i < spinner.getCount(); i++) {
                if (spinner.getItemAtPosition(i).toString().equals(value)) {
                    spinner.setSelection(i);
                    break;
                }
            }
        }

        private void updateShipList(String shipType) {
            List<String> ships = databaseHelper.getShipsByType(shipType);

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    itemView.getContext(), android.R.layout.simple_spinner_item, ships);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerShip.setAdapter(adapter);

            // 如果有船，选择第一个
            if (!ships.isEmpty()) {
                spinnerShip.setSelection(0);
            }
        }

        private void updateReloadValue(ShipData data) {
            if (data.shipName != null && !data.shipName.isEmpty()) {
                double reload = databaseHelper.calculateReload(data.shipName, data.level, data.affection);
                data.reload = reload;
                editReload.setText(String.format("%.1f", reload));
            }
        }

        private void updateEquipmentForShip(String shipName) {
            DatabaseHelper.ShipSlotInfo slotInfo = databaseHelper.getShipSlotInfo(shipName);
            if (slotInfo != null) {
                updateEquipmentLayout(slotInfo);
            }
        }

        private void updateEquipmentLayout(DatabaseHelper.ShipSlotInfo slotInfo) {
            // 重置所有槽位
            layoutSlot1.setVisibility(View.GONE);
            layoutSlot2.setVisibility(View.GONE);
            layoutSlot3.setVisibility(View.GONE);
            layoutMainGun.setVisibility(View.GONE);

            // 根据船类型和槽位信息更新布局
            switch (slotInfo.shipType) {
                case "航":
                    setupAircraftCarrierSlots(slotInfo);
                    break;
                case "战":
                    setupBattleshipSlots(slotInfo);
                    break;
                case "航战":
                    setupAviationBattleshipSlots(slotInfo);
                    break;
            }
        }

        private void setupAircraftCarrierSlots(DatabaseHelper.ShipSlotInfo slotInfo) {
            // 设置航母的舰载机槽位
            int visibleSlots = 0;

            if (slotInfo.slot1Type != null && slotInfo.slot1Count > 0) {
                setupSlot(layoutSlot1, spinnerPlane1, slotInfo.slot1Type, "槽位1");
                visibleSlots++;
            }

            if (slotInfo.slot2Type != null && slotInfo.slot2Count > 0) {
                setupSlot(layoutSlot2, spinnerPlane2, slotInfo.slot2Type, "槽位2");
                visibleSlots++;
            }

            if (slotInfo.slot3Type != null && slotInfo.slot3Count > 0) {
                setupSlot(layoutSlot3, spinnerPlane3, slotInfo.slot3Type, "槽位3");
                visibleSlots++;
            }

            layoutPlanes.setVisibility(visibleSlots > 0 ? View.VISIBLE : View.GONE);
        }

        private void setupBattleshipSlots(DatabaseHelper.ShipSlotInfo slotInfo) {
            // 设置战列舰的主炮槽位
            if (slotInfo.mainGunSlots > 0) {
                layoutMainGun.setVisibility(View.VISIBLE);
                setupMainGunSpinner();
            }
        }

        private void setupAviationBattleshipSlots(DatabaseHelper.ShipSlotInfo slotInfo) {
            // 设置航战的槽位
            if (slotInfo.mainGunSlots > 0) {
                layoutMainGun.setVisibility(View.VISIBLE);
                setupMainGunSpinner();
            }

            // 航战可能有固定的舰载机槽位
            if (slotInfo.planeSlots > 0) {
                // 这里可以根据具体需求设置航战的舰载机槽位
                layoutSlot1.setVisibility(View.VISIBLE);
                setupSlot(layoutSlot1, spinnerPlane1, "舰载机", "舰载机槽位");
                layoutPlanes.setVisibility(View.VISIBLE);
            }
        }

        private void setupSlot(LinearLayout layout, Spinner spinner, String slotType, String label) {
            layout.setVisibility(View.VISIBLE);

            // 根据槽位类型设置可选的舰载机
            List<String> availablePlanes = databaseHelper.getPlanesByType(slotType);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    itemView.getContext(), android.R.layout.simple_spinner_item, availablePlanes);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
        }

        private void setupMainGunSpinner() {
            List<String> mainGuns = databaseHelper.getAllMainGuns();
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    itemView.getContext(), android.R.layout.simple_spinner_item, mainGuns);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerMainGun.setAdapter(adapter);
        }
    }
}