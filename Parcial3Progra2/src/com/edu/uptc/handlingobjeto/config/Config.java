package com.edu.uptc.handlingobjeto.config;

import java.io.IOException;
import java.util.Objects;
import java.util.Properties;

public class Config {
    private static Config config;
    private Properties properties;
    
    private String pathFile;
    private String nameFileUsers;
    private String nameFileRooms;
    private String nameFileReservations;
    
    private Config() {
        this.properties = new Properties();
        try (var entrada = getClass().getClassLoader().getResourceAsStream("config/appconfig.properties")) {
            if (entrada == null) {
                setDefaultProperties();
                System.out.println("No se encontro config/appconfig.properties, usando valores por defecto");
            } else {
                properties.load(entrada);
                System.out.println("Archivo de configuracion cargado correctamente");
                loadPropertiesFromFile();
            }

        } catch (IOException ex) {
            setDefaultProperties();
            System.out.println("Error al cargar archivo de configuracion, usando valores por defecto");
        }
    }
    
    private void setDefaultProperties() {
        this.pathFile = "resources/data/";
        this.nameFileUsers = "users.txt";
        this.nameFileRooms = "rooms.json";
        this.nameFileReservations = "reservations.json";
        
        properties = new Properties();
        properties.setProperty("hotel.path.file", this.pathFile);
        properties.setProperty("hotel.name.file.users", this.nameFileUsers);
        properties.setProperty("hotel.name.file.rooms", this.nameFileRooms);
        properties.setProperty("hotel.name.file.reservations", this.nameFileReservations);
    }
    
    private void loadPropertiesFromFile() {
        this.pathFile = properties.getProperty("hotel.path.file");
        this.nameFileUsers = properties.getProperty("hotel.name.file.users");
        this.nameFileRooms = properties.getProperty("hotel.name.file.rooms");
        this.nameFileReservations = properties.getProperty("hotel.name.file.reservations");
        
        System.out.println("pathFile: " + this.pathFile);
    }

    public static Config getInstance() {
        if(Objects.isNull(config)) {
            config = new Config();
        }
        return config;
    }

    public Properties getProperties() {
        return properties;
    }

    public String getPathFile() {
        return pathFile;
    }

    public String getNameFileUsers() {
        return nameFileUsers;
    }

    public String getNameFileRooms() {
        return nameFileRooms;
    }

    public String getNameFileReservations() {
        return nameFileReservations;
    }
}