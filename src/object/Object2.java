package object;

import main.GamePanel;

import keyhandler.KeyHandler2;

import entity.Player2;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.Rectangle;

import javax.imageio.ImageIO;

import java.io.IOException;
import java.util.List;


public class Object2 extends Object{
    
    //定义窗体和键盘活动
    GamePanel gp;
    KeyHandler2 keyH;   
    
    //引入玩家对象和飞盘列表
    Player2 player2;
    public List<Object2> objectList;
       
    //设置一个提供给GamePanel使用的接口
    public Object2(GamePanel gp, KeyHandler2 keyH, Player2 player2, List<Object2> objectList) {
        
        super(gp);
        this.gp = gp;
        this.keyH = keyH;
        this.player2 = player2; // 关联Player2对象
        this.objectList = objectList; // 关联飞盘列表
    
        // 初始化碰撞参数（原代码保留）
        solidAreacol = new Rectangle();
        solidAreacol.x = 14;
        solidAreacol.y = 14;
        solidAreacol.width = 4;
        solidAreacol.height = 4;
        //设置横向碰撞参数
        solidArearow = new Rectangle();
        solidArearow.x = 14;
        solidArearow.y = 14;
        solidArearow.width = 4;
        solidArearow.height = 4;        
        

        setDefaultValues();
        getObjectImage();
        shoot();
        
    }
    
    //设置飞盘的参数
    public void setDefaultValues(){
        
        //设置飞盘的初始位置（是player的实时位置）
        x = player2.x;
        y = player2.y;
        speed = 8; // 飞盘速度
        direction = player2.direction; // 与Player1同方向
        flyDistance = 0;//重置飞行距离
        isFlying = false;//飞行中
        isCollected = false;//还没有被捡起
        
    }        
    
    //获取飞盘的运动图片
    public void getObjectImage() {
        try {
        
            O1 = ImageIO.read(getClass().getResourceAsStream("/objects/object.png"));
        
        } catch (IOException e) {
        
            e.printStackTrace();
            O1 = new BufferedImage(gp.tileSize, gp.tileSize, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = O1.createGraphics();

        }
    }
    
    public void shoot(){
        
        //按T键时才创建第一个飞盘
        if(now < player2.lastShootTime + player2.shootCoolDown)
            return;
        if (keyH.shootPressed == true && player2.discCount > 0) {
            
            //创建飞盘对象并赋值给变量
            Object2 newDisk = gp.newObject2;
            newDisk.isFlying = true;
            newDisk.isCollected = false;

            //把飞盘加入列表
            objectList.add(newDisk);
            player2.discCount--; // 飞盘数量减1
            
            //更新上次发射时间
            player2.lastShootTime = now;
            
            keyH.shootPressed = false; // 立即重置按键，避免重复生成
            
        }        
        //清理已收集的飞盘
        objectList.removeIf(obj -> obj.isCollected);
        
    }
    
    //飞盘的刷新设置
    public void update(){         
        
        //对飞行中的对象
        if (isFlying == true && isCollected == false){
            
            flyDistance += speed;//累计飞行的距离        
            //飞行n个色块则停止
            if (flyDistance >= MAX_flyDistance){
            
                isFlying = false;//不飞了
                speed = 0;//停下来

            }
        }
        
        collisionOn = false;//设置初始碰撞状态
        
        gp.cChecker_object2.checkEdgeBounce(this);//调用碰撞方法（撞墙）
                        
        if(isFlying == true && collisionOn == false){
            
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
        
        //获取飞行中的坐标
        int text_x = x;
        int text_y = y;
        //使飞盘对角色具有伤害
        Rectangle objectRect = new Rectangle(text_x + 10 - gp.tileSize/12 , text_y + 10 - gp.tileSize/12, gp.tileSize/6 , gp.tileSize/6);
        if(objectRect.intersects(gp.player1.tiles.get(gp.player1.tiles.size() - 1))){
            gp.player1.player1_life = gp.player1.player1_life - 1;
        }
        
        //玩家拾取
        checkPlayerCollect();
        
    }
    
    //飞盘的绘制
    public void draw(Graphics2D g2){    
        //绘制没拾取的飞盘
        //可拾取的发光
         if (!isCollected && O1 != null) {
            g2.drawImage(O1, x, y, gp.tileSize, gp.tileSize, null);
        }
    }
    
    private void checkPlayerCollect() {
        // 仅停止+未收集时检测
        if (isFlying == false && isCollected == false) {
            int tile = gp.tileSize;
            // 宽松检测：小车和飞盘的x/y差值小于1个图块即判定碰撞
            boolean isNear = Math.abs(player2.x - x) < tile && Math.abs(player2.y - y) < tile;

            if (isNear && player2.discCount < player2.MAX_DISC) {
                // 触发拾取
                isCollected = true;
                player2.discCount++;

            }
        }
    }
       
}


