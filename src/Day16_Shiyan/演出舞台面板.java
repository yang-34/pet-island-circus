import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * 60 FPS Java2D 演播舞台面板：
 * 1. 排演编排模式：展示 3 幕主舞台 + 2 个后台光环位，支持点击选槽与移除；
 * 2. 聚光灯 QTE 模式：横向往复扫描光柱，按空格或点击捕捉 PERFECT ×1.5；
 * 3. 逐幕爆分动画模式：按结算事件一步步弹出倍率、粒子火花与滚动票房。
 */
public class 演出舞台面板 extends JPanel {
	private static final long serialVersionUID = 1L;

	public enum 模式 {
		编排, 聚光灯, 结算动画
	}

	private static class 粒子 {
		double x, y, vx, vy;
		float life, maxLife;
		Color color;
		int size;

		粒子(double x, double y, double vx, double vy, float life, Color color, int size) {
			this.x = x;
			this.y = y;
			this.vx = vx;
			this.vy = vy;
			this.life = life;
			this.maxLife = life;
			this.color = color;
			this.size = size;
		}
	}

	private static class 飘字 {
		double x, y, vy;
		float life, maxLife;
		String text;
		Color color;

		飘字(double x, double y, String text, Color color) {
			this.x = x;
			this.y = y;
			this.vy = -1.15;
			this.life = 1.0f;
			this.maxLife = 1.0f;
			this.text = text;
			this.color = color;
		}
	}

	private final Supplier<主题配色> 主题供应;
	private final 导演引擎 引擎;
	private final List<宠物> 舞台槽位 = new ArrayList<>(List.of());
	private final List<宠物> 后台槽位 = new ArrayList<>(List.of());
	private final List<粒子> 粒子池 = new ArrayList<>();
	private final List<飘字> 飘字池 = new ArrayList<>();
	private final double[] 卡片弹跳 = new double[3];
	private final Random 随机 = new Random();

	private final Rectangle[] 舞台卡片区 = new Rectangle[3];
	private final Rectangle[] 舞台清除区 = new Rectangle[3];
	private final Rectangle[] 后台卡片区 = new Rectangle[2];
	private final Rectangle[] 后台清除区 = new Rectangle[2];
	private final Rectangle 聚光灯捕捉区 = new Rectangle();

	private 模式 当前模式 = 模式.编排;
	private int 选中舞台槽 = 0;
	private int 选中后台槽 = 0;
	private Runnable 阵容变更回调;

	// 聚光灯 QTE 状态
	private double 聚光灯进度 = 0.0;
	private double 聚光灯速度 = 0.022;
	private long 聚光灯开始毫秒 = 0L;
	private Consumer<导演引擎.聚光灯等级> 聚光灯回调;

	// 逐幕结算动画状态
	private 导演引擎.演出结算报告 当前报告;
	private int 动画步骤下标 = -1;
	private int 显示基础分 = 0;
	private double 显示倍率 = 1.0;
	private int 滚动票房 = 0;
	private int 目标票房 = 0;
	private String 当前事件标题 = "";
	private String 当前事件说明 = "";
	private String 当前事件类型 = "ACT";
	private int 高亮宠物编号 = -1;
	private long 上步切换毫秒 = 0L;
	private boolean 动画已收尾 = false;
	private int 连击音阶索引 = 0;
	private double 震动幅度 = 0.0;
	private float 金光闪烁 = 0.0f;
	private Runnable 结算完成回调;

	private final Timer 帧定时器;

	public 演出舞台面板(Supplier<主题配色> 主题供应, 导演引擎 引擎) {
		this.主题供应 = 主题供应;
		this.引擎 = 引擎;
		for (int i = 0; i < 3; i++) {
			舞台槽位.add(null);
			舞台卡片区[i] = new Rectangle();
			舞台清除区[i] = new Rectangle();
		}
		for (int i = 0; i < 2; i++) {
			后台槽位.add(null);
			后台卡片区[i] = new Rectangle();
			后台清除区[i] = new Rectangle();
		}
		setOpaque(true);
		setPreferredSize(new Dimension(640, 440));
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				处理点击(e.getX(), e.getY());
			}
		});

		this.帧定时器 = new Timer(16, e -> 推进帧());
		this.帧定时器.start();
	}

	public void 设置阵容变更回调(Runnable 回调) {
		this.阵容变更回调 = 回调;
	}

	public List<宠物> get舞台槽位() {
		return new ArrayList<>(舞台槽位);
	}

	public List<宠物> get后台槽位() {
		return new ArrayList<>(后台槽位);
	}

	public 模式 get当前模式() {
		return 当前模式;
	}

	public int get选中舞台槽() {
		return 选中舞台槽;
	}

	public int get选中后台槽() {
		return 选中后台槽;
	}

	public void 放入舞台槽(int 槽位, 宠物 候选) {
		引擎.校验舞台入位(舞台槽位, 槽位, 候选);
		舞台槽位.set(槽位, 候选);
		// 自动把选定光标移到下一个空位，提升连续选人流畅度
		for (int i = 0; i < 3; i++) {
			int 下一个 = (槽位 + 1 + i) % 3;
			if (舞台槽位.get(下一个) == null) {
				选中舞台槽 = 下一个;
				break;
			}
		}
		触发变更();
	}

	public void 放入后台槽(int 槽位, 宠物 候选) {
		引擎.校验后台入位(后台槽位, 槽位, 候选);
		后台槽位.set(槽位, 候选);
		选中后台槽 = (槽位 + 1) % 2;
		触发变更();
	}

	public void 清空阵容() {
		for (int i = 0; i < 3; i++) {
			舞台槽位.set(i, null);
		}
		for (int i = 0; i < 2; i++) {
			后台槽位.set(i, null);
		}
		选中舞台槽 = 0;
		选中后台槽 = 0;
		当前模式 = 模式.编排;
		触发变更();
	}

	public void 开始聚光灯(Consumer<导演引擎.聚光灯等级> 回调) {
		this.聚光灯回调 = 回调;
		this.聚光灯进度 = 0.08;
		this.聚光灯速度 = 0.024 + 引擎.get当前夜() * 0.0015;
		this.聚光灯开始毫秒 = System.currentTimeMillis();
		this.当前模式 = 模式.聚光灯;
		repaint();
	}

	public void 锁定聚光灯() {
		if (当前模式 != 模式.聚光灯 || 聚光灯回调 == null) {
			return;
		}
		double 距中心 = Math.abs(聚光灯进度 - 0.5);
		导演引擎.聚光灯等级 等级;
		if (距中心 <= 0.085) {
			等级 = 导演引擎.聚光灯等级.完美;
			生成火花(getWidth() / 2.0, getHeight() - 75.0, 28, new Color(0xF5B841));
			震动幅度 = 5.0;
			金光闪烁 = 0.85f;
			音效合成器.播放暴击音(true);
		} else if (距中心 <= 0.22) {
			等级 = 导演引擎.聚光灯等级.优秀;
			生成火花(getWidth() / 2.0, getHeight() - 75.0, 16, 主题供应.get().成功());
			音效合成器.播放暴击音(false);
		} else {
			等级 = 导演引擎.聚光灯等级.普通;
			音效合成器.播放点击();
		}
		Consumer<导演引擎.聚光灯等级> cb = this.聚光灯回调;
		this.聚光灯回调 = null;
		cb.accept(等级);
	}

	public void 播放结算动画(导演引擎.演出结算报告 报告, Runnable 完成回调) {
		this.当前报告 = 报告;
		this.结算完成回调 = 完成回调;
		this.当前模式 = 模式.结算动画;
		this.动画步骤下标 = -1;
		this.显示基础分 = 0;
		this.显示倍率 = 1.0;
		this.滚动票房 = 0;
		this.目标票房 = 0;
		this.动画已收尾 = false;
		this.高亮宠物编号 = -1;
		this.连击音阶索引 = 0;
		this.飘字池.clear();
		this.当前事件标题 = "灯光亮起 · 准备开演";
		this.当前事件说明 = "第一幕即将登场……";
		this.上步切换毫秒 = System.currentTimeMillis() - 320;
		repaint();
	}

	public void 立即结束动画() {
		if (当前模式 != 模式.结算动画 || 当前报告 == null) {
			return;
		}
		List<导演引擎.结算事件> 事件 = 当前报告.事件列表();
		if (!事件.isEmpty()) {
			导演引擎.结算事件 末 = 事件.get(事件.size() - 1);
			动画步骤下标 = 事件.size() - 1;
			显示基础分 = 当前报告.最终基础分();
			显示倍率 = 当前报告.最终倍率();
			目标票房 = 当前报告.本场票房();
			滚动票房 = 当前报告.本场票房();
			当前事件标题 = 末.标题();
			当前事件说明 = 末.说明();
			当前事件类型 = 末.类型();
		}
		高亮宠物编号 = -1;
		动画已收尾 = true;
		当前模式 = 模式.编排;
		if (当前报告 != null && 当前报告.已达标()) {
			音效合成器.播放过关音();
		}
		repaint();
		if (结算完成回调 != null) {
			Runnable cb = 结算完成回调;
			结算完成回调 = null;
			cb.run();
		}
	}

	public void 回到编排模式() {
		当前模式 = 模式.编排;
		高亮宠物编号 = -1;
		repaint();
	}

	public void 停止定时器() {
		帧定时器.stop();
	}

	private void 处理点击(int x, int y) {
		if (当前模式 == 模式.聚光灯) {
			if (聚光灯捕捉区.contains(x, y) || y > getHeight() - 150) {
				锁定聚光灯();
			}
			return;
		}
		if (当前模式 == 模式.结算动画) {
			立即结束动画();
			return;
		}
		for (int i = 0; i < 3; i++) {
			if (舞台清除区[i].contains(x, y) && 舞台槽位.get(i) != null) {
				舞台槽位.set(i, null);
				选中舞台槽 = i;
				触发变更();
				return;
			}
			if (舞台卡片区[i].contains(x, y)) {
				选中舞台槽 = i;
				触发变更();
				return;
			}
		}
		for (int i = 0; i < 2; i++) {
			if (后台清除区[i].contains(x, y) && 后台槽位.get(i) != null) {
				后台槽位.set(i, null);
				选中后台槽 = i;
				触发变更();
				return;
			}
			if (后台卡片区[i].contains(x, y)) {
				选中后台槽 = i;
				触发变更();
				return;
			}
		}
	}

	private void 推进帧() {
		boolean 需要重绘 = false;

		if (!粒子池.isEmpty()) {
			Iterator<粒子> it = 粒子池.iterator();
			while (it.hasNext()) {
				粒子 p = it.next();
				p.x += p.vx;
				p.y += p.vy;
				p.vy += 0.14;
				p.life -= 0.025f;
				if (p.life <= 0) {
					it.remove();
				}
			}
			需要重绘 = true;
		}
		if (!飘字池.isEmpty()) {
			Iterator<飘字> it = 飘字池.iterator();
			while (it.hasNext()) {
				飘字 f = it.next();
				f.y += f.vy;
				f.life -= 0.022f;
				if (f.life <= 0) {
					it.remove();
				}
			}
			需要重绘 = true;
		}
		for (int i = 0; i < 3; i++) {
			if (Math.abs(卡片弹跳[i]) > 0.2) {
				卡片弹跳[i] *= 0.84;
				需要重绘 = true;
			} else {
				卡片弹跳[i] = 0;
			}
		}
		if (震动幅度 > 0.15) {
			震动幅度 *= 0.82;
			需要重绘 = true;
		} else {
			震动幅度 = 0;
		}
		if (金光闪烁 > 0.02f) {
			金光闪烁 *= 0.88f;
			需要重绘 = true;
		} else {
			金光闪烁 = 0;
		}

		if (当前模式 == 模式.聚光灯) {
			聚光灯进度 += 聚光灯速度;
			if (聚光灯进度 >= 1.0) {
				聚光灯进度 = 1.0;
				聚光灯速度 = -Math.abs(聚光灯速度);
			} else if (聚光灯进度 <= 0.0) {
				聚光灯进度 = 0.0;
				聚光灯速度 = Math.abs(聚光灯速度);
			}
			if (System.currentTimeMillis() - 聚光灯开始毫秒 >= 3200) {
				锁定聚光灯();
			}
			需要重绘 = true;
		} else if (当前模式 == 模式.结算动画 && 当前报告 != null) {
			long now = System.currentTimeMillis();
			if (滚动票房 < 目标票房) {
				int 步进 = Math.max(1, (目标票房 - 滚动票房) / 5);
				滚动票房 = Math.min(目标票房, 滚动票房 + 步进);
				需要重绘 = true;
			}
			List<导演引擎.结算事件> 列表 = 当前报告.事件列表();
			if (动画步骤下标 + 1 < 列表.size()) {
				if (now - 上步切换毫秒 >= 460) {
					动画步骤下标++;
					上步切换毫秒 = now;
					导演引擎.结算事件 ev = 列表.get(动画步骤下标);
					显示基础分 = ev.当前基础分();
					显示倍率 = ev.当前总倍率();
					目标票房 = (int) Math.round(显示基础分 * 显示倍率);
					当前事件标题 = ev.标题();
					当前事件说明 = ev.说明();
					当前事件类型 = ev.类型();
					高亮宠物编号 = ev.关联宠物编号();

					触发事件视听反馈(ev);
					需要重绘 = true;
				}
			} else if (!动画已收尾 && now - 上步切换毫秒 >= 1300) {
				立即结束动画();
				return;
			}
		}

		if (需要重绘) {
			repaint();
		}
	}

	private void 触发事件视听反馈(导演引擎.结算事件 ev) {
		double cx = getWidth() * 0.5;
		double cy = getHeight() * 0.36;
		for (int i = 0; i < 3; i++) {
			宠物 p = 舞台槽位.get(i);
			if (p != null && p.get编号() == ev.关联宠物编号()) {
				卡片弹跳[i] = -14.0;
				Rectangle r = 舞台卡片区[i];
				if (r.width > 0) {
					cx = r.getCenterX();
					cy = r.y + 38.0;
				}
				break;
			}
		}

		主题配色 主题 = 主题供应.get();
		if ("PENALTY".equals(ev.类型())) {
			音效合成器.播放错误音();
			震动幅度 = 6.0;
			飘字池.add(new 飘字(cx, cy, "×" + String.format("%.2f", ev.倍率乘数()), 主题.危险()));
			return;
		}

		音效合成器.播放连击音(连击音阶索引++);
		if (ev.基础分变化() > 0) {
			飘字池.add(new 飘字(cx, cy, "+" + ev.基础分变化() + " 分", 主题.主色()));
		}
		if (ev.倍率增量() > 0.001) {
			飘字池.add(new 飘字(cx, cy - 16, "+" + String.format("%.2fx", ev.倍率增量()), new Color(0xE09F1F)));
		}
		if (ev.倍率乘数() > 1.001) {
			Color 金 = new Color(0xE09F1F);
			飘字池.add(new 飘字(cx, cy - 18, "×" + String.format("%.2f!", ev.倍率乘数()), 金));
			if (ev.倍率乘数() >= 1.6 || "CRIT".equals(ev.类型())) {
				震动幅度 = 4.5;
				金光闪烁 = 0.7f;
			}
		}
		if ("SYNERGY".equals(ev.类型()) || "CRIT".equals(ev.类型()) || "AURA".equals(ev.类型())) {
			Color c = "CRIT".equals(ev.类型()) ? new Color(0xF5B841) : 主题.主色();
			生成火花(cx, cy, 20, c);
		}
	}

	private void 生成火花(double cx, double cy, int 数量, Color 颜色) {
		for (int i = 0; i < 数量; i++) {
			double ang = 随机.nextDouble() * Math.PI * 2;
			double spd = 1.6 + 随机.nextDouble() * 4.2;
			粒子池.add(new 粒子(
					cx, cy,
					Math.cos(ang) * spd,
					Math.sin(ang) * spd - 1.5,
					0.8f + 随机.nextFloat() * 0.5f,
					颜色,
					4 + 随机.nextInt(5)));
		}
	}

	private void 触发变更() {
		repaint();
		if (阵容变更回调 != null) {
			阵容变更回调.run();
		}
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		主题配色 主题 = 主题供应.get();
		boolean 深色 = 主题 == 主题配色.深色;
		int w = getWidth();
		int h = getHeight();

		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

		// 1. 绘制定制舞台背景图（或优雅梯度兜底）
		RoundRectangle2D 外框 = new RoundRectangle2D.Float(0, 0, w, h, 18, 18);
		g2.setClip(外框);
		if (震动幅度 > 0.2) {
			int dx = (int) Math.round((随机.nextDouble() - 0.5) * 2.0 * 震动幅度);
			int dy = (int) Math.round((随机.nextDouble() - 0.5) * 2.0 * 震动幅度);
			g2.translate(dx, dy);
		}
		Image 舞台图 = 资源加载器.舞台背景(深色);
		if (舞台图 != null && 舞台图.getWidth(null) > 0) {
			double 比例 = Math.max((double) w / 舞台图.getWidth(null), (double) h / 舞台图.getHeight(null));
			int dw = (int) Math.ceil(舞台图.getWidth(null) * 比例);
			int dh = (int) Math.ceil(舞台图.getHeight(null) * 比例);
			g2.drawImage(舞台图, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
			g2.setColor(深色 ? new Color(22, 21, 18, 138) : new Color(247, 243, 236, 132));
			g2.fillRect(0, 0, w, h);
		} else {
			GradientPaint gp = new GradientPaint(0, 0, 主题.表面(), 0, h, 主题.背景());
			g2.setPaint(gp);
			g2.fillRect(0, 0, w, h);
		}

		// 2. 顶部实时记分板条
		绘制顶部记分板(g2, 主题, w);

		// 3. 中上部三幕主舞台卡片
		int 边距 = 18;
		int 卡片间距 = 14;
		int 卡宽 = (w - 边距 * 2 - 卡片间距 * 2) / 3;
		int 卡顶 = 76;
		int 卡高 = Math.max(176, Math.min(220, (h - 210)));
		String[] 幕标签 = { "第一幕 · 开场", "第二幕 · 暖场", "第三幕 · 压轴" };
		String[] 幕提示 = { "猴子开场 +0.6x", "八哥可复读前幕", "大象压轴吸50% / 西华+180" };

		for (int i = 0; i < 3; i++) {
			int cx = 边距 + i * (卡宽 + 卡片间距);
			int 弹跳偏移 = (int) Math.round(卡片弹跳[i]);
			舞台卡片区[i].setBounds(cx, 卡顶, 卡宽, 卡高);
			绘制舞台卡(g2, 主题, i, 舞台槽位.get(i), 幕标签[i], 幕提示[i], cx, 卡顶 + 弹跳偏移, 卡宽, 卡高);
		}

		// 4. 后台光环位（2 个）
		int 后台顶 = 卡顶 + 卡高 + 14;
		int 后台高 = 78;
		int 后台宽 = (w - 边距 * 2 - 卡片间距) / 2;
		for (int i = 0; i < 2; i++) {
			int bx = 边距 + i * (后台宽 + 卡片间距);
			后台卡片区[i].setBounds(bx, 后台顶, 后台宽, 后台高);
			绘制后台卡(g2, 主题, i, 后台槽位.get(i), bx, 后台顶, 后台宽, 后台高);
		}

		// 5. 底部交互条：排演提示 / 聚光灯 QTE / 逐幕爆分横幅
		int 底部顶 = 后台顶 + 后台高 + 12;
		int 底部高 = Math.max(66, h - 底部顶 - 14);
		绘制底部状态条(g2, 主题, 边距, 底部顶, w - 边距 * 2, 底部高);

		// 6. 火花粒子层
		for (粒子 p : 粒子池) {
			int alpha = Math.max(0, Math.min(255, (int) (255 * (p.life / p.maxLife))));
			g2.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alpha));
			g2.fillOval((int) p.x - p.size / 2, (int) p.y - p.size / 2, p.size, p.size);
		}

		// 7. 飘字弹出层（+基础分 / ×倍率）
		for (飘字 f : 飘字池) {
			int alpha = Math.max(0, Math.min(255, (int) (255 * (f.life / f.maxLife))));
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
			FontMetrics fm = g2.getFontMetrics();
			int tx = (int) Math.round(f.x - fm.stringWidth(f.text) / 2.0);
			int ty = (int) Math.round(f.y);
			g2.setColor(new Color(0, 0, 0, alpha / 2));
			g2.drawString(f.text, tx + 1, ty + 1);
			g2.setColor(new Color(f.color.getRed(), f.color.getGreen(), f.color.getBlue(), alpha));
			g2.drawString(f.text, tx, ty);
		}

		// 8. 结算最后阶段大印章与金光边框
		if (当前模式 == 模式.结算动画 && 当前报告 != null
				&& 动画步骤下标 >= 当前报告.事件列表().size() - 1) {
			String 印章 = 当前报告.已达标()
					? "★ 评级 " + 当前报告.评级() + " · 票房 " + 当前报告.本场票房() + "（KPI 已达标！）"
					: "评级 " + 当前报告.评级() + " · 票房 " + 当前报告.本场票房() + "（尚差 "
							+ Math.max(0, 当前报告.目标KPI() - 当前报告.本晚累计票房()) + "）";
			Color 印章色 = 当前报告.已达标() ? 主题.成功() : 主题.警告();
			int sw = Math.min(w - 60, 420);
			int sh = 42;
			int sx = (w - sw) / 2;
			int sy = 卡顶 + 卡高 / 2 - sh / 2;
			g2.setColor(new Color(主题.表面().getRed(), 主题.表面().getGreen(), 主题.表面().getBlue(), 238));
			g2.fillRoundRect(sx, sy, sw, sh, 14, 14);
			g2.setColor(印章色);
			g2.setStroke(new BasicStroke(2.2f));
			g2.drawRoundRect(sx, sy, sw, sh, 14, 14);
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
			居中文字(g2, 印章, sx, sy, sw, sh);
		}

		g2.setClip(null);
		if (金光闪烁 > 0.04f) {
			int a = Math.min(200, (int) (200 * 金光闪烁));
			g2.setColor(new Color(0xF5, 0xB8, 0x41, a));
			g2.setStroke(new BasicStroke(3.0f));
			g2.drawRoundRect(1, 1, w - 3, h - 3, 18, 18);
		}
		g2.setStroke(new BasicStroke(1.0f));
		g2.setColor(主题.边框());
		g2.drawRoundRect(0, 0, w - 1, h - 1, 18, 18);
		g2.dispose();
	}

	private void 绘制顶部记分板(Graphics2D g2, 主题配色 主题, int w) {
		int x = 18;
		int y = 12;
		int bw = w - 36;
		int bh = 50;
		g2.setColor(主题.表面());
		g2.fillRoundRect(x, y, bw, bh, 14, 14);
		g2.setColor(主题.边框());
		g2.drawRoundRect(x, y, bw, bh, 14, 14);

		int baseVal;
		double multVal;
		int totalVal;
		if (当前模式 == 模式.结算动画) {
			baseVal = 显示基础分;
			multVal = 显示倍率;
			totalVal = 滚动票房;
		} else {
			int 预估 = 0;
			for (宠物 p : 舞台槽位) {
				if (p != null) {
					预估 += p.get魅力值();
				}
			}
			baseVal = 预估;
			multVal = 1.0;
			totalVal = 0;
		}

		// 基础分胶囊
		int px = x + 14;
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		g2.setColor(主题.次要文字());
		g2.drawString(当前模式 == 模式.结算动画 ? "基础分" : "基础魅力和", px, y + 30);
		px += (当前模式 == 模式.结算动画 ? 48 : 76);

		g2.setColor(主题.混合(主题.主色(), 主题.表面(), 0.16));
		g2.fillRoundRect(px, y + 10, 74, 30, 10, 10);
		g2.setColor(主题.主色());
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		居中文字(g2, String.valueOf(baseVal), px, y + 10, 74, 30);
		px += 82;

		g2.setColor(主题.文字());
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		g2.drawString("×", px, y + 31);
		px += 20;

		Color 倍率底 = 当前模式 == 模式.结算动画 ? new Color(0xD9822B) : 主题.警告();
		g2.setColor(主题.混合(倍率底, 主题.表面(), 0.2));
		g2.fillRoundRect(px, y + 10, 78, 30, 10, 10);
		g2.setColor(倍率底);
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		String 倍率文 = 当前模式 == 模式.结算动画 ? String.format("%.2fx", multVal) : "待触发";
		居中文字(g2, 倍率文, px, y + 10, 78, 30);
		px += 86;

		if (当前模式 == 模式.结算动画) {
			g2.setColor(主题.文字());
			g2.drawString("=", px, y + 31);
			px += 20;
			g2.setColor(主题.成功());
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
			g2.drawString(String.valueOf(totalVal), px, y + 33);
		}

		String 状态文本 = switch (当前模式) {
			case 编排 -> "排演编排中";
			case 聚光灯 -> "✨ 聚光灯判定";
			case 结算动画 -> "🎬 演出计分中";
		};
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
		int pillW = g2.getFontMetrics().stringWidth(状态文本) + 22;
		int pillX = x + bw - pillW - 12;
		Color pillC = 当前模式 == 模式.聚光灯 ? 主题.警告() : 主题.主色();
		g2.setColor(主题.混合(pillC, 主题.表面(), 0.16));
		g2.fillRoundRect(pillX, y + 12, pillW, 26, 26, 26);
		g2.setColor(pillC);
		居中文字(g2, 状态文本, pillX, y + 12, pillW, 26);
	}

	private void 绘制舞台卡(Graphics2D g2, 主题配色 主题, int idx, 宠物 p, String 标题,
			String 提示, int x, int y, int w, int h) {
		boolean 正在高亮 = p != null && p.get编号() == 高亮宠物编号;
		boolean 是当前选中槽 = 当前模式 == 模式.编排 && 选中舞台槽 == idx;

		if (p == null) {
			g2.setColor(主题.混合(主题.表面(), 主题.背景(), 0.55));
			g2.fillRoundRect(x, y, w, h, 16, 16);
			Stroke 旧 = g2.getStroke();
			g2.setStroke(new BasicStroke(是当前选中槽 ? 2.2f : 1.4f, BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND, 1f, new float[] { 6f, 5f }, 0f));
			g2.setColor(是当前选中槽 ? 主题.主色() : 主题.边框());
			g2.drawRoundRect(x, y, w - 1, h - 1, 16, 16);
			g2.setStroke(旧);

			g2.setColor(是当前选中槽 ? 主题.主色() : 主题.次要文字());
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
			居中文字(g2, 标题, x, y + 26, w, 24);
			g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 26));
			居中文字(g2, "+", x, y + h / 2 - 22, w, 34);
			g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
			g2.setColor(主题.次要文字());
			居中文字(g2, "点击左侧演员上台", x, y + h / 2 + 16, w, 20);
			居中文字(g2, 提示, x, y + h - 34, w, 20);
			舞台清除区[idx].setBounds(0, 0, 0, 0);
			return;
		}

		// 已放置宠物卡
		g2.setColor(主题.表面());
		g2.fillRoundRect(x, y, w, h, 16, 16);
		Stroke 旧 = g2.getStroke();
		g2.setStroke(new BasicStroke(正在高亮 ? 2.8f : (是当前选中槽 ? 2.0f : 1.2f)));
		g2.setColor(正在高亮 ? new Color(0xF5B841) : (是当前选中槽 ? 主题.主色() : 主题.边框()));
		g2.drawRoundRect(x, y, w - 1, h - 1, 16, 16);
		g2.setStroke(旧);

		// 顶部幕次标签 + 移除 ×
		g2.setColor(主题.次要文字());
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
		g2.drawString(标题, x + 12, y + 20);

		if (当前模式 == 模式.编排) {
			int rx = x + w - 26;
			int ry = y + 8;
			舞台清除区[idx].setBounds(rx - 2, ry - 2, 22, 22);
			g2.setColor(主题.表面次层());
			g2.fillOval(rx, ry, 18, 18);
			g2.setColor(主题.次要文字());
			居中文字(g2, "×", rx, ry, 18, 18);
		} else {
			舞台清除区[idx].setBounds(0, 0, 0, 0);
		}

		// 头像
		int 头像尺寸 = Math.min(72, Math.max(54, h - 116));
		int ax = x + (w - 头像尺寸) / 2;
		int ay = y + 28;
		Shape 裁切 = new RoundRectangle2D.Float(ax, ay, 头像尺寸, 头像尺寸, 16, 16);
		Shape 原裁切 = g2.getClip();
		g2.setClip(裁切);
		Image img = 资源加载器.宠物头像(p);
		if (img != null && img.getWidth(null) > 0) {
			g2.drawImage(img, ax, ay, 头像尺寸, 头像尺寸, null);
		} else {
			g2.setColor(主题.混合(主题.主色(), 主题.表面(), 0.2));
			g2.fillRect(ax, ay, 头像尺寸, 头像尺寸);
			g2.setColor(主题.主色());
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
			居中文字(g2, p.get宠物名称().substring(0, 1), ax, ay, 头像尺寸, 头像尺寸);
		}
		g2.setClip(原裁切);
		g2.setColor(主题.边框());
		g2.drawRoundRect(ax, ay, 头像尺寸, 头像尺寸, 16, 16);

		// 名称与魅力
		int ty = ay + 头像尺寸 + 18;
		g2.setColor(主题.文字());
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
		居中文字(g2, p.get宠物名称() + " (" + p.get宠物类型() + ")", x + 6, ty - 14, w - 12, 20);

		导演词条.词条说明 词条 = 导演词条.获取词条(p);
		g2.setColor(主题.主色());
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
		居中文字(g2, "★ " + 词条.称号(), x + 6, ty + 6, w - 12, 18);

		// 魅力与体力消耗
		int 体力耗 = 引擎.计算上场体力消耗(p, 后台槽位);
		String 数值 = "魅力 " + p.get魅力值() + "  ·  体 " + p.get体力() + " (-" + 体力耗 + ")";
		g2.setColor(p.get体力() < 体力耗 ? 主题.危险() : 主题.次要文字());
		g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		居中文字(g2, 数值, x + 6, y + h - 24, w - 12, 18);
	}

	private void 绘制后台卡(Graphics2D g2, 主题配色 主题, int idx, 宠物 p, int x, int y, int w, int h) {
		boolean 是当前选中 = 当前模式 == 模式.编排 && 选中后台槽 == idx;
		if (p == null) {
			g2.setColor(主题.混合(主题.表面(), 主题.背景(), 0.55));
			g2.fillRoundRect(x, y, w, h, 14, 14);
			Stroke 旧 = g2.getStroke();
			g2.setStroke(new BasicStroke(是当前选中 ? 2.0f : 1.2f, BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND, 1f, new float[] { 5f, 4f }, 0f));
			g2.setColor(是当前选中 ? 主题.警告() : 主题.边框());
			g2.drawRoundRect(x, y, w - 1, h - 1, 14, 14);
			g2.setStroke(旧);
			g2.setColor(主题.次要文字());
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
			居中文字(g2, "后台光环位 " + (idx + 1) + "（可放入观赏型宠物）", x + 10, y + 18, w - 20, 20);
			g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
			居中文字(g2, "例：变色龙拟态 / 猫高冷倍率 / 兔子减耗 / 苍华免惩罚", x + 10, y + 40, w - 20, 20);
			后台清除区[idx].setBounds(0, 0, 0, 0);
			return;
		}

		g2.setColor(主题.表面());
		g2.fillRoundRect(x, y, w, h, 14, 14);
		g2.setColor(是当前选中 ? 主题.警告() : 主题.边框());
		g2.drawRoundRect(x, y, w - 1, h - 1, 14, 14);

		int ax = x + 12;
		int ay = y + 13;
		int sz = 52;
		Shape 裁切 = new RoundRectangle2D.Float(ax, ay, sz, sz, 12, 12);
		Shape 原裁切 = g2.getClip();
		g2.setClip(裁切);
		Image img = 资源加载器.宠物头像(p);
		if (img != null && img.getWidth(null) > 0) {
			g2.drawImage(img, ax, ay, sz, sz, null);
		}
		g2.setClip(原裁切);
		g2.setColor(主题.边框());
		g2.drawRoundRect(ax, ay, sz, sz, 12, 12);

		导演词条.词条说明 词条 = 导演词条.获取词条(p);
		g2.setColor(主题.文字());
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		g2.drawString(p.get宠物名称() + " · " + 词条.称号(), ax + sz + 12, y + 30);
		g2.setColor(主题.警告());
		g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		g2.drawString(词条.简述(), ax + sz + 12, y + 52);

		if (当前模式 == 模式.编排) {
			int rx = x + w - 24;
			int ry = y + 8;
			后台清除区[idx].setBounds(rx - 2, ry - 2, 22, 22);
			g2.setColor(主题.表面次层());
			g2.fillOval(rx, ry, 18, 18);
			g2.setColor(主题.次要文字());
			居中文字(g2, "×", rx, ry, 18, 18);
		} else {
			后台清除区[idx].setBounds(0, 0, 0, 0);
		}
	}

	private void 绘制底部状态条(Graphics2D g2, 主题配色 主题, int x, int y, int w, int h) {
		g2.setColor(主题.表面());
		g2.fillRoundRect(x, y, w, h, 14, 14);
		g2.setColor(主题.边框());
		g2.drawRoundRect(x, y, w - 1, h - 1, 14, 14);

		if (当前模式 == 模式.聚光灯) {
			int 轨宽 = w - 200;
			int 轨高 = 22;
			int 轨x = x + 18;
			int 轨y = y + (h - 轨高) / 2 + 8;

			g2.setColor(主题.文字());
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
			g2.drawString("按 [SPACE] 或点击右侧按钮捕捉中心金色区域！（PERFECT ×1.5 | GREAT ×1.2）", 轨x, y + 20);

			g2.setColor(主题.表面次层());
			g2.fillRoundRect(轨x, 轨y, 轨宽, 轨高, 轨高, 轨高);

			// GREAT 区 (0.28..0.72)
			int gx = 轨x + (int) (轨宽 * 0.28);
			int gw = (int) (轨宽 * 0.44);
			g2.setColor(主题.混合(主题.成功(), 主题.表面(), 0.45));
			g2.fillRoundRect(gx, 轨y, gw, 轨高, 8, 8);

			// PERFECT 金区 (0.415..0.585)
			int px = 轨x + (int) (轨宽 * 0.415);
			int pw = (int) (轨宽 * 0.17);
			g2.setColor(new Color(0xF5B841));
			g2.fillRoundRect(px, 轨y, pw, 轨高, 8, 8);

			// 扫描指针
			int mx = 轨x + (int) (轨宽 * 聚光灯进度);
			g2.setColor(Color.WHITE);
			g2.fillRoundRect(mx - 4, 轨y - 5, 8, 轨高 + 10, 6, 6);
			g2.setColor(主题.文字());
			g2.drawRoundRect(mx - 4, 轨y - 5, 8, 轨高 + 10, 6, 6);

			int bx = x + w - 166;
			int by = y + (h - 36) / 2;
			聚光灯捕捉区.setBounds(bx, by, 148, 36);
			g2.setColor(主题.主色());
			g2.fillRoundRect(bx, by, 148, 36, 12, 12);
			g2.setColor(主题.主色文字());
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
			居中文字(g2, "✨ 捕捉聚光灯", bx, by, 148, 36);
			return;
		}

		聚光灯捕捉区.setBounds(0, 0, 0, 0);
		if (当前模式 == 模式.结算动画) {
			Color 高亮 = switch (当前事件类型) {
				case "CRIT" -> new Color(0xE09F1F);
				case "SYNERGY", "AURA", "RELIC" -> 主题.主色();
				case "PENALTY" -> 主题.危险();
				default -> 主题.文字();
			};
			g2.setColor(高亮);
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
			g2.drawString(当前事件标题, x + 16, y + 26);
			g2.setColor(主题.次要文字());
			g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			g2.drawString(当前事件说明 + "（点击舞台可快进）", x + 16, y + 48);
			return;
		}

		// 编排模式：展示实时羁绊预览胶囊
		导演引擎.羁绊预览 预览 = 引擎.预览羁绊(舞台槽位, 后台槽位);
		if (预览.激活标签().isEmpty()) {
			g2.setColor(主题.次要文字());
			g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			g2.drawString("💡 提示：" + 预览.摘要说明(), x + 16, y + h / 2 + 5);
		} else {
			g2.setColor(主题.文字());
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
			g2.drawString("已激活联动词条：", x + 14, y + 22);
			int tx = x + 14;
			int ty = y + 32;
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
			for (String tag : 预览.激活标签()) {
				int tw = g2.getFontMetrics().stringWidth(tag) + 18;
				if (tx + tw > x + w - 14) {
					break;
				}
				Color c = tag.startsWith("光环") ? 主题.警告() : 主题.主色();
				g2.setColor(主题.混合(c, 主题.表面(), 0.16));
				g2.fillRoundRect(tx, ty, tw, 22, 22, 22);
				g2.setColor(c);
				居中文字(g2, tag, tx, ty, tw, 22);
				tx += tw + 8;
			}
		}
	}

	private void 居中文字(Graphics2D g2, String 文本, int x, int y, int w, int h) {
		FontMetrics fm = g2.getFontMetrics();
		String s = 文本 == null ? "" : 文本;
		while (fm.stringWidth(s) > w - 6 && s.length() > 4) {
			s = s.substring(0, s.length() - 2) + "…";
		}
		int tx = x + Math.max(0, (w - fm.stringWidth(s)) / 2);
		int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
		g2.drawString(s, tx, ty);
	}
}
