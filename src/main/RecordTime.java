package main;

import main.GamePanel;

public class RecordTime {
    
    GamePanel gp;
    
    public int Simpletime;
    public int Doubletime;
    
    public int SimpleRecord = 0;
    public int DoubleRecord = 0;
    
    public RecordTime(GamePanel gp){
        this.gp = gp;
        
        RecordTimeupdate_Simple();
        RecordTimeupdate_Double();
        
    }
    
    public void RecordTimeupdate_Simple(){
        Simpletime++;
    }
    
    public void RecordTimeupdate_Double(){
        Doubletime++;
    }
 
    public void storeRecord(){
        if(Simpletime/gp.FPS > SimpleRecord){
            SimpleRecord = Simpletime/gp.FPS;
        }
        if(Doubletime/gp.FPS > DoubleRecord){
            DoubleRecord = Doubletime/gp.FPS;
        }
    }
    
}