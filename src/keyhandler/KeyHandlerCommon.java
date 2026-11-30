package keyhandler;

import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;

import main.GamePanel;

public class KeyHandlerCommon implements KeyListener{
    
    GamePanel gp;
    
    //使接入Gamepanel
    public KeyHandlerCommon(GamePanel gp){
        this.gp = gp;
    }
    
    @Override
    public void keyTyped(KeyEvent e){
        
    }

    //设置键盘按下的接受效果
    @Override
    public void keyPressed(KeyEvent e){    

        int code = e.getKeyCode();//接受按钮按下
        
        //设置开始界面的按键效果
        if(gp.title == gp.titleState){
            
            //设置按键滑动
            if(code == KeyEvent.VK_A && gp.ui.commandNum > 0){
                gp.ui.commandNum--;
            }else if(code == KeyEvent.VK_D && gp.ui.commandNum < 1){
                gp.ui.commandNum++;
            }else if(code == KeyEvent.VK_J){//设置确定按键
                //设置不同选择下的效果
                switch(gp.ui.commandNum){
                    case 0:gp.title = gp.titleEnd;gp.newGame = gp.newGame_Open;code = 0;break;
                    case 1:break;
                }
            }           
        }
        //设置游戏玩家数量的选择
        if(gp.title == gp.titleEnd && gp.GameScreen == gp.GameWait){//设置初始界面选择后的按键
            if(code == KeyEvent.VK_A && gp.ui.Grabgame > 0 && gp.newGame == gp.newGame_Open){
                gp.ui.Grabgame--;
            }else if(code == KeyEvent.VK_D && gp.ui.Grabgame < 1 && gp.newGame == gp.newGame_Open){
                gp.ui.Grabgame++;
            }else if(code == KeyEvent.VK_J && gp.newGame == gp.newGame_Open){
                //设置不同选择下的效果
                switch(gp.ui.Grabgame){
                    case 0:gp.GameScreen = gp.GameOpen;gp.Game = gp.Game_Simple;break;
                    case 1:gp.GameScreen = gp.GameOpen;gp.Game = gp.Game_Double;break;
                }
                code = 0;
            }else if(code == KeyEvent.VK_ESCAPE){//返回上一页
                gp.title = gp.titleState;
                gp.newGame = gp.newGame_Close;
            }
        }
        //设置关卡选择的按钮
        if(((gp.GameScreen == gp.GameOpen && gp.Game == gp.Game_Simple) || (gp.GameScreen == gp.GameOpen && gp.Game == gp.Game_Double)) && gp.LevelClick == gp.NoClick){
            if(code == KeyEvent.VK_A && gp.ui.Level > 0){
                gp.ui.Level--;
            }else if(code == KeyEvent.VK_D && gp.ui.Level < 4){
                gp.ui.Level++;
            }else if(code == KeyEvent.VK_J){
                //选取不同关卡时的效果
                switch(gp.ui.Level){
                    case 0:gp.LevelClick = gp.Click;gp.GameLevel = gp.GameLevel_1;break;
                    case 1:gp.LevelClick = gp.Click;gp.GameLevel = gp.GameLevel_2;break;
                    case 2:gp.LevelClick = gp.Click;gp.GameLevel = gp.GameLevel_3;break;
                    case 3:gp.LevelClick = gp.Click;gp.GameLevel = gp.GameLevel_4;break;
                    case 4:gp.LevelClick = gp.Click;gp.GameLevel = gp.GameLevel_5;break;
                }
                
                //使玩家参数刷新
                gp.player1.newTime = true;
                gp.player2.newTime = true;
                
            }else if(code == KeyEvent.VK_ESCAPE){//返回上一页
                gp.GameScreen = gp.GameWait;
            }
        }
        
        if(gp.LevelClick == gp.Click){
            //设置游戏暂停按钮
            if((code == KeyEvent.VK_ESCAPE && gp.player1.player1_life > 0 && gp.Game == gp.Game_Simple) || (code == KeyEvent.VK_ESCAPE && gp.player1.player1_life > 0 && gp.player2.player2_life > 0 && gp.Game == gp.Game_Double)){
                if(gp.isWin == false){
                    if(gp.gameState == gp.playState){
                        gp.gameState = gp.pauseState;
                    }else if(gp.gameState == gp.pauseState){
                        gp.gameState = gp.playState;
                    } 
                }else if(gp.isWin == true && code == KeyEvent.VK_ESCAPE){
                    gp.gameState = gp.playState;
                    gp.recordTime.storeRecord();
                    if(gp.GameLevel == gp.GameLevel_1){
                        gp.up.addvalue_Game1();
                    }if(gp.GameLevel == gp.GameLevel_2){
                        gp.up.addvalue_Game2();
                    }if(gp.GameLevel == gp.GameLevel_3){
                        gp.up.addvalue_Game3();
                    }if(gp.GameLevel == gp.GameLevel_4){
                        gp.up.addvalue_Game4();
                    }if(gp.GameLevel == gp.GameLevel_5){
                        gp.up.addvalue_Game5();
                    }
                    gp.LevelClick = gp.NoClick;
                    gp.isWin = false;
                }
            }else if((code == KeyEvent.VK_ESCAPE && gp.player1.player1_life <= 0 && gp.Game == gp.Game_Simple) || (code == KeyEvent.VK_ESCAPE && gp.player1.player1_life <= 0 && gp.player2.player2_life <= 0 && gp.Game == gp.Game_Double)){
                gp.LevelClick = gp.NoClick;
                gp.gameState = gp.playState;
            }
            //设置暂停时的选择效果
            if(gp.gameState == gp.pauseState){
                if(code == KeyEvent.VK_A && gp.ui.State > 0){
                    gp.ui.State--;
                }else if(code == KeyEvent.VK_D && gp.ui.State < 1){
                    gp.ui.State++;
                }else if(code == KeyEvent.VK_J){
                    switch(gp.ui.State){
                        case 0:gp.gameState = gp.playState;break;//继续游戏
                        case 1:gp.LevelClick = gp.NoClick;gp.gameState = gp.playState;break;//返回关卡选择
                    }
                }
            }
        }else if(gp.LevelClick == gp.NoClick){
            if(code == KeyEvent.VK_T && gp.ui.Time == false && gp.ui.condition == false){
                gp.ui.Time = true;
            }else if(gp.ui.Time == true && code == KeyEvent.VK_T && gp.ui.condition == false){
                gp.ui.Time = false;
            }
            if(code == KeyEvent.VK_R && gp.ui.condition == false && gp.ui.Time == false){
                gp.ui.condition = true;
            }else if(gp.ui.condition == true && code == KeyEvent.VK_R && gp.ui.Time == false && gp.ui.Time == false){
                gp.ui.condition = false;
            }
        }
        if(code == KeyEvent.VK_P){
            gp.isWin = true;
        }
    }
    
    //设置键盘按钮释放效果
    @Override
    public void keyReleased(KeyEvent e){
                      
    }
    
}
