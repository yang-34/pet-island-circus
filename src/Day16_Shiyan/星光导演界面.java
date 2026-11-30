import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Shape;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * v2.0《宠物岛马戏团：星光导演版》主窗口。
 * 结合 3 幕节目单构筑 + 后台光环 + 聚光灯 QTE + 逐幕爆分动画 + 8 晚 KPI 与商店秘宝系统。
 */
public class 星光导演界面 extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter 时间格式 = DateTimeFormatter.ofPattern("HH:mm:ss");

	private static final List<String> 全部成就列表 = List.of(
			"首场爆满 · 破千票房",
			"星光传奇 · 单场破 5000",
			"神之一手 · 3 次完美聚光灯",
			"拟态炼金术 · 变色龙激活跨种共鸣",
			"秘宝收藏家 · 集齐 3 件星光秘宝",
			"星光总导演 · 通关全部 8 晚巡演");

	private 主题配色 当前主题 = 主题配色.浅色;
	private final Supplier<主题配色> 主题供应 = () -> 当前主题;

	private 宠物名录 名录;
	private 导演引擎 引擎;
	private 演出舞台面板 舞台面板;
	private 命令试验台 命令试验台;

	private final DefaultListModel<宠物> 花名册模型 = new DefaultListModel<>();
	private final JList<宠物> 花名册列表 = new JList<>(花名册模型);
	private int 筛选模式 = 0; // 0=全部 1=表演 2=观赏

	private final 胶囊标签 夜数徽章 = new 胶囊标签(主题供应, "第 1/8 晚", 胶囊标签.语义.主要);
	private final JLabel 场次标签 = new JLabel();
	private final JLabel 金币标签 = new JLabel();
	private final JLabel 最高分标签 = new JLabel();
	private final JProgressBar 票房进度 = new JProgressBar(0, 420);

	private final JLabel 选中详情标题 = new JLabel("点击列表查看词条");
	private final JTextArea 选中详情文本 = new JTextArea();

	private final JLabel 关卡标题标签 = new JLabel();
	private final 胶囊标签 规则徽章 = new 胶囊标签(主题供应, "规则", 胶囊标签.语义.警告);
	private final JLabel 规则说明标签 = new JLabel();
	private final JPanel 秘宝栏面板 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
	private final JPanel 商店列表面板 = new JPanel();
	private final 扁平按钮 下一晚按钮 = new 扁平按钮("开启第 2 晚", 主题供应, 扁平按钮.样式.主要);
	private final 扁平按钮 刷新商店按钮 = new 扁平按钮("刷新 (25金)", 主题供应, 扁平按钮.样式.次要);

	private final 扁平按钮 开演按钮 = new 扁平按钮("★ 开演！（聚光灯判定）", 主题供应, 扁平按钮.样式.主要);
	private final 扁平按钮 快演按钮 = new 扁平按钮("▸ 快速开演", 主题供应, 扁平按钮.样式.次要);
	private final 扁平按钮 主题切换按钮 = new 扁平按钮("深色", 主题供应, 扁平按钮.样式.次要);
	private final 扁平按钮 音效切换按钮 = new 扁平按钮("音效 开", 主题供应, 扁平按钮.样式.次要);

	private final JTextArea 播报区 = new JTextArea();
	private final JTextArea 成就区 = new JTextArea();
	private final JTextField 命令输入 = new JTextField();
	private final JTabbedPane 右下标签页 = new JTabbedPane();

	private JScrollPane 花名册滚动;
	private JScrollPane 详情滚动;
	private JScrollPane 播报滚动;
	private JScrollPane 成就滚动;

	public 星光导演界面() {
		super("宠物岛马戏团 · 星光导演版 v2.0");
		初始化新局状态(false);

		Image 图标 = 资源加载器.窗口图标();
		if (图标 != null) {
			setIconImage(图标);
		}
		应用UIManager默认(当前主题);
		初始化窗口布局();
		应用主题到组件();
		刷新全部();
		记录("欢迎来到《宠物岛马戏团：星光导演版》！排满 3 幕阵容 + 后台光环，挑战 8 晚巡演 KPI！");
	}

	private void 初始化新局状态(boolean 保留界面) {
		this.名录 = 宠物岛数据.创建初始名录();
		this.引擎 = new 导演引擎(名录);
		游戏状态 兼容状态 = new 游戏状态();
		this.命令试验台 = new 命令试验台(
				名录,
				兼容状态,
				new 表演服务(名录, 兼容状态),
				new 经营服务(名录, 兼容状态),
				new 存档服务(),
				this::记录);
		if (保留界面 && 舞台面板 != null) {
			舞台面板.清空阵容();
			// 重建舞台面板绑定新引擎
			Container 父 = 舞台面板.getParent();
			舞台面板.停止定时器();
			舞台面板 = new 演出舞台面板(主题供应, 引擎);
			舞台面板.设置阵容变更回调(this::刷新状态与按钮);
			if (父 != null) {
				父.remove(0);
				父.add(舞台面板, BorderLayout.CENTER, 0);
				父.revalidate();
			}
			刷新花名册();
			刷新全部();
			记录("已开启全新 8 晚巡演赛季！");
		}
	}

	private void 初始化窗口布局() {
		setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));
		getRootPane().setBorder(new EmptyBorder(10, 12, 12, 12));
		setSize(1340, 880);
		setMinimumSize(new Dimension(1140, 760));
		setLocationRelativeTo(null);

		add(创建顶部栏(), BorderLayout.NORTH);

		JPanel 主体 = new JPanel(new BorderLayout(10, 0));
		主体.setOpaque(false);
		主体.add(创建左侧花名册(), BorderLayout.WEST);
		主体.add(创建中央舞台区(), BorderLayout.CENTER);
		主体.add(创建右侧战术区(), BorderLayout.EAST);
		add(主体, BorderLayout.CENTER);

		// 空格键捕获聚光灯
		getRootPane().registerKeyboardAction(
				e -> {
					if (舞台面板 != null && 舞台面板.get当前模式() == 演出舞台面板.模式.聚光灯) {
						舞台面板.锁定聚光灯();
					}
				},
				KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0),
				JComponent.WHEN_IN_FOCUSED_WINDOW);

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				if (舞台面板 != null) {
					舞台面板.停止定时器();
				}
				统一执行(() -> {
					throw new 退出游戏异常("窗口关闭。");
				});
			}
		});
	}

	private JPanel 创建顶部栏() {
		主题卡片 顶卡 = new 主题卡片(主题供应);
		顶卡.setLayout(new BorderLayout(10, 0));

		JPanel 指标 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
		指标.setOpaque(false);
		指标.add(夜数徽章);

		票房进度.setStringPainted(true);
		票房进度.setPreferredSize(new Dimension(210, 26));
		指标.add(票房进度);

		场次标签.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		金币标签.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		最高分标签.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		指标.add(场次标签);
		指标.add(金币标签);

		Image 奖杯 = 资源加载器.奖杯图标();
		if (奖杯 != null) {
			JLabel 奖杯图 = new JLabel(new ImageIcon(奖杯.getScaledInstance(20, 20, Image.SCALE_SMOOTH)));
			指标.add(奖杯图);
		}
		指标.add(最高分标签);

		JPanel 操作 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
		操作.setOpaque(false);
		音效切换按钮.addActionListener(e -> {
			音效合成器.set静音(!音效合成器.is静音());
			音效切换按钮.setText(音效合成器.is静音() ? "音效 关" : "音效 开");
			if (!音效合成器.is静音()) {
				音效合成器.播放点击();
			}
		});
		操作.add(音效切换按钮);
		主题切换按钮.addActionListener(e -> 切换主题());
		操作.add(主题切换按钮);

		扁平按钮 新局按钮 = new 扁平按钮("新开一局", 主题供应, 扁平按钮.样式.次要);
		新局按钮.addActionListener(e -> 初始化新局状态(true));
		操作.add(新局按钮);

		扁平按钮 经典按钮 = new 扁平按钮("经典版", 主题供应, 扁平按钮.样式.次要);
		经典按钮.setToolTipText("打开经典控制台/图鉴实验版窗口");
		经典按钮.addActionListener(e -> 打开经典视图());
		操作.add(经典按钮);

		扁平按钮 退出按钮 = new 扁平按钮("退出", 主题供应, 扁平按钮.样式.危险);
		退出按钮.addActionListener(e -> 统一执行(() -> {
			throw new 退出游戏异常("玩家选择退出游戏。");
		}));
		操作.add(退出按钮);

		顶卡.add(指标, BorderLayout.CENTER);
		顶卡.add(操作, BorderLayout.EAST);
		return 顶卡;
	}

	private JPanel 创建左侧花名册() {
		主题卡片 左侧 = new 主题卡片(主题供应);
		左侧.setLayout(new BorderLayout(0, 8));
		左侧.setPreferredSize(new Dimension(355, 0));

		JPanel 头部 = new JPanel(new BorderLayout(0, 6));
		头部.setOpaque(false);
		JLabel 标题 = new JLabel("岛屿阵容（20 只）");
		标题.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
		头部.add(标题, BorderLayout.NORTH);

		JPanel 筛选行 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
		筛选行.setOpaque(false);
		扁平按钮 全部Btn = new 扁平按钮("全部", 主题供应, 扁平按钮.样式.次要);
		扁平按钮 明星Btn = new 扁平按钮("舞台 14", 主题供应, 扁平按钮.样式.次要);
		扁平按钮 光环Btn = new 扁平按钮("光环 6", 主题供应, 扁平按钮.样式.次要);
		全部Btn.addActionListener(e -> { 筛选模式 = 0; 刷新花名册(); });
		明星Btn.addActionListener(e -> { 筛选模式 = 1; 刷新花名册(); });
		光环Btn.addActionListener(e -> { 筛选模式 = 2; 刷新花名册(); });
		筛选行.add(全部Btn);
		筛选行.add(明星Btn);
		筛选行.add(光环Btn);
		头部.add(筛选行, BorderLayout.CENTER);
		左侧.add(头部, BorderLayout.NORTH);

		花名册列表.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		花名册列表.setFixedCellHeight(62);
		花名册列表.setCellRenderer(new 宠物卡片渲染器());
		花名册列表.addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				刷新选中宠物详情();
			}
		});
		花名册列表.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					宠物 选中 = 花名册列表.getSelectedValue();
					if (选中 != null) {
						统一执行(() -> {
							if (选中 instanceof 马戏团专属) {
								舞台面板.放入舞台槽(舞台面板.get选中舞台槽(), 选中);
							} else {
								舞台面板.放入后台槽(舞台面板.get选中后台槽(), 选中);
							}
							音效合成器.播放点击();
						});
					}
				}
			}
		});
		刷新花名册();

		花名册滚动 = new JScrollPane(花名册列表,
				ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		花名册滚动.setBorder(new EmptyBorder(0, 0, 0, 0));
		左侧.add(花名册滚动, BorderLayout.CENTER);

		JPanel 底部详情 = new JPanel(new BorderLayout(0, 6));
		底部详情.setOpaque(false);
		选中详情标题.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		底部详情.add(选中详情标题, BorderLayout.NORTH);

		选中详情文本.setEditable(false);
		选中详情文本.setLineWrap(true);
		选中详情文本.setWrapStyleWord(true);
		选中详情文本.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		选中详情文本.setBorder(new EmptyBorder(6, 8, 6, 8));
		详情滚动 = new JScrollPane(选中详情文本);
		详情滚动.setPreferredSize(new Dimension(0, 76));
		详情滚动.setBorder(new LineBorder(当前主题.边框(), 1, true));
		底部详情.add(详情滚动, BorderLayout.CENTER);

		JPanel 按钮网格 = new JPanel(new GridLayout(2, 2, 6, 6));
		按钮网格.setOpaque(false);
		扁平按钮 上台Btn = new 扁平按钮("安排上台", 主题供应, 扁平按钮.样式.主要);
		上台Btn.addActionListener(e -> 统一执行(this::安排上台操作));
		扁平按钮 后台Btn = new 扁平按钮("放入后台光环", 主题供应, 扁平按钮.样式.次要);
		后台Btn.addActionListener(e -> 统一执行(this::放入后台操作));
		扁平按钮 休整Btn = new 扁平按钮("休整(45金)", 主题供应, 扁平按钮.样式.次要);
		休整Btn.addActionListener(e -> 统一执行(this::休整操作));
		扁平按钮 清空Btn = new 扁平按钮("清空阵容", 主题供应, 扁平按钮.样式.次要);
		清空Btn.addActionListener(e -> {
			舞台面板.清空阵容();
			音效合成器.播放点击();
		});
		按钮网格.add(上台Btn);
		按钮网格.add(后台Btn);
		按钮网格.add(休整Btn);
		按钮网格.add(清空Btn);
		底部详情.add(按钮网格, BorderLayout.SOUTH);

		左侧.add(底部详情, BorderLayout.SOUTH);
		return 左侧;
	}

	private JPanel 创建中央舞台区() {
		JPanel 中央 = new JPanel(new BorderLayout(0, 10));
		中央.setOpaque(false);

		this.舞台面板 = new 演出舞台面板(主题供应, 引擎);
		舞台面板.设置阵容变更回调(this::刷新状态与按钮);
		中央.add(舞台面板, BorderLayout.CENTER);

		主题卡片 操作条 = new 主题卡片(主题供应);
		操作条.setLayout(new BorderLayout(10, 0));
		JPanel 左动作 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
		左动作.setOpaque(false);
		开演按钮.addActionListener(e -> 统一执行(() -> 启动演出(false)));
		快演按钮.addActionListener(e -> 统一执行(() -> 启动演出(true)));
		左动作.add(开演按钮);
		左动作.add(快演按钮);

		JPanel 右动作 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
		右动作.setOpaque(false);
		下一晚按钮.addActionListener(e -> 统一执行(this::开启下一晚操作));
		右动作.add(下一晚按钮);

		操作条.add(左动作, BorderLayout.WEST);
		操作条.add(右动作, BorderLayout.EAST);
		中央.add(操作条, BorderLayout.SOUTH);
		return 中央;
	}

	private JPanel 创建右侧战术区() {
		JPanel 右侧 = new JPanel(new BorderLayout(0, 10));
		右侧.setOpaque(false);
		右侧.setPreferredSize(new Dimension(355, 0));

		// 1. 当晚评委规则 + 秘宝栏
		主题卡片 规则卡 = new 主题卡片(主题供应);
		规则卡.setLayout(new BoxLayout(规则卡, BoxLayout.Y_AXIS));

		JPanel 标题行 = new JPanel(new BorderLayout(6, 0));
		标题行.setOpaque(false);
		标题行.setAlignmentX(Component.LEFT_ALIGNMENT);
		关卡标题标签.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
		标题行.add(关卡标题标签, BorderLayout.CENTER);
		标题行.add(规则徽章, BorderLayout.EAST);
		规则卡.add(标题行);
		规则卡.add(Box.createVerticalStrut(6));

		规则说明标签.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		规则说明标签.setAlignmentX(Component.LEFT_ALIGNMENT);
		规则说明标签.putClientProperty("主题角色", "muted");
		规则卡.add(规则说明标签);
		规则卡.add(Box.createVerticalStrut(8));

		JLabel 秘宝头 = new JLabel("已持星光秘宝（上限 5 件）：");
		秘宝头.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
		秘宝头.setAlignmentX(Component.LEFT_ALIGNMENT);
		规则卡.add(秘宝头);
		秘宝栏面板.setOpaque(false);
		秘宝栏面板.setAlignmentX(Component.LEFT_ALIGNMENT);
		规则卡.add(秘宝栏面板);

		右侧.add(规则卡, BorderLayout.NORTH);

		// 2. 幕间星光商店
		主题卡片 商店卡 = new 主题卡片(主题供应);
		商店卡.setLayout(new BorderLayout(0, 8));
		JPanel 商店头 = new JPanel(new BorderLayout());
		商店头.setOpaque(false);
		JLabel 店名 = new JLabel("幕间星光商店（过关后开启购买）");
		店名.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		刷新商店按钮.addActionListener(e -> 统一执行(() -> {
			引擎.刷新商店();
			记录("已刷新星光商店货架（-25 金币）。");
			刷新全部();
		}));
		商店头.add(店名, BorderLayout.CENTER);
		商店头.add(刷新商店按钮, BorderLayout.EAST);
		商店卡.add(商店头, BorderLayout.NORTH);

		商店列表面板.setLayout(new BoxLayout(商店列表面板, BoxLayout.Y_AXIS));
		商店列表面板.setOpaque(false);
		商店卡.add(商店列表面板, BorderLayout.CENTER);
		右侧.add(商店卡, BorderLayout.CENTER);

		// 3. 底部三合一标签页（播报 / 成就 / 命令试验台）
		主题卡片 底部卡 = new 主题卡片(主题供应);
		底部卡.setLayout(new BorderLayout());
		底部卡.setPreferredSize(new Dimension(0, 220));

		播报区.setEditable(false);
		播报区.setLineWrap(true);
		播报区.setWrapStyleWord(true);
		播报区.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		播报区.setBorder(new EmptyBorder(6, 6, 6, 6));
		播报滚动 = new JScrollPane(播报区);
		播报滚动.setBorder(new EmptyBorder(0, 0, 0, 0));

		成就区.setEditable(false);
		成就区.setLineWrap(true);
		成就区.setWrapStyleWord(true);
		成就区.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		成就区.setBorder(new EmptyBorder(6, 6, 6, 6));
		成就滚动 = new JScrollPane(成就区);
		成就滚动.setBorder(new EmptyBorder(0, 0, 0, 0));

		JPanel 命令面板 = new JPanel(new BorderLayout(6, 6));
		命令面板.setOpaque(false);
		命令面板.setBorder(new EmptyBorder(8, 8, 8, 8));
		JLabel 提示 = new JLabel("实验指令：C abc / X / C 99 / D 17 / E 1 1 / F");
		提示.putClientProperty("主题角色", "muted");
		提示.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		命令面板.add(提示, BorderLayout.NORTH);

		JPanel 输入行 = new JPanel(new BorderLayout(6, 0));
		输入行.setOpaque(false);
		命令输入.addActionListener(e -> 执行试验命令());
		扁平按钮 执行Btn = new 扁平按钮("执行", 主题供应, 扁平按钮.样式.主要);
		执行Btn.addActionListener(e -> 执行试验命令());
		输入行.add(命令输入, BorderLayout.CENTER);
		输入行.add(执行Btn, BorderLayout.EAST);
		命令面板.add(输入行, BorderLayout.CENTER);

		右下标签页.addTab("演出播报", 播报滚动);
		右下标签页.addTab("成就勋章", 成就滚动);
		右下标签页.addTab("命令试验台", 命令面板);
		底部卡.add(右下标签页, BorderLayout.CENTER);

		右侧.add(底部卡, BorderLayout.SOUTH);
		return 右侧;
	}

	private void 安排上台操作() {
		宠物 选中 = 花名册列表.getSelectedValue();
		if (选中 == null) {
			throw new 宠物岛异常("请先在左侧花名册中选中一只宠物。");
		}
		舞台面板.放入舞台槽(舞台面板.get选中舞台槽(), 选中);
		音效合成器.播放点击();
	}

	private void 放入后台操作() {
		宠物 选中 = 花名册列表.getSelectedValue();
		if (选中 == null) {
			throw new 宠物岛异常("请先在左侧花名册中选中一只观赏型宠物。");
		}
		舞台面板.放入后台槽(舞台面板.get选中后台槽(), 选中);
		音效合成器.播放点击();
	}

	private void 休整操作() {
		String 消息 = 引擎.后台休整恢复();
		音效合成器.播放购买音();
		记录(消息);
		刷新全部();
	}

	private void 启动演出(boolean 跳过QTE) {
		if (舞台面板.get当前模式() != 演出舞台面板.模式.编排) {
			return;
		}
		List<宠物> 舞台 = 舞台面板.get舞台槽位();
		List<宠物> 后台 = 舞台面板.get后台槽位();
		// 前置安全检查，确保缺位、无表演能力、自我合作、体力不足在开演前拦截
		if (引擎.get当前阶段() != 导演引擎.阶段.编排中) {
			throw new 宠物岛异常("当前不处于编排阶段，请先进入下一晚或新开一局。");
		}
		if (舞台.get(0) == null || 舞台.get(1) == null || 舞台.get(2) == null) {
			throw new 宠物岛异常("请排满 3 幕演出阵容（开场、暖场、压轴）再开演！");
		}
		for (宠物 p : 舞台) {
			p.检查体力(引擎.计算上场体力消耗(p, 后台));
		}

		if (跳过QTE) {
			结算并播放(舞台, 后台, 导演引擎.聚光灯等级.普通);
		} else {
			开演按钮.setEnabled(false);
			快演按钮.setEnabled(false);
			舞台面板.开始聚光灯(等级 -> 统一执行(() -> 结算并播放(舞台, 后台, 等级)));
		}
	}

	private void 结算并播放(List<宠物> 舞台, List<宠物> 后台, 导演引擎.聚光灯等级 等级) {
		导演引擎.演出结算报告 报告 = 引擎.执行演出(舞台, 后台, 等级);
		记录(String.format("第 %d 晚演出 [%s] | 聚光灯 %s | 票房 %d（累计 %d/%d）| +%d 金币",
				引擎.get当前夜(), 报告.评级(), 等级.get英文名(),
				报告.本场票房(), 报告.本晚累计票房(), 报告.目标KPI(), 报告.获得金币()));
		for (String 成就 : 报告.新解锁成就()) {
			记录("🏆 解锁成就：" + 成就);
		}

		舞台面板.播放结算动画(报告, () -> {
			刷新全部();
			if (引擎.get当前阶段() == 导演引擎.阶段.通关胜利) {
				主题弹窗.显示(this, 主题供应, "🎉 终极巡演通关胜利！",
						"恭喜总导演通关全部 8 晚星光盛典！\n\n"
								+ "本场票房：" + 报告.本场票房() + "（评级 " + 报告.评级() + "）\n"
								+ "本局总票房：" + 引擎.get本局总票房() + "\n"
								+ "历史最高单场：" + 引擎.get历史最高单场() + "\n"
								+ "本局激活羁绊：" + String.join("、", 引擎.get本局触发羁绊()) + "\n"
								+ "解锁成就数：" + 引擎.get本局成就().size() + " / " + 全部成就列表.size(),
						"VICTORY");
			} else if (引擎.get当前阶段() == 导演引擎.阶段.破产失败) {
				主题弹窗.显示(this, 主题供应, "巡演遗憾止步第 " + 引擎.get当前夜() + " 晚",
						"本晚累计票房 " + 报告.本晚累计票房() + " 未能达到 KPI " + 报告.目标KPI() + "。\n\n"
								+ "本局总票房：" + 引擎.get本局总票房() + "\n"
								+ "最高单场票房：" + 引擎.get最高单场票房() + "\n"
								+ "建议搭配：变色龙拟态 + 鸳鸯/狗狗/大象压轴 + 星光秘宝！\n点击顶部「新开一局」即可再战。",
						"ERROR");
			} else if (报告.已达标()) {
				记录("✅ 第 " + 引擎.get当前夜() + " 晚 KPI 达标！已开启右侧「幕间星光商店」，购物后点击「开启下一晚」。");
			}
		});
	}

	private void 开启下一晚操作() {
		引擎.进入下一夜();
		舞台面板.回到编排模式();
		记录("🌙 进入 " + 引擎.get当前关卡().标题() + "，全岛恢复 35 点休整体力，演出场次重置为 2！");
		刷新全部();

		导演事件.事件实例 事件 = 引擎.抽取突发事件();
		if (事件 != null) {
			while (true) {
				boolean 选A = 主题弹窗.选择(this, 主题供应,
						事件.标题(), 事件.背景描述(),
						事件.选项A标题(), 事件.选项A效果(),
						事件.选项B标题(), 事件.选项B效果());
				try {
					String 结果 = 引擎.处理事件抉择(事件, 选A);
					音效合成器.播放点击();
					记录("🎭 [突发事件] " + 结果);
					刷新全部();
					break;
				} catch (宠物岛异常 ex) {
					音效合成器.播放错误音();
					主题弹窗.显示(this, 主题供应, "无法选择该方案", ex.getMessage(), "WARN");
				}
			}
		}
	}

	private void 执行试验命令() {
		String 文本 = 命令输入.getText();
		命令输入.setText("");
		记录("> " + 文本);
		统一执行(() -> {
			命令试验台.执行(文本);
			刷新全部();
		});
	}

	private void 打开经典视图() {
		宠物名录 经典名录 = 宠物岛数据.创建初始名录();
		游戏状态 经典状态 = new 游戏状态();
		Swing游戏界面 经典窗口 = new Swing游戏界面(经典名录, 经典状态,
				new 表演服务(经典名录, 经典状态),
				new 经营服务(经典名录, 经典状态),
				new 存档服务());
		经典窗口.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		经典窗口.setVisible(true);
	}

	public void 切换主题() {
		当前主题 = 主题配色.取反(当前主题);
		应用UIManager默认(当前主题);
		SwingUtilities.updateComponentTreeUI(this);
		应用主题到组件();
		刷新全部();
		repaint();
	}

	private void 统一执行(可执行操作 操作) {
		try {
			操作.执行();
		} catch (退出游戏异常 e) {
			处理退出(e);
		} catch (IOException e) {
			音效合成器.播放错误音();
			记录("[异常] " + e.getClass().getSimpleName() + "：" + IO错误消息(e));
			主题弹窗.显示(this, 主题供应, "存档/读档失败", IO错误消息(e), "ERROR");
		} catch (宠物岛异常 e) {
			音效合成器.播放错误音();
			记录("[异常] " + e.getClass().getSimpleName() + "：" + e.getMessage());
			主题弹窗.显示(this, 主题供应, "操作失败", e.getMessage(), "WARN");
		} catch (InputMismatchException e) {
			音效合成器.播放错误音();
			记录("[异常] InputMismatchException：宠物编号必须是整数。");
			主题弹窗.显示(this, 主题供应, "输入格式错误", "宠物编号必须是整数，请重新输入。", "WARN");
		} catch (RuntimeException e) {
			音效合成器.播放错误音();
			记录("[系统异常] " + e.getClass().getSimpleName() + "：" + e.getMessage());
			主题弹窗.显示(this, 主题供应, "系统异常", e.getClass().getSimpleName() + "：" + e.getMessage(), "ERROR");
		}
	}

	private void 处理退出(退出游戏异常 e) {
		记录("[退出] " + e.getMessage());
		String 总结 = "巡演进度：第 " + 引擎.get当前夜() + " / " + 导演引擎.总夜数 + " 晚\n"
				+ "本局总票房：" + 引擎.get本局总票房() + "\n"
				+ "最高单场票房：" + 引擎.get最高单场票房() + "\n"
				+ "历史最高单场：" + 引擎.get历史最高单场() + "\n"
				+ "解锁成就：" + 引擎.get本局成就().size() + " / " + 全部成就列表.size() + "\n"
				+ "触发羁绊：" + (引擎.get本局触发羁绊().isEmpty() ? "暂无" : String.join("、", 引擎.get本局触发羁绊()));
		主题弹窗.显示(this, 主题供应, "星光导演赛季总结", 总结,
				引擎.get当前阶段() == 导演引擎.阶段.通关胜利 ? "VICTORY" : "INFO");
		dispose();
		System.exit(0);
	}

	private String IO错误消息(IOException e) {
		if (e instanceof NoSuchFileException f) {
			return "存档文件不存在：" + f.getFile();
		}
		if (e instanceof AccessDeniedException f) {
			return "没有访问权限：" + f.getFile();
		}
		return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
	}

	private void 刷新全部() {
		刷新状态与按钮();
		刷新商店与秘宝();
		刷新花名册显示();
		刷新选中宠物详情();
		刷新成就区();
	}

	private void 刷新状态与按钮() {
		舞台规则.夜晚关卡 关 = 引擎.get当前关卡();
		夜数徽章.设置文本(关.是Boss夜() ? "第 " + 关.夜数() + "/8 晚 [BOSS]" : "第 " + 关.夜数() + "/8 晚");
		夜数徽章.设置语义(关.是Boss夜() ? 胶囊标签.语义.危险 : 胶囊标签.语义.主要);

		int 目标KPI = 引擎.get当前目标KPI();
		票房进度.setMaximum(目标KPI);
		票房进度.setValue(Math.min(引擎.get本夜累计票房(), 目标KPI));
		票房进度.setString("本晚票房 " + 引擎.get本夜累计票房() + " / " + 目标KPI);

		场次标签.setText("剩余演出 " + 引擎.get本夜剩余演出() + "/" + 导演引擎.每夜演出次数);
		金币标签.setText("金币 " + 引擎.get金币());
		最高分标签.setText("最高 " + 引擎.get历史最高单场());

		关卡标题标签.setText(关.标题());
		规则徽章.设置文本(关.规则名称());
		规则徽章.设置语义(关.是Boss夜() ? 胶囊标签.语义.危险 : 胶囊标签.语义.警告);
		规则说明标签.setText("<html><body style='width:295px'>" + 关.规则说明() + "</body></html>");

		boolean 可演 = 引擎.get当前阶段() == 导演引擎.阶段.编排中
				&& 舞台面板.get当前模式() == 演出舞台面板.模式.编排;
		开演按钮.setEnabled(可演);
		快演按钮.setEnabled(可演);
		boolean 可进下晚 = 引擎.get当前阶段() == 导演引擎.阶段.幕间商店;
		下一晚按钮.setEnabled(可进下晚);
		下一晚按钮.setText(引擎.get当前夜() < 导演引擎.总夜数
				? "开启第 " + (引擎.get当前夜() + 1) + " 晚 →" : "巡演已完结");
		刷新商店按钮.setEnabled(引擎.get当前阶段() == 导演引擎.阶段.幕间商店);
	}

	private void 刷新商店与秘宝() {
		秘宝栏面板.removeAll();
		if (引擎.get已持秘宝().isEmpty()) {
			JLabel 空 = new JLabel("（暂无秘宝，通过本晚 KPI 后在商店选购）");
			空.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
			空.setForeground(当前主题.次要文字());
			秘宝栏面板.add(空);
		} else {
			for (导演词条.星光秘宝 m : 引擎.get已持秘宝()) {
				胶囊标签 标 = new 胶囊标签(主题供应, m.get名称(), 胶囊标签.语义.成功);
				标.setToolTipText(m.get描述());
				秘宝栏面板.add(标);
			}
		}
		秘宝栏面板.revalidate();
		秘宝栏面板.repaint();

		商店列表面板.removeAll();
		boolean 可购 = 引擎.get当前阶段() == 导演引擎.阶段.幕间商店;
		List<导演引擎.商店商品> 货架 = 引擎.get商店货架();
		for (int i = 0; i < 货架.size(); i++) {
			final int 下标 = i;
			导演引擎.商店商品 商品 = 货架.get(i);
			JPanel 行 = new JPanel(new BorderLayout(8, 2));
			行.setOpaque(true);
			行.setBackground(当前主题.表面次层());
			行.setBorder(BorderFactory.createCompoundBorder(
					new LineBorder(当前主题.边框(), 1, true),
					new EmptyBorder(7, 10, 7, 10)));
			行.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

			JPanel 文 = new JPanel(new BorderLayout(0, 2));
			文.setOpaque(false);
			JLabel 名 = new JLabel(商品.名称() + "  (" + 商品.价格() + " 金币)");
			名.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
			名.setForeground(当前主题.文字());
			JLabel 描 = new JLabel("<html><body style='width:185px'>" + 商品.描述() + "</body></html>");
			描.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
			描.setForeground(当前主题.次要文字());
			文.add(名, BorderLayout.NORTH);
			文.add(描, BorderLayout.CENTER);

			扁平按钮 买Btn = new 扁平按钮(可购 ? "购买" : "待开启", 主题供应,
					可购 ? 扁平按钮.样式.主要 : 扁平按钮.样式.次要);
			买Btn.setEnabled(可购);
			买Btn.addActionListener(e -> 统一执行(() -> {
				String 结果 = 引擎.购买商品(下标);
				音效合成器.播放购买音();
				记录("🛍️ " + 结果);
				刷新全部();
			}));

			行.add(文, BorderLayout.CENTER);
			行.add(买Btn, BorderLayout.EAST);
			商店列表面板.add(行);
			商店列表面板.add(Box.createVerticalStrut(6));
		}
		商店列表面板.revalidate();
		商店列表面板.repaint();
	}

	private void 刷新花名册() {
		宠物 原选中 = 花名册列表.getSelectedValue();
		花名册模型.clear();
		for (宠物 p : 名录.全部()) {
			boolean 可表演 = p instanceof 马戏团专属;
			if (筛选模式 == 1 && !可表演) {
				continue;
			}
			if (筛选模式 == 2 && 可表演) {
				continue;
			}
			花名册模型.addElement(p);
		}
		if (原选中 != null) {
			for (int i = 0; i < 花名册模型.size(); i++) {
				if (花名册模型.get(i).get编号() == 原选中.get编号()) {
					花名册列表.setSelectedIndex(i);
					return;
				}
			}
		}
		if (!花名册模型.isEmpty()) {
			花名册列表.setSelectedIndex(0);
		}
	}

	private void 刷新花名册显示() {
		花名册列表.repaint();
	}

	private void 刷新选中宠物详情() {
		宠物 p = 花名册列表.getSelectedValue();
		if (p == null) {
			选中详情标题.setText("点击列表查看词条");
			选中详情文本.setText("");
			return;
		}
		导演词条.词条说明 词条 = 导演词条.获取词条(p);
		选中详情标题.setText(String.format("%02d · %s（%s / %s）· ★%s",
				p.get编号(), p.get宠物名称(), p.get宠物类型(), p.get性别(), 词条.称号()));
		选中详情文本.setText(词条.详述() + "\n基础魅力：" + p.get魅力值() + "  |  当前体力：" + p.get体力() + "/100");
		选中详情文本.setCaretPosition(0);
	}

	private void 刷新成就区() {
		StringBuilder sb = new StringBuilder();
		sb.append("本局已解锁 ").append(引擎.get本局成就().size()).append(" / ").append(全部成就列表.size()).append("\n\n");
		for (String 成就 : 全部成就列表) {
			boolean 有 = 引擎.get本局成就().contains(成就);
			sb.append(有 ? "✅ [已解锁] " : "⬜ [未解锁] ").append(成就).append('\n');
		}
		成就区.setText(sb.toString());
		成就区.setCaretPosition(0);
	}

	private void 记录(String 消息) {
		String 时间 = LocalTime.now().format(时间格式);
		播报区.append("[" + 时间 + "] " + 消息 + "\n");
		播报区.setCaretPosition(播报区.getDocument().getLength());
	}

	private void 应用UIManager默认(主题配色 主题) {
		设置UI颜色("Panel.background", 主题.背景());
		设置UI颜色("Panel.foreground", 主题.文字());
		设置UI颜色("Label.foreground", 主题.文字());
		设置UI颜色("TextField.background", 主题.输入背景());
		设置UI颜色("TextField.foreground", 主题.文字());
		设置UI颜色("TextField.caretForeground", 主题.文字());
		设置UI颜色("TextArea.background", 主题.日志背景());
		设置UI颜色("TextArea.foreground", 主题.文字());
		设置UI颜色("TabbedPane.background", 主题.表面次层());
		设置UI颜色("TabbedPane.foreground", 主题.文字());
		设置UI颜色("TabbedPane.selected", 主题.标签页选中());
		设置UI颜色("TabbedPane.selectedForeground", 主题.主色());
		设置UI颜色("TabbedPane.tabAreaBackground", 主题.表面());
		设置UI颜色("TabbedPane.contentAreaColor", 主题.表面());
		设置UI颜色("TabbedPane.unselectedBackground", 主题.表面次层());
		设置UI颜色("TabbedPane.highlight", 主题.边框());
		设置UI颜色("TabbedPane.light", 主题.边框());
		设置UI颜色("TabbedPane.shadow", 主题.边框());
		设置UI颜色("TabbedPane.darkShadow", 主题.边框());
		设置UI颜色("ProgressBar.background", 主题.表面次层());
		设置UI颜色("ProgressBar.foreground", 主题.主色());
		设置UI颜色("ProgressBar.selectionForeground", 主题.对比文字(主题.主色()));
		设置UI颜色("ProgressBar.selectionBackground", 主题.文字());
		设置UI颜色("ScrollPane.background", 主题.表面());
		设置UI颜色("Viewport.background", 主题.表面());
	}

	private void 设置UI颜色(String 键, Color 颜色) {
		UIManager.put(键, new ColorUIResource(颜色));
	}

	private void 应用主题到组件() {
		getContentPane().setBackground(当前主题.背景());
		getRootPane().setBackground(当前主题.背景());

		花名册列表.setBackground(当前主题.表面());
		花名册列表.setForeground(当前主题.文字());
		安装滚动条UI(花名册滚动);
		安装滚动条UI(详情滚动);
		安装滚动条UI(播报滚动);
		安装滚动条UI(成就滚动);

		选中详情文本.setBackground(当前主题.表面次层());
		选中详情文本.setForeground(当前主题.文字());
		if (详情滚动 != null) {
			详情滚动.setBorder(new LineBorder(当前主题.边框(), 1, true));
		}

		播报区.setBackground(当前主题.日志背景());
		播报区.setForeground(当前主题.文字());
		成就区.setBackground(当前主题.日志背景());
		成就区.setForeground(当前主题.文字());

		命令输入.setBackground(当前主题.输入背景());
		命令输入.setForeground(当前主题.文字());
		命令输入.setCaretColor(当前主题.文字());
		命令输入.setBorder(BorderFactory.createCompoundBorder(
				new LineBorder(当前主题.边框(), 1, true),
				new EmptyBorder(6, 10, 6, 10)));

		票房进度.setBackground(当前主题.表面次层());
		票房进度.setForeground(当前主题.主色());
		票房进度.setBorder(new LineBorder(当前主题.边框(), 1, true));

		右下标签页.setBackground(当前主题.表面次层());
		右下标签页.setForeground(当前主题.文字());
		for (int i = 0; i < 右下标签页.getTabCount(); i++) {
			右下标签页.setBackgroundAt(i, 当前主题.表面次层());
			右下标签页.setForegroundAt(i, 当前主题.文字());
		}

		主题切换按钮.setText(当前主题 == 主题配色.浅色 ? "深色" : "浅色");
		递归应用文字颜色(this);
		if (舞台面板 != null) {
			舞台面板.repaint();
		}
	}

	private void 递归应用文字颜色(Component 组件) {
		if (组件 instanceof JLabel 标签) {
			Object 角色 = 标签.getClientProperty("主题角色");
			标签.setForeground("muted".equals(角色) ? 当前主题.次要文字() : 当前主题.文字());
		}
		if (组件 instanceof Container 容器) {
			for (Component 子 : 容器.getComponents()) {
				递归应用文字颜色(子);
			}
		}
	}

	private void 安装滚动条UI(JScrollPane 滚动) {
		if (滚动 == null) {
			return;
		}
		滚动.getViewport().setBackground(当前主题.表面());
		JScrollBar 垂直 = 滚动.getVerticalScrollBar();
		垂直.setPreferredSize(new Dimension(8, 0));
		垂直.setUnitIncrement(18);
		垂直.setUI(new BasicScrollBarUI() {
			@Override
			protected javax.swing.JButton createDecreaseButton(int orientation) {
				return 零按钮();
			}

			@Override
			protected javax.swing.JButton createIncreaseButton(int orientation) {
				return 零按钮();
			}

			private javax.swing.JButton 零按钮() {
				javax.swing.JButton b = new javax.swing.JButton();
				b.setPreferredSize(new Dimension(0, 0));
				return b;
			}

			@Override
			protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) {
				g.setColor(当前主题.表面());
				g.fillRect(r.x, r.y, r.width, r.height);
			}

			@Override
			protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle r) {
				if (r.isEmpty()) {
					return;
				}
				g.setColor(当前主题.混合(当前主题.主色(), 当前主题.表面(), 0.28));
				((java.awt.Graphics2D) g).fillRoundRect(r.x + 1, r.y + 2,
						Math.max(2, r.width - 2), Math.max(2, r.height - 4), 6, 6);
			}
		});
	}

	private class 宠物卡片渲染器 extends JPanel implements ListCellRenderer<宠物> {
		private static final long serialVersionUID = 1L;
		private final JLabel 头像图 = new JLabel();
		private final JLabel 主标 = new JLabel();
		private final JLabel 副标 = new JLabel();
		private final 胶囊标签 定位 = new 胶囊标签(主题供应, "表演", 胶囊标签.语义.成功);

		宠物卡片渲染器() {
			setLayout(new BorderLayout(8, 2));
			setBorder(new EmptyBorder(6, 8, 6, 8));
			setPreferredSize(new Dimension(300, 62));
			头像图.setPreferredSize(new Dimension(44, 44));
			头像图.setHorizontalAlignment(SwingConstants.CENTER);
			add(头像图, BorderLayout.WEST);

			JPanel 中 = new JPanel(new BorderLayout(0, 2));
			中.setOpaque(false);
			主标.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
			副标.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
			中.add(主标, BorderLayout.NORTH);
			中.add(副标, BorderLayout.CENTER);
			add(中, BorderLayout.CENTER);

			JPanel 右 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
			右.setOpaque(false);
			右.add(定位);
			add(右, BorderLayout.EAST);
		}

		@Override
		public Component getListCellRendererComponent(JList<? extends 宠物> list, 宠物 value,
				int index, boolean isSelected, boolean cellHasFocus) {
			主题配色 主题 = 当前主题;
			setBackground(isSelected ? 主题.选中背景() : (index % 2 == 0 ? 主题.表面() : 主题.斑马纹()));

			Image img = 资源加载器.宠物头像(value);
			if (img != null) {
				头像图.setIcon(new ImageIcon(img.getScaledInstance(42, 42, Image.SCALE_SMOOTH)));
				头像图.setText("");
			} else {
				头像图.setIcon(null);
				头像图.setText(value.get宠物名称().substring(0, 1));
			}

			boolean 可表演 = value instanceof 马戏团专属;
			boolean 疲劳预警 = 引擎.get当前关卡().防腻惩罚()
					&& 引擎.get上场演员编号().contains(value.get编号());
			String 后缀 = 疲劳预警 ? " [疲劳]" : "";
			主标.setText(String.format("%02d %s (%s)%s",
					value.get编号(), value.get宠物名称(), value.get宠物类型(), 后缀));
			主标.setForeground(疲劳预警 ? 主题.危险() : 主题.文字());

			导演词条.词条说明 词 = 导演词条.获取词条(value);
			副标.setText("魅力" + value.get魅力值() + " 体" + value.get体力() + " · " + 词.简述());
			副标.setForeground(value.get体力() < 25 ? 主题.危险() : 主题.次要文字());

			定位.设置文本(可表演 ? "表演" : "光环");
			定位.设置语义(可表演 ? 胶囊标签.语义.成功 : 胶囊标签.语义.警告);
			return this;
		}
	}

	@FunctionalInterface
	private interface 可执行操作 {
		void 执行() throws 退出游戏异常, IOException;
	}
}
