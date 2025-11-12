package com.edu.uptc.handlingobjeto.model;

import com.edu.uptc.handlingobjeto.enums.RoomType;
import com.edu.uptc.handlingobjeto.enums.RoomStatus;

public class HotelRoom {
    private String roomNumber;
    private RoomType typeOfRoom;
    private RoomStatus status;
    private String employeeName;
    
    public HotelRoom() {}
    
    public HotelRoom(String roomNumber, RoomType typeOfRoom, RoomStatus status, String employeeName) {
        this.roomNumber = roomNumber;
        this.typeOfRoom = typeOfRoom;
        this.status = status;
        this.employeeName = employeeName;
    }
    
    public String getRoomNumber() {
    	return roomNumber; 
    	}
    public void setRoomNumber(String roomNumber) {
    	this.roomNumber = roomNumber; 
    	}
    
    public RoomType getTypeOfRoom() {
    	return typeOfRoom; 
    	}
    public void setTypeOfRoom(RoomType typeOfRoom) {
    	this.typeOfRoom = typeOfRoom; 
    	}
    
    public RoomStatus getStatus() {
    	return status; 
    	}
    public void setStatus(RoomStatus status) {
    	this.status = status; 
    	}
    
    public String getEmployeeName() {
    	return employeeName; 
    	}
    public void setEmployeeName(String employeeName) {
    	this.employeeName = employeeName; 
    	}
    
    @Override
    public String toString() {
        return "HotelRoom{roomNumber='" + roomNumber + "', typeOfRoom=" + typeOfRoom + 
               ", status=" + status + ", employeeName='" + employeeName + "'}";
    }
}
