package com.navy.calculator.tool;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "NavalCalculator.db";
    private static final int DATABASE_VERSION = 1;

    // 表名
    public static final String TABLE_SHIPS = "ships";
    public static final String TABLE_PLANE = "plane";
    public static final String TABLE_MAIN_GUN = "main_gun";

    // 通用列名
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_RELOAD = "reload";
    public static final String COLUMN_AFFECTION = "affection";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建船表（所有类型都在一个表中）
        String createShipsTable = "CREATE TABLE " + TABLE_SHIPS + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_NAME + " TEXT," +
                COLUMN_TYPE + " TEXT," +
                "level_1_reload REAL," +
                "level_100_reload REAL," +
                "level_120_reload REAL," +
                "level_125_reload REAL," +
                "slot1_type TEXT," +
                "slot1_count INTEGER," +
                "slot2_type TEXT," +
                "slot2_count INTEGER," +
                "slot3_type TEXT," +
                "slot3_count INTEGER," +
                "main_gun_slots INTEGER," +
                "plane_slots INTEGER," +
                "default_affection TEXT)";
        db.execSQL(createShipsTable);

        // 创建舰载机表
        String createPlaneTable = "CREATE TABLE " + TABLE_PLANE + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_NAME + " TEXT," +
                "plane_type TEXT," +
                "cd_time REAL)";
        db.execSQL(createPlaneTable);

        // 创建主炮表
        String createMainGunTable = "CREATE TABLE " + TABLE_MAIN_GUN + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_NAME + " TEXT," +
                "shell_type TEXT," +
                "cd_time REAL)";
        db.execSQL(createMainGunTable);

        // 插入示例数据
        insertSampleData(db);
    }

    private void insertSampleData(SQLiteDatabase db) {
        // 插入舰载机数据
        insertPlane(db, "零战五二型", "战斗机", 18.1);
        insertPlane(db, "烈风", "战斗机", 17.6);
        insertPlane(db, "九七式舰攻", "鱼雷机", 19.2);
        insertPlane(db, "流星", "鱼雷机", 18.5);
        insertPlane(db, "九九式舰爆", "轰炸机", 20.1);
        insertPlane(db, "彗星", "轰炸机", 19.8);

        // 插入主炮数据
        insertMainGun(db, "46cm三连装炮", "穿甲弹", 20.0);
        insertMainGun(db, "38cm四连装炮", "高爆弹", 18.5);
        insertMainGun(db, "41cm连装炮", "穿甲弹", 19.2);

        // 插入船数据 - 航母
        insertShip(db, "赤城", "航", 100.0, 120.0, 125.0, 128.0,
                "战斗机", 2, "鱼雷机", 2, "轰炸机", 2, 0, 0, "爱");
        insertShip(db, "加贺", "航", 105.0, 125.0, 130.0, 133.0,
                "战斗机", 2, "鱼雷机", 2, "轰炸机", 2, 0, 0, "爱");

        // 特殊航母 - 有一个主炮槽位
        insertShip(db, "航母D", "航", 100.0, 120.0, 125.0, 128.0,
                "主炮", 1, "鱼雷机", 2, "轰炸机", 2, 0, 0, "爱");
        // 特殊航母 - 只有两个槽位
        insertShip(db, "航母E", "航", 95.0, 115.0, 120.0, 123.0,
                "战斗机", 2, "鱼雷机", 2, null, 0, 0, 0, "爱");

        // 插入战列舰数据
        insertShip(db, "大和", "战", 110.0, 130.0, 135.0, 138.0,
                null, 0, null, 0, null, 0, 3, 0, "爱");
        insertShip(db, "武藏", "战", 112.0, 132.0, 137.0, 140.0,
                null, 0, null, 0, null, 0, 3, 0, "爱");

        // 插入航战数据
        insertShip(db, "伊势", "航战", 105.0, 125.0, 130.0, 133.0,
                null, 0, null, 0, null, 0, 2, 2, "爱");
        insertShip(db, "日向", "航战", 107.0, 127.0, 132.0, 135.0,
                null, 0, null, 0, null, 0, 2, 2, "爱");
    }

    private void insertShip(SQLiteDatabase db, String name, String type,
                            double l1, double l100, double l120, double l125,
                            String slot1Type, int slot1Count,
                            String slot2Type, int slot2Count,
                            String slot3Type, int slot3Count,
                            int mainGunSlots, int planeSlots, String affection) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NAME, name);
        cv.put(COLUMN_TYPE, type);
        cv.put("level_1_reload", l1);
        cv.put("level_100_reload", l100);
        cv.put("level_120_reload", l120);
        cv.put("level_125_reload", l125);
        cv.put("slot1_type", slot1Type);
        cv.put("slot1_count", slot1Count);
        cv.put("slot2_type", slot2Type);
        cv.put("slot2_count", slot2Count);
        cv.put("slot3_type", slot3Type);
        cv.put("slot3_count", slot3Count);
        cv.put("main_gun_slots", mainGunSlots);
        cv.put("plane_slots", planeSlots);
        cv.put("default_affection", affection);
        db.insert(TABLE_SHIPS, null, cv);
    }

    private void insertPlane(SQLiteDatabase db, String name, String type, double cdTime) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NAME, name);
        cv.put("plane_type", type);
        cv.put("cd_time", cdTime);
        db.insert(TABLE_PLANE, null, cv);
    }

    private void insertMainGun(SQLiteDatabase db, String name, String shellType, double cdTime) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NAME, name);
        cv.put("shell_type", shellType);
        cv.put("cd_time", cdTime);
        db.insert(TABLE_MAIN_GUN, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SHIPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLANE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MAIN_GUN);
        onCreate(db);
    }

    // 根据类型获取船列表
    public List<String> getShipsByType(String shipType) {
        List<String> ships = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_SHIPS, new String[]{COLUMN_NAME},
                COLUMN_TYPE + " = ?", new String[]{shipType}, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                ships.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return ships;
    }

    // 获取所有舰载机
    public List<String> getAllPlanes() {
        List<String> planes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PLANE, new String[]{COLUMN_NAME}, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                planes.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return planes;
    }

    // 根据类型获取舰载机
    public List<String> getPlanesByType(String type) {
        List<String> planes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        if ("舰载机".equals(type)) {
            // 返回所有舰载机
            return getAllPlanes();
        } else if (type.contains("+")) {
            // 组合类型，如"战斗机+轰炸机"
            String[] types = type.split("\\+");
            StringBuilder placeholders = new StringBuilder();
            for (int i = 0; i < types.length; i++) {
                if (i > 0) placeholders.append(",");
                placeholders.append("?");
            }

            String selection = "plane_type IN (" + placeholders + ")";
            Cursor cursor = db.query(TABLE_PLANE, new String[]{COLUMN_NAME},
                    selection, types, null, null, null);

            if (cursor.moveToFirst()) {
                do {
                    planes.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
            cursor.close();
        } else {
            // 单一类型
            Cursor cursor = db.query(TABLE_PLANE, new String[]{COLUMN_NAME},
                    "plane_type = ?", new String[]{type}, null, null, null);

            if (cursor.moveToFirst()) {
                do {
                    planes.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return planes;
    }

    // 获取所有主炮
    public List<String> getAllMainGuns() {
        List<String> guns = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MAIN_GUN, new String[]{COLUMN_NAME}, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                guns.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return guns;
    }

    // 获取船的装备槽位信息
    public ShipSlotInfo getShipSlotInfo(String shipName) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_SHIPS, null, COLUMN_NAME + " = ?",
                new String[]{shipName}, null, null, null);

        if (cursor.moveToFirst()) {
            ShipSlotInfo info = new ShipSlotInfo();
            info.shipType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
            info.slot1Type = cursor.getString(cursor.getColumnIndexOrThrow("slot1_type"));
            info.slot1Count = cursor.getInt(cursor.getColumnIndexOrThrow("slot1_count"));
            info.slot2Type = cursor.getString(cursor.getColumnIndexOrThrow("slot2_type"));
            info.slot2Count = cursor.getInt(cursor.getColumnIndexOrThrow("slot2_count"));
            info.slot3Type = cursor.getString(cursor.getColumnIndexOrThrow("slot3_type"));
            info.slot3Count = cursor.getInt(cursor.getColumnIndexOrThrow("slot3_count"));
            info.mainGunSlots = cursor.getInt(cursor.getColumnIndexOrThrow("main_gun_slots"));
            info.planeSlots = cursor.getInt(cursor.getColumnIndexOrThrow("plane_slots"));

            cursor.close();
            return info;
        }
        cursor.close();
        return null;
    }

    // 计算装填值
    public double calculateReload(String shipName, int level, String affection) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_SHIPS,
                new String[]{"level_1_reload", "level_100_reload", "level_120_reload", "level_125_reload"},
                COLUMN_NAME + " = ?", new String[]{shipName}, null, null, null);

        if (cursor.moveToFirst()) {
            double level1 = cursor.getDouble(0);
            double level100 = cursor.getDouble(1);
            double level120 = cursor.getDouble(2);
            double level125 = cursor.getDouble(3);

            // 线性插值计算等级对应的装填
            double baseReload = interpolateReload(level, level1, level100, level120, level125);

            // 好感加成
            double affectionMultiplier = getAffectionMultiplier(affection);

            cursor.close();
            return baseReload * affectionMultiplier;
        }
        cursor.close();
        return 0;
    }

    private double interpolateReload(int level, double l1, double l100, double l120, double l125) {
        if (level <= 1) return l1;
        if (level >= 125) return l125;

        if (level <= 100) {
            // 1-100级线性插值
            return l1 + (l100 - l1) * (level - 1) / 99;
        } else if (level <= 120) {
            // 100-120级线性插值
            return l100 + (l120 - l100) * (level - 100) / 20;
        } else {
            // 120-125级线性插值
            return l120 + (l125 - l120) * (level - 120) / 5;
        }
    }

    private double getAffectionMultiplier(String affection) {
        switch (affection) {
            case "爱": return 1.06;
            case "喜欢": return 1.03;
            case "友好": return 1.0;
            case "陌生": return 0.97;
            default: return 1.0;
        }
    }

    // 获取舰载机CD时间
    public double getPlaneCD(String planeName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PLANE, new String[]{"cd_time"},
                COLUMN_NAME + " = ?", new String[]{planeName}, null, null, null);
        if (cursor.moveToFirst()) {
            double cd = cursor.getDouble(0);
            cursor.close();
            return cd;
        }
        cursor.close();
        return 0;
    }

    // 获取主炮CD时间
    public double getMainGunCD(String gunName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MAIN_GUN, new String[]{"cd_time"},
                COLUMN_NAME + " = ?", new String[]{gunName}, null, null, null);
        if (cursor.moveToFirst()) {
            double cd = cursor.getDouble(0);
            cursor.close();
            return cd;
        }
        cursor.close();
        return 0;
    }

    public static class ShipSlotInfo {
        public String shipType;
        public String slot1Type;
        public int slot1Count;
        public String slot2Type;
        public int slot2Count;
        public String slot3Type;
        public int slot3Count;
        public int mainGunSlots;
        public int planeSlots;
    }
}