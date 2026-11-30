import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Supplier;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/**
 * 扁平圆角按钮。通过 Graphics2D 自绘，避免 macOS Aqua 外观强制白底按钮。
 */
public class 扁平按钮 extends JButton {
	private static final long serialVersionUID = 1L;

	public enum 样式 {
		主要, 次要, 危险
	}

	private final Supplier<主题配色> 主题供应;
	private final 样式 按钮样式;
	private boolean 悬停;

	public 扁平按钮(String 文本, Supplier<主题配色> 主题供应, 样式 样式) {
		super(文本);
		this.主题供应 = 主题供应;
		this.按钮样式 = 样式;
		setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		setBorder(new EmptyBorder(6, 14, 6, 14));
		setContentAreaFilled(false);
		setBorderPainted(false);
		setFocusPainted(false);
		setOpaque(false);
		setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				悬停 = true;
				repaint();
			}

			@Override
			public void mouseExited(MouseEvent e) {
				悬停 = false;
				repaint();
			}
		});
	}

	@Override
	public void updateUI() {
		super.updateUI();
		setContentAreaFilled(false);
		setBorderPainted(false);
		setFocusPainted(false);
		setOpaque(false);
		setBorder(new EmptyBorder(6, 14, 6, 14));
	}

	@Override
	public Dimension getPreferredSize() {
		Dimension 尺寸 = super.getPreferredSize();
		return new Dimension(尺寸.width + 8, Math.max(32, 尺寸.height + 6));
	}

	@Override
	protected void paintComponent(Graphics g) {
		主题配色 主题 = 主题供应.get();
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
				RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		int 宽 = getWidth();
		int 高 = getHeight();
		int 半径 = Math.min(12, 高 / 2);
		Color 底色 = 按钮样式 == 样式.主要 ? 主题.主色()
				: 按钮样式 == 样式.危险 ? 主题.危险() : 主题.表面();
		if (!isEnabled()) {
			底色 = 主题.表面次层();
		} else if (getModel().isPressed()) {
			底色 = 主题.加深(底色, 0.10);
		} else if (悬停) {
			底色 = 按钮样式 == 样式.次要 ? 主题.表面次层() : 主题.变亮(底色, 0.08);
		}

		g2.setColor(底色);
		g2.fillRoundRect(0, 0, 宽, 高, 半径, 半径);
		if (按钮样式 == 样式.次要) {
			g2.setColor(主题.边框());
			g2.drawRoundRect(0, 0, 宽 - 1, 高 - 1, 半径, 半径);
		}
		if (isFocusOwner()) {
			Color 主色 = 主题.主色();
			g2.setColor(new Color(主色.getRed(), 主色.getGreen(), 主色.getBlue(), 110));
			g2.drawRoundRect(2, 2, 宽 - 5, 高 - 5, 半径, 半径);
		}

		Color 文字色 = !isEnabled() ? 主题.次要文字()
				: 按钮样式 == 样式.次要 ? 主题.文字() : 主题.对比文字(底色);
		g2.setColor(文字色);
		g2.setFont(getFont());
		FontMetrics 字体度量 = g2.getFontMetrics();
		String 文本 = getText() == null ? "" : getText();
		int 文本宽 = 字体度量.stringWidth(文本);
		int 文本X = Math.max(0, (宽 - 文本宽) / 2);
		int 文本Y = (高 - 字体度量.getHeight()) / 2 + 字体度量.getAscent();
		g2.drawString(文本, 文本X, 文本Y);
		g2.dispose();
	}
}
