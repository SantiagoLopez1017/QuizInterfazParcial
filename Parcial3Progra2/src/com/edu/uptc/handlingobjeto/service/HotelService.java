package com.edu.uptc.handlingobjeto.service;

import java.time.LocalDate;
import java.util.List;

import com.edu.uptc.handlingobjeto.enums.ETypeFileEnum;
import com.edu.uptc.handlingobjeto.enums.RoomStatus;
import com.edu.uptc.handlingobjeto.enums.RoomType;
import com.edu.uptc.handlingobjeto.model.HotelRoom;
import com.edu.uptc.handlingobjeto.model.RoomReservation;
import com.edu.uptc.handlingobjeto.model.User;
import com.edu.uptc.handlingobjeto.persistence.HotelRoomPersistence;
import com.edu.uptc.handlingobjeto.persistence.ReservationPersistence;
import com.edu.uptc.handlingobjeto.persistence.UserPersistence;

public class HotelService {
	
    private UserPersistence userPersistence;
    private HotelRoomPersistence roomPersistence;
    private ReservationPersistence reservationPersistence;
    private User currentUser;
   
    public HotelService() {
        this.userPersistence = new UserPersistence();
        this.roomPersistence = new HotelRoomPersistence();
        this.reservationPersistence = new ReservationPersistence();
        createDefaultUsers();
        
        loadInitialData();
    }
    
    private void createDefaultUsers() {
        createUser("admin", "admin123", "Administrador");
        createUser("recepcion", "recepcion123", "Recepcionista");
        createUser("santi", "123", "Santiago Administrador");
    }
    
    private void loadInitialData() {
        userPersistence.loadFile(ETypeFileEnum.SERIALIZATE);
        roomPersistence.loadFile(ETypeFileEnum.JSON);
        reservationPersistence.loadFile(ETypeFileEnum.JSON);
    }
    
    public boolean login(String username, String password) {
        User user = userPersistence.login(username, password);
        if (user != null) {
            this.currentUser = user;
            return true;
        }
        return false;
    }
    
    public void logout() {
        this.currentUser = null;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public boolean isUserLoggedIn() {
        return currentUser != null;
    }
    
    public boolean createUser(String username, String password, String employeeName) {
        User user = new User(username, password, employeeName);
        return userPersistence.addUser(user);
    }
    
    public boolean createRoom(String roomNumber, RoomType roomType) {
        if (!isUserLoggedIn()) {
            System.out.println("Error: No hay usuario loggeado");
            return false;
        }
        
        HotelRoom room = new HotelRoom(roomNumber, roomType, RoomStatus.AVAILABLE, currentUser.getEmployeeName());
        return roomPersistence.addRoom(room);
    }
    
    public List<HotelRoom> getAllRooms() {
        return roomPersistence.getAllRooms();
    }
    
    public HotelRoom findRoomByNumber(String roomNumber) {
        return roomPersistence.findRoomByNumber(roomNumber);
    }
    
    public boolean createReservation(String reservationCode, LocalDate entryDate, String customerName, String roomNumber) {
        if (!isUserLoggedIn()) {
            System.out.println("Error: No hay usuario loggeado");
            return false;
        }
        
        HotelRoom room = roomPersistence.findRoomByNumber(roomNumber);
        if (room == null) {
            System.out.println("Error: La habitacion no existe");
            return false;
        }
        
        if (room.getStatus() == RoomStatus.BUSY) {
            System.out.println("Error: La habitacion ya esta ocupada");
            return false;
        }
        
        // VALIDACIÓN: La fecha de entrada no puede ser en el pasado
        if (entryDate.isBefore(LocalDate.now())) {
            System.out.println("Error: La fecha de entrada no puede ser en el pasado");
            return false;
        }
        
        RoomReservation reservation = new RoomReservation(reservationCode, entryDate, null, customerName, roomNumber);
        boolean reservationCreated = reservationPersistence.addReservation(reservation);
        
        if (reservationCreated) {
            roomPersistence.updateRoomStatus(roomNumber, RoomStatus.BUSY);
            System.out.println("Reserva creada y habitacion marcada como ocupada");
        }
        
        return reservationCreated;
    }
    
    public List<RoomReservation> getAllReservations() {
        return reservationPersistence.getAllReservations();
    }
    
    public boolean updateReservation(String reservationCode, LocalDate entryDate, String customerName, String roomNumber) {
        if (!isUserLoggedIn()) {
            System.out.println("Error: No hay usuario loggeado");
            return false;
        }
        
        RoomReservation existingReservation = reservationPersistence.findReservationByCode(reservationCode);
        if (existingReservation == null) {
            System.out.println("Error: La reserva no existe");
            return false;
        }
        
        HotelRoom newRoom = roomPersistence.findRoomByNumber(roomNumber);
        if (newRoom == null) {
            System.out.println("Error: La nueva habitación no existe");
            return false;
        }
        
        // VALIDACIÓN: La fecha de entrada no puede ser en el pasado
        if (entryDate.isBefore(LocalDate.now())) {
            System.out.println("Error: La fecha de entrada no puede ser en el pasado");
            return false;
        }
        
        // VALIDACIÓN: Si ya tiene fecha de salida, la nueva entrada debe ser antes de la salida
        if (existingReservation.getDepartureDate() != null && entryDate.isAfter(existingReservation.getDepartureDate())) {
            System.out.println("Error: La fecha de entrada no puede ser después de la fecha de salida existente");
            return false;
        }
      
        String oldRoomNumber = existingReservation.getRoomNumber();
        if (!oldRoomNumber.equals(roomNumber)) {
            // Liberar la habitación anterior
            roomPersistence.updateRoomStatus(oldRoomNumber, RoomStatus.AVAILABLE);
            // Ocupar la nueva habitación (si está disponible)
            if (newRoom.getStatus() == RoomStatus.BUSY) {
                System.out.println("Error: La nueva habitación ya está ocupada");
                // Revertir: volver a ocupar la habitación anterior
                roomPersistence.updateRoomStatus(oldRoomNumber, RoomStatus.BUSY);
                return false;
            }
            roomPersistence.updateRoomStatus(roomNumber, RoomStatus.BUSY);
        }
        
        // Actualizar los datos de la reserva
        existingReservation.setEntryDate(entryDate);
        existingReservation.setCustomerName(customerName);
        existingReservation.setRoomNumber(roomNumber);
        
        // Guardar los cambios
        reservationPersistence.dumpFile(ETypeFileEnum.JSON);
        System.out.println("Reserva actualizada exitosamente");
        return true;
    }
    
    public boolean updateReservationDeparture(String reservationCode, LocalDate departureDate) {
        if (!isUserLoggedIn()) {
            System.out.println("Error: No hay usuario loggeado");
            return false;
        }
        
        RoomReservation reservation = reservationPersistence.findReservationByCode(reservationCode);
        if (reservation == null) {
            System.out.println("Error: La reserva no existe");
            return false;
        }
        
        // VALIDACIÓN: La fecha de salida debe ser después de la fecha de entrada
        if (departureDate.isBefore(reservation.getEntryDate()) || departureDate.isEqual(reservation.getEntryDate())) {
            System.out.println("Error: La fecha de salida debe ser posterior a la fecha de entrada");
            return false;
        }
        
        boolean updated = reservationPersistence.updateReservationDeparture(reservationCode, departureDate);
        
        if (updated) {
            roomPersistence.updateRoomStatus(reservation.getRoomNumber(), RoomStatus.AVAILABLE);
            System.out.println("Fecha de salida actualizada y habitacion liberada");
        }
        
        return updated;
    }
    
    public boolean deleteReservation(String reservationCode) {
        if (!isUserLoggedIn()) {
            System.out.println("Error: No hay usuario loggeado");
            return false;
        }
        
        boolean deactivated = reservationPersistence.deactivateReservation(reservationCode);
        
        if (deactivated) {
            RoomReservation reservation = reservationPersistence.findReservationByCode(reservationCode);
            if (reservation != null) {
                roomPersistence.updateRoomStatus(reservation.getRoomNumber(), RoomStatus.AVAILABLE);
                System.out.println("Reserva eliminada logicamente y habitacion liberada");
            }
        }
        
        return deactivated;
    }
    
    public void saveAllData() {
        userPersistence.dumpFile(ETypeFileEnum.SERIALIZATE);
        roomPersistence.dumpFile(ETypeFileEnum.JSON);
        reservationPersistence.dumpFile(ETypeFileEnum.JSON);
        System.out.println("Todos los datos guardados correctamente");
    }
}