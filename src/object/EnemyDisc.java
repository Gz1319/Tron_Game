package object;

import entity.Player1;
import entity.Player2;
import java.awt.*;
import java.awt.image.BufferedImage;
import main.GamePanel;

public class EnemyDisc extends Object {

    private final GamePanel gp;
    private final String direction; // up/down/left/right
    private int lifeDistance;

    public EnemyDisc(GamePanel gp, int startX, int startY, String direction) {
        super(gp);
        this.gp = gp;
        this.x = startX;
        this.y = startY;
        this.direction = direction;
        this.speed = 8;
        this.isFlying = true;
        this.isCollected = false;
        this.lifeDistance = 0;

        // 简单的碰撞盒（与 Object1 保持一致的小盒）
        solidAreacol = new Rectangle();
        solidAreacol.x = 14;
        solidAreacol.y = 14;
        solidAreacol.width = 4;
        solidAreacol.height = 4;
        solidArearow = new Rectangle();
        solidArearow.x = 14;
        solidArearow.y = 14;
        solidArearow.width = 4;
        solidArearow.height = 4;

        // 使用占位图，避免资源缺失
        O1 = new BufferedImage(gp.tileSize, gp.tileSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = O1.createGraphics();
        g2.setColor(new Color(255, 50, 50));
        g2.fillRect(0, 0, gp.tileSize, gp.tileSize);
        g2.dispose();
    }

    public void update() {
        if (!isFlying) return;

        lifeDistance += speed;
        if (lifeDistance >= MAX_flyDistance) {
            isFlying = false;
        }

        // 移动（直线）
        switch (direction) {
            case "up":
                y -= speed;
                break;
            case "down":
                y += speed;
                break;
            case "left":
                x -= speed;
                break;
            case "right":
                x += speed;
                break;
        }

        // 边界：白色框内
        Rectangle play = gp.getPlayBounds();
        int discSize = gp.tileSize / 2; // 缩小飞盘尺寸
        int ox = x + (gp.tileSize - discSize) / 2;
        int oy = y + (gp.tileSize - discSize) / 2;
        Rectangle discRect = new Rectangle(ox, oy, discSize, discSize);
        if (!play.intersects(discRect)) {
            isFlying = false;
        }

        // 命中检测：命中任意玩家即死亡
        killOnHit(gp.player1);
        killOnHit(gp.player2);
    }

    private void killOnHit(Player1 p1) {
        if (p1 == null) return;
        Rectangle playerRect = new Rectangle(p1.x, p1.y, gp.tileSize, gp.tileSize);
        int discSize = gp.tileSize / 2;
        int ox = x + (gp.tileSize - discSize) / 2;
        int oy = y + (gp.tileSize - discSize) / 2;
        Rectangle discRect = new Rectangle(ox, oy, discSize, discSize);
        if (discRect.intersects(playerRect)) {
            p1.player1_life = 0;
            isFlying = false;
        }
    }

    private void killOnHit(Player2 p2) {
        if (p2 == null) return;
        Rectangle playerRect = new Rectangle(p2.x, p2.y, gp.tileSize, gp.tileSize);
        int discSize = gp.tileSize / 2;
        int ox = x + (gp.tileSize - discSize) / 2;
        int oy = y + (gp.tileSize - discSize) / 2;
        Rectangle discRect = new Rectangle(ox, oy, discSize, discSize);
        if (discRect.intersects(playerRect)) {
            p2.player2_life = 0;
            isFlying = false;
        }
    }

    public void draw(Graphics2D g2) {
        if (isFlying) {
            int discSize = gp.tileSize / 2;
            int ox = x + (gp.tileSize - discSize) / 2;
            int oy = y + (gp.tileSize - discSize) / 2;
            g2.setColor(Color.RED);
            g2.fillOval(ox, oy, discSize, discSize);
        }
    }
}
