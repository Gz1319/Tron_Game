package main;

import AI.Enemy;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.*;
//
//import javafx.application.Application;
//import javafx.scene.Scene;
//import javafx.scene.layout.StackPane;
//import javafx.scene.media.Media;
//import javafx.scene.media.MediaPlayer;
//import javafx.scene.media.MediaView;
//import javafx.stage.Stage;
//import java.io.File;

public class UI extends JFrame{
    
    GamePanel gp;
    
    private Graphics2D g2;
    
    public BufferedImage back , fight , button_1 , choice , state , playerwindow , enemywindow , Die , button_2 , button_3 , button_4 , button_5 , win;//定义图片
    
    public boolean Load = true;//加载图片
    
    public int commandNum = 0;//定义一个初始界面选择数
    
    public int Grabgame = 0;//定义一个游戏模式选择数
    
    public int Level = 0;//定义一个关卡选择
    
    public int State = 0;//定义一个暂停选择
    
    public boolean Time = false;//定义查看最佳成绩
    
    public boolean condition = false;//查看角色状态
    
    //动画相关的参数
    private boolean isPlayingLevelAnim = false; // 是否在播放关卡前动画
    private int animFrame = 0; // 当前动画帧
    private final int TOTAL_ANIM_FRAMES = 15; // 动画总帧数（比如15帧）
    private final int ANIM_DELAY = 50; // 每帧延迟50ms（约20帧/秒）
    private int targetLevel; // 要进入的目标关卡

    
    //创建生成UI的方法
    public UI(GamePanel gp){
        
        this.gp = gp;
        
    }
    
    //绘制界面
    public void draw(Graphics2D g2){
        
        this.g2 = g2;    
        
        //加载图片
        if(Load == true){
            getPlayerImage();
        }
        
        //不同阶段UI的加载
        if(gp.title == gp.titleState){                        
            drawTitleScreen();
        }
        if(gp.title == gp.titleEnd){
            if(gp.newGame == gp.newGame_Open && gp.GameScreen == gp.GameWait){
                drawplayerGrab();
            }
            if(gp.newGame == gp.newGame_Open && gp.GameScreen == gp.GameOpen){
                if(gp.LevelClick == gp.NoClick){
                    LevelGrab();
                    
                }else if(gp.LevelClick == gp.Click){
                    drawfight();
                    if(gp.gameState == gp.pauseState){
                        GameState();
                    }
                    //设置死亡界面
                    if(gp.GameScreen == gp.GameOpen && gp.Game == gp.Game_Double && gp.player1.player1_life <= 0 && gp.player2.player2_life <= 0 && gp.isWin == false){
                        die();
                    }else if(gp.GameScreen == gp.GameOpen && gp.Game == gp.Game_Simple && gp.player1.player1_life <= 0 && gp.isWin == false){
                        die();
                    }
                    //设置胜利界面
                    if(gp.isWin == true){
                        win();
                    }
                }
            }
        }
        if(Time == true){
            bestRank();
        }else if(condition == true){
            playerAility();
        }
    }
    
    //获取UI的图片
    public void getPlayerImage(){
        
        try{
            
            back = ImageIO.read(getClass().getResourceAsStream("UIs/back.png"));
            fight = ImageIO.read(getClass().getResourceAsStream("UIs/fight.png"));
            button_1 = ImageIO.read(getClass().getResourceAsStream("UIs/button_1.png"));
            button_2 = ImageIO.read(getClass().getResourceAsStream("UIs/button_2.png"));
            button_3 = ImageIO.read(getClass().getResourceAsStream("UIs/button_3.png"));
            button_4 = ImageIO.read(getClass().getResourceAsStream("UIs/button_4.png"));
            button_5 = ImageIO.read(getClass().getResourceAsStream("UIs/button_5.png"));     
            choice = ImageIO.read(getClass().getResourceAsStream("UIs/choice.png"));
            playerwindow = ImageIO.read(getClass().getResourceAsStream("UIs/playerwindow.png"));
            enemywindow = ImageIO.read(getClass().getResourceAsStream("UIs/enemywindow.png"));
            state = ImageIO.read(getClass().getResourceAsStream("UIs/State.png"));
            Die = ImageIO.read(getClass().getResourceAsStream("UIs/Die.png"));
            win = ImageIO.read(getClass().getResourceAsStream("UIs/win.png"));
            
            Load = false;//检测是否下载图片
            
        }catch(IOException e){
            e.printStackTrace();
        }
        
    }
    
    //绘制游戏开始界面
    public void drawTitleScreen(){
        
        g2.drawImage(back , 0 , 0 ,  gp.tileSize * 64 , gp.tileSize * 40 , null);//绘制开始游戏的背景
        
        g2.setFont(g2.getFont().deriveFont(Font.BOLD , 192F));//设置字体
        String text = "Tron";//标题名
        
        //设置字体位置
        int x = getXforCenteredText(text);
        int y = gp.tileSize * 15;      
        
        //为字体绘制阴影
        g2.setColor(Color.gray);//阴影颜色
        g2.drawString(text , x + 5 , y + 5);//阴影位置
        
        //绘制字体
        g2.setColor(Color.white);//字体颜色
        g2.drawString(text , x , y);//绘制字体
        
        //坐标设置
        y += gp.tileSize * 2;
        
        g2.setFont(g2.getFont().deriveFont(Font.BOLD , 48F));//设置字体的参数
        
        text = "NEW GAME";//内容
        x = getXforCenteredText(text);
        y += gp.tileSize * 10;
        g2.drawString(text , x + gp.tileSize , y);//绘制字体
        if(commandNum == 0){
            g2.drawString(">", x - gp.tileSize * 2 , y);
        }
        
        text = "LOAD GAME";//内容
        x = getXforCenteredText(text);
        y += gp.tileSize * 4;
        g2.drawString(text , x + gp.tileSize , y);//绘制字体
        if(commandNum == 1){
            g2.drawString(">", x - gp.tileSize * 2 , y);
        }                
        
    }
    
    //绘制战斗界面
    public void drawfight(){
        
        String text;
        
        g2.drawImage(fight , gp.tileSize * 12 , 0 ,  gp.tileSize * 40 , gp.tileSize * 40 , null);//绘制战斗的背景
        
        //绘制人物状态栏
        g2.drawImage(playerwindow , -gp.tileSize * 4 , 0 ,  gp.tileSize * 21 , gp.tileSize * 40 , null);
        //绘制敌人和玩家行为状态栏
        g2.drawImage(enemywindow, gp.tileSize * 47 , 0 ,  gp.tileSize * 21 , gp.tileSize * 40 , null);
        
        //绘制角色一及其状态
        g2.drawImage(gp.player1.left1, gp.tileSize * 3 + gp.tileSize/2 , gp.tileSize * 5 + gp.tileSize/2 ,  gp.tileSize * 6 , gp.tileSize * 6 , null);
        g2.setColor(Color.white);//字体颜色
        g2.setFont(g2.getFont().deriveFont(Font.BOLD , 12F));//设置字体的参数
        text = "PLAYER1_LEVEL:";
        g2.drawString(text + gp.player1.player1_level , gp.tileSize * 4 ,gp.tileSize * 14 );//绘制字体
        if(gp.player1.player1_life > 0){
            text = "PLAYER1_LIFE:";
            g2.drawString(text + gp.player1.player1_life , gp.tileSize * 4 ,gp.tileSize * 15 );//绘制字体
        }else if(gp.player1.player1_life <= 0){
            text = "PLAYER1_LIFE:0";
            g2.drawString(text , gp.tileSize * 4 ,gp.tileSize * 15 );//绘制字体
        }
        text = "PLAYER1_SPEED:";
        g2.drawString(text + gp.player1.speed , gp.tileSize * 4 ,gp.tileSize * 16 );//绘制字体
        text = "PLAYER1_DISCCOUNT:";
        g2.drawString(text + gp.player1.discCount , gp.tileSize * 4 ,gp.tileSize * 17 );//绘制字体
        
        
        if(gp.Game == gp.Game_Double){
            //绘制角色二及其状态
            g2.drawImage(gp.player2.left1, gp.tileSize * 3 + gp.tileSize/2 , gp.tileSize * 20 + gp.tileSize/2 ,  gp.tileSize * 6 , gp.tileSize * 6 , null);
            g2.setColor(Color.white);//字体颜色
            g2.setFont(g2.getFont().deriveFont(Font.BOLD , 12F));//设置字体的参数
            text = "PLAYER2_LEVEL:";
            g2.drawString(text + gp.player2.player2_level , gp.tileSize * 4 ,gp.tileSize * 30 );//绘制字体
            if(gp.player2.player2_life > 0){
                text = "PLAYER2_LIFE:";
                g2.drawString(text + gp.player2.player2_life , gp.tileSize * 4 ,gp.tileSize * 31 );//绘制字体
            }else if(gp.player2.player2_life <= 0){
                text = "PLAYER2_LIFE:0";
                g2.drawString(text , gp.tileSize * 4 ,gp.tileSize * 31 );//绘制字体
            }
            text = "PLAYER2_SPEED:";
            g2.drawString(text + gp.player2.speed , gp.tileSize * 4 ,gp.tileSize * 32 );//绘制字体
            text = "PLAYER2_DISCCOUNT:";
            g2.drawString(text + gp.player2.discCount , gp.tileSize * 4 ,gp.tileSize * 33 );//绘制字体
        }
        
        List<Integer> test = new ArrayList<>();
        
        List<Enemy> fightListCopy = new ArrayList<>(gp.EnemyList);
        
        //绘制敌人血量
        for(Enemy ey : fightListCopy){
            test.add(ey.HP);
        }
        
        for(int i = 0 ; i < 7 ; i++){
            text = "Enemy_PH:";
            g2.drawString(text + test.get(i) , gp.tileSize * 56 ,gp.tileSize * 10 + gp.tileSize * i);//绘制字体
        }

        
        //绘制游戏时长
        g2.setFont(g2.getFont().deriveFont(Font.BOLD , 30F));//设置字体的参数
        text = "Time";
        g2.drawString(text , gp.tileSize * 56 ,gp.tileSize * 28);//绘制字体
        text = "";
        g2.drawString(text + gp.recordTime.Simpletime/60 , gp.tileSize * 57 ,gp.tileSize * 30);//绘制字体
        
    }    
    
    //设置游戏失败的画面
    public void die(){
        
        g2.drawImage(Die , gp.tileSize * 19 , gp.tileSize * 4 ,  gp.tileSize * 25 , gp.tileSize * 30 , null);
        
    }
    
    //设置游戏胜利的画面
    public void win(){

        g2.drawImage(win , gp.tileSize * 17 , gp.tileSize * 12 ,  gp.tileSize * 30 , gp.tileSize * 15 , null);
        
    }
    
    //绘制游戏选取游玩角色界面
    public void drawplayerGrab(){
        
        String text;
        
        int x;
        int y;
        
        g2.drawImage(back , 0 , 0 ,  gp.tileSize * 64 , gp.tileSize * 40 , null);//绘制开始游戏的背景
        
        g2.setColor(Color.white);//字体颜色
        g2.setFont(g2.getFont().deriveFont(Font.BOLD , 48F));//设置字体的参数
        
        text = "SINGLE GAME";//内容
        x = getXforCenteredText(text);
        y = gp.tileSize * 10;
        g2.drawString(text , x + gp.tileSize , y);//绘制字体
        if(Grabgame == 0){
            g2.drawString(">", x - gp.tileSize * 2 , y);
        }
        
        text = "DOUBLE GAME";//内容
        x = getXforCenteredText(text);
        y += gp.tileSize * 20;
        g2.drawString(text , x + gp.tileSize , y);//绘制字体
        if(Grabgame == 1){
            g2.drawString(">", x - gp.tileSize * 2 , y);
        }
        
    }
    
    //关卡选择画面
    public void LevelGrab(){
        
        String level;
        
        int x;
        int y_up;
        int y_down;
        
        g2.drawImage(back , 0 , 0 ,  gp.tileSize * 64 , gp.tileSize * 40 , null);//绘制游戏的背景
        
        level = "O";
        x = getXforCenteredText(level);
        y_up = gp.tileSize * 10;
        y_down = gp.tileSize * 30;
        
        if(Level == 0){
            g2.drawImage(choice, x - gp.tileSize * 22 - gp.tileSize/2 , y_up - gp.tileSize * 3 - gp.tileSize/2 ,  gp.tileSize * 11  , gp.tileSize * 11 , null);
//        // 判断是否点击了关卡1按钮（这里需要你原来的点击检测逻辑）
//            if (isButtonClicked(button_1) && !isPlayingLevelAnim) {
//                targetLevel = 1; // 记录目标关卡
//                isPlayingLevelAnim = true; // 标记开始播放动画
//                startLevelAnim(); // 启动动画
//            }
        }
        g2.drawImage(button_1 , x - gp.tileSize * 21 , y_up - gp.tileSize * 2 ,  gp.tileSize * 8  , gp.tileSize * 8 , null);
        
        if(Level == 1){
            g2.drawImage(choice , x - gp.tileSize * 12 - gp.tileSize/2 , y_down - gp.tileSize * 3 - gp.tileSize/2 ,  gp.tileSize * 11 , gp.tileSize * 11 , null);
        }
        g2.drawImage(button_2 , x - gp.tileSize * 11 , y_down - gp.tileSize * 2 ,  gp.tileSize * 8 , gp.tileSize * 8 , null);
        
        if(Level == 2){
            g2.drawImage(choice , x - gp.tileSize * 3 - gp.tileSize/2 , y_up - gp.tileSize * 3 - gp.tileSize/2 ,  gp.tileSize * 11 , gp.tileSize * 11 , null);
        }
        g2.drawImage(button_3 , x - gp.tileSize * 2 , y_up - gp.tileSize * 2 ,  gp.tileSize * 8 , gp.tileSize * 8 , null);
        
        if(Level == 3){
            g2.drawImage(choice , x + gp.tileSize * 8 - gp.tileSize/2 , y_down - gp.tileSize * 3 - gp.tileSize/2 ,  gp.tileSize * 11 , gp.tileSize * 11 , null);
        }
        g2.drawImage(button_4 , x + gp.tileSize * 9 , y_down - gp.tileSize * 2 ,  gp.tileSize * 8 , gp.tileSize * 8 , null);
        
        if(Level == 4){
            g2.drawImage(choice , x + gp.tileSize * 18 - gp.tileSize/2 , y_up - gp.tileSize * 3 - gp.tileSize/2 ,  gp.tileSize * 11 , gp.tileSize * 11 , null);
        }
        g2.drawImage(button_5 , x + gp.tileSize * 19 , y_up - gp.tileSize * 2 ,  gp.tileSize * 8 , gp.tileSize * 8 , null);
        
    }
    
    //设置游戏暂停界面
    public void GameState(){
        
        String text;
        
        int x;
        int y;
        
        text = "o";
        x = getXforCenteredText(text) - gp.tileSize * 3;
        y = gp.tileSize * 20;
        
        g2.drawImage(state , x - gp.tileSize * 6 , y - gp.tileSize * 10 ,  gp.tileSize * 20 , gp.tileSize * 20 , null);
        
        text = "Continue";
        g2.setColor(Color.LIGHT_GRAY);//字体颜色
        g2.setFont(g2.getFont().deriveFont(Font.BOLD , 48F));//设置字体的参数
        g2.drawString(text , x , y - gp.tileSize * 2);//绘制字体
        if(State == 0){
            g2.setColor(Color.white);//字体颜色
            g2.setFont(g2.getFont().deriveFont(Font.BOLD , 48F));//设置字体的参数
            g2.drawString(text , x , y - gp.tileSize * 2);//绘制字体
        }        
        
        text = "Give up";
        g2.setColor(Color.LIGHT_GRAY);//字体颜色
        g2.setFont(g2.getFont().deriveFont(Font.BOLD , 48F));//设置字体的参数
        g2.drawString(text , x , y + gp.tileSize * 2);//绘制字体
        if(State == 1){
            g2.setColor(Color.white);//字体颜色
            g2.setFont(g2.getFont().deriveFont(Font.BOLD , 48F));//设置字体的参数
            g2.drawString(text , x , y + gp.tileSize * 2);//绘制字体
        }
        
    }
    
    //查询最佳记录时的模板
    public void bestRank(){
        
        String text;
        
        int x;
        int y;
        
        g2.drawImage(state , gp.tileSize * 22 , gp.tileSize * 10 ,  gp.tileSize * 20 , gp.tileSize * 20 , null);
        
        g2.setColor(Color.white);//字体颜色
        g2.setFont(g2.getFont().deriveFont(Font.BOLD , 44F));//设置字体的参数
        
        text = "Best Record";//内容
        x = getXforCenteredText(text);
        y = gp.tileSize * 17;
        g2.drawString(text , x + gp.tileSize , y);//绘制字体
        
        text = "Simple:" + gp.recordTime.SimpleRecord;//内容
        x = getXforCenteredText(text) - gp.tileSize;
        y = gp.tileSize * 20;
        g2.drawString(text , x + gp.tileSize , y);//绘制字体
        
        text = "Double:" + gp.recordTime.DoubleRecord;//内容
        x = getXforCenteredText(text) - gp.tileSize;
        y = gp.tileSize * 23;
        g2.drawString(text , x + gp.tileSize , y);//绘制字体
        
    }
    
    //查询角色属性
    public void playerAility(){
        
        g2.drawImage(state , gp.tileSize * 12 , gp.tileSize * 10 ,  gp.tileSize * 20 , gp.tileSize * 20 , null);
        g2.drawImage(state , gp.tileSize * 32 , gp.tileSize * 10 ,  gp.tileSize * 20 , gp.tileSize * 20 , null);
        
        g2.setColor(Color.white);//字体颜色
        g2.setFont(g2.getFont().deriveFont(Font.BOLD , 22F));//设置字体的参数
        
        String text;
        
        text = "Simple";
        g2.drawString(text , gp.tileSize * 20 ,gp.tileSize * 17 );//绘制字体
        text = "PLayer_Level:";
        g2.drawString(text + gp.player1.player1_level, gp.tileSize * 18 ,gp.tileSize * 19 );//绘制字体
        
        text = "Double";
        g2.drawString(text , gp.tileSize * 40 ,gp.tileSize * 17 );//绘制字体
        text = "PLayer1_Level:";
        g2.drawString(text + gp.player1.player1_level, gp.tileSize * 38 ,gp.tileSize * 19 );//绘制字体
        text = "PLayer2_Level:";
        g2.drawString(text + gp.player2.player2_level, gp.tileSize * 38 ,gp.tileSize * 21 );//绘制字体
        
    }
    
    //设置X方向上的中点坐标
    public int getXforCenteredText(String text){
        
        int length = (int)g2.getFontMetrics().getStringBounds(text , g2).getWidth();
        int x = gp.screenWidth/2 - length/2 - gp.tileSize;
        return x;
        
    }
    
    
//    private void startLevelAnim() {
//    Timer animTimer = new Timer(ANIM_DELAY, e -> {
//        animFrame++;
//        // 重绘界面（触发paintComponent，绘制当前动画帧）
//        repaint();
//        
//        // 动画播放完毕
//        if (animFrame >= TOTAL_ANIM_FRAMES) {
//            ((Timer)e.getSource()).stop(); // 停止定时器
//            isPlayingLevelAnim = false;
//            animFrame = 0;
//            loadTargetLevel(); // 动画结束后，加载目标关卡
//        }
//    });
//    animTimer.start();
//}
    
}
