package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import entity.Player1;
import entity.Player2;
import entity.PlayerLevel;

import collisionchecker.CollisionChecker_player1;
import collisionchecker.CollisionChecker_player2;
import collisionchecker.CollisionChecker_object1;
import collisionchecker.CollisionChecker_object2;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.ArrayList;

import keyhandler.KeyHandler1;
import keyhandler.KeyHandler2;
import keyhandler.KeyHandlerCommon;

import object.Object1;
import object.Object2;

import tile.TileManager;

import AI.*;
import tile.floor.downFloor;
import tile.floor.upFloor;

public class GamePanel extends JPanel implements Runnable{
    
    //屏幕设置
    final int originalTileSize = 8;//设置一个16x16的方块
    final int scale = 3;//设置方块放缩倍数
    
    public final int tileSize = originalTileSize * scale;//计算方块大小
    public final int maxScreenCol = 64;//以方格数确定宽
    public final int maxScreenRow = 40;//以方格数确定高
    public final int screenWidth = tileSize * maxScreenCol;//计算窗口宽
    public final int screenHeight = tileSize * maxScreenRow;//计算窗口高
    
    //设置地图参数
    public final int maxMapCol = 64;//以方格数确定宽
    public final int maxMapRow = 40;//以方格数确定高
    
    int FPS = 60;//设置游戏帧数
    
    public TileManager tileM = new TileManager(this);//定义地图
    
    //定义键盘活动
    public KeyHandler1 keyH1 = new KeyHandler1();
    public KeyHandler2 keyH2 = new KeyHandler2();
    KeyHandlerCommon keyH = new KeyHandlerCommon(this);
    
    //定义飞盘
    public Object1 newObject1;
    public Object2 newObject2;
    
    //定义碰撞
    public CollisionChecker_player1 cChecker_player1 = new CollisionChecker_player1(this);
    public CollisionChecker_player2 cChecker_player2 = new CollisionChecker_player2(this);    
    public CollisionChecker_object1 cChecker_object1 = new CollisionChecker_object1(this);
    public CollisionChecker_object2 cChecker_object2 = new CollisionChecker_object2(this);
    
    //定义UI
    public UI ui = new UI(this);
    
    Thread gameThread;//为游戏时钟定义线程
    
    //定义角色
    public Player1 player1 = new Player1(this , keyH1);//角色一
    public Player2 player2 = new Player2(this , keyH2);//角色二
    
    //定义角色升级
    public PlayerLevel up = new PlayerLevel(this);
    
    //生成敌人列表
    public List<Enemy> EnemyList = new ArrayList<>();
    
    // 飞盘列表
    public List<Object1> objectList1 = new CopyOnWriteArrayList<>();
    public List<Object2> objectList2 = new CopyOnWriteArrayList<>();
    public List<object.EnemyDisc> enemyDiscs = new CopyOnWriteArrayList<>();
    
    //地板列表
    public List<upFloor> upFloorList; 
    public List<downFloor> downFloorList; 
    
    
    //计时器
    public RecordTime recordTime = new RecordTime(this);
    
    //定义游戏中断变量
    public int gameState;
    public final int playState = 1;
    public final int pauseState = 2;
    
    //定义一个游戏中断确定数
    public int ClickState;
    public int isClickState = 1;
    public int noClickState = 0;
    
    //定义开始界面
    public int title;
    public final int titleEnd = 0;
    public final int titleState = 1;
    
    //定义新游戏的开始
    public int newGame;
    public final int newGame_Open = 1;
    public final int newGame_Close = 0;
    
    //定义游戏模式
    public int Game;
    public final int Game_Simple = 0;
    public final int Game_Double = 1;
    
    //定义游戏模式选择界面
    public int GameScreen;
    public int GameWait = 0;
    public int GameOpen = 1;
    
    //定义一个关卡目标数
    public int GameLevel;
    public int GameLevel_1 = 0;
    public int GameLevel_2 = 1;
    public int GameLevel_3 = 2;
    public int GameLevel_4 = 3;
    public int GameLevel_5 = 4;
    
    //定义关卡是否选择
    public int LevelClick;
    public int Click = 1;
    public int NoClick = 0;
    
    //创建生成窗体的方法
    public GamePanel(){
        
        this.setPreferredSize(new Dimension(screenWidth , screenHeight));//设置窗体的宽高
        this.setBackground(Color.black);//设置窗体背景颜色
        this.setDoubleBuffered(true);//启用默认的双重缓冲，并提供无闪烁的图形呈现
        
        //关联角色和键盘
        keyH1.setPlayer1(player1);
        keyH2.setPlayer2(player2);
        
        //对键盘活动进行监听
        this.addKeyListener(keyH1);//角色一
        this.addKeyListener(keyH2);//角色二
        this.addKeyListener(keyH);//通用键盘活动
        
        this.setFocusable(true);//使当前控件可以获取用户在界面上选择或操作组件的能力
        
        //窗体直接生成地板
        upFloorList = new ArrayList<>(); 
        downFloorList = new ArrayList<>();
        for(int i = 0; i < 5; i++){
            upFloor upfloor = new upFloor(this, player1, player2);
            upFloorList.add(upfloor);
            downFloor downfloor = new downFloor(this, player1, player2);
            downFloorList.add(downfloor);
        }
    }
    
    //游戏的开始设置
    public void setupGame(){
        
        gameState = playState;//设定中断初始值
        title = titleState;//设置开始界面
        newGame = newGame_Close;
        GameScreen = GameWait;
        LevelClick = NoClick;
        
    }    
    
    //线程的创建和启用
    public void startGameThread(){
        
        gameThread = new Thread(this);//创建线程
        gameThread.start();//启用线程
        
    }
    
    // 可玩区域（白色框内）：排除四周一圈墙（占1个tile）
    public java.awt.Rectangle getPlayBounds() {
        int margin = tileSize; // 边界墙厚度为1个tile
        return new java.awt.Rectangle(margin, margin, screenWidth - 2 * margin, screenHeight - 2 * margin);
    }
    
    //设置游戏运行
    @Override
    public void run(){
        
        double drawInterval = 1000000000/FPS;//设置时间间隔
        double delta = 0;
        long lastTime = System.nanoTime();//设置并赋值过去的时间
        long currentTime;//定义当前时间
        
        while(gameThread != null){
            
            currentTime = System.nanoTime();//赋值当前时间
            
            delta += (currentTime - lastTime) / drawInterval;
            
            lastTime = currentTime;
            
            //使绘画在正确范围内绘制
            if(delta >= 1){
                update();
                repaint();
                delta--;
            }
        }               
        
    }
    
    //定义是否胜利
    public boolean isWin = false;
    
    //定义刷新敌人
    public boolean isExist = false;
    
    //设置游戏刷新
    public void update(){
        
        List<Integer> test = new ArrayList<>();
        
        for(int i = 0 ; i < 7 ; i++){
            for(Enemy ey : EnemyList){
                test.add(ey.HP);
            }
        }
        
        int num = 0;
        for(Enemy ey : EnemyList){
            if(ey.HP <= 0){
                num++;
            }
            if(num == 7){
                isWin = true;
            }
        }    
         
        if(isExist == true && LevelClick == NoClick){
            for(int i = EnemyList.size() - 1 ; i >= 0 ; i--){
                EnemyList.remove(i);
                if(EnemyList.size() == 0){
                    isExist = false;
                }
            }
        }
        

        
        //生成敌人
        if(GameLevel == GameLevel_1 && isExist == false && LevelClick == Click){
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            isExist = true;
        }else if(GameLevel == GameLevel_2 && isExist == false && LevelClick == Click){
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Sark("Sark",4,100,this));
            isExist = true;
        }else if(GameLevel == GameLevel_3 && isExist == false && LevelClick == Click){
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            isExist = true;
        }else if(GameLevel == GameLevel_4 && isExist == false && LevelClick == Click){
            EnemyList.add(new Rinzler(this));
            EnemyList.add(new Rinzler(this));
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Sark("Sark",4,100,this));            
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            isExist = true;
        }else if(GameLevel == GameLevel_5 && isExist == false && LevelClick == Click){
            EnemyList.add(new Clu(this));
            EnemyList.add(new Clu(this));
            EnemyList.add(new Clu(this));
            EnemyList.add(new Rinzler(this));
            EnemyList.add(new Rinzler(this));
            EnemyList.add(new Sark("Sark",4,100,this));
            EnemyList.add(new Koura("Koura","Yellow",2,10,this));
            isExist = true;
        }
        
        //设置游戏开始对于刷新的影响
        if(newGame == newGame_Open){
            
            //设置单人模式
            if(Game == Game_Simple && GameScreen == GameOpen){
                //设置不同关卡时的效果  
                if(LevelClick == Click){       
                    //确定游戏中止按钮对更新的影响
                    if(gameState == playState){
                        //计时
                        recordTime.RecordTimeupdate_Simple();
                        //设置角色死亡对刷新的影响
                        if(player1.player1_life > 0 || isWin == false){
                            changeSpeed();
                            //设置游戏角色的更新
                            player1.update();
                            
                            //角色闪避
                            player1.updateDodge();
                    
                            // 更新AI：使其绕开光幕并追击最近的玩家
                            for (Enemy enemy : EnemyList) {
                                enemy.update(player1, player2);
                            }
                            
                            //赋值飞盘
                            newObject1 = new Object1(this , keyH1 , player1, objectList1);
                    
                            //更新所有列表中的飞盘
                            for (Object1 obj1 : objectList1) {            
                                obj1.update();
                            }
                            
                            // 更新敌人飞盘
                            for (object.EnemyDisc ed : enemyDiscs) {
                                ed.update();
                            }
                            
                            
                        }else if(player1.player1_life <= 0 || isWin == true){
                            //死亡后无法刷新,清空参数
                            player1.Regressupdate();
                            for(Enemy ey : EnemyList){
                                ey.Regressupdate();
                            }
                            isExist = false;
                            
                        }  
            
                    }                             
                    //设置暂停
                    if(newGame == newGame_Close){   
            
                    }
                }
            }
            
            //设置双人模式
            if(Game == Game_Double && GameScreen == GameOpen){
                //设置不同关卡时的效果  
                if(LevelClick == Click){ 
                    //确定游戏中止按钮对更新的影响
                    if(gameState == playState){
                        //计时
                        recordTime.RecordTimeupdate_Double();
                        //设置角色死亡对游戏的影响
                        if((player1.player1_life > 0 || player2.player2_life > 0) || isWin == false){
                            changeSpeed();
                            //设置游戏角色的更新
                            player1.update();
                            player2.update();
                            //角色闪避
                            player1.updateDodge();
                            player2.updateDodge();
                    
                            // 更新AI：使其绕开光幕并追击最近的玩家
                            for (Enemy enemy : EnemyList) {
                                enemy.update(player1, player2);
                            }
                        
                            //赋值飞盘
                            newObject1 = new Object1(this , keyH1 , player1, objectList1);
                            newObject2 = new Object2(this , keyH2 , player2, objectList2);
                    
                            //更新所有列表中的飞盘
                            for (Object1 obj1 : objectList1) {            
                                obj1.update();
                            }
                            for (Object2 obj2 : objectList2) {            
                                obj2.update();
                            }
                            
                            // 更新敌人飞盘
                            for (object.EnemyDisc ed : enemyDiscs) {
                                ed.update();
                            }
                            
                        }else if((player1.player1_life <= 0 && player2.player2_life <= 0) || isWin == true){
                            //死亡后无法刷新,清空参数
                            player1.Regressupdate();
                            player2.Regressupdate();
                            isExist = false;
                            
                        }
                    }                             
                    //设置暂停
                    if(newGame == newGame_Close){   
            
                    }
                }
            }
        
        }else if(title == titleState){//设置游戏开始界面时不刷新
            
        }

    }
    
        //更新玩家速度
    public void changeSpeed(){

        player1.onUpFloor = false;
        player1.onDownFloor = false;
        
        player2.onUpFloor = false;
        player2.onDownFloor = false;
        
        boolean player1OnUpFloor = false;  // 是否踩中加速地板
        boolean player1OnDownFloor = false; // 是否踩中减速地板
        boolean player2OnUpFloor = false;
        boolean player2OnDownFloor = false;

        for (upFloor floor : upFloorList) {
            floor.checkOn(); // 检测碰撞
            if (floor.player1.onUpFloor) player1OnUpFloor = true;
            if (floor.player2.onUpFloor) player2OnUpFloor = true;
    }

    // 3. 遍历所有减速地板，标记玩家是否踩中
    for (downFloor floor : downFloorList) {
        floor.checkOn(); // 检测碰撞
        if (floor.player1.onDownFloor) player1OnDownFloor = true;
        if (floor.player2.onDownFloor) player2OnDownFloor = true;
    }

    // 4. 统一设置速度（优先级：减速>加速>默认）
    player1.speed = player1OnDownFloor ? 2 : (player1OnUpFloor ? 6 : 4);
    player2.speed = player2OnDownFloor ? 2 : (player2OnUpFloor ? 6 : 4);

}
           
    
    //设置游戏的绘制
    public void paintComponent(Graphics g){
        
        super.paintComponent(g);//使父类调用paintComponent（），确保组件背景被正确绘制
        
        Graphics2D g2 = (Graphics2D)g;//定义且创建一个二维图像处理方法
        
        //设置游戏开始界面
        if(title == titleState){
            
            ui.draw(g2);//绘制UI
            g2.dispose();//呈现绘制内容
            
        }
        if(title == titleEnd){

            if(GameScreen == GameWait){
                ui.draw(g2);
                g2.dispose();//呈现绘制内容
            }
            
            //单人游戏的绘制
            if(Game == Game_Simple && GameScreen == GameOpen){
                
                //设置不同关卡
                if(LevelClick == NoClick){
                    
                    ui.draw(g2);
                    
                }else if(LevelClick == Click){ 
                    
                    ui.draw(g2);
                    
                    tileM.draw(g2);//绘制地图
                    for (upFloor floor : upFloorList) {
                        floor.draw(g2);
                    }
                    for (downFloor floor : downFloorList) {
                        floor.draw(g2);
                    }
                    
                    if(player1.player1_life > 0 && isWin == false){
                        
                        //角色移动时生成光幕
                        player1.drawlight(g2);
                        
                        //绘制敌人光幕
                        for (Enemy enemy : EnemyList) {
                            enemy.drawlight(g2);
                        }
                        
                        //绘制角色
                        player1.draw(g2);
                        
                        //绘制敌人
                        for (Enemy enemy : EnemyList) {
                            enemy.draw(g2);
                        }
                        
                        //绘制飞盘
                        for (Object1 obj1 : objectList1) {
                            obj1.draw(g2);
                        }
                        
                        // 绘制敌人飞盘
                        for (object.EnemyDisc ed : enemyDiscs) {
                            ed.draw(g2);
                        }
                        
                    }
                    
                    g2.dispose();//呈现绘制内容
                    
                }
                
            }else if(Game == Game_Double && GameScreen == GameOpen){//双人游戏的绘制
                
                //设置不同关卡
                if(LevelClick == NoClick){
                    
                    ui.draw(g2);
                    
                }else if(LevelClick == Click){ 
                    
                    ui.draw(g2);
                    
                    tileM.draw(g2);//绘制地图
                    //绘制加速地板
                    for (upFloor floor : upFloorList) {
                        floor.draw(g2);
                    }
                    for (downFloor floor : downFloorList) {
                        floor.draw(g2);
                    }
                    
                    if((player1.player1_life > 0 || player2.player2_life > 0) && isWin == false){
                        
                        //角色移动时生成光幕
                        player1.drawlight(g2);
                        player2.drawlight(g2);
                        
                        //绘制敌人光幕
                        for (Enemy enemy : EnemyList) {
                            enemy.drawlight(g2);
                        }
                        
                        //绘制角色
                        player1.draw(g2);
                        player2.draw(g2);
                        
                        //绘制敌人
                        for (Enemy enemy : EnemyList) {
                            enemy.draw(g2);
                        }
                        
                        //绘制飞盘
                        for (Object1 obj1 : objectList1) {
                            obj1.draw(g2);
                        }
                        for (Object2 obj2 : objectList2) {
                            obj2.draw(g2);
                        }
                        
                        // 绘制敌人飞盘
                        for (object.EnemyDisc ed : enemyDiscs) {
                            ed.draw(g2);
                        }
                        
                    }
                    
                    
                    g2.dispose();//呈现绘制内容
                    
                }
                
             
            }
            
        }    
        
    }
    
}
