package com.navy.calculator.tool;

public class Constants {
    
    // 数据库常量
    public static final String DATABASE_NAME = "navy_calculator.db";
    public static final int DATABASE_VERSION = 1;
    
    // 表名
    public static final String TABLE_SHIPS = "ships";
    public static final String TABLE_PLANES = "planes";
    public static final String TABLE_MAIN_GUNS = "main_guns";
    public static final String TABLE_HISTORY = "history";
    
    // SharedPreferences键
    public static final String PREFS_NAME = "calculator_prefs";
    public static final String KEY_CURRENT_POSITION = "current_position";
    public static final String KEY_CONFIG_PREFIX = "config_";
    
    // 船类型
    public static final int SHIP_TYPE_CARRIER = 0;      // 航
    public static final int SHIP_TYPE_BATTLESHIP = 1;   // 战
    public static final int SHIP_TYPE_AVIATION_BATTLESHIP = 2; // 航战
    
    // 好感度系数
    public static final double AFFECTION_LOVE = 1.06;       // 爱
    public static final double AFFECTION_LIKE = 1.03;       // 喜欢
    public static final double AFFECTION_FRIENDLY = 1.00;   // 友好
    public static final double AFFECTION_STRANGER = 0.97;   // 陌生
    
    // 轴类型
    public static final int AXIS_NONE = 0;
    public static final int AXIS_20S = 1;
    public static final int AXIS_26S = 2;
    
    // 轴系数
    public static final double[] AXIS_20S_MULTIPLIERS = {0.9, 1.0, 1.1};
    public static final double[] AXIS_26S_MULTIPLIERS = {0.85, 1.0, 1.15};
    
    // 默认值
    public static final int DEFAULT_LEVEL = 100;
    public static final String DEFAULT_AFFECTION = "友好";
    public static final String DEFAULT_SHIP_TYPE = "请选择类型";
    public static final String DEFAULT_SHIP_NAME = "请选择船名";
    
    // 输入限制
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 125;
    public static final double MIN_BUFF_VALUE = -100;
    public static final double MAX_BUFF_VALUE = 1000;
    public static final double MIN_CAT_VALUE = 0;
    public static final double MAX_CAT_VALUE = 100;
}