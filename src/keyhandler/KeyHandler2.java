package keyhandler;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import entity.Player2;

public class KeyHandler2 implements KeyListener{
    
    //定义用于判断方向的布尔变量
    public boolean upPressed , downPressed , leftPressed , rightPressed; 
    //定义发射飞盘的布尔变量
    public boolean shootPressed;
    
    public KeyHandler2(){}
    Player2 player2;
    public void setPlayer2(Player2 player2){
        this.player2 = player2;
    }
    
    @Override
    public void keyTyped(KeyEvent e){
        
    }
    
    //接受键盘上按压产生的的指令并处理
    @Override
    public void keyPressed(KeyEvent e){
        
        int code = e.getKeyCode();//接受键盘上按压产生的指令
        
        //将对应指令进行处理形成对应方向
        if(code == KeyEvent.VK_I){
            upPressed = true;
        }
        if(code == KeyEvent.VK_K){
            downPressed = true;
        }        
        if(code == KeyEvent.VK_J){
            leftPressed = true;
        }
        if(code == KeyEvent.VK_L){
            rightPressed = true;
        }
        if(code == KeyEvent.VK_O){
            shootPressed = true;
        }
        //闪避
        if(code == KeyEvent.VK_P){
            if(player2 != null){
                player2.startDodge();//触发闪避
            }
        }
        
    }

    //接受键盘上释放按钮的指令并处理
    @Override
    public void keyReleased(KeyEvent e){
        
        int code = e.getKeyCode();//接受释放按钮的指令
        
        //对指令进行处理形成对应方向
        if(code == KeyEvent.VK_I){
            upPressed = false;
        }
        if(code == KeyEvent.VK_K){
            downPressed = false;
        }        
        if(code == KeyEvent.VK_J){
            leftPressed = false;
        }
        if(code == KeyEvent.VK_L){
            rightPressed = false;
        }
        if(code == KeyEvent.VK_O){
            shootPressed = false;
        }
        
    }
 
}
