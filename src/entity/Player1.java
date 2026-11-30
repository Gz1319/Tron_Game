package entity;

import main.GamePanel;

import keyhandler.KeyHandler1;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.Rectangle;

import AI.*;

import java.awt.*;

import javax.imageio.ImageIO;

import java.io.IOException;

import java.util.concurrent.CopyOnWriteArrayList;

public class Player1 extends Entity{
    
    //定义窗体和键盘活动
    GamePanel gp;
    KeyHandler1 keyH1;
    
    //定义刷新
    public boolean newTime = false;
    
    //定义是否升级
    public boolean levelup = false;
    
    //升级数
    public boolean leveltime = false;
    
    //设置一个提供给GamePanel使用的接口
    public Player1(GamePanel gp , KeyHandler1 keyH1){        
        
        this.gp = gp;//使GamePanel中的数据导入
        this.keyH1 = keyH1;//使键盘活动可以导入
        
        //赋值并设置碰撞判断的相关参数
        //设置纵向碰撞参数
        solidAreacol1 = new Rectangle();
        solidAreacol1.x = 13;
        solidAreacol1.y = 6;
        solidAreacol1.width = 6;
        solidAreacol1.height = 13;
        //设置横向碰撞参数
        solidArearow1 = new Rectangle();
        solidArearow1.x = 6;
        solidArearow1.y = 13;
        solidArearow1.width = 20;
        solidArearow1.height = 6;        
        
        //调用以下方法
        setDefaultValues();
        getPlayerImage();
        
    }
    
    //设置角色的参数
    public void setDefaultValues(){
        
        //设置角色的初始位置
        x = gp.tileSize * 22;
        y = gp.tileSize * 10;
        speed = 4;//设置角色的速度
        direction = "down";//设置初始动作    
        tiles = new CopyOnWriteArrayList<>();//定义一个生成方块的数组
        
    }
    
    public void ability(){
        
        //设置player1不同等级所拥有的效果
        if(player1_level >= 0){
            player1_life = 3;
            if(player1_level >= 10){
                player1_life = 4;
                if(player1_level >= 15){
                    discCount = 4;
                }
                if(player1_level >= 20){
                    player1_life = 5;
                    if(player1_level >= 30){
                        player1_life = 6;
                        discCount = 5;
                        if(player1_level >= 40){
                            player1_life = 7;
                            if(player1_level >= 45){
                                discCount = 6;
                            }
                            if(player1_level >= 50){
                                player1_life = 8;
                                speed +=  1/2;
                                if(player1_level >= 60){
                                    player1_life = 9;
                                    discCount = 7;
                                    if(player1_level >= 70){
                                        player1_life = 10;
                                        if(player1_level >= 75){
                                            discCount = 8;
                                        }
                                        if(player1_level >= 80){
                                            player1_life = 11;
                                            if(player1_level >= 90){
                                                player1_life = 12;
                                                discCount = 9;
                                                speed +=  1/2;
                                                if(player1_level >= 99){
                                                    player1_level = 99;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
    }
    
    //获取角色的运动图片
    public void getPlayerImage(){
        
        try{
            
            up1 = ImageIO.read(getClass().getResourceAsStream("person1/personup.png"));
            down1 = ImageIO.read(getClass().getResourceAsStream("person1/persondown.png"));
            left1 = ImageIO.read(getClass().getResourceAsStream("person1/personleft.png"));
            right1 = ImageIO.read(getClass().getResourceAsStream("person1/personright.png"));
            
        }catch(IOException e){
            e.printStackTrace();
        }
        
    }        
    
    //角色的刷新设置
    public void update(){
       
        //设置角色有生命时可活动
        if(player1_life > 0){
            //通过键盘活动，通过速度改变角色位置,并赋予对应的运动图片
            if(keyH1.upPressed == true && direction != "down"){
                direction = "up";
            }else if(keyH1.downPressed == true && direction != "up"){
                direction = "down";
            }else if(keyH1.leftPressed == true && direction != "right"){
                direction = "left";
            }else if(keyH1.rightPressed == true && direction != "left"){
                direction = "right";
            }
        
            collisionOn = false;//设置初始碰撞状态
            gp.cChecker_player1.checkTile(this);//调用碰撞方法
        
            if(collisionOn == false){
            
                switch(direction){
                    case"up":
                        y -= speed;
                        break;
                    case"down":
                        y += speed;                    
                        break;
                    case"left":
                        x -= speed;            
                        break;
                    case"right":
                        x += speed;            
                        break;
                }
            
            }
            
            //增加生成的light
            tiles.add(new Rectangle(x + 10, y + 10 , gp.tileSize/6, gp.tileSize/6));
            
        }
        
        //设置角色死亡无法操作
        if(player1_life <= 0){
            
        }
        
        //调用与light相碰的方法
        checkCollision();
        //使游戏在中间退出时清空其参数
        Regressupdate();
//        //角色等级提升效果
//        ability();
    }
    
    //绘制light
    public void drawlight(Graphics2D g2){
        
        g2.setColor(Color.RED);//设定颜色
        //绘制各个light
        for (Rectangle tile : tiles) {
            g2.fill(tile);
        }
        
    }
    
    //设定碰撞方法
    public void checkCollision() {
        if (isDodge) {
            return;
        }
        
        //设定角色与light重叠检测范围
        Rectangle playerRect = new Rectangle(x + 10 - gp.tileSize/12 , y + 10 - gp.tileSize/12, gp.tileSize/6 , gp.tileSize/6);
        
        //重叠判定及其效果
        for (Rectangle tile : tiles) {
            if (playerRect.intersects(tile) && tile != tiles.get(tiles.size() - 1) && tile != tiles.get(tiles.size() - 2) && tile != tiles.get(tiles.size() - 3)){
                player1_life = player1_life - 12;
                break;
            }
        }
        
        //判断是否与player2的light是否重叠
        for (Rectangle tile : gp.player2.tiles) {
            if (playerRect.intersects(tile)){
                player1_life = player1_life - 12;
                break;
            }
        }
        
        for(Enemy ey : gp.EnemyList){
            for(Rectangle tile : ey.tiles){
                if(playerRect.intersects(tile)){
                    player1_life = player1_life - 12;
                    break;
                }
            }
        }
        
    }
    
    //角色的绘制
    public void draw(Graphics2D g2){
        
        //定义图片
        BufferedImage image = null;
        
        //判断运动方向并赋予不同的运动动作
        switch(direction){
            case"up":
                image = up1;
                break;
            case"down":
                image = down1;
                break;
            case"left":
                image = left1;
                break;
            case"right":
                image = right1;
                break;
        }
        if (isDodge) {
            // 设置光环颜色（比如半透明的蓝色）
            g2.setColor(new Color(0, 100, 255, 150)); // 最后一个参数是透明度（0-255）
            // 绘制圆形：参数是（x坐标, y坐标, 宽度, 高度），宽高相同就是正圆
            // 这里的坐标和大小可以根据车辆位置调整（比如以车辆为中心，半径比车辆大一些）
            int haloSize = gp.tileSize + 20; // 光环大小（比车辆大20像素）
            int haloX = x + (gp.tileSize - haloSize) / 2; // 居中对齐
            int haloY = y + (gp.tileSize - haloSize) / 2;
            g2.drawOval(haloX, haloY, haloSize, haloSize); // 描边光环
        }
        //绘制动作
        g2.drawImage(image, x , y , gp.tileSize , gp.tileSize , null);
        
    }   
    
    
    
    //刷新参数
    public void Regressupdate(){
        if(newTime == true){
            //设置角色的初始位置
            x = gp.tileSize * 22;
            y = gp.tileSize * 10;
            speed = 4;//设置角色的速度
            direction = "down";//设置初始动作
            for (Rectangle tile : tiles) {
                tiles.remove(tile);
            }
            player1_life = 3;
            
            newTime = false;
        }
    }
    
}
