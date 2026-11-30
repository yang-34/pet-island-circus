import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Supplier;

import javax.swing.JComponent;

/**
 * 112×112 圆角宠物头像。
 * 图片缺失时绘制与当前主题协调的圆角首字占位徽章。
 */
public class 圆角头像 extends JComponent {
	private static final long serialVersionUID = 1L;

	private final Supplier<主题配色> 主题供应;
	private final int 尺寸;
	private Image 图片;
	private String 文字 = "?";

	public 圆角头像(Supplier<主题配色> 主题供应, int 尺寸) {
		this.主题供应 = 主题供应;
		this.尺寸 = 尺寸;
		setOpaque(false);
		setPreferredSize(new Dimension(尺寸, 尺寸));
		setMinimumSize(new Dimension(尺寸, 尺寸));
		setMaximumSize(new Dimension(尺寸, 尺寸));
	}

	public void 设置图片(Image 图片) {
		this.图片 = 图片;
		repaint();
	}

	public void 设置文字(String 文字) {
		this.文字 = 文字;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		主题配色 主题 = 主题供应.get();
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
				RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		int 宽 = getWidth();
		int 高 = getHeight();
		int 半径 = 24;
		Shape 形状 = new RoundRectangle2D.Float(0, 0, 宽, 高, 半径, 半径);
		g2.clip(形状);
		g2.setColor(主题.表面次层());
		g2.fill(形状);

		boolean 已绘制图片 = false;
		if (图片 != null) {
			int 图宽 = 图片.getWidth(null);
			int 图高 = 图片.getHeight(null);
			if (图宽 > 0 && 图高 > 0) {
				double 比例 = Math.max((double) 宽 / 图宽, (double) 高 / 图高);
				int 绘制宽 = (int) Math.ceil(图宽 * 比例);
				int 绘制高 = (int) Math.ceil(图高 * 比例);
				int 绘制X = (宽 - 绘制宽) / 2;
				int 绘制Y = (高 - 绘制高) / 2;
				g2.drawImage(图片, 绘制X, 绘制Y, 绘制宽, 绘制高, null);
				已绘制图片 = true;
			}
		}

		if (!已绘制图片) {
			g2.setColor(主题.混合(主题.主色(), 主题.表面(), 0.18));
			g2.fill(形状);
			String 首字 = 文字 == null || 文字.isBlank() ? "?" : 文字.substring(0, 1);
			g2.setColor(主题.主色());
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(28, 尺寸 / 3)));
			FontMetrics 字体度量 = g2.getFontMetrics();
			int 文本X = (宽 - 字体度量.stringWidth(首字)) / 2;
			int 文本Y = (高 - 字体度量.getHeight()) / 2 + 字体度量.getAscent();
			g2.drawString(首字, 文本X, 文本Y);
		}

		g2.setClip(null);
		g2.setColor(主题.边框());
		g2.draw(形状);
		g2.dispose();
	}
}
