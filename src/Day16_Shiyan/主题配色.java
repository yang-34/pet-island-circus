import java.awt.Color;

/**
 * 浅色 / 深色两套 Design Tokens。
 * 所有自绘组件实时读取当前主题，切换主题时不需要重建窗口。
 */
public final class 主题配色 {
	public static final 主题配色 浅色 = new 主题配色(
			new Color(0xF7F3EC), new Color(0xFFFDF9), new Color(0xF1ECE3),
			new Color(0xE4DCCF), new Color(0x2C2A26), new Color(0x7C756A),
			new Color(0x2F6B52), new Color(0xFFFFFF), new Color(0x2E7D5B),
			new Color(0xA66A1F), new Color(0xB94A45), new Color(0xF2ECE2),
			new Color(0xFBF7F0), new Color(0xE3EFE7), new Color(0xFFFDF9),
			new Color(0xFCF9F3), new Color(0xFFFDF9));

	public static final 主题配色 深色 = new 主题配色(
			new Color(0x1D1C19), new Color(0x272520), new Color(0x322F29),
			new Color(0x3D3931), new Color(0xF3EEE4), new Color(0xB9B0A3),
			new Color(0x78C79B), new Color(0x14251A), new Color(0x7CC79E),
			new Color(0xE0B15C), new Color(0xE07A72), new Color(0x23211D),
			new Color(0x2C2923), new Color(0x34443A), new Color(0x2B2823),
			new Color(0x211F1B), new Color(0x2B2823));

	private final Color 背景;
	private final Color 表面;
	private final Color 表面次层;
	private final Color 边框;
	private final Color 文字;
	private final Color 次要文字;
	private final Color 主色;
	private final Color 主色文字;
	private final Color 成功;
	private final Color 警告;
	private final Color 危险;
	private final Color 表头背景;
	private final Color 斑马纹;
	private final Color 选中背景;
	private final Color 输入背景;
	private final Color 日志背景;
	private final Color 标签页选中;

	private 主题配色(Color 背景, Color 表面, Color 表面次层, Color 边框,
			Color 文字, Color 次要文字, Color 主色, Color 主色文字,
			Color 成功, Color 警告, Color 危险, Color 表头背景,
			Color 斑马纹, Color 选中背景, Color 输入背景, Color 日志背景,
			Color 标签页选中) {
		this.背景 = 背景;
		this.表面 = 表面;
		this.表面次层 = 表面次层;
		this.边框 = 边框;
		this.文字 = 文字;
		this.次要文字 = 次要文字;
		this.主色 = 主色;
		this.主色文字 = 主色文字;
		this.成功 = 成功;
		this.警告 = 警告;
		this.危险 = 危险;
		this.表头背景 = 表头背景;
		this.斑马纹 = 斑马纹;
		this.选中背景 = 选中背景;
		this.输入背景 = 输入背景;
		this.日志背景 = 日志背景;
		this.标签页选中 = 标签页选中;
	}

	public Color 背景() {
		return 背景;
	}

	public Color 表面() {
		return 表面;
	}

	public Color 表面次层() {
		return 表面次层;
	}

	public Color 边框() {
		return 边框;
	}

	public Color 文字() {
		return 文字;
	}

	public Color 次要文字() {
		return 次要文字;
	}

	public Color 主色() {
		return 主色;
	}

	public Color 主色文字() {
		return 主色文字;
	}

	public Color 成功() {
		return 成功;
	}

	public Color 警告() {
		return 警告;
	}

	public Color 危险() {
		return 危险;
	}

	public Color 表头背景() {
		return 表头背景;
	}

	public Color 斑马纹() {
		return 斑马纹;
	}

	public Color 选中背景() {
		return 选中背景;
	}

	public Color 输入背景() {
		return 输入背景;
	}

	public Color 日志背景() {
		return 日志背景;
	}

	public Color 标签页选中() {
		return 标签页选中;
	}

	public static 主题配色 取反(主题配色 当前) {
		return 当前 == 浅色 ? 深色 : 浅色;
	}

	public Color 体力色(int 体力) {
		if (体力 >= 60) {
			return 成功;
		}
		if (体力 >= 30) {
			return 警告;
		}
		return 危险;
	}

	/**
	 * 根据填充色亮度选择可读的文字颜色。
	 */
	public Color 对比文字(Color 填充色) {
		double 亮度 = 0.299 * 填充色.getRed() + 0.587 * 填充色.getGreen()
				+ 0.114 * 填充色.getBlue();
		return 亮度 > 155 ? new Color(0x1E1D1A) : Color.WHITE;
	}

	/**
	 * 把前景色按比例混入背景色，用于胶囊底色、悬停色等。
	 */
	public Color 混合(Color 前景, Color 背景色, double 比例) {
		double 权重 = Math.max(0, Math.min(1, 比例));
		int 红 = (int) Math.round(前景.getRed() * 权重 + 背景色.getRed() * (1 - 权重));
		int 绿 = (int) Math.round(前景.getGreen() * 权重 + 背景色.getGreen() * (1 - 权重));
		int 蓝 = (int) Math.round(前景.getBlue() * 权重 + 背景色.getBlue() * (1 - 权重));
		return new Color(红, 绿, 蓝);
	}

	public Color 变亮(Color 颜色, double 比例) {
		return 混合(Color.WHITE, 颜色, 比例);
	}

	public Color 加深(Color 颜色, double 比例) {
		return 混合(Color.BLACK, 颜色, 比例);
	}
}
