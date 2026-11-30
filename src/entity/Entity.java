package entity;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import java.util.List;

public class Entity {
    
    //角色飞盘
    public int discCount = 3; // 初始3个飞盘
    public final int MAX_DISC = 3; // 最多持有3个飞盘    
    
    //定义角色的速度和位置
    public int x , y;
    public int speed; 
    
    //定义角色的运动图像
    public BufferedImage up1 , down1 , left1 , right1;
    public String direction;//定义方向
    
    //定义碰撞判断
    public Rectangle solidAreacol1;//定义纵向碰撞
    public Rectangle solidArearow1;//定义横向碰撞
    //定义碰撞判断
    public Rectangle solidAreacol2;//定义纵向碰撞
    public Rectangle solidArearow2;//定义横向碰撞
    
    public boolean collisionOn = false;//设置默认判断为无
    
    //定义角色生命
    public int player1_life = 3;
    public int player2_life = 3;
    
    //定义角色等级
    public int player1_level;
    public int player2_level;
    
    public  List<Rectangle> tiles;//定义一个生成方块的数组
    
    // 闪避配置（子类可自定义）
    protected int dodgeDuration = 500; // 持续0.5秒
    protected int dodgeCooldown = 2000; // 冷却2秒
    // 闪避状态
    public boolean isDodge = false;
    
    //发射冷却
    public long shootCoolDown = 5000; //发射冷却是5s
    public long lastShootTime = 0;  //上次的发射时间(初始是0)
    
    //是否踩中地板
    public boolean onUpFloor = false;
    public boolean onDownFloor = false;
    
    
    // 时间戳（用于帧循环更新，更稳定）
    public long dodgeEndTime = 0;
    public long cooldownEndTime = 0;
    
    
    
    public void startDodge() {
        long now = System.currentTimeMillis();
        // 冷却未结束则不执行
        if (now < dodgeEndTime + dodgeCooldown) {
            return;
        }
        // 进入闪避状态
        isDodge = true;
        dodgeEndTime = now + dodgeDuration; // 设置新的冷却结束时间
        // 这里可以加闪避的额外效果（比如角色位移、无敌等）
    }

    // 每帧更新闪避状态（和游戏循环同步）
    public void updateDodge() {
        long now = System.currentTimeMillis();
        // 到时间关闭闪避
        if (now >= dodgeEndTime) isDodge = false;
    }
    
}
