package com.navy.calculator.tool;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private Spinner spinnerTable;
    private RecyclerView recyclerView;
    private Button btnAdd, btnSave;
    private AdminAdapter adapter;
    private String currentTable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        databaseHelper = new DatabaseHelper(this);
        initializeViews();
        setupTableSpinner();
    }

    private void initializeViews() {
        spinnerTable = findViewById(R.id.spinner_table);
        recyclerView = findViewById(R.id.recycler_view_admin);
        btnAdd = findViewById(R.id.btn_add);
        btnSave = findViewById(R.id.btn_save);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnAdd.setOnClickListener(v -> addNewItem());
        btnSave.setOnClickListener(v -> saveAllChanges());
    }

    private void setupTableSpinner() {
        String[] tables = {"船", "舰载机", "主炮"};
        ArrayAdapter<String> tableAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, tables);
        tableAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTable.setAdapter(tableAdapter);

        spinnerTable.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentTable = parent.getItemAtPosition(position).toString();
                loadTableData(currentTable);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadTableData(String table) {
        List<ContentValues> data = new ArrayList<>();
        Cursor cursor = null;

        try {
            switch (table) {
                case "船":
                    cursor = databaseHelper.getReadableDatabase().query(
                            DatabaseHelper.TABLE_SHIPS, null, null, null, null, null, null);
                    break;
                case "舰载机":
                    cursor = databaseHelper.getReadableDatabase().query(
                            DatabaseHelper.TABLE_PLANE, null, null, null, null, null, null);
                    break;
                case "主炮":
                    cursor = databaseHelper.getReadableDatabase().query(
                            DatabaseHelper.TABLE_MAIN_GUN, null, null, null, null, null, null);
                    break;
            }

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    ContentValues values = new ContentValues();
                    for (int i = 0; i < cursor.getColumnCount(); i++) {
                        switch (cursor.getType(i)) {
                            case Cursor.FIELD_TYPE_STRING:
                                values.put(cursor.getColumnName(i), cursor.getString(i));
                                break;
                            case Cursor.FIELD_TYPE_INTEGER:
                                values.put(cursor.getColumnName(i), cursor.getInt(i));
                                break;
                            case Cursor.FIELD_TYPE_FLOAT:
                                values.put(cursor.getColumnName(i), cursor.getDouble(i));
                                break;
                        }
                    }
                    data.add(values);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        adapter = new AdminAdapter(data, table);
        recyclerView.setAdapter(adapter);
    }

    private void addNewItem() {
        ContentValues newItem = new ContentValues();
        // 根据当前表设置默认值
        switch (currentTable) {
            case "船":
                newItem.put(DatabaseHelper.COLUMN_NAME, "新船");
                newItem.put(DatabaseHelper.COLUMN_TYPE, "航");
                newItem.put("level_1_reload", 100.0);
                newItem.put("level_100_reload", 120.0);
                newItem.put("level_120_reload", 125.0);
                newItem.put("level_125_reload", 128.0);
                newItem.put("default_affection", "爱");
                break;
            case "舰载机":
                newItem.put(DatabaseHelper.COLUMN_NAME, "新飞机");
                newItem.put("plane_type", "战斗机");
                newItem.put("cd_time", 18.0);
                break;
            case "主炮":
                newItem.put(DatabaseHelper.COLUMN_NAME, "新主炮");
                newItem.put("shell_type", "穿甲弹");
                newItem.put("cd_time", 20.0);
                break;
        }

        adapter.addItem(newItem);
    }

    private void saveAllChanges() {
        if (adapter != null) {
            boolean success = adapter.saveAllChanges(databaseHelper);
            if (success) {
                Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
                loadTableData(currentTable); // 刷新数据
            } else {
                Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
            }
        }
    }
}