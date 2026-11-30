package AI;

import main.GamePanel;

public class Clu extends Enemy {
    
    GamePanel gp;

    public Clu(GamePanel gp) {
        
        super("Clu", "Gold", 4, 1000 , gp);
        
    }
    
}