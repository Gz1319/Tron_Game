package main;

import java.io.Serializable;
import java.io.*;

import main.GamePanel;

public class LoadSave implements Serializable{
    
    GamePanel gp;

    public LoadSave() {

    }
    
    public void saveGame(LoadSave ls, int index) {
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("save/save" + index + ".data"))) {
            
            oos.writeObject(ls);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
        
    }
    
    public LoadSave loadGame(int index) {
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("save/save" + index + ".data"))) {
            
            return (LoadSave) ois.readObject();
            
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
        
    }
    
}
