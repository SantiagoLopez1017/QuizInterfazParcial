package com.edu.uptc.handlingobjeto.persistence;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import com.edu.uptc.handlingobjeto.enums.ETypeFileEnum;
import com.edu.uptc.handlingobjeto.interfaces.IActionsFile;
import com.edu.uptc.handlingobjeto.model.User;

public class UserPersistence extends FilePlain implements IActionsFile {
    private List<User> users;
    
    public UserPersistence() {
        this.users = new ArrayList<>();
    }
    
    @Override
    public void loadFile(ETypeFileEnum eTypeFileEnum) {
        if (eTypeFileEnum.equals(ETypeFileEnum.SERIALIZATE)) {
            loadFileSerializate();
        }
    }
    
    @Override
    public void dumpFile(ETypeFileEnum eTypeFileEnum) {
        if (eTypeFileEnum.equals(ETypeFileEnum.SERIALIZATE)) {
            dumpFileSerializate();
        }
    }
    
    @SuppressWarnings("unchecked")
    private void loadFileSerializate() {
        this.users.clear();
        String filePath = config.getPathFile() + config.getNameFileUsers();
        try (FileInputStream fileIn = new FileInputStream(filePath);
             ObjectInputStream in = new ObjectInputStream(fileIn)) {
            this.users = (List<User>) in.readObject();
            System.out.println("Usuarios cargados: " + this.users.size());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error cargando usuarios: " + e.getMessage());
            System.out.println("Se creará una nueva lista de usuarios vacía");
            this.users = new ArrayList<>();
        }
    }
    
    private void dumpFileSerializate() {
        String filePath = config.getPathFile() + config.getNameFileUsers();
        try (FileOutputStream fileOut = new FileOutputStream(filePath);
             ObjectOutputStream out = new ObjectOutputStream(fileOut)) {
            out.writeObject(this.users);
            System.out.println("Usuarios guardados: " + this.users.size());
        } catch (IOException i) {
            System.out.println("Error guardando usuarios: " + i.getMessage());
        }
    }
    
    public boolean addUser(User user) {
        if (findUserByUsername(user.getUsername()) == null) {
            this.users.add(user);
            dumpFile(ETypeFileEnum.SERIALIZATE);
            return true;
        }
        return false;
    }
    
    public User findUserByUsername(String username) {
        for (User user : this.users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
    
    public User login(String username, String password) {
        User user = findUserByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    
    public List<User> getAllUsers() {
        return new ArrayList<>(this.users);
    }
}