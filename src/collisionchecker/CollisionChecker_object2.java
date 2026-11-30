package collisionchecker;

import object.Object2;

import main.GamePanel;

public class CollisionChecker_object2 {
    
    static GamePanel gp;
    
    //使GamePanel可以调用
    public CollisionChecker_object2(GamePanel gp){
        
        this.gp = gp;
        
    }    
    
    public static void checkEdgeBounce(Object2 object2){
        
        int objectLeftWorldX = object2.x + object2.solidArearow.x;
        int objectRightWorldX = object2.x + object2.solidArearow.x + object2.solidArearow.width;
        int objectTopWorldY = object2.y + object2.solidAreacol.y;
        int objectBottomWorldY = object2.y + object2.solidAreacol.y + object2.solidAreacol.height;
        
        int objectLeftCol = objectLeftWorldX/gp.tileSize;
        int objectRightCol = objectRightWorldX/gp.tileSize;
        int objectTopRow = objectTopWorldY/gp.tileSize;
        int objectBottomRow = objectBottomWorldY/gp.tileSize;
        
        int tileNum1 , tileNum2;
                
        //飞盘运动的碰撞判定
        switch(object2.direction){
        case"up":
            objectTopRow = (objectTopWorldY - object2.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[objectLeftCol][objectTopRow];
            tileNum2 = gp.tileM.mapTileNum[objectRightCol][objectTopRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                object2.direction = "down";//设置与上边缘方块碰撞后，碰撞生效
                //gp.player2.collisionOn = true;
                //object1.collisionOn = true;
            }
            break;
        case"down":
            objectBottomRow = (objectBottomWorldY + object2.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[objectLeftCol][objectBottomRow];
            tileNum2 = gp.tileM.mapTileNum[objectRightCol][objectBottomRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                object2.direction = "up";//设置与下边缘方块碰撞后，碰撞生效戏
                //object1.collisionOn = true;
                //gp.player2.collisionOn = true;
            }
            break;
        case"left":
            objectLeftCol = (objectLeftWorldX - object2.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[objectLeftCol][objectTopRow];
            tileNum2 = gp.tileM.mapTileNum[objectLeftCol][objectBottomRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                object2.direction = "right";//设置与左边缘方块碰撞后，碰撞生效
                //object1.collisionOn = true;
                //gp.player2.collisionOn = true;
            }
            break;
        case"right":
            objectRightCol = (objectRightWorldX - object2.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[objectRightCol][objectTopRow];
            tileNum2 = gp.tileM.mapTileNum[objectRightCol][objectBottomRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                object2.direction = "left";//设置与右边缘方块碰撞后，碰撞生效
                //object1.collisionOn = true;
                //gp.player2.collisionOn = true;
            }
            break;
        }    
        
    }
    
}
