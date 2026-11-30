package entity;

import main.GamePanel;

public class PlayerLevel{
    
    GamePanel gp;
    
    public int player_bottle_Simple = 0;
    public int player_bottle_Double = 0;
    
    public PlayerLevel(GamePanel gp){
        this.gp = gp;
    }
    
    public void addvalue_Game1(){
        if(gp.Game == gp.Game_Double){
            player_bottle_Double += 70;
            gp.player1.player1_level = player_bottle_Double/500;
            gp.player2.player2_level = player_bottle_Double/500;
        }else if(gp.Game == gp.Game_Simple){
            player_bottle_Simple += 70;
            gp.player1.player1_level = player_bottle_Simple/500;
        }
    }
    
    public void addvalue_Game2(){
        if(gp.Game == gp.Game_Double){
            player_bottle_Double += 340;
            gp.player1.player1_level = player_bottle_Double/500;
            gp.player2.player2_level = player_bottle_Double/500;
        }else if(gp.Game == gp.Game_Simple){
            player_bottle_Simple += 340;
            gp.player1.player1_level = player_bottle_Simple/500;
        }
    }
    
    public void addvalue_Game3(){
        if(gp.Game == gp.Game_Double){
            player_bottle_Double += 520;
            gp.player1.player1_level = player_bottle_Double/500;
            gp.player2.player2_level = player_bottle_Double/500;
        }else if(gp.Game == gp.Game_Simple){
            player_bottle_Simple += 520;
            gp.player1.player1_level = player_bottle_Simple/500;
        }
    }
    
    public void addvalue_Game4(){
        if(gp.Game == gp.Game_Double){
            player_bottle_Double += 1320;
            gp.player1.player1_level = player_bottle_Double/500;
            gp.player2.player2_level = player_bottle_Double/500;
        }else if(gp.Game == gp.Game_Simple){
            player_bottle_Simple += 1320;
            gp.player1.player1_level = player_bottle_Simple/500;
        }
    }
    
    public void addvalue_Game5(){
        if(gp.Game == gp.Game_Double){
            player_bottle_Double += 4110;
            gp.player1.player1_level = player_bottle_Double/500;
            gp.player2.player2_level = player_bottle_Double/500;
        }else if(gp.Game == gp.Game_Simple){
            player_bottle_Simple += 4110;
            gp.player1.player1_level = player_bottle_Simple/500;
        }
    }
    
}
