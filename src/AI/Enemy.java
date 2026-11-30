package AI; // 声明包名

// 导入必要的实体类和主游戏面板
import entity.Player1;
import entity.Player2;
import main.GamePanel;

// 导入Java图形库和工具库
import java.awt.*;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class Enemy {
    
    // --- 核心属性 ---
    public int x, y;          // 敌人的当前坐标
    public int speed;         // 移动速度
    public int HP = 3;            // 生命值
    public String name;       // 敌人名称
    public int value;     //敌人的经验值

    // --- 渲染与逻辑辅助 ---
    private Color renderColor; // 渲染颜色
    GamePanel gp;      // 游戏面板引用，用于获取地图信息和玩家位置

    // 存储敌人留下的轨迹（光墙），使用 CopyOnWriteArrayList 防止多线程读写冲突（例如一边遍历渲染一边添加新尾迹）
    public List<Rectangle> tiles = new CopyOnWriteArrayList<>();
    private Random rand = new Random(); // 随机数生成器

    // --- 移动与状态控制 ---
    private Point lastMove = new Point(0, 0); // 记录上一帧的移动方向
    private int turnCooldown = 0;             // 转向冷却计时器（防止敌人每帧都换方向导致鬼畜抖动）
    private int shootCooldown = 0;            // 射击冷却计时器

    // 构造函数：初始化敌人属性
    public Enemy(String name, String colorName, int speed, int value , GamePanel gp) {
        this.gp = gp;
        this.name = name;
        this.value = value;
        this.speed = speed;


        // 初始化颜色，避免在 draw 方法中重复解析字符串，提高性能
        this.renderColor = parseColor(colorName);
        // 第一次生成位置
        respawn();
    }
    
    // 辅助方法：根据字符串名称解析颜色
    private Color parseColor(String colorName) {
        switch (colorName) {
            case "Yellow": return new Color(150, 150, 20);
            case "Gold":   return new Color(200, 246, 0);
            case "Red":    return new Color(200, 10, 10);
            case "Green":  return new Color(78, 213, 86);
            default:       return new Color(179, 78, 213); // 默认紫色
        }
    }

    // 重生逻辑：随机找一个离玩家足够远的位置
    private void respawn() {
        int safeRadius = gp.tileSize * 20; // 安全半径，避免直接生成在玩家脸上
        Point p1 = new Point(gp.player1.x, gp.player1.y); // 假设的玩家1初始位置（或者应当动态获取）
        Point p2 = new Point(gp.player2.x, gp.player2.y); // 假设的玩家2初始位置

        do {
            // 随机生成坐标，"/ 4 * 4" 是为了让坐标对齐网格（假设是4的倍数）
            x = rand.nextInt(gp.tileSize * 38) + gp.tileSize * 13 / 4 * 4;
            y = rand.nextInt(gp.tileSize * 38) + gp.tileSize / 4 * 4;
        } while (p1.distance(x, y) <= safeRadius || p2.distance(x, y) <= safeRadius);
        // 循环直到找到一个距离两个玩家都超过安全半径的位置
    }

    // 每一帧调用的更新方法
    public void update(Player1 p1, Player2 p2) {
        // 如果死掉了或者游戏还没准备好，就不执行逻辑
        if (HP <= 0 || gp == null) return;

        // 1. 确定最近的目标（追杀逻辑）
        // 计算到玩家1的距离
        double d1 = Math.hypot(p1.x - x, p1.y - y);
        // 计算到玩家2的距离
        double d2 = Math.hypot(p2.x - x, p2.y - y);
        // 谁近就选谁作为目标点 (target)
        Point target = d1 < d2 ? new Point(p1.x, p1.y) : new Point(p2.x, p2.y);

        // 2. AI移动逻辑（核心寻路算法）
        moveAI(target.x, target.y);

        // 3. 自身碰撞检测（检查是否撞到了自己的旧尾迹）
        checkSelfCollision();

        // 4. 射击逻辑（判断是否开火）
        maybeShoot(target.x, target.y);

        // 5. 生成尾迹
        // 创建一个新的矩形块代表当前位置的轨迹
        Rectangle trail = new Rectangle(x + 10, y + 10, gp.tileSize / 6, gp.tileSize / 6);
        // 只有当轨迹在游戏边界内时才添加
        if (gp.getPlayBounds().contains(trail)) {
            tiles.add(trail);
        }
        
        //设置刷新参数
        Regressupdate();
        
        //设置与玩家光幕碰撞
        checkCollision();
        
        //设定边界
        outDie();
        
    }

    // AI 移动决策核心
    private void moveAI(int tx, int ty) {
        // 1. 惯性检查
        // 如果正在移动(lastMove != 0) 且 转向冷却(turnCooldown)还没结束
        if (turnCooldown > 0 && (lastMove.x != 0 || lastMove.y != 0)) {
            // 检查按照当前方向走下一步会不会撞墙
            if (!isBlocked(x + lastMove.x, y + lastMove.y)) {
                // 如果前方畅通，就继续走，不进行复杂的重新寻路（优化性能且让移动更平滑）
                x += lastMove.x;
                y += lastMove.y;
                turnCooldown--; // 冷却减少
                return; // 直接结束本帧移动逻辑
            } else {
                // 如果前方突然被挡住了（比如玩家突然切过来），立即重置冷却，强制重新寻找方向
                turnCooldown = 0;
            }
        }

        // 2. 定义四个候选移动方向：上、下、左、右
        Point[] dirs = {
                new Point(0, -speed),  // 上
                new Point(0, speed),   // 下
                new Point(-speed, 0),  // 左
                new Point(speed, 0)    // 右
        };

        // 3. 对每个方向进行评分 (评分系统：分数越低越好)
        Point bestDir = null;           // 最佳方向
        double minScore = Double.MAX_VALUE; // 初始化最小分数为无穷大

        for (Point dir : dirs) {
            // 调用评分函数获取该方向的分数
            double score = evaluateDirection(dir, tx, ty);

            // 如果这个方向的分数比当前记录的最小分数还要小（更好）
            if (score < minScore) {
                minScore = score; // 更新最小分数
                bestDir = dir;    // 记录这个方向为最佳方向
            }
        }

        // 4. 执行移动
        if (bestDir != null) {
            x += bestDir.x; // 更新坐标
            y += bestDir.y;

            // 如果改变了方向（和上一帧方向不一样）
            if (bestDir.x != lastMove.x || bestDir.y != lastMove.y) {
                turnCooldown = 10; // 设置10帧的冷却，让它走一段直线再考虑转向
                lastMove = bestDir; // 记录新的移动方向
            }
        }
    }

    /**
     * 核心智能算法：给方向打分
     * 分数 = (移动后与玩家的距离) + (障碍物惩罚)
     */
    private double evaluateDirection(Point dir, int tx, int ty) {
        // 1. 掉头惩罚：检查这个方向是否是“回头路”
        boolean isReverse = (dir.x == -lastMove.x && dir.y == -lastMove.y) && (lastMove.x != 0 || lastMove.y != 0);

        // 2. 模拟移动一步后的位置
        int nextX = x + dir.x;
        int nextY = y + dir.y;

        // 3. 第一层检测（硬障碍）：如果紧接着的一步就是墙
        if (isBlocked(nextX, nextY)) {
            return 999999.0; // 给一个极大的分数，表示这个方向绝对不可行
        }

        // 4. 第二层检测（前瞻/软障碍）：检查未来一段距离是否有墙 (Raycast / 射线检测)
        // 向前看 3 个格子的距离
        int lookAheadDist = gp.tileSize * 3;
        // 如果前方不远就是死路
        if (isPathBlocked(nextX, nextY, dir, lookAheadDist)) {
            // 这是一个“软障碍”，给一个较大的惩罚值 (5000)，但比撞墙(999999)要好
            // 加上距离分是为了在都是死路的情况下，选离玩家近的那条（垂死挣扎）
            return 5000.0 + Math.hypot(tx - nextX, ty - nextY);
        }

        // 5. 计算基础距离分：移动后离目标越近，分数越低（使用勾股定理距离）
        double distScore = Math.hypot(tx - nextX, ty - nextY);

        // 如果是掉头，加 20 分惩罚，优先选择侧向移动而不是原地掉头
        if (isReverse) distScore += 20;

        return distScore; // 返回最终得分
    }

    // 辅助方法：射线检测前方是否有障碍（预测未来）
    private boolean isPathBlocked(int startX, int startY, Point dir, int length) {
        int steps = length / speed; // 计算需要检测多少步
        // 创建一个探测矩形
        Rectangle feeler = new Rectangle(0, 0, gp.tileSize / 4, gp.tileSize / 4);

        for (int i = 1; i <= steps; i += 2) { // 步进式检测，每次跳一步，减少计算量
            int checkX = startX + dir.x * i; // 计算检测点的X
            int checkY = startY + dir.y * i; // 计算检测点的Y
            feeler.setLocation(checkX + 10, checkY + 10); // 更新探测矩形位置 (+10用于居中)

            // 检查这个探测点是否碰撞了任何东西
            if (checkCollisionWait(feeler)) return true; // 有障碍，返回true
        }
        return false; // 前方通畅
    }

    // 提取的纯碰撞检测逻辑，检测矩形是否碰到墙或轨迹
    private boolean checkCollisionWait(Rectangle rect) {
        if (intersects(rect, tiles, true)) return true; // 撞自己尾迹
        if (intersects(rect, gp.player1.tiles, false)) return true; // 撞玩家1尾迹
        if (intersects(rect, gp.player2.tiles, false)) return true; // 撞玩家2尾迹
        // 检查是否超出游戏屏幕边界
        if (rect.x < 0 || rect.x > gp.screenWidth || rect.y < 0 || rect.y > gp.screenHeight) return true;
        return false;
    }

    // 这里的 isBlocked 用于单点检测（下一步会不会撞）
    private boolean isBlocked(int tx, int ty) {
        if (gp == null) return false;
        // 创建一个临时的碰撞盒
        Rectangle rect = new Rectangle(tx + 10, ty + 10, gp.tileSize / 6, gp.tileSize / 6);

        // 检查自身尾迹（参数true表示忽略最近生成的几个，防止撞到刚拉出来的尾巴）
        if (intersects(rect, tiles, true)) return true;
        // 检查玩家
        if (intersects(rect, gp.player1.tiles, false)) return true;
        if (intersects(rect, gp.player2.tiles, false)) return true;
        // 检查其他敌人（避免敌人互相穿模）
        for (Enemy e : gp.EnemyList) {
            if (e != this && intersects(rect, e.tiles, false)) return true;
        }
        return false;
    }

    // 通用的矩形列表碰撞检测函数
    private boolean intersects(Rectangle rect, List<Rectangle> list, boolean ignoreTail) {
        if (list == null || list.isEmpty()) return false;
        // 如果是检查自己的尾巴，忽略最后5个点（因为头部肯定和刚生成的尾巴重叠）
        int limit = ignoreTail ? Math.max(0, list.size() - 5) : list.size();

        for (int i = 0; i < limit; i++) {
            // 只要碰到列表里的任何一个矩形，就视为碰撞
            if (rect.intersects(list.get(i))) return true;
        }
        return false;
    }

    // 自身碰撞扣血逻辑（只有这个会扣HP）
    private void checkSelfCollision() {
        if (tiles.size() < 5) return; // 尾巴太短不检测
        Rectangle head = new Rectangle(x + 10, y + 10, gp.tileSize / 6, gp.tileSize / 6);

        // 遍历自己的尾迹（忽略最近的5个）
        for (int i = 0; i < tiles.size() - 5; i++) {
            if (head.intersects(tiles.get(i))) {
                HP -= 3; // 撞到自己扣3点血
                break;
            }
        }
    }

    //走出边界就死
    private void outDie(){
        
        if(x <= gp.tileSize * 13 || x >= gp.tileSize * 51 || y <= gp.tileSize || y >= gp.tileSize * 39){
            HP -= 3;
        }
        
    }
    
    //判断是否与角色lignt重叠
    private void checkCollision(){
        
        Rectangle head = new Rectangle(x + 10, y + 10, gp.tileSize / 6, gp.tileSize / 6);
        
        //判断是否与player2的light是否重叠
        for (Rectangle tile : gp.player2.tiles) {
            if (head.intersects(tile)){
                HP -= 3;
                break;
            }
        }
        
        //判断是否与player1的light是否重叠
        for (Rectangle tile : gp.player1.tiles) {
            if (head.intersects(tile)){
                HP -= 3;
                break;
            }
        }
        
    }
    
    // 射击判断逻辑
    private void maybeShoot(int tx, int ty) {
        if (shootCooldown > 0) { shootCooldown--; return; } // 如果还在冷却，减少冷却时间并返回

        int dx = tx - x, dy = ty - y; // 计算与目标的坐标差
        // 确定射击方向：比较水平差和垂直差，哪个大就往哪个轴向射击
        String dir = (Math.abs(dx) >= Math.abs(dy)) ? (dx > 0 ? "right" : "left") : (dy > 0 ? "down" : "up");

        // 只有当视线通畅（没有墙挡着）才开枪
        if (hasLineOfSight(dir, gp.tileSize * 10)) {
            // 添加子弹对象到游戏面板
            gp.enemyDiscs.add(new object.EnemyDisc(gp, x, y, dir));
            shootCooldown = 60; // 重置射击冷却（60帧，约1秒）
        }
    }

    // 视线检测（Raycast）：判断敌人和玩家之间是否有障碍物
    private boolean hasLineOfSight(String dir, int maxRange) {
        int cx = x, cy = y; // 射线起点
        int dx = 0, dy = 0;
        // 设置射线增量
        switch(dir) {
            case "up": dy = -speed; break;
            case "down": dy = speed; break;
            case "left": dx = -speed; break;
            case "right": dx = speed; break;
        }

        int steps = maxRange / speed; // 步数
        Rectangle ray = new Rectangle(0, 0, gp.tileSize/2, gp.tileSize/2); // 射线检测块

        for (int i = 0; i < steps; i++) {
            cx += dx; cy += dy; // 移动射线
            ray.setLocation(cx + (gp.tileSize - ray.width)/2, cy + (gp.tileSize - ray.height)/2);

            // 如果射线碰到了任何墙壁（包括自己、玩家），则视线被阻挡
            if (intersects(ray, tiles, true)) return false;
            if (intersects(ray, gp.player1.tiles, false)) return false;
            if (intersects(ray, gp.player2.tiles, false)) return false;
        }
        return true; // 视线通畅
    }

    // 绘制敌人本体
    public void draw(Graphics g) {
        // 根据血量决定颜色，死掉变黑，活着是红
        if (HP <= 0) {
            g.setColor(Color.BLACK);
        } else {
            g.setColor(Color.RED);
        }

        // 计算绘制尺寸并绘制圆形
        int tile = gp != null ? gp.tileSize : 10;
        int size = (int)(tile * 0.65);
        g.fillOval(x + (tile - size) / 2, y + (tile - size) / 2, size, size);
    }

    // 绘制敌人的轨迹（光墙）
    public void drawlight(Graphics2D g) {
        g.setColor(renderColor); // 设置轨迹颜色
        // 遍历所有尾迹块并填充
        for (Rectangle tile : tiles) {
            g.fill(tile);
        }
    }
    
    public boolean newTime = false;
    
    public void Regressupdate(){
        
        if(newTime == true){
            
            for(Rectangle tile : tiles){
                tiles.remove(tile);
            }    
            respawn();
            HP = 3;
            newTime = false;

        }
        
    }
    
}