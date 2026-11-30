/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tile.floor;

/**
 *
 * @author matebook GT14
 */
import main.GamePanel;
import entity.Player1;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;
import entity.Player2;
public class upFloor extends Floor{
    
    public Player1 player1;
    public Player2 player2;
    public GamePanel gp;
    
    //关联
    public upFloor(GamePanel gp, Player1 player1, Player2 player2) {  
        super(gp);
        this.gp = gp;
        this.player1 = player1; 
        this.player2 = player2;
        getFloorImage();
        setDefaultValues();
    }
    Random random = new Random();
     
    //随机地板
     public void setDefaultValues(){
         
//        x = random.nextInt(gp.screenHeight - floorLength)+ floorWidth/2;
//        y = random.nextInt(gp.screenWidth - floorWidth)+ floorWidth/2;

        x = random.nextInt(38) * gp.tileSize + gp.tileSize * 13;
        y = random.nextInt(38) * gp.tileSize + gp.tileSize * 1;
    }
    
    //如果踩到地板，状态为压到
    public void checkOn(){
        
        //更新实时的新地板
        floorArea_horizontol = x + floorLength;
        floorArea_vertical = y + floorWidth;
        
        if (player1.x >= x && player1.x <= floorArea_horizontol && 
                player1.y >= y && player1.y <= floorArea_vertical){
            
            player1.onUpFloor = true;
            System.out.println("111");
        }
        else{
            
            player1.onUpFloor = false;
        }
        
        if (player2.x >= x && player2.x <= floorArea_horizontol && 
                player2.y >= y && player2.y <= floorArea_vertical){
            
            player2.onUpFloor = true;
            System.out.println("111");
        }
        else{
            
            player2.onUpFloor = false;
        }
    }
    
    
    
    
    //抓取图片
    public void getFloorImage() {
        try {
        
            f1 = ImageIO.read(getClass().getResourceAsStream("image/up.png"));
        
        } catch (IOException e) {
        
            e.printStackTrace();
            f1 = new BufferedImage(gp.tileSize, gp.tileSize, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = f1.createGraphics();

        }
    }
    
    //绘制地板
    public void draw(Graphics2D g2){
        
        if ( f1 != null) {
            
        
            g2.drawImage(f1, x, y, floorLength, floorWidth, null);
        }
    }
    

}

