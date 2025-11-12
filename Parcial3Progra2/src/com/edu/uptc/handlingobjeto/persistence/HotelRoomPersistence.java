package com.edu.uptc.handlingobjeto.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.stream.Collectors;

import com.edu.uptc.handlingobjeto.enums.ETypeFileEnum;
import com.edu.uptc.handlingobjeto.enums.RoomStatus;
import com.edu.uptc.handlingobjeto.enums.RoomType;
import com.edu.uptc.handlingobjeto.interfaces.IActionsFile;
import com.edu.uptc.handlingobjeto.model.HotelRoom;
import com.edu.uptc.handlingobjeto.constants.CommonConstants;

public class HotelRoomPersistence extends FilePlain implements IActionsFile {
    private List<HotelRoom> rooms;
    
    public HotelRoomPersistence() {
        this.rooms = new ArrayList<>();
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
        this.rooms.clear();
        String filePath = config.getPathFile() + config.getNameFileRooms();
        List<String> contentInLine = this.reader(filePath)
                .stream().filter(line -> !line.equals("[") && !line.equals("]") &&
                        !line.equals(CommonConstants.BREAK_LINE) &&
                        !line.trim().isEmpty() && !line.trim().isBlank())
                .collect(Collectors.toList());
        
        for (String line : contentInLine) {
            line = line.replace("{", "").replace("},", "").replace("}", "").trim();
            StringTokenizer tokens = new StringTokenizer(line, CommonConstants.COMMA);
            
            String roomNumber = "", typeOfRoom = "", status = "", employeeName = "";
            
            while (tokens.hasMoreElements()) {
                String[] keyValue = tokens.nextToken().split(":");
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim().replace("\"", "");
                    String value = escapeValue(keyValue[1].trim());
                    
                    switch (key) {
                        case "roomNumber": roomNumber = value; break;
                        case "typeOfRoom": typeOfRoom = value; break;
                        case "status": status = value; break;
                        case "employeeName": employeeName = value; break;
                    }
                }
            }
            
            if (!roomNumber.isEmpty()) {
                RoomType roomType = RoomType.valueOf(typeOfRoom.toUpperCase());
                RoomStatus roomStatus = RoomStatus.valueOf(status.toUpperCase());
                this.rooms.add(new HotelRoom(roomNumber, roomType, roomStatus, employeeName));
            }
        }
    }
    
    private void dumpFileJSON() {
        String rutaArchivo = config.getPathFile() + config.getNameFileRooms();
        List<String> content = new ArrayList<String>();
        content.add(CommonConstants.OPENING_BRACKET);
        
        int contador = 0;
        int total = rooms.size();
        
        for (HotelRoom room : this.rooms) {
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append(" \"roomNumber\":\"").append(escape(room.getRoomNumber())).append("\",");
            json.append(" \"typeOfRoom\":\"").append(room.getTypeOfRoom()).append("\",");
            json.append(" \"status\":\"").append(room.getStatus()).append("\",");
            json.append(" \"employeeName\":\"").append(escape(room.getEmployeeName())).append("\"");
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
    
    public boolean addRoom(HotelRoom room) {
        if (findRoomByNumber(room.getRoomNumber()) == null) {
            this.rooms.add(room);
            dumpFile(ETypeFileEnum.JSON);
            return true;
        }
        return false;
    }
    
    public HotelRoom findRoomByNumber(String roomNumber) {
        for (HotelRoom room : this.rooms) {
            if (room.getRoomNumber().equals(roomNumber)) {
                return room;
            }
        }
        return null;
    }
    
    public List<HotelRoom> getAllRooms() {
        return new ArrayList<>(this.rooms);
    }
    
    public boolean updateRoomStatus(String roomNumber, RoomStatus status) {
        HotelRoom room = findRoomByNumber(roomNumber);
        if (room != null) {
            room.setStatus(status);
            dumpFile(ETypeFileEnum.JSON);
            return true;
        }
        return false;
    }
    
    private String escapeValue(String value) {
        return value.replace("\"", "").trim();
    }
    
    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}