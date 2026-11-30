package AI;

import main.GamePanel;

public class Rinzler extends Enemy{
    
    GamePanel gp;
    
    public Rinzler (GamePanel gp){
        super( "Rinzler","Red",2 , 500 , gp);
    }
}