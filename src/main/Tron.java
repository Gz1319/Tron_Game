package main;

import javax.swing.JFrame;

public class Tron {

    public static void main(String[] args) {
        
        //生成窗口
        JFrame window = new JFrame();//定义一个窗体
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//设置关闭程序
        window.setResizable(false);//设置无法改变窗口大小        
        
        //创建窗体并导入
        GamePanel gamePanel = new GamePanel();//定义窗体
        window.add(gamePanel);//将窗体添加入窗口中
        
        //设置窗口呈现
        window.pack();//使窗口根据窗体调节大小
        window.setLocationRelativeTo(null);//将窗口居中显示在屏幕中央
        window.setVisible(true);//窗口可视化
        
        //启用游戏时钟
        gamePanel.startGameThread();//启用线程
        
        //启用游戏设置
        gamePanel.setupGame();
        
    }
    
}
