package com.navy.calculator.tool;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    
    // 数据库助手
    private DatabaseHelper dbHelper;
    
    // 当前配置位置（1,2,3）
    private int currentPosition = 1;
    
    // 视图引用
    private MaterialButton btnPosition1, btnPosition2, btnPosition3;
    private ImageView btnResetDefault;
    private Spinner spinnerShipType, spinnerShipName, spinnerAffection;
    private EditText etLevel, etReload;
    private LinearLayout layoutEquipmentContainer;
    private Spinner spinnerBuff1Type, spinnerBuff2Type;
    private EditText etBuff1Value, etBuff2Value;
    private Spinner spinnerCat1Type, spinnerCat2Type;
    private EditText etCat1Value, etCat2Value;
    private Spinner spinnerAxis;
    private MaterialButton btnCalculate;
    private LinearLayout layoutResultsContainer;
    private TextView tvDisplayTime1, tvDisplayTime2, tvDisplayTime3;
    private TextView tvActualTime1, tvActualTime2, tvActualTime3;
    private TextView tvResultDetails;
    
    // 装备Spinner列表（动态生成）
    private List<Spinner> equipmentSpinners = new ArrayList<>();
    
    // 公式管理器
    private FormulaManager formulaManager;
    
    // 配置缓存（用于三个位置）
    private Map<String, Object>[] positionConfigs = new HashMap[3];
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        try {
        // 初始化配置缓存
        for (int i = 0; i < 3; i++) {
            positionConfigs[i] = new HashMap<>();
        }
        
        // 初始化视图
        initViews();
        
        // 初始化数据库
        dbHelper = new DatabaseHelper(this);
        
        // 初始化公式管理器
        formulaManager = FormulaManager.getInstance();
        
        // 加载保存的配置
        loadSavedConfig();
        
        // 设置工具栏
        setSupportActionBar(findViewById(R.id.toolbar));
        }catch (Exception e) {
        e.printStackTrace();
        Toast.makeText(this, "初始化失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
        // 可选：显示友好错误界面
    }

    }
    
    /**
     * 初始化所有视图
     */
    private void initViews() {
        try {
        // 位置切换按钮
        btnPosition1 = findViewById(R.id.btn_position_1);
        btnPosition2 = findViewById(R.id.btn_position_2);
        btnPosition3 = findViewById(R.id.btn_position_3);
        
        // 设置位置切换按钮点击事件
        btnPosition1.setOnClickListener(v -> switchPosition(1));
        btnPosition2.setOnClickListener(v -> switchPosition(2));
        btnPosition3.setOnClickListener(v -> switchPosition(3));
        
        // 恢复默认按钮
        btnResetDefault = findViewById(R.id.btn_reset_default);
        btnResetDefault.setOnClickListener(v -> resetToDefault());
        
        // 基础配置视图
        spinnerShipType = findViewById(R.id.spinner_ship_type);
        spinnerShipName = findViewById(R.id.spinner_ship_name);
        etLevel = findViewById(R.id.et_level);
        etReload = findViewById(R.id.et_reload);
        spinnerAffection = findViewById(R.id.spinner_affection);
        
        // 装备容器
        layoutEquipmentContainer = findViewById(R.id.layout_equipment_container);
        
        // Buff和Cat视图
        spinnerBuff1Type = findViewById(R.id.spinner_buff1_type);
        spinnerBuff2Type = findViewById(R.id.spinner_buff2_type);
        etBuff1Value = findViewById(R.id.et_buff1_value);
        etBuff2Value = findViewById(R.id.et_buff2_value);
        spinnerCat1Type = findViewById(R.id.spinner_cat1_type);
        spinnerCat2Type = findViewById(R.id.spinner_cat2_type);
        etCat1Value = findViewById(R.id.et_cat1_value);
        etCat2Value = findViewById(R.id.et_cat2_value);
        
        // 轴选择和计算
        spinnerAxis = findViewById(R.id.spinner_axis);
        btnCalculate = findViewById(R.id.btn_calculate);
        
        // 结果视图
        layoutResultsContainer = findViewById(R.id.layout_results_container);
        tvDisplayTime1 = findViewById(R.id.tv_display_time_1);
        tvDisplayTime2 = findViewById(R.id.tv_display_time_2);
        tvDisplayTime3 = findViewById(R.id.tv_display_time_3);
        tvActualTime1 = findViewById(R.id.tv_actual_time_1);
        tvActualTime2 = findViewById(R.id.tv_actual_time_2);
        tvActualTime3 = findViewById(R.id.tv_actual_time_3);
        tvResultDetails = findViewById(R.id.tv_result_details);
        
        // 设置监听器
        setupListeners();
        
        // 初始化Spinner数据
        initSpinnerData();
        }catch (Exception e) {
        e.printStackTrace();
        Toast.makeText(this, "视图初始化失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
        // 可选：显示友好错误界面
    }
    }
    
    /**
     * 初始化Spinner数据
     */
    private void initSpinnerData() {
        // 船类型Spinner
        ArrayAdapter<CharSequence> shipTypeAdapter = ArrayAdapter.createFromResource(
                this, R.array.ship_types, android.R.layout.simple_spinner_item);
        shipTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerShipType.setAdapter(shipTypeAdapter);
        
        // 好感度Spinner
        ArrayAdapter<CharSequence> affectionAdapter = ArrayAdapter.createFromResource(
                this, R.array.affection_levels, android.R.layout.simple_spinner_item);
        affectionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAffection.setAdapter(affectionAdapter);
        
        // Buff类型Spinner
        ArrayAdapter<CharSequence> buffTypeAdapter = ArrayAdapter.createFromResource(
                this, R.array.buff_types, android.R.layout.simple_spinner_item);
        buffTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBuff1Type.setAdapter(buffTypeAdapter);
        spinnerBuff2Type.setAdapter(buffTypeAdapter);
        
        // Cat类型Spinner
        ArrayAdapter<CharSequence> catTypeAdapter = ArrayAdapter.createFromResource(
                this, R.array.cat_types, android.R.layout.simple_spinner_item);
        catTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCat1Type.setAdapter(catTypeAdapter);
        spinnerCat2Type.setAdapter(catTypeAdapter);
        
        // 轴类型Spinner
        ArrayAdapter<CharSequence> axisAdapter = ArrayAdapter.createFromResource(
                this, R.array.axis_types, android.R.layout.simple_spinner_item);
        axisAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAxis.setAdapter(axisAdapter);
        
        // 初始化船名Spinner（空）
        ArrayAdapter<String> shipNameAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, new ArrayList<>());
        shipNameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerShipName.setAdapter(shipNameAdapter);
    }
    
    /**
     * 设置监听器
     */
    private void setupListeners() {
        // 船类型选择监听
        spinnerShipType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    String selectedType = parent.getItemAtPosition(position).toString();
                    updateShipNames(selectedType);
                    updateEquipmentLayout(selectedType);
                    saveCurrentConfig();
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        
        // 船名选择监听
        spinnerShipName.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    String selectedShip = parent.getItemAtPosition(position).toString();
                    calculateAndUpdateReload(selectedShip);
                    saveCurrentConfig();
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        
        // 等级输入监听
        etLevel.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            
            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().isEmpty() && spinnerShipName.getSelectedItemPosition() > 0) {
                    String selectedShip = spinnerShipName.getSelectedItem().toString();
                    calculateAndUpdateReload(selectedShip);
                    saveCurrentConfig();
                }
            }
        });
        
        // 好感度选择监听
        spinnerAffection.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && spinnerShipName.getSelectedItemPosition() > 0) {
                    String selectedShip = spinnerShipName.getSelectedItem().toString();
                    calculateAndUpdateReload(selectedShip);
                    saveCurrentConfig();
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        
        // 装填值输入监听（手动输入时，自动更新标记为手动）
        etReload.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            
            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().isEmpty()) {
                    saveCurrentConfig();
                }
            }
        });
        
        // Buff值输入监听
        etBuff1Value.addTextChangedListener(createConfigSavingTextWatcher());
        etBuff2Value.addTextChangedListener(createConfigSavingTextWatcher());
        
        // Cat值输入监听
        etCat1Value.addTextChangedListener(createConfigSavingTextWatcher());
        etCat2Value.addTextChangedListener(createConfigSavingTextWatcher());
        
        // Buff类型选择监听
        spinnerBuff1Type.setOnItemSelectedListener(createConfigSavingItemSelectedListener());
        spinnerBuff2Type.setOnItemSelectedListener(createConfigSavingItemSelectedListener());
        
        // Cat类型选择监听
        spinnerCat1Type.setOnItemSelectedListener(createConfigSavingItemSelectedListener());
        spinnerCat2Type.setOnItemSelectedListener(createConfigSavingItemSelectedListener());
        
        // 轴选择监听
        spinnerAxis.setOnItemSelectedListener(createConfigSavingItemSelectedListener());
        
        // 计算按钮点击监听
        btnCalculate.setOnClickListener(v -> performCalculation());
    }
    
    /**
     * 创建配置保存的TextWatcher
     */
    private TextWatcher createConfigSavingTextWatcher() {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            
            @Override
            public void afterTextChanged(Editable s) {
                saveCurrentConfig();
            }
        };
    }
    
    /**
     * 创建配置保存的ItemSelectedListener
     */
    private AdapterView.OnItemSelectedListener createConfigSavingItemSelectedListener() {
        return new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                saveCurrentConfig();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
    }
    
    /**
     * 切换配置位置
     */
    private void switchPosition(int newPosition) {
        if (newPosition == currentPosition) {
            return;
        }
        
        // 保存当前配置
        saveCurrentConfig();
        
        // 更新当前位置
        currentPosition = newPosition;
        
        // 更新按钮状态
        updatePositionButtons();
        
        // 加载新位置的配置
        loadPositionConfig(newPosition);
    }
    
    /**
     * 更新位置按钮状态
     */
    private void updatePositionButtons() {
        // 重置所有按钮
        btnPosition1.setBackgroundColor(getResources().getColor(R.color.primary_color));
        btnPosition2.setBackgroundColor(getResources().getColor(R.color.primary_color));
        btnPosition3.setBackgroundColor(getResources().getColor(R.color.primary_color));
        btnPosition1.setTextColor(getResources().getColor(R.color.white));
        btnPosition2.setTextColor(getResources().getColor(R.color.white));
        btnPosition3.setTextColor(getResources().getColor(R.color.white));
        
        // 高亮当前按钮
        switch (currentPosition) {
            case 1:
                btnPosition1.setBackgroundColor(getResources().getColor(R.color.accent_color));
                break;
            case 2:
                btnPosition2.setBackgroundColor(getResources().getColor(R.color.accent_color));
                break;
            case 3:
                btnPosition3.setBackgroundColor(getResources().getColor(R.color.accent_color));
                break;
        }
    }
    
    /**
     * 加载位置配置
     */
    private void loadPositionConfig(int position) {
        Map<String, Object> config = positionConfigs[position - 1];
        
        if (config.isEmpty()) {
            // 如果配置为空，加载默认配置
            loadDefaultConfig();
        } else {
            // 加载保存的配置
            applyConfig(config);
        }
        
        // 隐藏结果区域
        layoutResultsContainer.setVisibility(View.GONE);
    }
    
    /**
     * 应用配置
     */
    private void applyConfig(Map<String, Object> config) {
        // 恢复船类型
        String shipType = (String) config.get("shipType");
        if (shipType != null) {
            setSpinnerSelection(spinnerShipType, shipType);
        }
        
        // 恢复船名
        String shipName = (String) config.get("shipName");
        if (shipName != null && !shipName.equals("请选择船名")) {
            setSpinnerSelection(spinnerShipName, shipName);
        }
        
        // 恢复等级
        String level = (String) config.get("level");
        if (level != null) {
            etLevel.setText(level);
        }
        
        // 恢复装填值
        String reload = (String) config.get("reload");
        if (reload != null) {
            etReload.setText(reload);
        }
        
        // 恢复好感度
        String affection = (String) config.get("affection");
        if (affection != null) {
            setSpinnerSelection(spinnerAffection, affection);
        }
        
        // 恢复Buff设置
        String buff1Type = (String) config.get("buff1Type");
        String buff2Type = (String) config.get("buff2Type");
        String buff1Value = (String) config.get("buff1Value");
        String buff2Value = (String) config.get("buff2Value");
        
        if (buff1Type != null) setSpinnerSelection(spinnerBuff1Type, buff1Type);
        if (buff2Type != null) setSpinnerSelection(spinnerBuff2Type, buff2Type);
        if (buff1Value != null) etBuff1Value.setText(buff1Value);
        if (buff2Value != null) etBuff2Value.setText(buff2Value);
        
        // 恢复Cat设置
        String cat1Type = (String) config.get("cat1Type");
        String cat2Type = (String) config.get("cat2Type");
        String cat1Value = (String) config.get("cat1Value");
        String cat2Value = (String) config.get("cat2Value");
        
        if (cat1Type != null) setSpinnerSelection(spinnerCat1Type, cat1Type);
        if (cat2Type != null) setSpinnerSelection(spinnerCat2Type, cat2Type);
        if (cat1Value != null) etCat1Value.setText(cat1Value);
        if (cat2Value != null) etCat2Value.setText(cat2Value);
        
        // 恢复轴选择
        String axisType = (String) config.get("axisType");
        if (axisType != null) {
            setSpinnerSelection(spinnerAxis, axisType);
        }
        
        // 恢复装备配置（需要在船类型和船名恢复后进行）
        if (shipType != null && shipName != null && !shipName.equals("请选择船名")) {
            updateEquipmentLayout(shipType);
            
            // 延迟加载装备选择，确保装备Spinner已创建
            layoutEquipmentContainer.post(() -> {
                for (int i = 0; i < equipmentSpinners.size(); i++) {
                    String equipmentKey = "equipment" + i;
                    String equipmentName = (String) config.get(equipmentKey);
                    if (equipmentName != null) {
                        setSpinnerSelection(equipmentSpinners.get(i), equipmentName);
                    }
                }
            });
        }
    }
    
    /**
     * 设置Spinner选中项
     */
    private void setSpinnerSelection(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }
    
    /**
     * 更新船名列表
     */
    private void updateShipNames(String shipType) {
        List<String> shipNames = dbHelper.getShipNamesByType(shipType);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, shipNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerShipName.setAdapter(adapter);
        
        // 重置船名选择
        spinnerShipName.setSelection(0);
        
        // 重置装填值
        etReload.setText("");
    }
    
    /**
     * 计算并更新装填值
     */
    private void calculateAndUpdateReload(String shipName) {
        try {
            // 获取等级
            String levelStr = etLevel.getText().toString();
            if (levelStr.isEmpty()) {
                return;
            }
            
            int level = Integer.parseInt(levelStr);
            if (level < Constants.MIN_LEVEL || level > Constants.MAX_LEVEL) {
                Toast.makeText(this, "等级必须在" + Constants.MIN_LEVEL + "-" + Constants.MAX_LEVEL + "之间", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // 获取好感度
            String affection = spinnerAffection.getSelectedItem().toString();
            
            // 计算装填值
            double reload = dbHelper.calculateShipReload(shipName, level, affection);
            
            // 更新显示
            etReload.setText(String.format("%.1f", reload));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 更新装备布局
     */
    private void updateEquipmentLayout(String shipType) {
        // 清空现有装备视图
        layoutEquipmentContainer.removeAllViews();
        equipmentSpinners.clear();
        
        // 根据船类型创建装备槽位
        switch (shipType) {
            case "航":
                createPlaneSlots(3);
                break;
            case "战":
                createMainGunSlot();
                break;
            case "航战":
                createPlaneSlots(2);
                createMainGunSlot();
                break;
        }
    }
    
    /**
     * 创建舰载机槽位
     */
    private void createPlaneSlots(int count) {
        for (int i = 0; i < count; i++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setPadding(0, 0, 0, getResources().getDimensionPixelSize(R.dimen.margin_medium));
            
            // 标签
            TextView label = new TextView(this);
            label.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            label.setText("舰载机 " + (i + 1) + ":");
            label.setTextSize(getResources().getDimension(R.dimen.text_size_normal));
            label.setTextColor(getResources().getColor(R.color.gray_dark));
            
            // 下拉框
            Spinner spinner = new Spinner(this);
            LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 2);
            spinnerParams.setMargins(getResources().getDimensionPixelSize(R.dimen.margin_medium), 0, 0, 0);
            spinner.setLayoutParams(spinnerParams);
            spinner.setBackgroundResource(R.drawable.spinner_background);
            
            // 设置舰载机数据
            List<String> planes = dbHelper.getAllPlanes();
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_spinner_item, planes);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
            
            // 添加监听器
            final int index = i;
            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    saveCurrentConfig();
                }
                
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
            
            rowLayout.addView(label);
            rowLayout.addView(spinner);
            layoutEquipmentContainer.addView(rowLayout);
            
            equipmentSpinners.add(spinner);
        }
    }
    
    /**
     * 创建主炮槽位
     */
    private void createMainGunSlot() {
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        
        // 标签
        TextView label = new TextView(this);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        label.setText("主炮:");
        label.setTextSize(getResources().getDimension(R.dimen.text_size_normal));
        label.setTextColor(getResources().getColor(R.color.gray_dark));
        
        // 下拉框
        Spinner spinner = new Spinner(this);
        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 2);
        spinnerParams.setMargins(getResources().getDimensionPixelSize(R.dimen.margin_medium), 0, 0, 0);
        spinner.setLayoutParams(spinnerParams);
        spinner.setBackgroundResource(R.drawable.spinner_background);
        
        // 设置主炮数据
        List<String> mainGuns = dbHelper.getAllMainGuns();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, mainGuns);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        
        // 添加监听器
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                saveCurrentConfig();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        
        rowLayout.addView(label);
        rowLayout.addView(spinner);
        layoutEquipmentContainer.addView(rowLayout);
        
        equipmentSpinners.add(spinner);
    }
    
    /**
     * 执行计算
     */
    private void performCalculation() {
        try {
            // 验证输入
            if (!validateInputs()) {
                return;
            }
            
            // 获取船类型
            String shipType = spinnerShipType.getSelectedItem().toString();
            String shipName = spinnerShipName.getSelectedItem().toString();
            
            // 获取装填值
            double reload = Double.parseDouble(etReload.getText().toString());
            
            // 计算装备CD
            double equipmentCD = calculateEquipmentCooldown();
            
            // 获取Buff数据
            List<BuffData> buffs = new ArrayList<>();
            if (!etBuff1Value.getText().toString().isEmpty()) {
                String buff1Type = spinnerBuff1Type.getSelectedItem().toString();
                double buff1Value = Double.parseDouble(etBuff1Value.getText().toString());
                if (buff1Value != 0 && !buff1Type.equals("请选择Buff类型")) {
                    buffs.add(new BuffData(buff1Type, buff1Value));
                }
            }
            if (!etBuff2Value.getText().toString().isEmpty()) {
                String buff2Type = spinnerBuff2Type.getSelectedItem().toString();
                double buff2Value = Double.parseDouble(etBuff2Value.getText().toString());
                if (buff2Value != 0 && !buff2Type.equals("请选择Buff类型")) {
                    buffs.add(new BuffData(buff2Type, buff2Value));
                }
            }
            
            // 获取Cat数据
            List<CatData> cats = new ArrayList<>();
            if (!etCat1Value.getText().toString().isEmpty()) {
                String cat1Type = spinnerCat1Type.getSelectedItem().toString();
                double cat1Value = Double.parseDouble(etCat1Value.getText().toString());
                if (cat1Value != 0 && !cat1Type.equals("请选择猫类型")) {
                    cats.add(new CatData(cat1Type, cat1Value));
                }
            }
            if (!etCat2Value.getText().toString().isEmpty()) {
                String cat2Type = spinnerCat2Type.getSelectedItem().toString();
                double cat2Value = Double.parseDouble(etCat2Value.getText().toString());
                if (cat2Value != 0 && !cat2Type.equals("请选择猫类型")) {
                    cats.add(new CatData(cat2Type, cat2Value));
                }
            }
            
            // 获取轴类型
            String axisType = spinnerAxis.getSelectedItem().toString();
            
            // 使用公式管理器计算
            double totalReload = reload;
            
            // 应用装备CD
            double baseTime = formulaManager.getBaseFormulaForShipType(shipType)
                    .calculate(totalReload, equipmentCD);
            
            // 应用Buff
            for (BuffData buff : buffs) {
                baseTime = formulaManager.getFormula("buff_application")
                        .calculate(baseTime, buff.value);
            }
            
            // 应用Cat
            for (CatData cat : cats) {
                baseTime = formulaManager.getFormula("cat_application")
                        .calculate(baseTime, cat.value);
            }
            
            // 获取轴系数
            double[] axisMultipliers = getAxisMultipliers(axisType);
            
            // 计算三个位置的结果
            List<CalculationResult> results = new ArrayList<>();
            StringBuilder details = new StringBuilder("计算详情：\n");
            details.append("船名: ").append(shipName).append("\n");
            details.append("船类型: ").append(shipType).append("\n");
            details.append("装填值: ").append(String.format("%.1f", reload)).append("\n");
            details.append("装备CD: ").append(String.format("%.1f", equipmentCD)).append("\n");
            
            if (!buffs.isEmpty()) {
                details.append("Buff: ");
                for (BuffData buff : buffs) {
                    details.append(buff.type).append(" ").append(String.format("%.1f%%", buff.value)).append(" ");
                }
                details.append("\n");
            }
            
            if (!cats.isEmpty()) {
                details.append("Cat: ");
                for (CatData cat : cats) {
                    details.append(cat.type).append(" ").append(String.format("%.1f%%", cat.value)).append(" ");
                }
                details.append("\n");
            }
            
            details.append("轴类型: ").append(axisType).append("\n");
            details.append("使用公式: ").append(formulaManager.getBaseFormulaForShipType(shipType).getName()).append("\n\n");
            details.append("计算结果:\n");
            
            for (int i = 0; i < 3; i++) {
                double displayTime = baseTime * axisMultipliers[i];
                double actualTime = displayTime; // 实际时间目前和显示时间相同
                
                CalculationResult result = new CalculationResult(i + 1, displayTime, actualTime);
                result.setFormulaUsed(formulaManager.getBaseFormulaForShipType(shipType).getName());
                results.add(result);
                
                details.append(String.format("位置%d: 显示时间=%.2fs, 实际时间=%.2fs\n", 
                        i + 1, displayTime, actualTime));
            }
            
            // 显示结果
            displayResults(results);
            tvResultDetails.setText(details.toString());
            
            // 保存到历史记录
            saveToHistory(shipName, shipType, reload, equipmentCD, buffs, cats, axisType, results, details.toString());
            
            // 显示结果区域
            layoutResultsContainer.setVisibility(View.VISIBLE);
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "计算失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * 计算装备CD
     */
    private double calculateEquipmentCooldown() {
        double totalCD = 0;
        
        String shipType = spinnerShipType.getSelectedItem().toString();
        
        switch (shipType) {
            case "航":
                // 计算所有舰载机CD
                for (Spinner spinner : equipmentSpinners) {
                    if (spinner.getSelectedItemPosition() > 0) {
                        String planeName = spinner.getSelectedItem().toString();
                        double cd = dbHelper.getPlaneCooldown(planeName);
                        totalCD += cd;
                    }
                }
                break;
                
            case "战":
                // 计算主炮CD
                if (!equipmentSpinners.isEmpty() && equipmentSpinners.get(0).getSelectedItemPosition() > 0) {
                    String gunName = equipmentSpinners.get(0).getSelectedItem().toString();
                    totalCD = dbHelper.getMainGunCooldown(gunName);
                }
                break;
                
            case "航战":
                // 计算舰载机CD
                for (int i = 0; i < equipmentSpinners.size() - 1; i++) { // 最后一个为主炮
                    Spinner spinner = equipmentSpinners.get(i);
                    if (spinner.getSelectedItemPosition() > 0) {
                        String planeName = spinner.getSelectedItem().toString();
                        double cd = dbHelper.getPlaneCooldown(planeName);
                        totalCD += cd;
                    }
                }
                // 计算主炮CD
                if (!equipmentSpinners.isEmpty() && equipmentSpinners.get(equipmentSpinners.size() - 1).getSelectedItemPosition() > 0) {
                    String gunName = equipmentSpinners.get(equipmentSpinners.size() - 1).getSelectedItem().toString();
                    totalCD += dbHelper.getMainGunCooldown(gunName);
                }
                break;
        }
        
        return totalCD;
    }
    
    /**
     * 获取轴系数
     */
    private double[] getAxisMultipliers(String axisType) {
        switch (axisType) {
            case "20s轴":
                return Constants.AXIS_20S_MULTIPLIERS;
            case "26s轴":
                return Constants.AXIS_26S_MULTIPLIERS;
            default: // 无轴
                return new double[]{1.0, 1.0, 1.0};
        }
    }
    
    /**
     * 显示计算结果
     */
    private void displayResults(List<CalculationResult> results) {
        if (results.size() >= 3) {
            tvDisplayTime1.setText(results.get(0).formatDisplayTime());
            tvDisplayTime2.setText(results.get(1).formatDisplayTime());
            tvDisplayTime3.setText(results.get(2).formatDisplayTime());
            
            tvActualTime1.setText(results.get(0).formatActualTime());
            tvActualTime2.setText(results.get(1).formatActualTime());
            tvActualTime3.setText(results.get(2).formatActualTime());
        }
    }
    
    /**
     * 保存到历史记录
     */
    private void saveToHistory(String shipName, String shipType, double reload, 
                              double equipmentCD, List<BuffData> buffs, 
                              List<CatData> cats, String axisType,
                              List<CalculationResult> results, String details) {
        
        HistoryRecord record = new HistoryRecord();
        record.setPosition(currentPosition);
        record.setShipName(shipName);
        record.setShipType(shipType);
        record.setLevel(Integer.parseInt(etLevel.getText().toString()));
        record.setAffection(spinnerAffection.getSelectedItem().toString());
        record.setReload(reload);
        record.setEquipmentData(getEquipmentDataAsString());
        record.setBuffData(getBuffDataAsString());
        record.setCatData(getCatDataAsString());
        record.setAxisType(axisType);
        record.setResults(getResultsAsString(results));
        record.setCalculationDetails(details);
        
        dbHelper.saveHistory(record);
    }
    
    /**
     * 获取装备数据字符串
     */
    private String getEquipmentDataAsString() {
        StringBuilder sb = new StringBuilder();
        for (Spinner spinner : equipmentSpinners) {
            if (spinner.getSelectedItemPosition() > 0) {
                sb.append(spinner.getSelectedItem().toString()).append(",");
            }
        }
        return sb.toString();
    }
    
    /**
     * 获取Buff数据字符串
     */
    private String getBuffDataAsString() {
        StringBuilder sb = new StringBuilder();
        if (!etBuff1Value.getText().toString().isEmpty() && spinnerBuff1Type.getSelectedItemPosition() > 0) {
            sb.append(spinnerBuff1Type.getSelectedItem()).append(":")
              .append(etBuff1Value.getText()).append(";");
        }
        if (!etBuff2Value.getText().toString().isEmpty() && spinnerBuff2Type.getSelectedItemPosition() > 0) {
            sb.append(spinnerBuff2Type.getSelectedItem()).append(":")
              .append(etBuff2Value.getText()).append(";");
        }
        return sb.toString();
    }
    
    /**
     * 获取Cat数据字符串
     */
    private String getCatDataAsString() {
        StringBuilder sb = new StringBuilder();
        if (!etCat1Value.getText().toString().isEmpty() && spinnerCat1Type.getSelectedItemPosition() > 0) {
            sb.append(spinnerCat1Type.getSelectedItem()).append(":")
              .append(etCat1Value.getText()).append(";");
        }
        if (!etCat2Value.getText().toString().isEmpty() && spinnerCat2Type.getSelectedItemPosition() > 0) {
            sb.append(spinnerCat2Type.getSelectedItem()).append(":")
              .append(etCat2Value.getText()).append(";");
        }
        return sb.toString();
    }
    
    /**
     * 获取结果字符串
     */
    private String getResultsAsString(List<CalculationResult> results) {
        StringBuilder sb = new StringBuilder();
        for (CalculationResult result : results) {
            sb.append(String.format("位置%d:%.2f/%.2f;", 
                    result.getPosition(), result.getDisplayTime(), result.getActualTime()));
        }
        return sb.toString();
    }
    
    /**
     * 验证输入
     */
    private boolean validateInputs() {
        // 验证船类型
        if (spinnerShipType.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "请选择船类型", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // 验证船名
        if (spinnerShipName.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "请选择船名", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // 验证等级
        String levelStr = etLevel.getText().toString();
        if (levelStr.isEmpty()) {
            Toast.makeText(this, "请输入等级", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        try {
            int level = Integer.parseInt(levelStr);
            if (level < Constants.MIN_LEVEL || level > Constants.MAX_LEVEL) {
                Toast.makeText(this, 
                        String.format("等级必须在%d-%d之间", Constants.MIN_LEVEL, Constants.MAX_LEVEL), 
                        Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "等级必须是有效数字", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // 验证装填值
        String reloadStr = etReload.getText().toString();
        if (reloadStr.isEmpty()) {
            Toast.makeText(this, "装填值不能为空", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
    
    /**
     * 保存当前配置
     */
    private void saveCurrentConfig() {
        Map<String, Object> config = positionConfigs[currentPosition - 1];
        
        // 添加空检查
        if (spinnerShipType.getSelectedItem() != null) {
            config.put("shipType", spinnerShipType.getSelectedItem().toString());
        } else {
            config.put("shipType", "");
        }
    
        if (spinnerShipName.getSelectedItem() != null) {
            config.put("shipName", spinnerShipName.getSelectedItem().toString());
        } else {
            config.put("shipName", "");
        }
    
        // 对于 EditText
        String level = etLevel.getText() != null ? etLevel.getText().toString() : "";
        String reload = etReload.getText() != null ? etReload.getText().toString() : "";
        config.put("level", level);
        config.put("reload", reload);
    
        if (spinnerAffection.getSelectedItem() != null) {
            config.put("affection", spinnerAffection.getSelectedItem().toString());
        } else {
            config.put("affection", "");
        }
    
        // Buff配置 - 添加空检查
        if (spinnerBuff1Type.getSelectedItem() != null) {
            config.put("buff1Type", spinnerBuff1Type.getSelectedItem().toString());
        } else {
            config.put("buff1Type", "");
        }
    
        if (spinnerBuff2Type.getSelectedItem() != null) {
            config.put("buff2Type", spinnerBuff2Type.getSelectedItem().toString());
        } else {
            config.put("buff2Type", "");
        }
    
        String buff1Value = etBuff1Value.getText() != null ? etBuff1Value.getText().toString() : "";
        String buff2Value = etBuff2Value.getText() != null ? etBuff2Value.getText().toString() : "";
        config.put("buff1Value", buff1Value);
        config.put("buff2Value", buff2Value);
    
        // Cat配置 - 添加空检查
        if (spinnerCat1Type.getSelectedItem() != null) {
            config.put("cat1Type", spinnerCat1Type.getSelectedItem().toString());
        } else {
            config.put("cat1Type", "");
        }
    
        if (spinnerCat2Type.getSelectedItem() != null) {
            config.put("cat2Type", spinnerCat2Type.getSelectedItem().toString());
        } else {
            config.put("cat2Type", "");
        }
    
        String cat1Value = etCat1Value.getText() != null ? etCat1Value.getText().toString() : "";
        String cat2Value = etCat2Value.getText() != null ? etCat2Value.getText().toString() : "";
        config.put("cat1Value", cat1Value);
        config.put("cat2Value", cat2Value);
    
        // 轴配置
        if (spinnerAxis.getSelectedItem() != null) {
            config.put("axisType", spinnerAxis.getSelectedItem().toString());
        } else {
            config.put("axisType", "");
        }
    
        // 装备配置
        for (int i = 0; i < equipmentSpinners.size(); i++) {
            Spinner spinner = equipmentSpinners.get(i);
            if (spinner.getSelectedItem() != null) {
                config.put("equipment" + i, spinner.getSelectedItem().toString());
            } else {
                config.put("equipment" + i, "");
            }
    }
    
    // 保存到SharedPreferences
    saveConfigToPrefs();
}
    
    /**
     * 保存配置到SharedPreferences
     */
    private void saveConfigToPrefs() {
        SharedPreferences prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        // 保存当前位置
        editor.putInt(Constants.KEY_CURRENT_POSITION, currentPosition);
        
        // 保存每个位置的配置（简化版，实际应该序列化为JSON）
        for (int i = 0; i < 3; i++) {
            String configKey = Constants.KEY_CONFIG_PREFIX + (i + 1);
            // 这里可以序列化config为JSON字符串保存
        }
        
        editor.apply();
    }
    
    /**
     * 加载保存的配置
     */
    private void loadSavedConfig() {
        SharedPreferences prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
        int savedPosition = prefs.getInt(Constants.KEY_CURRENT_POSITION, 1);
        
        // 切换到保存的位置
        switchPosition(savedPosition);
        
        // 加载默认配置
        loadDefaultConfig();
    }
    
    /**
     * 加载默认配置
     */
    private void loadDefaultConfig() {
        // 设置默认值
        spinnerShipType.setSelection(0);
        etLevel.setText(String.valueOf(Constants.DEFAULT_LEVEL));
        spinnerAffection.setSelection(2); // 友好
        
        // 清空其他字段
        spinnerShipName.setSelection(0);
        etReload.setText("");
        etBuff1Value.setText("0");
        etBuff2Value.setText("0");
        etCat1Value.setText("0");
        etCat2Value.setText("0");
        
        // 重置装备布局
        layoutEquipmentContainer.removeAllViews();
        equipmentSpinners.clear();
    }
    
    /**
     * 重置为默认设置
     */
    private void resetToDefault() {
        loadDefaultConfig();
        
        // 清空当前配置
        positionConfigs[currentPosition - 1].clear();
        
        // 隐藏结果区域
        layoutResultsContainer.setVisibility(View.GONE);
        
        Toast.makeText(this, "已恢复默认设置", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * 创建菜单
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }
    
    /**
     * 菜单项选择
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.menu_database) {
            // 打开数据库管理界面
            Intent intent = new Intent(this, AdminExcelActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_history) {
            // 打开历史记录界面
            Intent intent = new Intent(this, HistoryActivity.class);
            startActivity(intent);
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
    
    // 内部数据类
    private static class BuffData {
        String type;
        double value;
        
        BuffData(String type, double value) {
            this.type = type;
            this.value = value;
        }
    }
    
    private static class CatData {
        String type;
        double value;
        
        CatData(String type, double value) {
            this.type = type;
            this.value = value;
        }
    }
}