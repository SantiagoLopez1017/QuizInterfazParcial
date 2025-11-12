package com.edu.uptc.handlingobjeto.persistence;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.stream.Collectors;

import com.edu.uptc.handlingobjeto.enums.ETypeFileEnum;
import com.edu.uptc.handlingobjeto.interfaces.IActionsFile;
import com.edu.uptc.handlingobjeto.model.RoomReservation;
import com.edu.uptc.handlingobjeto.constants.CommonConstants;

public class ReservationPersistence extends FilePlain implements IActionsFile {
    private List<RoomReservation> reservations;
    
    public ReservationPersistence() {
        this.reservations = new ArrayList<>();
    }
    
    @Override
    public void loadFile(ETypeFileEnum eTypeFileEnum) {
        if (eTypeFileEnum.equals(ETypeFileEnum.JSON)) {
            loadFileJSON();
        }
    }
    
    @Override
    public void dumpFile(ETypeFileEnum eTypeFileEnum) {
        if (eTypeFileEnum.equals(ETypeFileEnum.JSON)) {
            dumpFileJSON();
        }
    }
    
    private void loadFileJSON() {
        this.reservations.clear();
        String filePath = config.getPathFile() + config.getNameFileReservations();
        List<String> contentInLine = this.reader(filePath)
                .stream().filter(line -> !line.equals("[") && !line.equals("]") &&
                        !line.equals(CommonConstants.BREAK_LINE) &&
                        !line.trim().isEmpty() && !line.trim().isBlank())
                .collect(Collectors.toList());
        
        for (String line : contentInLine) {
            line = line.replace("{", "").replace("},", "").replace("}", "").trim();
            StringTokenizer tokens = new StringTokenizer(line, CommonConstants.COMMA);
            
            String reservationCode = "", entryDate = "", departureDate = "", customerName = "", roomNumber = "", active = "";
            
            while (tokens.hasMoreElements()) {
                String[] keyValue = tokens.nextToken().split(":");
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim().replace("\"", "");
                    String value = escapeValue(keyValue[1].trim());
                    
                    switch (key) {
                        case "reservationCode": reservationCode = value; break;
                        case "entryDate": entryDate = value; break;
                        case "departureDate": departureDate = value; break;
                        case "customerName": customerName = value; break;
                        case "roomNumber": roomNumber = value; break;
                        case "active": active = value; break;
                    }
                }
            }
            
            if (!reservationCode.isEmpty()) {
                LocalDate entry = LocalDate.parse(entryDate);
                LocalDate departure = departureDate.equals("null") ? null : LocalDate.parse(departureDate);
                boolean isActive = Boolean.parseBoolean(active);
                
                RoomReservation reservation = new RoomReservation(reservationCode, entry, departure, customerName, roomNumber);
                reservation.setActive(isActive);
                this.reservations.add(reservation);
            }
        }
    }
    
    private void dumpFileJSON() {
        String rutaArchivo = config.getPathFile() + config.getNameFileReservations();
        List<String> content = new ArrayList<String>();
        content.add(CommonConstants.OPENING_BRACKET);
        
        int contador = 0;
        int total = reservations.size();
        
        for (RoomReservation reservation : this.reservations) {
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append(" \"reservationCode\":\"").append(escape(reservation.getReservationCode())).append("\",");
            json.append(" \"entryDate\":\"").append(reservation.getEntryDate()).append("\",");
            json.append(" \"departureDate\":").append(reservation.getDepartureDate() != null ? "\"" + reservation.getDepartureDate() + "\"" : "null").append(",");
            json.append(" \"customerName\":\"").append(escape(reservation.getCustomerName())).append("\",");
            json.append(" \"roomNumber\":\"").append(escape(reservation.getRoomNumber())).append("\",");
            json.append(" \"active\":").append(reservation.isActive());
            json.append("}");
            
            contador++;
            if (contador < total) {
                json.append(",");
            }
            content.add(json.toString());
        }
        
        content.add(CommonConstants.CLOSING_BRACKET);
        this.writer(rutaArchivo, content);
    }
    
    public boolean addReservation(RoomReservation reservation) {
        if (findReservationByCode(reservation.getReservationCode()) == null) {
            this.reservations.add(reservation);
            dumpFile(ETypeFileEnum.JSON);
            return true;
        }
        return false;
    }
    
    public RoomReservation findReservationByCode(String reservationCode) {
        for (RoomReservation reservation : this.reservations) {
            if (reservation.getReservationCode().equals(reservationCode) && reservation.isActive()) {
                return reservation;
            }
        }
        return null;
    }
    
    public List<RoomReservation> getAllReservations() {
        return this.reservations.stream()
                .filter(RoomReservation::isActive)
                .collect(Collectors.toList());
    }
    
    public List<RoomReservation> getAllReservationsIncludingInactive() {
        return new ArrayList<>(this.reservations);
    }
    
    public boolean updateReservationDeparture(String reservationCode, LocalDate departureDate) {
        RoomReservation reservation = findReservationByCode(reservationCode);
        if (reservation != null) {
            reservation.setDepartureDate(departureDate);
            dumpFile(ETypeFileEnum.JSON);
            return true;
        }
        return false;
    }
    
    public boolean deactivateReservation(String reservationCode) {
        for (RoomReservation reservation : this.reservations) {
            if (reservation.getReservationCode().equals(reservationCode)) {
                reservation.setActive(false);
                dumpFile(ETypeFileEnum.JSON);
                return true;
            }
        }
        return false;
    }
    
    public List<RoomReservation> findReservationsByRoomNumber(String roomNumber) {
        return this.reservations.stream()
                .filter(r -> r.getRoomNumber().equals(roomNumber) && r.isActive())
                .collect(Collectors.toList());
    }
    
    private String escapeValue(String value) {
        return value.replace("\"", "").trim();
    }
    
    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}