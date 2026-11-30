/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tile.floor;

/**
 *
 * @author matebook GT14
 */
import java.awt.image.BufferedImage;
import main.GamePanel;

public class Floor {
    
    //关联GamePanel
    public GamePanel gp;
    public Floor(GamePanel gp){ 
        this.gp=gp;
        this.floorWidth = gp.tileSize * 2;
        this.floorLength = gp.tileSize * 2;
        this.floorArea_horizontol = x +floorLength;
        this.floorArea_vertical = y + floorWidth;
    }
    
    //地板尺寸：3×3的图块
    public int floorWidth ;
    public int floorLength ;
    
    //地板坐标
    int x ;
    int y ;
    
    //地板范围
    public int floorArea_horizontol ;
    public int floorArea_vertical ;
    
    //定义地板的图像
    public BufferedImage f1;
    
    
    
   


    
}
