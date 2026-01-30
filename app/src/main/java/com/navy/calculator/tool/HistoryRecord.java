package com.navy.calculator.tool;

public class HistoryRecord {
    private int id;
    private String timestamp;
    private int position;
    private String shipName;
    private String shipType;
    private int level;
    private String affection;
    private double reload;
    private String equipmentData;
    private String buffData;
    private String catData;
    private String axisType;
    private String results;
    private String calculationDetails;
    
    // Getter和Setter方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    
    public String getShipName() { return shipName; }
    public void setShipName(String shipName) { this.shipName = shipName; }
    
    public String getShipType() { return shipType; }
    public void setShipType(String shipType) { this.shipType = shipType; }
    
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    
    public String getAffection() { return affection; }
    public void setAffection(String affection) { this.affection = affection; }
    
    public double getReload() { return reload; }
    public void setReload(double reload) { this.reload = reload; }
    
    public String getEquipmentData() { return equipmentData; }
    public void setEquipmentData(String equipmentData) { this.equipmentData = equipmentData; }
    
    public String getBuffData() { return buffData; }
    public void setBuffData(String buffData) { this.buffData = buffData; }
    
    public String getCatData() { return catData; }
    public void setCatData(String catData) { this.catData = catData; }
    
    public String getAxisType() { return axisType; }
    public void setAxisType(String axisType) { this.axisType = axisType; }
    
    public String getResults() { return results; }
    public void setResults(String results) { this.results = results; }
    
    public String getCalculationDetails() { return calculationDetails; }
    public void setCalculationDetails(String calculationDetails) { this.calculationDetails = calculationDetails; }
}