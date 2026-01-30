package com.navy.calculator.tool;

public class ShipData {
    private int id;
    private String name;
    private String type;
    private double level1Reload;
    private double level100Reload;
    private double level120Reload;
    private double level125Reload;
    private int equipmentSlots;
    private String equipmentSlotTypes; // JSON格式存储槽位类型
    
    // 构造方法
    public ShipData() {}
    
    public ShipData(String name, String type, double level1Reload, double level100Reload,
                   double level120Reload, double level125Reload, int equipmentSlots, String equipmentSlotTypes) {
        this.name = name;
        this.type = type;
        this.level1Reload = level1Reload;
        this.level100Reload = level100Reload;
        this.level120Reload = level120Reload;
        this.level125Reload = level125Reload;
        this.equipmentSlots = equipmentSlots;
        this.equipmentSlotTypes = equipmentSlotTypes;
    }
    
    // Getter和Setter方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public double getLevel1Reload() { return level1Reload; }
    public void setLevel1Reload(double level1Reload) { this.level1Reload = level1Reload; }
    
    public double getLevel100Reload() { return level100Reload; }
    public void setLevel100Reload(double level100Reload) { this.level100Reload = level100Reload; }
    
    public double getLevel120Reload() { return level120Reload; }
    public void setLevel120Reload(double level120Reload) { this.level120Reload = level120Reload; }
    
    public double getLevel125Reload() { return level125Reload; }
    public void setLevel125Reload(double level125Reload) { this.level125Reload = level125Reload; }
    
    public int getEquipmentSlots() { return equipmentSlots; }
    public void setEquipmentSlots(int equipmentSlots) { this.equipmentSlots = equipmentSlots; }
    
    public String getEquipmentSlotTypes() { return equipmentSlotTypes; }
    public void setEquipmentSlotTypes(String equipmentSlotTypes) { this.equipmentSlotTypes = equipmentSlotTypes; }
    
    /**
     * 根据等级计算装填值（线性插值）
     */
    public double calculateReloadAtLevel(int level) {
        if (level <= 1) return level1Reload;
        if (level <= 100) {
            // 1-100级线性插值
            return level1Reload + (level100Reload - level1Reload) * (level - 1) / 99;
        } else if (level <= 120) {
            // 100-120级线性插值
            return level100Reload + (level120Reload - level100Reload) * (level - 100) / 20;
        } else if (level <= 125) {
            // 120-125级线性插值
            return level120Reload + (level125Reload - level120Reload) * (level - 120) / 5;
        } else {
            // 超过125级按125级计算
            return level125Reload;
        }
    }
}