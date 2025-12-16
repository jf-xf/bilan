package com.navy.calculator.tool;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ShipAdapter.OnDataChangeListener {
    private RecyclerView recyclerView;
    private ShipAdapter adapter;
    private List<ShipData> shipDataList;
    private DatabaseHelper databaseHelper;
    private Button btnCalculate, btnAddColumn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        initializeViews();
        setupRecyclerView();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recycler_view);
        btnCalculate = findViewById(R.id.btn_calculate);
        btnAddColumn = findViewById(R.id.btn_add_column);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add);

        btnCalculate.setOnClickListener(v -> calculateAll());
        btnAddColumn.setOnClickListener(v -> addNewColumn());
        fabAdd.setOnClickListener(v -> addNewShip());
    }

    private void setupRecyclerView() {
        shipDataList = new ArrayList<>();
        // 添加初始的三条数据
        for (int i = 0; i < 3; i++) {
            shipDataList.add(new ShipData());
        }

        GridLayoutManager layoutManager = new GridLayoutManager(this, 3);
        recyclerView.setLayoutManager(layoutManager);

        adapter = new ShipAdapter(shipDataList, databaseHelper, this);
        recyclerView.setAdapter(adapter);
    }

    private void addNewShip() {
        shipDataList.add(new ShipData());
        adapter.notifyItemInserted(shipDataList.size() - 1);
    }

    private void addNewColumn() {
        // 这里可以添加列的逻辑，暂时与添加船相同
        addNewShip();
    }

    private void calculateAll() {
        // 计算所有船的数据
        for (ShipData data : shipDataList) {
            calculateShipData(data);
        }
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "计算完成", Toast.LENGTH_SHORT).show();
    }

    private void calculateShipData(ShipData data) {
        // 这里实现具体的计算逻辑
        // 暂时设置为0，后续根据公式计算
        data.displayTime = 0;
        data.actualTime = 0;
        data.result = 0;

        // 如果选择了轴，进行计算
        if (!"无".equals(data.axis)) {
            // 调用计算公式
            data.result = calculateResult(data);
        }
    }

    private double calculateResult(ShipData data) {
        // 这里实现具体的计算公式
        // 暂时返回0，后续根据实际公式计算
        return 0;
    }

    @Override
    public void onDataChanged() {
        // 当数据变化时的处理
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_settings) {
            showPasswordDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("输入密码");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        builder.setView(input);

        builder.setPositiveButton("确定", (dialog, which) -> {
            String password = input.getText().toString();
            if ("1234".equals(password)) {
                startActivity(new Intent(MainActivity.this, AdminActivity.class));
            } else {
                Toast.makeText(MainActivity.this, "密码错误", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }
}