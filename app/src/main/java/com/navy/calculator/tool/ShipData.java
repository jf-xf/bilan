package com.navy.calculator.tool;

public class ShipData {
    public String shipType;
    public String shipName;
    public int level;
    public double reload;
    public String affection;
    public String buff1Type;
    public double buff1Value;
    public String buff2Type;
    public double buff2Value;
    public String cat1Type;
    public double cat1Value;
    public String cat2Type;
    public double cat2Value;
    public String plane1;
    public String plane2;
    public String plane3;
    public String mainGun;
    public String axis;
    public double displayTime;
    public double actualTime;
    public double result;

    public ShipData() {
        // 默认值
        shipType = "航";
        level = 1;
        affection = "爱";
        axis = "无";
        displayTime = 0;
        actualTime = 0;
        result = 0;
    }
}
