import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.function.Supplier;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * 扁平圆角卡片容器，替代生硬的 TitledBorder。
 */
public class 主题卡片 extends JPanel {
	private static final long serialVersionUID = 1L;

	private final Supplier<主题配色> 主题供应;

	public 主题卡片(Supplier<主题配色> 主题供应) {
		this.主题供应 = 主题供应;
		setOpaque(false);
		setBorder(new EmptyBorder(12, 14, 12, 14));
	}

	@Override
	public void updateUI() {
		super.updateUI();
		setOpaque(false);
	}

	@Override
	protected void paintComponent(Graphics g) {
		主题配色 主题 = 主题供应.get();
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int 宽 = getWidth();
		int 高 = getHeight();
		g2.setColor(主题.表面());
		g2.fillRoundRect(0, 0, 宽, 高, 18, 18);
		g2.setColor(主题.边框());
		g2.drawRoundRect(0, 0, 宽 - 1, 高 - 1, 18, 18);
		g2.dispose();
		super.paintComponent(g);
	}
}
