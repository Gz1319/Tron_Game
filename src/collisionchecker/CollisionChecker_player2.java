package collisionchecker;

import static collisionchecker.CollisionChecker_player2.gp;

import entity.Entity;

import main.GamePanel;

import object.Object2;

public class CollisionChecker_player2 {
    
    static GamePanel gp;
    
    //使GamePanel可以调用
    public CollisionChecker_player2(GamePanel gp){
        
        this.gp = gp;
        
    }
    
    public void checkTile(Entity entity){
        
        int entityLeftWorldX = entity.x + entity.solidArearow2.x;
        int entityRightWorldX = entity.x + entity.solidArearow2.x + entity.solidArearow2.width;
        int entityTopWorldY = entity.y + entity.solidAreacol2.y;
        int entityBottomWorldY = entity.y + entity.solidAreacol2.y + entity.solidAreacol2.height;
        
        int entityLeftCol = entityLeftWorldX/gp.tileSize;
        int entityRightCol = entityRightWorldX/gp.tileSize;
        int entityTopRow = entityTopWorldY/gp.tileSize;
        int entityBottomRow = entityBottomWorldY/gp.tileSize;
        
        int tileNum1 , tileNum2;
        
        //跟随角色运动的碰撞判定
        switch(entity.direction){
        case"up":
            entityTopRow = (entityTopWorldY - entity.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
            tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                entity.collisionOn = true;//设置与上边缘方块碰撞后，碰撞生效
                gp.player2.player2_life -= 12;
            }
            break;
        case"down":
            entityBottomRow = (entityBottomWorldY + entity.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
            tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                entity.collisionOn = true;//设置与下边缘方块碰撞后，碰撞生效戏
                gp.player2.player2_life -= 12;
            }
            break;
        case"left":
            entityLeftCol = (entityLeftWorldX - entity.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
            tileNum2 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                entity.collisionOn = true;//设置与左边缘方块碰撞后，碰撞生效
                gp.player2.player2_life -= 12;
            }
            break;
        case"right":
            entityRightCol = (entityRightWorldX - entity.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
            tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                entity.collisionOn = true;//设置与右边缘方块碰撞后，碰撞生效
                gp.player2.player2_life -= 12;
            }
            break;
        }        
               
    }

} 
    
/*    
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
        
        //跟随角色运动的碰撞判定
        switch(object2.direction){
        case"up":
            objectTopRow = (objectTopWorldY - object2.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[objectLeftCol][objectTopRow];
            tileNum2 = gp.tileM.mapTileNum[objectRightCol][objectTopRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                object2.direction = "down";//设置与上边缘方块碰撞后，碰撞生效
            }
            break;
        case"down":
            objectBottomRow = (objectBottomWorldY + object2.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[objectLeftCol][objectBottomRow];
            tileNum2 = gp.tileM.mapTileNum[objectRightCol][objectBottomRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                object2.direction = "up";//设置与下边缘方块碰撞后，碰撞生效戏
            }
            break;
        case"left":
            objectLeftCol = (objectLeftWorldX - object2.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[objectLeftCol][objectTopRow];
            tileNum2 = gp.tileM.mapTileNum[objectLeftCol][objectBottomRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                object2.direction = "right";//设置与左边缘方块碰撞后，碰撞生效
            }
            break;
        case"right":
            objectRightCol = (objectRightWorldX - object2.speed)/gp.tileSize;
            tileNum1 = gp.tileM.mapTileNum[objectRightCol][objectTopRow];
            tileNum2 = gp.tileM.mapTileNum[objectRightCol][objectBottomRow];
            if(gp.tileM.tile[tileNum1].collision == true || gp.tileM.tile[tileNum2].collision == true){
                object2.direction = "left";//设置与右边缘方块碰撞后，碰撞生效
            }
            break;
        }    
        
    }
     
}
*/