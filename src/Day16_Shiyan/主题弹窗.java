import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.util.function.Supplier;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * 与明暗主题完全一致的定制模态弹窗，替代原生 Metal 风格 JOptionPane。
 */
public final class 主题弹窗 {

	private 主题弹窗() {
	}

	public static void 显示(Frame 父窗口, Supplier<主题配色> 主题供应,
			String 标题, String 正文, String 语义类型) {
		主题配色 主题 = 主题供应.get();
		JDialog 对话框 = new JDialog(父窗口, 标题, true);
		对话框.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

		JPanel 根 = new JPanel(new BorderLayout(12, 12));
		根.setBackground(主题.表面());
		根.setBorder(new EmptyBorder(16, 18, 16, 18));

		JPanel 头部 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		头部.setOpaque(false);
		if ("VICTORY".equals(语义类型)) {
			Image 奖杯 = 资源加载器.奖杯图标();
			if (奖杯 != null) {
				头部.add(new JLabel(new ImageIcon(奖杯.getScaledInstance(36, 36, Image.SCALE_SMOOTH))));
			}
		} else {
			胶囊标签.语义 语义 = switch (语义类型) {
				case "ERROR" -> 胶囊标签.语义.危险;
				case "WARN" -> 胶囊标签.语义.警告;
				default -> 胶囊标签.语义.主要;
			};
			String 徽章字 = switch (语义类型) {
				case "ERROR" -> "错误";
				case "WARN" -> "异常提示";
				default -> "提示";
			};
			头部.add(new 胶囊标签(主题供应, 徽章字, 语义));
		}
		JLabel 标题标签 = new JLabel(标题);
		标题标签.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		标题标签.setForeground(主题.文字());
		头部.add(标题标签);
		根.add(头部, BorderLayout.NORTH);

		JTextArea 内容区 = new JTextArea(正文);
		内容区.setEditable(false);
		内容区.setLineWrap(true);
		内容区.setWrapStyleWord(true);
		内容区.setBackground(主题.背景());
		内容区.setForeground(主题.文字());
		内容区.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		内容区.setBorder(new EmptyBorder(10, 12, 10, 12));
		内容区.setCaretPosition(0);

		int 行数 = Math.max(4, Math.min(18, 正文.split("\n", -1).length + 1));
		JScrollPane 滚动 = new JScrollPane(内容区);
		滚动.setBorder(new LineBorder(主题.边框(), 1, true));
		滚动.setPreferredSize(new Dimension(460, Math.min(340, 28 + 行数 * 22)));
		根.add(滚动, BorderLayout.CENTER);

		JPanel 底部 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		底部.setOpaque(false);
		扁平按钮 确定按钮 = new 扁平按钮("确定", 主题供应, 扁平按钮.样式.主要);
		确定按钮.addActionListener(e -> 对话框.dispose());
		底部.add(确定按钮);
		根.add(底部, BorderLayout.SOUTH);

		对话框.setContentPane(根);
		对话框.getRootPane().registerKeyboardAction(
				e -> 对话框.dispose(),
				KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
				JComponent.WHEN_IN_FOCUSED_WINDOW);
		对话框.pack();
		对话框.setLocationRelativeTo(父窗口);
		对话框.setVisible(true);
	}

	/**
	 * 突发抉择二选一弹窗：返回 true 代表选择方案 A，false 代表选择方案 B。
	 */
	public static boolean 选择(Frame 父窗口, Supplier<主题配色> 主题供应,
			String 标题, String 背景描述,
			String 选项A标题, String 选项A效果,
			String 选项B标题, String 选项B效果) {
		主题配色 主题 = 主题供应.get();
		final boolean[] 结果 = { false };
		JDialog 对话框 = new JDialog(父窗口, "突发导演抉择 · " + 标题, true);
		对话框.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

		JPanel 根 = new JPanel(new BorderLayout(12, 12));
		根.setBackground(主题.表面());
		根.setBorder(new EmptyBorder(18, 20, 18, 20));

		JPanel 头部 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		头部.setOpaque(false);
		头部.add(new 胶囊标签(主题供应, "突发事件", 胶囊标签.语义.警告));
		JLabel 标题标 = new JLabel(标题);
		标题标.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		标题标.setForeground(主题.文字());
		头部.add(标题标);
		根.add(头部, BorderLayout.NORTH);

		JPanel 中部 = new JPanel();
		中部.setLayout(new BoxLayout(中部, BoxLayout.Y_AXIS));
		中部.setOpaque(false);

		JTextArea 描述区 = new JTextArea(背景描述);
		描述区.setEditable(false);
		描述区.setLineWrap(true);
		描述区.setWrapStyleWord(true);
		描述区.setBackground(主题.背景());
		描述区.setForeground(主题.文字());
		描述区.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		描述区.setBorder(new EmptyBorder(10, 12, 10, 12));
		描述区.setMaximumSize(new Dimension(520, 90));
		描述区.setAlignmentX(JComponent.LEFT_ALIGNMENT);
		中部.add(描述区);
		中部.add(Box.createVerticalStrut(12));

		JPanel 双卡 = new JPanel(new GridLayout(1, 2, 12, 0));
		双卡.setOpaque(false);
		双卡.setAlignmentX(JComponent.LEFT_ALIGNMENT);
		双卡.setPreferredSize(new Dimension(520, 142));

		双卡.add(构建选项卡(主题, 主题供应, 选项A标题, 选项A效果, 扁平按钮.样式.主要, () -> {
			结果[0] = true;
			对话框.dispose();
		}));
		双卡.add(构建选项卡(主题, 主题供应, 选项B标题, 选项B效果, 扁平按钮.样式.次要, () -> {
			结果[0] = false;
			对话框.dispose();
		}));
		中部.add(双卡);

		根.add(中部, BorderLayout.CENTER);
		对话框.setContentPane(根);
		对话框.pack();
		对话框.setLocationRelativeTo(父窗口);
		对话框.setVisible(true);
		return 结果[0];
	}

	private static JPanel 构建选项卡(主题配色 主题, Supplier<主题配色> 主题供应,
			String 标题, String 效果, 扁平按钮.样式 样式, Runnable 动作) {
		JPanel 卡 = new JPanel(new BorderLayout(0, 8));
		卡.setBackground(主题.表面次层());
		卡.setBorder(javax.swing.BorderFactory.createCompoundBorder(
				new LineBorder(主题.边框(), 1, true),
				new EmptyBorder(12, 12, 12, 12)));

		JLabel 标题标 = new JLabel(标题);
		标题标.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
		标题标.setForeground(主题.文字());
		卡.add(标题标, BorderLayout.NORTH);

		JTextArea 效果区 = new JTextArea(效果);
		效果区.setEditable(false);
		效果区.setLineWrap(true);
		效果区.setWrapStyleWord(true);
		效果区.setOpaque(false);
		效果区.setForeground(主题.次要文字());
		效果区.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		卡.add(效果区, BorderLayout.CENTER);

		扁平按钮 选Btn = new 扁平按钮("选择此方案", 主题供应, 样式);
		选Btn.addActionListener(e -> 动作.run());
		卡.add(选Btn, BorderLayout.SOUTH);
		return 卡;
	}
}
