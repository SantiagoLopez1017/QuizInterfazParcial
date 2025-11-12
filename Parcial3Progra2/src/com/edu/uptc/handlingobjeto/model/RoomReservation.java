package com.edu.uptc.handlingobjeto.model;

import java.time.LocalDate;

public class RoomReservation {
    private String reservationCode;
    private LocalDate entryDate;
    private LocalDate departureDate;
    private String customerName;
    private String roomNumber;
    private boolean active;
    
    public RoomReservation() {}
    
    public RoomReservation(String reservationCode, LocalDate entryDate, LocalDate departureDate, 
                          String customerName, String roomNumber) {
        this.reservationCode = reservationCode;
        this.entryDate = entryDate;
        this.departureDate = departureDate;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.active = true;
    }

    public RoomReservation(String reservationCode, LocalDate entryDate, LocalDate departureDate, 
                          String customerName, String roomNumber, boolean active) {
        this.reservationCode = reservationCode;
        this.entryDate = entryDate;
        this.departureDate = departureDate;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.active = active;
    }

    public String getReservationCode() {
        return reservationCode;
    }

    public void setReservationCode(String reservationCode) {
        this.reservationCode = reservationCode;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(LocalDate departureDate) {
        this.departureDate = departureDate;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "RoomReservation [reservationCode=" + reservationCode + ", entryDate=" + entryDate + ", departureDate="
                + departureDate + ", customerName=" + customerName + ", roomNumber=" + roomNumber + ", active=" + active
                + "]";
    }
}
