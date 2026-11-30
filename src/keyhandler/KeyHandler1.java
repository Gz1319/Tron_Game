package keyhandler;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import entity.Player1;

public class KeyHandler1 implements KeyListener{
    
    //定义用于判断方向的布尔变量
    public boolean upPressed , downPressed , leftPressed , rightPressed; 
    //定义发射飞盘的布尔变量
    public boolean shootPressed;
    
    public KeyHandler1(){}
    Player1 player1;
    public void setPlayer1(Player1 player1){
        this.player1 = player1;
    }
    
    @Override
    public void keyTyped(KeyEvent e){
        
    }
    
    //接受键盘上按压产生的的指令并处理
    @Override
    public void keyPressed(KeyEvent e){
        
        int code = e.getKeyCode();//接受键盘上按压产生的指令
        
        //将对应指令进行处理形成对应方向
        if(code == KeyEvent.VK_W ){
            upPressed = true;
        }
        if(code == KeyEvent.VK_S){
            downPressed = true;
        }        
        if(code == KeyEvent.VK_A){
            leftPressed = true;
        }
        if(code == KeyEvent.VK_D){
            rightPressed = true;
        }  
        if(code == KeyEvent.VK_C){
            shootPressed = true;
        }
        //闪避
        if(code == KeyEvent.VK_V){
            if(player1 != null){
                player1.startDodge();//触发闪避
            }
        }
        
    }

    //接受键盘上释放按钮的指令并处理
    @Override
    public void keyReleased(KeyEvent e){
        
        int code = e.getKeyCode();//接受释放按钮的指令
        
        //对指令进行处理形成对应方向
        if(code == KeyEvent.VK_W){
            upPressed = false;
        }
        if(code == KeyEvent.VK_S){
            downPressed = false;
        }        
        if(code == KeyEvent.VK_A){
            leftPressed = false;
        }
        if(code == KeyEvent.VK_D){
            rightPressed = false;
        }
        if(code == KeyEvent.VK_C){
            shootPressed = false;
        }        
        
    }
    
}