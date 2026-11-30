import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.InputMismatchException;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Swing 游戏主窗口。
 * 复用现有宠物名录、游戏状态、表演服务、经营服务和存档服务，不复制业务规则。
 */
public class Swing游戏界面 extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter 时间格式 = DateTimeFormatter.ofPattern("HH:mm:ss");

	private final 宠物名录 名录;
	private final 游戏状态 状态;
	private final 表演服务 表演服务;
	private final 经营服务 经营服务;
	private final 存档服务 存档;
	private final 命令试验台 命令试验台;
	private final 宠物表格模型 表格模型 = new 宠物表格模型();

	private 主题配色 当前主题 = 主题配色.浅色;
	private final Supplier<主题配色> 主题供应 = () -> 当前主题;
	private final Image 横幅图片;

	private final JLabel 天数标签 = new JLabel();
	private final JLabel 行动点标签 = new JLabel();
	private final JLabel 资金标签 = new JLabel();
	private final JLabel 总魅力标签 = new JLabel();
	private final JProgressBar 人气进度 = new JProgressBar(0, 游戏状态.通关人气);
	private final JTable 宠物表格 = new JTable(表格模型) {
		private static final long serialVersionUID = 1L;

		@Override
		public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
			Component 组件 = super.prepareRenderer(renderer, row, column);
			if (!isRowSelected(row)) {
				组件.setBackground(row % 2 == 0 ? 当前主题.表面() : 当前主题.斑马纹());
			} else {
				组件.setBackground(当前主题.选中背景());
			}
			if (组件 instanceof JComponent 子组件) {
				子组件.setOpaque(true);
			}
			return 组件;
		}
	};
	private final 圆角头像 头像 = new 圆角头像(主题供应, 112);
	private final JLabel 详情名称 = new JLabel("请选择宠物");
	private final 胶囊标签 详情定位 = new 胶囊标签(主题供应, "—", 胶囊标签.语义.中性);
	private final JProgressBar 体力进度 = new JProgressBar(0, 100);
	private final JTextArea 详情区 = new JTextArea();
	private final JTextArea 日志区 = new JTextArea();
	private final JTextField 命令输入 = new JTextField();
	private final JComboBox<宠物> 合作者下拉;
	private final 扁平按钮 主题切换按钮 = new 扁平按钮("深色", 主题供应, 扁平按钮.样式.次要);
	private final JTabbedPane 底部 = new JTabbedPane();

	private JScrollPane 表格滚动;
	private JScrollPane 详情滚动;
	private JScrollPane 日志滚动;
	private boolean 按编号排序 = true;

	public Swing游戏界面(宠物名录 名录, 游戏状态 状态, 表演服务 表演服务,
			经营服务 经营服务, 存档服务 存档) {
		super("宠物岛马戏团 · Swing");
		this.名录 = 名录;
		this.状态 = 状态;
		this.表演服务 = 表演服务;
		this.经营服务 = 经营服务;
		this.存档 = 存档;
		this.命令试验台 = new 命令试验台(名录, 状态, 表演服务, 经营服务, 存档, this::记录);
		this.合作者下拉 = new JComboBox<>(名录.全部().toArray(new 宠物[0]));
		if (合作者下拉.getItemCount() > 1) {
			合作者下拉.setSelectedIndex(1);
		}
		this.横幅图片 = 资源加载器.横幅();
		Image 图标 = 资源加载器.窗口图标();
		setIconImage(图标 != null ? 图标 : 创建占位图标());
		应用UIManager默认(当前主题);
		初始化界面();
		应用主题到组件();
		刷新全部();
		记录("欢迎来到宠物岛马戏团！左侧选择宠物，或使用下方命令试验台。");
	}

	private void 初始化界面() {
		setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));
		getRootPane().setBorder(new EmptyBorder(10, 12, 12, 12));
		add(创建顶部(), BorderLayout.NORTH);
		add(创建中部(), BorderLayout.CENTER);
		add(创建底部(), BorderLayout.SOUTH);
		setSize(1240, 850);
		setMinimumSize(new Dimension(1060, 740));
		setLocationRelativeTo(null);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				统一执行(() -> {
					throw new 退出游戏异常("窗口关闭。");
				});
			}
		});
	}

	private JPanel 创建顶部() {
		JPanel 顶部 = new JPanel(new BorderLayout(0, 8));
		顶部.setOpaque(false);
		if (横幅图片 != null) {
			JLabel 横幅 = new JLabel(缩放横幅(横幅图片));
			横幅.setHorizontalAlignment(SwingConstants.CENTER);
			横幅.setOpaque(false);
			顶部.add(横幅, BorderLayout.NORTH);
		}

		主题卡片 状态卡片 = new 主题卡片(主题供应);
		状态卡片.setLayout(new BorderLayout(12, 0));

		JPanel 指标 = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 2));
		指标.setOpaque(false);
		天数标签.setFont(天数标签.getFont().deriveFont(Font.BOLD, 15f));
		行动点标签.setFont(行动点标签.getFont().deriveFont(Font.BOLD, 15f));
		资金标签.setFont(资金标签.getFont().deriveFont(Font.BOLD, 15f));
		总魅力标签.setFont(总魅力标签.getFont().deriveFont(Font.BOLD, 15f));
		指标.add(天数标签);
		指标.add(行动点标签);
		指标.add(资金标签);
		指标.add(总魅力标签);
		人气进度.setStringPainted(true);
		人气进度.setPreferredSize(new Dimension(260, 26));
		指标.add(人气进度);

		JPanel 操作 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
		操作.setOpaque(false);
		操作.add(创建按钮("结束一天", 扁平按钮.样式.主要, this::结束一天操作));
		操作.add(创建按钮("存档", 扁平按钮.样式.次要, this::存档操作));
		操作.add(创建按钮("读档", 扁平按钮.样式.次要, this::读档操作));
		主题切换按钮.addActionListener(e -> 切换主题());
		操作.add(主题切换按钮);
		操作.add(创建按钮("退出", 扁平按钮.样式.危险, () -> {
			throw new 退出游戏异常("玩家选择退出游戏。");
		}));

		状态卡片.add(指标, BorderLayout.CENTER);
		状态卡片.add(操作, BorderLayout.EAST);
		顶部.add(状态卡片, BorderLayout.CENTER);
		return 顶部;
	}

	private JSplitPane 创建中部() {
		主题卡片 左侧卡片 = new 主题卡片(主题供应);
		左侧卡片.setLayout(new BorderLayout(6, 6));

		JPanel 左侧头部 = new JPanel(new BorderLayout(0, 4));
		左侧头部.setOpaque(false);
		JPanel 标题行 = new JPanel(new BorderLayout());
		标题行.setOpaque(false);
		JLabel 图鉴标题 = new JLabel("宠物图鉴");
		图鉴标题.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		标题行.add(图鉴标题, BorderLayout.WEST);
		标题行.add(次要标签(名录.数量() + " 只"), BorderLayout.EAST);

		JPanel 排序栏 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		排序栏.setOpaque(false);
		排序栏.add(次要标签("排序"));
		排序栏.add(创建按钮("按编号排序", 扁平按钮.样式.次要, () -> {
			按编号排序 = true;
			刷新表格();
		}));
		排序栏.add(创建按钮("按魅力值排序", 扁平按钮.样式.次要, () -> {
			按编号排序 = false;
			刷新表格();
		}));
		左侧头部.add(标题行, BorderLayout.NORTH);
		左侧头部.add(排序栏, BorderLayout.CENTER);

		宠物表格.setRowHeight(34);
		宠物表格.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		宠物表格.setFillsViewportHeight(true);
		宠物表格.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		宠物表格.setShowGrid(false);
		宠物表格.setIntercellSpacing(new Dimension(0, 0));
		宠物表格.getTableHeader().setReorderingAllowed(false);
		宠物表格.getTableHeader().setPreferredSize(new Dimension(0, 36));
		int[] 列宽 = { 50, 110, 80, 60, 70, 70, 70 };
		for (int i = 0; i < 列宽.length; i++) {
			宠物表格.getColumnModel().getColumn(i).setPreferredWidth(列宽[i]);
		}
		宠物表格.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				刷新详情();
			}
		});
		表格滚动 = new JScrollPane(宠物表格);
		表格滚动.setBorder(new EmptyBorder(0, 0, 0, 0));

		左侧卡片.add(左侧头部, BorderLayout.NORTH);
		左侧卡片.add(表格滚动, BorderLayout.CENTER);

		主题卡片 右侧卡片 = new 主题卡片(主题供应);
		右侧卡片.setLayout(new BorderLayout(8, 10));

		JPanel 详情头部 = new JPanel(new BorderLayout(14, 0));
		详情头部.setOpaque(false);
		详情头部.add(头像, BorderLayout.WEST);

		JPanel 信息 = new JPanel();
		信息.setLayout(new BoxLayout(信息, BoxLayout.Y_AXIS));
		信息.setOpaque(false);
		JPanel 名称行 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		名称行.setOpaque(false);
		详情名称.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
		名称行.add(详情名称);
		名称行.add(详情定位);
		信息.add(名称行);
		信息.add(Box.createVerticalStrut(8));
		体力进度.setStringPainted(true);
		体力进度.setMaximum(100);
		体力进度.setPreferredSize(new Dimension(280, 18));
		体力进度.setMinimumSize(new Dimension(180, 18));
		信息.add(体力进度);
		详情头部.add(信息, BorderLayout.CENTER);
		右侧卡片.add(详情头部, BorderLayout.NORTH);

		详情区.setEditable(false);
		详情区.setLineWrap(true);
		详情区.setWrapStyleWord(true);
		详情区.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
		详情区.setBorder(new EmptyBorder(8, 8, 8, 8));
		详情滚动 = new JScrollPane(详情区);
		详情滚动.setBorder(new EmptyBorder(0, 0, 0, 0));
		右侧卡片.add(详情滚动, BorderLayout.CENTER);

		JPanel 操作区 = new JPanel();
		操作区.setLayout(new BoxLayout(操作区, BoxLayout.Y_AXIS));
		操作区.setOpaque(false);

		JPanel 第一行 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		第一行.setOpaque(false);
		第一行.add(创建按钮("单独表演", 扁平按钮.样式.主要, this::单独表演操作));
		第一行.add(创建按钮("训练", 扁平按钮.样式.次要, this::训练操作));
		操作区.add(第一行);

		JPanel 第二行 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		第二行.setOpaque(false);
		第二行.add(次要标签("合作者："));
		合作者下拉.setPreferredSize(new Dimension(170, 28));
		第二行.add(合作者下拉);
		第二行.add(创建按钮("合作表演", 扁平按钮.样式.主要, this::合作表演操作));
		操作区.add(第二行);

		JPanel 第三行 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		第三行.setOpaque(false);
		第三行.add(创建按钮("全体喂食", 扁平按钮.样式.次要, this::全体喂食操作));
		操作区.add(第三行);

		右侧卡片.add(操作区, BorderLayout.SOUTH);

		JSplitPane 分栏 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, 左侧卡片, 右侧卡片);
		分栏.setResizeWeight(0.62);
		分栏.setDividerLocation(700);
		分栏.setDividerSize(8);
		分栏.setBorder(null);
		return 分栏;
	}

	private JPanel 创建底部() {
		日志区.setEditable(false);
		日志区.setLineWrap(true);
		日志区.setWrapStyleWord(true);
		日志区.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
		日志区.setBorder(new EmptyBorder(6, 6, 6, 6));
		日志滚动 = new JScrollPane(日志区);
		日志滚动.setBorder(new EmptyBorder(0, 0, 0, 0));

		JPanel 命令面板 = new JPanel(new BorderLayout(6, 6));
		命令面板.setOpaque(false);
		命令面板.setBorder(new EmptyBorder(8, 8, 8, 8));
		命令面板.add(次要标签("示例：C 1 / E 1 2 / C abc / X / C 99 / D 17 / E 1 1 / F"),
				BorderLayout.NORTH);

		JPanel 输入行 = new JPanel(new BorderLayout(8, 0));
		输入行.setOpaque(false);
		命令输入.setToolTipText("输入命令后按回车，或点击执行");
		命令输入.addActionListener(e -> 执行命令());
		扁平按钮 执行按钮 = new 扁平按钮("执行", 主题供应, 扁平按钮.样式.主要);
		执行按钮.addActionListener(e -> 执行命令());
		输入行.add(命令输入, BorderLayout.CENTER);
		输入行.add(执行按钮, BorderLayout.EAST);
		命令面板.add(输入行, BorderLayout.CENTER);
		命令面板.add(次要标签("命令会真实调用服务层；异常会弹窗并写入日志。"),
				BorderLayout.SOUTH);

		底部.addTab("演出与异常日志", 日志滚动);
		底部.addTab("命令试验台", 命令面板);
		底部.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		底部.setPreferredSize(new Dimension(0, 240));

		主题卡片 卡片 = new 主题卡片(主题供应);
		卡片.setLayout(new BorderLayout());
		卡片.setBorder(new EmptyBorder(6, 8, 8, 8));
		卡片.add(底部, BorderLayout.CENTER);
		return 卡片;
	}

	private JLabel 次要标签(String 文本) {
		JLabel 标签 = new JLabel(文本);
		标签.putClientProperty("主题角色", "muted");
		return 标签;
	}

	private 扁平按钮 创建按钮(String 文本, 扁平按钮.样式 样式, 可执行操作 操作) {
		扁平按钮 按钮 = new 扁平按钮(文本, 主题供应, 样式);
		按钮.addActionListener(e -> 统一执行(操作));
		return 按钮;
	}

	public void 切换主题() {
		当前主题 = 主题配色.取反(当前主题);
		应用主题();
	}

	private void 应用主题() {
		应用UIManager默认(当前主题);
		SwingUtilities.updateComponentTreeUI(this);
		应用主题到组件();
		刷新全部();
		repaint();
	}

	private void 应用UIManager默认(主题配色 主题) {
		设置UI颜色("Panel.background", 主题.背景());
		设置UI颜色("Panel.foreground", 主题.文字());
		设置UI颜色("Label.foreground", 主题.文字());
		设置UI颜色("OptionPane.background", 主题.表面());
		设置UI颜色("OptionPane.messageForeground", 主题.文字());

		设置UI颜色("Table.background", 主题.表面());
		设置UI颜色("Table.foreground", 主题.文字());
		设置UI颜色("Table.gridColor", 主题.边框());
		设置UI颜色("Table.selectionBackground", 主题.选中背景());
		设置UI颜色("Table.selectionForeground", 主题.文字());
		设置UI颜色("Table.focusCellBackground", 主题.选中背景());
		设置UI颜色("Table.focusCellForeground", 主题.文字());
		设置UI颜色("TableHeader.background", 主题.表头背景());
		设置UI颜色("TableHeader.foreground", 主题.次要文字());

		设置UI颜色("ComboBox.background", 主题.输入背景());
		设置UI颜色("ComboBox.foreground", 主题.文字());
		设置UI颜色("ComboBox.selectionBackground", 主题.选中背景());
		设置UI颜色("ComboBox.selectionForeground", 主题.文字());
		设置UI颜色("ComboBox.buttonBackground", 主题.输入背景());

		设置UI颜色("TextField.background", 主题.输入背景());
		设置UI颜色("TextField.foreground", 主题.文字());
		设置UI颜色("TextField.caretForeground", 主题.文字());
		设置UI颜色("TextArea.background", 主题.日志背景());
		设置UI颜色("TextArea.foreground", 主题.文字());
		设置UI颜色("TextArea.caretForeground", 主题.文字());

		设置UI颜色("TabbedPane.background", 主题.背景());
		设置UI颜色("TabbedPane.foreground", 主题.文字());
		设置UI颜色("TabbedPane.selected", 主题.标签页选中());
		设置UI颜色("TabbedPane.tabAreaBackground", 主题.背景());
		设置UI颜色("TabbedPane.contentAreaColor", 主题.表面());
		设置UI颜色("TabbedPane.focus", 主题.主色());
		设置UI颜色("TabbedPane.selectHighlight", 主题.边框());
		设置UI颜色("TabbedPane.darkShadow", 主题.边框());

		设置UI颜色("ProgressBar.background", 主题.表面次层());
		设置UI颜色("ProgressBar.foreground", 主题.主色());
		设置UI颜色("ProgressBar.selectionForeground", 主题.对比文字(主题.主色()));
		设置UI颜色("ProgressBar.selectionBackground", 主题.文字());

		设置UI颜色("ScrollBar.thumb", 主题.边框());
		设置UI颜色("ScrollBar.track", 主题.表面次层());
		设置UI颜色("ScrollPane.background", 主题.表面());
		设置UI颜色("Viewport.background", 主题.表面());
		设置UI颜色("SplitPane.background", 主题.背景());
		UIManager.put("SplitPane.dividerSize", 8);
	}

	private void 设置UI颜色(String 键, Color 颜色) {
		UIManager.put(键, new ColorUIResource(颜色));
	}

	private void 安装下拉框UI() {
		合作者下拉.setUI(new BasicComboBoxUI() {
			@Override
			protected JButton createArrowButton() {
				JButton 箭头 = new JButton("▾");
				箭头.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
				箭头.setForeground(当前主题.文字());
				箭头.setBorder(new EmptyBorder(0, 6, 0, 6));
				箭头.setContentAreaFilled(false);
				箭头.setFocusPainted(false);
				箭头.setOpaque(false);
				return 箭头;
			}

			@Override
			public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
				g.setColor(当前主题.输入背景());
				g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
			}
		});
		合作者下拉.setFocusable(false);
		合作者下拉.setOpaque(true);
		合作者下拉.setBackground(当前主题.输入背景());
		合作者下拉.setForeground(当前主题.文字());
		合作者下拉.setRenderer(new 合作者渲染器());
	}

	private void 安装滚动条UI(JScrollPane 滚动) {
		if (滚动 == null) {
			return;
		}
		JScrollBar 垂直 = 滚动.getVerticalScrollBar();
		垂直.setUI(new 扁平滚动条UI());
		垂直.setPreferredSize(new Dimension(10, 0));
		垂直.setUnitIncrement(18);
		垂直.setOpaque(false);
		JScrollBar 水平 = 滚动.getHorizontalScrollBar();
		水平.setUI(new 扁平滚动条UI());
		水平.setPreferredSize(new Dimension(0, 10));
		水平.setUnitIncrement(18);
		水平.setOpaque(false);
	}

	private void 应用主题到组件() {
		getContentPane().setBackground(当前主题.背景());
		getRootPane().setBackground(当前主题.背景());

		天数标签.setForeground(当前主题.文字());
		行动点标签.setForeground(当前主题.文字());
		资金标签.setForeground(当前主题.文字());
		总魅力标签.setForeground(当前主题.文字());
		人气进度.setBackground(当前主题.表面次层());
		人气进度.setForeground(当前主题.主色());
		人气进度.setBorder(new LineBorder(当前主题.边框(), 1, true));
		人气进度.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

		宠物表格.setBackground(当前主题.表面());
		宠物表格.setForeground(当前主题.文字());
		宠物表格.setGridColor(当前主题.边框());
		宠物表格.setSelectionBackground(当前主题.选中背景());
		宠物表格.setSelectionForeground(当前主题.文字());
		宠物表格.setShowGrid(false);
		宠物表格.setIntercellSpacing(new Dimension(0, 0));
		宠物表格.setRowHeight(34);
		宠物表格.setFillsViewportHeight(true);
		宠物表格.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		宠物表格.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		宠物表格.setBorder(null);
		宠物表格.setDefaultRenderer(Object.class, new 默认单元格渲染器());
		宠物表格.setDefaultRenderer(Integer.class, new 数字单元格渲染器());
		宠物表格.getColumnModel().getColumn(5).setCellRenderer(new 体力单元格渲染器());
		宠物表格.getColumnModel().getColumn(6).setCellRenderer(new 定位单元格渲染器());

		JTableHeader 表头 = 宠物表格.getTableHeader();
		表头.setBackground(当前主题.表头背景());
		表头.setForeground(当前主题.次要文字());
		表头.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		表头.setPreferredSize(new Dimension(0, 36));
		表头.setBorder(null);
		表头.setDefaultRenderer(new 表头渲染器());

		if (表格滚动 != null) {
			表格滚动.setBorder(new EmptyBorder(0, 0, 0, 0));
			表格滚动.getViewport().setBackground(当前主题.表面());
			安装滚动条UI(表格滚动);
		}
		if (详情滚动 != null) {
			详情滚动.setBorder(new EmptyBorder(0, 0, 0, 0));
			详情滚动.getViewport().setBackground(当前主题.表面());
			安装滚动条UI(详情滚动);
		}
		if (日志滚动 != null) {
			日志滚动.setBorder(new EmptyBorder(0, 0, 0, 0));
			日志滚动.getViewport().setBackground(当前主题.日志背景());
			安装滚动条UI(日志滚动);
		}

		详情名称.setForeground(当前主题.文字());
		详情区.setBackground(当前主题.表面());
		详情区.setForeground(当前主题.文字());
		详情区.setCaretColor(当前主题.文字());
		详情区.setBorder(new EmptyBorder(8, 8, 8, 8));
		详情区.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

		体力进度.setBackground(当前主题.表面次层());
		体力进度.setBorder(new LineBorder(当前主题.边框(), 1, true));
		体力进度.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

		合作者下拉.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			安装下拉框UI();
			合作者下拉.setBorder(new LineBorder(当前主题.边框(), 1, true));

		日志区.setBackground(当前主题.日志背景());
		日志区.setForeground(当前主题.文字());
		日志区.setCaretColor(当前主题.文字());
		日志区.setBorder(new EmptyBorder(6, 6, 6, 6));
		日志区.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

		命令输入.setBackground(当前主题.输入背景());
		命令输入.setForeground(当前主题.文字());
		命令输入.setCaretColor(当前主题.文字());
		命令输入.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		命令输入.setBorder(BorderFactory.createCompoundBorder(
				new LineBorder(当前主题.边框(), 1, true),
				new EmptyBorder(6, 10, 6, 10)));

		底部.setBackground(当前主题.背景());
		底部.setForeground(当前主题.文字());
		底部.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		底部.setOpaque(false);

		主题切换按钮.setText(当前主题 == 主题配色.浅色 ? "深色" : "浅色");
		主题切换按钮.setToolTipText(当前主题 == 主题配色.浅色
				? "切换到深色主题" : "切换到浅色主题");
		主题切换按钮.repaint();
		头像.repaint();
		详情定位.repaint();

		递归应用标签颜色(this);
		宠物表格.repaint();
		底部.repaint();
		repaint();
	}

	private void 递归应用标签颜色(Component 组件) {
		if (组件 instanceof JLabel 标签) {
			Object 角色 = 标签.getClientProperty("主题角色");
			标签.setForeground("muted".equals(角色) ? 当前主题.次要文字() : 当前主题.文字());
		}
		if (组件 instanceof Container 容器) {
			for (Component 子组件 : 容器.getComponents()) {
				递归应用标签颜色(子组件);
			}
		}
	}

	private void 执行命令() {
		String 文本 = 命令输入.getText();
		命令输入.setText("");
		记录("> " + 文本);
		统一执行(() -> {
			命令试验台.执行(文本);
			刷新全部();
		});
	}

	private void 单独表演操作() {
		宠物 选中 = 获取选中宠物();
		if (选中 == null) {
			throw new 宠物岛异常("请先在左侧选择一只宠物。");
		}
		表演结果 结果 = 表演服务.单独表演(选中.get编号());
		记录("[演出] " + 选中.get宠物名称() + " 单独表演：" + 结果.描述()
				+ "（魅力 +" + 结果.发起者魅力增量() + "）");
		刷新全部();
	}

	private void 合作表演操作() {
		宠物 发起者 = 获取选中宠物();
		if (发起者 == null) {
			throw new 宠物岛异常("请先在左侧选择一只宠物。");
		}
		宠物 合作者 = (宠物) 合作者下拉.getSelectedItem();
		if (合作者 == null) {
			throw new 宠物岛异常("请选择合作宠物。");
		}
		表演结果 结果 = 表演服务.合作表演(发起者.get编号(), 合作者.get编号());
		记录("[演出] " + 发起者.get宠物名称() + " 与 " + 合作者.get宠物名称()
				+ "：" + 结果.描述() + "（魅力 +" + 结果.发起者魅力增量()
				+ "/+" + 结果.合作者魅力增量() + "）");
		刷新全部();
	}

	private void 训练操作() {
		宠物 选中 = 获取选中宠物();
		if (选中 == null) {
			throw new 宠物岛异常("请先在左侧选择一只宠物。");
		}
		记录(经营服务.训练(选中.get编号()));
		刷新全部();
	}

	private void 全体喂食操作() {
		记录(经营服务.喂食());
		刷新全部();
	}

	private void 结束一天操作() throws 退出游戏异常 {
		记录(经营服务.结束一天());
		刷新全部();
		if (状态.赛季结束()) {
			throw new 退出游戏异常("10 天赛季结束。");
		}
	}

	private void 存档操作() throws IOException {
		存档.保存(状态, 名录);
		记录("存档成功：" + 存档.get存档路径().toAbsolutePath());
	}

	private void 读档操作() throws IOException {
		存档.载入(状态, 名录);
		记录("读档成功：" + 存档.get存档路径().toAbsolutePath());
		刷新全部();
	}

	private void 统一执行(可执行操作 操作) {
		try {
			操作.执行();
		} catch (退出游戏异常 e) {
			处理退出(e);
		} catch (IOException e) {
			记录异常(e);
			JOptionPane.showMessageDialog(this, IO错误消息(e), "存档/读档失败",
					JOptionPane.ERROR_MESSAGE);
		} catch (宠物岛异常 e) {
			记录异常(e);
			JOptionPane.showMessageDialog(this, e.getMessage(), "操作失败",
					JOptionPane.WARNING_MESSAGE);
		} catch (InputMismatchException e) {
			记录("[异常] InputMismatchException：宠物编号必须是整数。");
			JOptionPane.showMessageDialog(this, "宠物编号必须是整数，请重新输入。",
					"输入格式错误", JOptionPane.WARNING_MESSAGE);
		} catch (RuntimeException e) {
			记录异常(e);
			JOptionPane.showMessageDialog(this, e.getClass().getSimpleName() + "：" + e.getMessage(),
					"系统异常", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void 处理退出(退出游戏异常 e) {
		记录("[退出] " + e.getMessage());
		String 总结 = 构建赛季总结();
		JTextArea 区域 = new JTextArea(总结, 18, 52);
		区域.setEditable(false);
		区域.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
		区域.setCaretPosition(0);
		JOptionPane.showMessageDialog(this, new JScrollPane(区域), "赛季总结",
				JOptionPane.INFORMATION_MESSAGE);
		dispose();
		System.exit(0);
	}

	private String 构建赛季总结() {
		boolean 完整赛季 = 状态.赛季结束();
		boolean 通关 = 完整赛季 && 状态.是否通关();
		StringBuilder 文本 = new StringBuilder();
		文本.append("赛季：").append(完整赛季 ? "10 天已结束"
				: "第 " + 状态.get当前天数() + " 天提前退出").append('\n');
		文本.append("最终资金：").append(状态.get资金()).append('\n');
		文本.append("最终观众人气：").append(状态.get观众人气()).append(" / ")
				.append(游戏状态.通关人气).append('\n');
		文本.append("宠物总魅力：").append(总魅力()).append('\n');
		文本.append("结果：").append(通关 ? "通关成功"
				: (完整赛季 ? "挑战失败" : "未完成赛季")).append("\n\n");
		文本.append("最近日志：\n");
		List<String> 日志 = 状态.get演出日志();
		int 起始 = Math.max(0, 日志.size() - 12);
		for (int i = 起始; i < 日志.size(); i++) {
			文本.append(日志.get(i)).append('\n');
		}
		return 文本.toString();
	}

	private String IO错误消息(IOException e) {
		if (e instanceof NoSuchFileException 文件异常) {
			return "存档文件不存在：" + 文件异常.getFile();
		}
		if (e instanceof AccessDeniedException 权限异常) {
			return "没有访问权限：" + 权限异常.getFile();
		}
		return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
	}

	private void 记录异常(Exception e) {
		String 消息 = e.getMessage() == null ? "无详细信息" : e.getMessage();
		记录("[异常] " + e.getClass().getSimpleName() + "：" + 消息);
	}

	private void 记录(String 消息) {
		String 时间 = LocalTime.now().format(时间格式);
		日志区.append("[" + 时间 + "] " + 消息 + "\n");
		日志区.setCaretPosition(日志区.getDocument().getLength());
	}

	private void 刷新全部() {
		刷新状态();
		刷新表格();
		合作者下拉.repaint();
	}

	private void 刷新状态() {
		天数标签.setText("第 " + 状态.get当前天数() + "/" + 游戏状态.赛季天数 + " 天");
		行动点标签.setText("行动点 " + 状态.get剩余行动点() + "/" + 游戏状态.每日行动点);
		资金标签.setText("资金 " + 状态.get资金());
		总魅力标签.setText("总魅力 " + 总魅力());
		人气进度.setMaximum(游戏状态.通关人气);
		人气进度.setValue(Math.min(状态.get观众人气(), 游戏状态.通关人气));
		人气进度.setString("观众人气 " + 状态.get观众人气() + " / " + 游戏状态.通关人气);
	}

	private void 刷新表格() {
		宠物 选中 = 获取选中宠物();
		表格模型.设置宠物列表(按编号排序 ? 名录.按编号排序() : 名录.按魅力值排序());
		if (选中 != null) {
			选中宠物(选中);
		} else if (表格模型.getRowCount() > 0) {
			宠物表格.setRowSelectionInterval(0, 0);
		}
		刷新详情();
	}

	private 宠物 获取选中宠物() {
		int row = 宠物表格.getSelectedRow();
		if (row < 0 || row >= 表格模型.getRowCount()) {
			return null;
		}
		return 表格模型.get宠物At(row);
	}

	private void 选中宠物(宠物 目标) {
		for (int i = 0; i < 表格模型.getRowCount(); i++) {
			if (表格模型.get宠物At(i).get编号() == 目标.get编号()) {
				宠物表格.setRowSelectionInterval(i, i);
				return;
			}
		}
	}

	private void 刷新详情() {
		宠物 选中 = 获取选中宠物();
		if (选中 == null) {
			详情名称.setText("请选择宠物");
			详情定位.设置文本("—");
			详情定位.设置语义(胶囊标签.语义.中性);
			体力进度.setValue(0);
			体力进度.setString("体力 -");
			体力进度.setForeground(当前主题.次要文字());
			头像.设置图片(null);
			头像.设置文字("?");
			详情区.setText("");
			return;
		}
		boolean 可表演 = 选中 instanceof 马戏团专属;
		详情名称.setText(选中.get宠物名称() + " · " + 选中.get宠物类型());
		详情定位.设置文本(可表演 ? "可表演" : "观赏型");
		详情定位.设置语义(可表演 ? 胶囊标签.语义.成功 : 胶囊标签.语义.警告);
		int 体力 = 选中.get体力();
		体力进度.setValue(体力);
		体力进度.setString("体力 " + 体力 + " / 100");
		体力进度.setForeground(当前主题.体力色(体力));
		头像.设置图片(资源加载器.宠物头像(选中));
		头像.设置文字(选中.get宠物名称());
		详情区.setText(选中 + "\n\n" + 选中.介绍());
		详情区.setCaretPosition(0);
	}

	private int 总魅力() {
		return 名录.全部().stream().mapToInt(宠物::get魅力值).sum();
	}

	private ImageIcon 缩放横幅(Image 图片) {
		return new ImageIcon(图片.getScaledInstance(1120, 64, Image.SCALE_SMOOTH));
	}

	private Image 创建占位图标() {
		int 尺寸 = 64;
		BufferedImage 图片 = new BufferedImage(尺寸, 尺寸, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = 图片.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
				RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setColor(当前主题.主色());
		g2.fillRoundRect(4, 4, 56, 56, 18, 18);
		g2.setColor(当前主题.对比文字(当前主题.主色()));
		g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
		FontMetrics 字体度量 = g2.getFontMetrics();
		String 文本 = "宠";
		int 文本X = (尺寸 - 字体度量.stringWidth(文本)) / 2;
		int 文本Y = (尺寸 - 字体度量.getHeight()) / 2 + 字体度量.getAscent();
		g2.drawString(文本, 文本X, 文本Y);
		g2.dispose();
		return 图片;
	}

	private class 表头渲染器 extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value,
				boolean isSelected, boolean hasFocus, int row, int column) {
			setText(value == null ? "" : value.toString());
			setOpaque(true);
			setBackground(当前主题.表头背景());
			setForeground(当前主题.次要文字());
			setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
			setHorizontalAlignment(column == 0 || column == 4 || column == 5
					? SwingConstants.CENTER : SwingConstants.LEFT);
			setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createMatteBorder(0, 0, 1, 0, 当前主题.边框()),
					new EmptyBorder(0, 10, 0, 10)));
			return this;
		}
	}

	private class 默认单元格渲染器 extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value,
				boolean isSelected, boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			setOpaque(true);
			setForeground(当前主题.文字());
			setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			setHorizontalAlignment(SwingConstants.LEFT);
			setBorder(new EmptyBorder(0, 10, 0, 10));
			return this;
		}
	}

	private class 数字单元格渲染器 extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value,
				boolean isSelected, boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			setOpaque(true);
			setForeground(当前主题.文字());
			setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			setHorizontalAlignment(SwingConstants.RIGHT);
			setBorder(new EmptyBorder(0, 10, 0, 10));
			return this;
		}
	}

	private class 体力单元格渲染器 extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value,
				boolean isSelected, boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			int 体力 = value instanceof Integer 整数 ? 整数 : 0;
			setOpaque(true);
			setForeground(当前主题.体力色(体力));
			setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
			setHorizontalAlignment(SwingConstants.RIGHT);
			setBorder(new EmptyBorder(0, 10, 0, 10));
			return this;
		}
	}

	private class 定位单元格渲染器 extends JPanel implements TableCellRenderer {
		private static final long serialVersionUID = 1L;
		private final 胶囊标签 胶囊;

		定位单元格渲染器() {
			super(null);
			setOpaque(true);
			胶囊 = new 胶囊标签(主题供应, "—", 胶囊标签.语义.中性);
			add(胶囊);
		}

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value,
				boolean isSelected, boolean hasFocus, int row, int column) {
			String 文本 = value == null ? "" : value.toString();
			胶囊.设置文本(文本);
			胶囊.设置语义("可表演".equals(文本) ? 胶囊标签.语义.成功 : 胶囊标签.语义.警告);
			setBackground(isSelected ? 当前主题.选中背景()
					: (row % 2 == 0 ? 当前主题.表面() : 当前主题.斑马纹()));
			Dimension 尺寸 = 胶囊.getPreferredSize();
			胶囊.setBounds(10, Math.max(0, (table.getRowHeight() - 尺寸.height) / 2),
					尺寸.width, 尺寸.height);
			return this;
		}
	}

	private class 合作者渲染器 extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean isSelected, boolean cellHasFocus) {
			super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
			if (value instanceof 宠物 宠物) {
				setText(String.format("%02d · %s (%s)", 宠物.get编号(),
						宠物.get宠物名称(), 宠物.get宠物类型()));
			} else {
				setText("");
			}
			setOpaque(true);
			setBackground(isSelected ? 当前主题.选中背景() : 当前主题.输入背景());
			setForeground(当前主题.文字());
			setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			setBorder(new EmptyBorder(4, 8, 4, 8));
			return this;
		}
	}

	private class 扁平滚动条UI extends BasicScrollBarUI {
		private static final long serialVersionUID = 1L;

		@Override
		protected void configureScrollBarColors() {
		}

		@Override
		protected JButton createDecreaseButton(int orientation) {
			return 创建零按钮();
		}

		@Override
		protected JButton createIncreaseButton(int orientation) {
			return 创建零按钮();
		}

		private JButton 创建零按钮() {
			JButton 按钮 = new JButton();
			按钮.setPreferredSize(new Dimension(0, 0));
			按钮.setMinimumSize(new Dimension(0, 0));
			按钮.setMaximumSize(new Dimension(0, 0));
			return 按钮;
		}

		@Override
		protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setColor(当前主题.表面());
			g2.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
			g2.dispose();
		}

		@Override
		protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
			if (thumbBounds.isEmpty()) {
				return;
			}
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(当前主题.混合(当前主题.主色(), 当前主题.表面(), 0.28));
			g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
					Math.max(2, thumbBounds.width - 4), Math.max(2, thumbBounds.height - 4), 6, 6);
			g2.dispose();
		}

		@Override
		public Dimension getPreferredSize(JComponent c) {
			Dimension 尺寸 = super.getPreferredSize(c);
			if (c instanceof JScrollBar 滚动条 && 滚动条.getOrientation() == JScrollBar.HORIZONTAL) {
				return new Dimension(尺寸.width, 10);
			}
			return new Dimension(10, 尺寸.height);
		}
	}

	@FunctionalInterface
	private interface 可执行操作 {
		void 执行() throws 退出游戏异常, IOException;
	}
}
