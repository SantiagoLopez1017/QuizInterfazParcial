// Entity.java - MODELO GENÉRICO (cambiar según el parcial)
package com.edu.uptc.handlingobjeto.model;

import java.io.Serializable;

public class Entity implements Serializable {
    private String code;        // ID principal
    private String name;        // Atributo 1
    private String attribute1;  // Atributo 2  
    private int attribute2;     // Atributo 3
    private double attribute3;  // Atributo 4
    
    public Entity() {}
    
    public Entity(String code, String name, String attribute1, int attribute2, double attribute3) {
        this.code = code;
        this.name = name;
        this.attribute1 = attribute1;
        this.attribute2 = attribute2;
        this.attribute3 = attribute3;
    }
    
    // Getters y Setters
    public String getCode() {
    	return code; 
    	}
    public void setCode(String code) { 
    	this.code = code;
    	}
    
    public String getName() { 
    	return name; 
    	}
    public void setName(String name) {
    	this.name = name; 
    	}
    
    public String getAttribute1() {
    	return attribute1; 
    	}
    public void setAttribute1(String attribute1) {
    	this.attribute1 = attribute1; 
    	}
    
    public int getAttribute2() {
    	return attribute2; 
    	}
    public void setAttribute2(int attribute2) {
    	this.attribute2 = attribute2; 
    	}
    
    public double getAttribute3() {
    	return attribute3; 
    	}
    public void setAttribute3(double attribute3) {
    	this.attribute3 = attribute3; 
    	}
    
    @Override
    public String toString() {
        return "Entity{code='" + code + "', name='" + name + "', attribute1='" + attribute1 + 
               "', attribute2=" + attribute2 + ", attribute3=" + attribute3 + "}";
    }
}