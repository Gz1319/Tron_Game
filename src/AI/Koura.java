package AI;

import main.GamePanel;
import java.awt.Point;
import java.awt.Rectangle;

// 继承自 Enemy 父类
public class Koura extends Enemy {

    public Koura(String name, String colorName,int speed, int value, GamePanel gp) {
        // 调用父类构造函数，这里设定为蓝色
        super(name, "Yellow", speed, value, gp);
    }
    /**
     * 重写 1：移除所有智商
     * 这个 AI 不会躲避墙壁，哪怕前面是死路，只要离玩家近，它就会撞上去。
     */
    protected double evaluateDirection(Point dir, int tx, int ty) {
        // 计算下一步的位置
        int nextX = x + dir.x;
        int nextY = y + dir.y;

        // --- 核心修改 ---
        // 普通 AI 会在这里检查 isBlocked 和 isPathBlocked 并给予惩罚。
        // 这个傻瓜 AI 完全不检查！它只在乎距离。

        // 直接计算距离分数：离目标越近，分数越低（越好）
        return Math.hypot(tx - nextX, ty - nextY);
    }

    /**
     * 重写 2：增加撞墙即死逻辑
     * 父类的 update 只是移动。
     * 子类需要在移动完之后检查：“我现在的坐标是不是在墙里？”
     */
    @Override
    public void update(entity.Player1 p1, entity.Player2 p2) {
        // 1. 先执行正常的移动逻辑（它会傻乎乎地走进墙里）
        super.update(p1, p2);

        // 2. 移动完后，检查自己是否还在活着
        if (HP > 0) {
            // 检查当前位置 (x, y) 是否与任何光墙重叠
            // 注意：isBlocked 是我们在父类里写好的检查方法，确保它是 protected 权限
            if (checkDeathCollision()) {
                HP = 0; // 只要碰到，当场去世
                System.out.println(name + " 撞墙自杀了！");
            }
        }
    }

    // 专属的死亡碰撞检测
    private boolean checkDeathCollision() {
        // 创建一个代表当前敌人身体的矩形
        Rectangle body = new Rectangle(x + 10, y + 10, gp.tileSize / 6, gp.tileSize / 6);

        // 1. 检查是否撞到玩家1的轨迹
        if (intersects(body, gp.player1.tiles, false)) return true;
        // 2. 检查是否撞到玩家2的轨迹
        if (intersects(body, gp.player2.tiles, false)) return true;

        // 3. 检查是否撞到其他敌人的轨迹
        for (Enemy e : gp.EnemyList) {
            if (e != this) { // 不查自己，防止误判
                if (intersects(body, e.tiles, false)) return true;
            }
        }

        // 4. 检查是否撞到自己的旧轨迹（忽略刚生成的尾巴）
        // 父类里的 checkSelfCollision 已经处理了扣血，但这里为了确保“即死”，再查一遍
        if (intersects(body, this.tiles, true)) return true;

        // 5. 检查是否撞到地图边界
        if (x < 0 || x > gp.screenWidth || y < 0 || y > gp.screenHeight) return true;

        return false;
    }

    // 复制父类的辅助方法（因为父类里可能是 private，如果是 private 无法直接调用，只能复制一份）
    // 如果你在父类把 intersects 改成了 protected，这里就可以删掉
    private boolean intersects(Rectangle rect, java.util.List<Rectangle> list, boolean ignoreTail) {
        if (list == null || list.isEmpty()) return false;
        int limit = ignoreTail ? Math.max(0, list.size() - 5) : list.size();
        for (int i = 0; i < limit; i++) {
            if (rect.intersects(list.get(i))) return true;
        }
        return false;
    }
}