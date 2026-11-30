package tile;

import main.GamePanel;

import java.io.IOException;
import java.io.*;

import javax.imageio.ImageIO;

import java.awt.Graphics2D;

public class TileManager {
    
    GamePanel gp;
    public Tile[] tile;//定义照片的数列
    public int mapTileNum[][];//定义地图的尺寸
    
    //使GamePanel可以调用
    public TileManager(GamePanel gp){
        
        this.gp = gp;
        
        tile = new Tile[9];//确定导入图片的数量
        mapTileNum = new int[gp.maxMapCol][gp.maxMapRow];//设置地图尺寸的参数
        
        //调用方法
        getTileImage();
        loadMap("/maps/map1.txt");
        
    }
    
    //导入图片
    public void getTileImage(){
        
        //确定图片参数并导入
        try{
            
            tile[0] = new Tile();
            tile[0].image = ImageIO.read(getClass().getResourceAsStream("/tiles/ground.png"));
            
            tile[1] = new Tile();
            tile[1].image = ImageIO.read(getClass().getResourceAsStream("/tiles/11.png"));            
            tile[1].collision = true;//设置碰撞
            
            tile[2] = new Tile();
            tile[2].image = ImageIO.read(getClass().getResourceAsStream("/tiles/12.png"));            
            tile[2].collision = true;//设置碰撞
            
            tile[3] = new Tile();
            tile[3].image = ImageIO.read(getClass().getResourceAsStream("/tiles/13.png"));            
            tile[3].collision = true;//设置碰撞
            
            tile[4] = new Tile();
            tile[4].image = ImageIO.read(getClass().getResourceAsStream("/tiles/21.png"));            
            tile[4].collision = true;//设置碰撞
            
            tile[5] = new Tile();
            tile[5].image = ImageIO.read(getClass().getResourceAsStream("/tiles/23.png"));            
            tile[5].collision = true;//设置碰撞
            
            tile[6] = new Tile();
            tile[6].image = ImageIO.read(getClass().getResourceAsStream("/tiles/31.png"));            
            tile[6].collision = true;//设置碰撞
            
            tile[7] = new Tile();
            tile[7].image = ImageIO.read(getClass().getResourceAsStream("/tiles/32.png"));            
            tile[7].collision = true;//设置碰撞
            
            tile[8] = new Tile();
            tile[8].image = ImageIO.read(getClass().getResourceAsStream("/tiles/33.png"));            
            tile[8].collision = true;//设置碰撞
                    
        }catch(IOException e){
            e.printStackTrace();
        }
        
    }
    
    //导入地图文件
    public void loadMap(String filePath){
        
        try{
            
            //定义并赋值地图文件
            InputStream is = getClass().getResourceAsStream(filePath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            
            //定义长宽的判断数
            int col = 0;
            int row = 0;
            
            //读取各个位置的数
            while(col < gp.maxMapCol && row < gp.maxMapRow){
                
                String line = br.readLine();
                
                while(col < gp.maxMapCol){
                    
                    String numbers[] = line.split(" ");
                    
                    int num = Integer.parseInt(numbers[col]);
                    
                    mapTileNum[col][row] = num;
                    col++;
                    
                }
                
                //判断列是否读取完全
                if(col == gp.maxMapCol){
                    col = 0;
                    row++;
                }
                
            }
            
        }catch(Exception e){
            e.printStackTrace();
        }
        
    }
    
    //绘制地图
    public void draw(Graphics2D g2){
        
        //定义判断长宽位置的基本参数
        int col = 0;
        int row = 0;
        int x = 0;
        int y = 0;
        
        //绘制地图中每一个数字对应的图块
        while(col < gp.maxMapCol && row < gp.maxMapRow){
            
            int tileNum = mapTileNum[col][row];
            
            g2.drawImage(tile[tileNum].image , x , y , gp.tileSize , gp.tileSize , null);
            col++;
            x += gp.tileSize;
            
            //判断列是否绘制完
            if(col == gp.maxMapCol){
                col = 0;
                x = 0;
                row++;
                y += gp.tileSize;
            }
            
        }
        
    }
    
}
