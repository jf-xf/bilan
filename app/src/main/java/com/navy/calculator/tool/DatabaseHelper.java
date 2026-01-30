package com.navy.calculator.tool;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

import com.navy.calculator.tool.HistoryRecord;

public class DatabaseHelper extends SQLiteOpenHelper {
    
    private static final String TAG = "DatabaseHelper";
    
    // 创建船只表
    private static final String CREATE_TABLE_SHIPS = 
            "CREATE TABLE " + Constants.TABLE_SHIPS + "(" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL UNIQUE," +
            "type TEXT NOT NULL," +
            "level_1_reload REAL," +
            "level_100_reload REAL," +
            "level_120_reload REAL," +
            "level_125_reload REAL," +
            "equipment_slots INTEGER," +
            "equipment_slot_types TEXT" +
            ")";
    
    // 创建舰载机表
    private static final String CREATE_TABLE_PLANES = 
            "CREATE TABLE " + Constants.TABLE_PLANES + "(" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL UNIQUE," +
            "type TEXT NOT NULL," +
            "cooldown REAL," +
            "reload_bonus REAL DEFAULT 0," +
            "aviation_bonus REAL DEFAULT 0," +
            "firepower_bonus REAL DEFAULT 0," +
            "torpedo_bonus REAL DEFAULT 0," +
            "aa_bonus REAL DEFAULT 0" +
            ")";
    
    // 创建主炮表
    private static final String CREATE_TABLE_MAIN_GUNS = 
            "CREATE TABLE " + Constants.TABLE_MAIN_GUNS + "(" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL UNIQUE," +
            "type TEXT NOT NULL," +
            "cooldown REAL," +
            "reload_bonus REAL DEFAULT 0," +
            "firepower_bonus REAL DEFAULT 0," +
            "hit_rate_bonus REAL DEFAULT 0," +
            "armor_piercing REAL DEFAULT 0" +
            ")";
    
    // 创建历史记录表
    private static final String CREATE_TABLE_HISTORY = 
            "CREATE TABLE " + Constants.TABLE_HISTORY + "(" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP," +
            "position INTEGER," +
            "ship_name TEXT," +
            "ship_type TEXT," +
            "level INTEGER," +
            "affection TEXT," +
            "reload REAL," +
            "equipment_data TEXT," +
            "buff_data TEXT," +
            "cat_data TEXT," +
            "axis_type TEXT," +
            "results TEXT," +
            "calculation_details TEXT" +
            ")";
    
    public DatabaseHelper(Context context) {
        super(context, Constants.DATABASE_NAME, null, Constants.DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建所有表
        db.execSQL(CREATE_TABLE_SHIPS);
        db.execSQL(CREATE_TABLE_PLANES);
        db.execSQL(CREATE_TABLE_MAIN_GUNS);
        db.execSQL(CREATE_TABLE_HISTORY);
        
        // 插入默认数据
        insertDefaultData(db);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 升级数据库
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_SHIPS);
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_PLANES);
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_MAIN_GUNS);
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_HISTORY);
        onCreate(db);
    }
    
    /**
     * 插入默认数据
     */
    private void insertDefaultData(SQLiteDatabase db) {
        try {
            // 插入默认船只数据
            insertDefaultShips(db);
            // 插入默认舰载机数据
            insertDefaultPlanes(db);
            // 插入默认主炮数据
            insertDefaultMainGuns(db);
        } catch (Exception e) {
            Log.e(TAG, "插入默认数据失败: " + e.getMessage());
        }
    }
    
    private void insertDefaultShips(SQLiteDatabase db) {
        // 航母示例
        ContentValues cv1 = new ContentValues();
        cv1.put("name", "企业");
        cv1.put("type", "航");
        cv1.put("level_1_reload", 85);
        cv1.put("level_100_reload", 120);
        cv1.put("level_120_reload", 125);
        cv1.put("level_125_reload", 128);
        cv1.put("equipment_slots", 3);
        cv1.put("equipment_slot_types", "[\"fighter\", \"torpedo\", \"bomber\"]");
        db.insert(Constants.TABLE_SHIPS, null, cv1);
        
        // 战列舰示例
        ContentValues cv2 = new ContentValues();
        cv2.put("name", "俾斯麦");
        cv2.put("type", "战");
        cv2.put("level_1_reload", 60);
        cv2.put("level_100_reload", 90);
        cv2.put("level_120_reload", 95);
        cv2.put("level_125_reload", 98);
        cv2.put("equipment_slots", 1);
        cv2.put("equipment_slot_types", "[\"main_gun\"]");
        db.insert(Constants.TABLE_SHIPS, null, cv2);
        
        // 航战示例
        ContentValues cv3 = new ContentValues();
        cv3.put("name", "伊势改");
        cv3.put("type", "航战");
        cv3.put("level_1_reload", 70);
        cv1.put("level_100_reload", 100);
        cv1.put("level_120_reload", 105);
        cv1.put("level_125_reload", 108);
        cv3.put("equipment_slots", 2);
        cv3.put("equipment_slot_types", "[\"plane\", \"main_gun\"]");
        db.insert(Constants.TABLE_SHIPS, null, cv3);
    }
    
    private void insertDefaultPlanes(SQLiteDatabase db) {
        // 战斗机示例
        insertPlane(db, "零战五二型", "战斗机", 5.5, 5, 10, 0, 0, 20);
        insertPlane(db, "海喷火", "战斗机", 6.0, 8, 15, 0, 0, 25);
        
        // 鱼雷机示例
        insertPlane(db, "天山", "鱼雷机", 7.0, 3, 0, 0, 25, 0);
        insertPlane(db, "梭鱼", "鱼雷机", 7.5, 5, 0, 0, 30, 0);
        
        // 轰炸机示例
        insertPlane(db, "彗星", "轰炸机", 8.0, 4, 0, 20, 0, 0);
        insertPlane(db, "BTD", "轰炸机", 8.5, 6, 0, 25, 0, 0);
        
        // 组合类型示例
        insertPlane(db, "Ju-87C", "组合类型", 7.2, 4, 8, 12, 8, 10);
    }
    
    private void insertPlane(SQLiteDatabase db, String name, String type, double cooldown,
                            double reloadBonus, double aviationBonus, double firepowerBonus,
                            double torpedoBonus, double aaBonus) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("type", type);
        cv.put("cooldown", cooldown);
        cv.put("reload_bonus", reloadBonus);
        cv.put("aviation_bonus", aviationBonus);
        cv.put("firepower_bonus", firepowerBonus);
        cv.put("torpedo_bonus", torpedoBonus);
        cv.put("aa_bonus", aaBonus);
        db.insert(Constants.TABLE_PLANES, null, cv);
    }
    
    private void insertDefaultMainGuns(SQLiteDatabase db) {
        // 普通主炮
        insertMainGun(db, "381mm三连装炮", "普通主炮", 20.0, 5, 15, 2, 0);
        insertMainGun(db, "406mm三连装炮", "普通主炮", 22.0, 8, 20, 1, 0);
        
        // 穿甲弹
        insertMainGun(db, "MK6三连装炮", "穿甲弹", 24.0, 10, 25, 0, 50);
        insertMainGun(db, "46cm三连装炮", "穿甲弹", 26.0, 12, 28, -1, 60);
        
        // 高爆弹
        insertMainGun(db, "三联装203mm主炮", "高爆弹", 18.0, 3, 18, 3, 0);
    }
    
    private void insertMainGun(SQLiteDatabase db, String name, String type, double cooldown,
                              double reloadBonus, double firepowerBonus, double hitRateBonus,
                              double armorPiercing) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("type", type);
        cv.put("cooldown", cooldown);
        cv.put("reload_bonus", reloadBonus);
        cv.put("firepower_bonus", firepowerBonus);
        cv.put("hit_rate_bonus", hitRateBonus);
        cv.put("armor_piercing", armorPiercing);
        db.insert(Constants.TABLE_MAIN_GUNS, null, cv);
    }
    
    // ==================== 船只相关操作 ====================
    
    /**
     * 获取所有船只
     */
    public List<ShipData> getAllShips() {
        List<ShipData> shipList = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        
        Cursor cursor = db.query(Constants.TABLE_SHIPS,
                null, null, null, null, null, "name ASC");
        
        if (cursor.moveToFirst()) {
            do {
                ShipData ship = cursorToShip(cursor);
                shipList.add(ship);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return shipList;
    }
    
    /**
     * 根据类型获取船只
     */
    public List<String> getShipNamesByType(String type) {
        List<String> shipNames = new ArrayList<>();
        shipNames.add("请选择船名"); // 添加默认选项
        
        SQLiteDatabase db = getReadableDatabase();
        String selection = "type = ?";
        String[] selectionArgs = {type};
        
        Cursor cursor = db.query(Constants.TABLE_SHIPS,
                new String[]{"name"}, selection, selectionArgs, null, null, "name ASC");
        
        if (cursor.moveToFirst()) {
            do {
                shipNames.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return shipNames;
    }
    
    /**
     * 根据船名获取船只数据
     */
    public ShipData getShipByName(String name) {
        SQLiteDatabase db = getReadableDatabase();
        String selection = "name = ?";
        String[] selectionArgs = {name};
        
        Cursor cursor = db.query(Constants.TABLE_SHIPS,
                null, selection, selectionArgs, null, null, null);
        
        ShipData ship = null;
        if (cursor.moveToFirst()) {
            ship = cursorToShip(cursor);
        }
        
        cursor.close();
        return ship;
    }
    
    /**
     * 计算船只装填值
     */
    public double calculateShipReload(String shipName, int level, String affection) {
        ShipData ship = getShipByName(shipName);
        if (ship == null) {
            return 0;
        }
        
        // 计算基础装填
        double baseReload = ship.calculateReloadAtLevel(level);
        
        // 应用好感度系数
        double affectionMultiplier = getAffectionMultiplier(affection);
        return baseReload * affectionMultiplier;
    }
    
    /**
     * 获取好感度系数
     */
    private double getAffectionMultiplier(String affection) {
        switch (affection) {
            case "爱": return Constants.AFFECTION_LOVE;
            case "喜欢": return Constants.AFFECTION_LIKE;
            case "友好": return Constants.AFFECTION_FRIENDLY;
            case "陌生": return Constants.AFFECTION_STRANGER;
            default: return 1.0;
        }
    }
    
    /**
     * 获取船只的装备槽位类型
     */
    public List<String> getEquipmentSlotTypes(String shipName) {
        List<String> slotTypes = new ArrayList<>();
        ShipData ship = getShipByName(shipName);
        
        if (ship != null && ship.getEquipmentSlotTypes() != null) {
            try {
                JSONArray jsonArray = new JSONArray(ship.getEquipmentSlotTypes());
                for (int i = 0; i < jsonArray.length(); i++) {
                    slotTypes.add(jsonArray.getString(i));
                }
            } catch (JSONException e) {
                Log.e(TAG, "解析装备槽位类型失败: " + e.getMessage());
            }
        }
        
        return slotTypes;
    }
    
    // ==================== 舰载机相关操作 ====================
    
    /**
     * 获取所有舰载机
     */
    public List<String> getAllPlanes() {
        List<String> planes = new ArrayList<>();
        planes.add("请选择舰载机"); // 添加默认选项
        
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(Constants.TABLE_PLANES,
                new String[]{"name"}, null, null, null, null, "name ASC");
        
        if (cursor.moveToFirst()) {
            do {
                planes.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return planes;
    }
    
    /**
     * 根据类型获取舰载机
     */
    public List<String> getPlanesByType(String type) {
        List<String> planes = new ArrayList<>();
        planes.add("请选择舰载机"); // 添加默认选项
        
        SQLiteDatabase db = getReadableDatabase();
        String selection = "type = ?";
        String[] selectionArgs = {type};
        
        Cursor cursor = db.query(Constants.TABLE_PLANES,
                new String[]{"name"}, selection, selectionArgs, null, null, "name ASC");
        
        if (cursor.moveToFirst()) {
            do {
                planes.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return planes;
    }
    
    /**
     * 获取舰载机CD时间
     */
    public double getPlaneCooldown(String planeName) {
        if (planeName.equals("请选择舰载机")) {
            return 0;
        }
        
        SQLiteDatabase db = getReadableDatabase();
        String selection = "name = ?";
        String[] selectionArgs = {planeName};
        
        Cursor cursor = db.query(Constants.TABLE_PLANES,
                new String[]{"cooldown"}, selection, selectionArgs, null, null, null);
        
        double cooldown = 0;
        if (cursor.moveToFirst()) {
            cooldown = cursor.getDouble(0);
        }
        
        cursor.close();
        return cooldown;
    }
    
    // ==================== 主炮相关操作 ====================
    
    /**
     * 获取所有主炮
     */
    public List<String> getAllMainGuns() {
        List<String> guns = new ArrayList<>();
        guns.add("请选择主炮"); // 添加默认选项
        
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(Constants.TABLE_MAIN_GUNS,
                new String[]{"name"}, null, null, null, null, "name ASC");
        
        if (cursor.moveToFirst()) {
            do {
                guns.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return guns;
    }
    
    /**
     * 获取主炮CD时间
     */
    public double getMainGunCooldown(String gunName) {
        if (gunName.equals("请选择主炮")) {
            return 0;
        }
        
        SQLiteDatabase db = getReadableDatabase();
        String selection = "name = ?";
        String[] selectionArgs = {gunName};
        
        Cursor cursor = db.query(Constants.TABLE_MAIN_GUNS,
                new String[]{"cooldown"}, selection, selectionArgs, null, null, null);
        
        double cooldown = 0;
        if (cursor.moveToFirst()) {
            cooldown = cursor.getDouble(0);
        }
        
        cursor.close();
        return cooldown;
    }
    
    // ==================== 历史记录相关操作 ====================
    
    /**
     * 保存历史记录
     */
    public long saveHistory(HistoryRecord record) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put("position", record.getPosition());
        values.put("ship_name", record.getShipName());
        values.put("ship_type", record.getShipType());
        values.put("level", record.getLevel());
        values.put("affection", record.getAffection());
        values.put("reload", record.getReload());
        values.put("equipment_data", record.getEquipmentData());
        values.put("buff_data", record.getBuffData());
        values.put("cat_data", record.getCatData());
        values.put("axis_type", record.getAxisType());
        values.put("results", record.getResults());
        values.put("calculation_details", record.getCalculationDetails());
        
        return db.insert(Constants.TABLE_HISTORY, null, values);
    }
    
    /**
     * 获取所有历史记录
     */
    public List<HistoryRecord> getAllHistory() {
        List<HistoryRecord> historyList = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        
        Cursor cursor = db.query(Constants.TABLE_HISTORY,
                null, null, null, null, null, "timestamp DESC");
        
        if (cursor.moveToFirst()) {
            do {
                HistoryRecord record = cursorToHistoryRecord(cursor);
                historyList.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return historyList;
    }
    
    /**
     * 清空历史记录
     */
    public int clearAllHistory() {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(Constants.TABLE_HISTORY, null, null);
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * Cursor转换为ShipData
     */
    private ShipData cursorToShip(Cursor cursor) {
        ShipData ship = new ShipData();
        ship.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        ship.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        ship.setType(cursor.getString(cursor.getColumnIndexOrThrow("type")));
        ship.setLevel1Reload(cursor.getDouble(cursor.getColumnIndexOrThrow("level_1_reload")));
        ship.setLevel100Reload(cursor.getDouble(cursor.getColumnIndexOrThrow("level_100_reload")));
        ship.setLevel120Reload(cursor.getDouble(cursor.getColumnIndexOrThrow("level_120_reload")));
        ship.setLevel125Reload(cursor.getDouble(cursor.getColumnIndexOrThrow("level_125_reload")));
        ship.setEquipmentSlots(cursor.getInt(cursor.getColumnIndexOrThrow("equipment_slots")));
        ship.setEquipmentSlotTypes(cursor.getString(cursor.getColumnIndexOrThrow("equipment_slot_types")));
        return ship;
    }
    
    /**
     * Cursor转换为HistoryRecord
     */
    private HistoryRecord cursorToHistoryRecord(Cursor cursor) {
        HistoryRecord record = new HistoryRecord();
        record.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        record.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow("timestamp")));
        record.setPosition(cursor.getInt(cursor.getColumnIndexOrThrow("position")));
        record.setShipName(cursor.getString(cursor.getColumnIndexOrThrow("ship_name")));
        record.setShipType(cursor.getString(cursor.getColumnIndexOrThrow("ship_type")));
        record.setLevel(cursor.getInt(cursor.getColumnIndexOrThrow("level")));
        record.setAffection(cursor.getString(cursor.getColumnIndexOrThrow("affection")));
        record.setReload(cursor.getDouble(cursor.getColumnIndexOrThrow("reload")));
        record.setEquipmentData(cursor.getString(cursor.getColumnIndexOrThrow("equipment_data")));
        record.setBuffData(cursor.getString(cursor.getColumnIndexOrThrow("buff_data")));
        record.setCatData(cursor.getString(cursor.getColumnIndexOrThrow("cat_data")));
        record.setAxisType(cursor.getString(cursor.getColumnIndexOrThrow("axis_type")));
        record.setResults(cursor.getString(cursor.getColumnIndexOrThrow("results")));
        record.setCalculationDetails(cursor.getString(cursor.getColumnIndexOrThrow("calculation_details")));
        return record;
    }
    
    // ==================== 数据库管理相关 ====================
    
    /**
     * 获取表数据（用于Excel显示）
     */
    public Cursor getTableData(String tableName) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(tableName, null, null, null, null, null, null);
    }
    
    /**
     * 获取表的列名
     */
    public String[] getTableColumns(String tableName) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + tableName + " LIMIT 1", null);
        if (cursor != null) {
            String[] columns = cursor.getColumnNames();
            cursor.close();
            return columns;
        }
        return new String[0];
    }
}
