package object;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import main.GamePanel;

public class Object {
    
    public GamePanel gp;
    
    //定义飞盘状态
    public boolean isFlying;//判断是否飞行
    public boolean isCollected;//判断有没有被捡起
    public int flyDistance = 0;//飞行距离
    public final int MAX_flyDistance;//最大飞行距离为3个图块
    
    public Object(GamePanel gp){
        this.gp = gp;
        this.MAX_flyDistance = gp.tileSize * 6; // n个tileSize
    }
    
    //定义飞盘的速度和位置
    public int x , y;
    public int speed; 
    
    //定义飞盘的运动图像
    public BufferedImage O1;
    public String direction;//定义方向
    
    //定义碰撞判断
    public Rectangle solidAreacol;//定义纵向碰撞
    public Rectangle solidArearow;//定义横向碰撞
    
    public boolean collisionOn = false;//设置默认判断为无
    
    long now = System.currentTimeMillis();
    
}