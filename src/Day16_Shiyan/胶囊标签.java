import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.function.Supplier;

import javax.swing.JComponent;

/**
 * 扁平胶囊标签，用于“可表演 / 观赏型”等状态。
 */
public class 胶囊标签 extends JComponent {
	private static final long serialVersionUID = 1L;

	public enum 语义 {
		主要, 成功, 警告, 危险, 中性
	}

	private final Supplier<主题配色> 主题供应;
	private String 文本;
	private 语义 当前语义;

	public 胶囊标签(Supplier<主题配色> 主题供应, String 文本, 语义 语义) {
		this.主题供应 = 主题供应;
		this.文本 = 文本;
		this.当前语义 = 语义;
		setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
		setOpaque(false);
	}

	public void 设置文本(String 文本) {
		this.文本 = 文本;
		revalidate();
		repaint();
	}

	public void 设置语义(语义 语义) {
		this.当前语义 = 语义;
		repaint();
	}

	@Override
	public Dimension getPreferredSize() {
		FontMetrics 字体度量 = getFontMetrics(getFont());
		String 内容 = 文本 == null ? "" : 文本;
		return new Dimension(字体度量.stringWidth(内容) + 20, 22);
	}

	@Override
	public Dimension getMinimumSize() {
		return getPreferredSize();
	}

	@Override
	protected void paintComponent(Graphics g) {
		主题配色 主题 = 主题供应.get();
		Color 语义色 = switch (当前语义) {
			case 主要 -> 主题.主色();
			case 成功 -> 主题.成功();
			case 警告 -> 主题.警告();
			case 危险 -> 主题.危险();
			case 中性 -> 主题.次要文字();
		};
		Color 底色 = 当前语义 == 语义.中性 ? 主题.表面次层()
				: 主题.混合(语义色, 主题.表面(), 0.16);

		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
				RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		int 宽 = getWidth();
		int 高 = getHeight();
		g2.setColor(底色);
		g2.fillRoundRect(0, 0, 宽, 高, 高, 高);

		g2.setColor(语义色);
		g2.setFont(getFont());
		FontMetrics 字体度量 = g2.getFontMetrics();
		String 内容 = 文本 == null ? "" : 文本;
		int 文本X = Math.max(0, (宽 - 字体度量.stringWidth(内容)) / 2);
		int 文本Y = (高 - 字体度量.getHeight()) / 2 + 字体度量.getAscent();
		g2.drawString(内容, 文本X, 文本Y);
		g2.dispose();
	}
}
