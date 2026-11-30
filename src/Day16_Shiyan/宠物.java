/**
 * 宠物岛所有动物的抽象基类。
 * 负责名称、性别、编号、魅力和体力等公共状态，不负责菜单、输入和注册。
 */
public abstract class 宠物 implements Comparable<宠物> {
	private int 编号;
	private final String 宠物类型;
	private final String 宠物名称;
	private final String 性别;
	private int 魅力值;
	private int 体力;

	protected 宠物(String 名称, String 性别, int 基础魅力值) {
		this(名称, 性别, 基础魅力值, 100);
	}

	protected 宠物(String 名称, String 性别, int 基础魅力值, int 基础体力) {
		if (名称 == null || 名称.isBlank()) {
			throw new IllegalArgumentException("宠物名称不能为空。");
		}
		if (!"雄性".equals(性别) && !"雌性".equals(性别)) {
			throw new IllegalArgumentException("性别只能是雄性或雌性。");
		}
		if (基础魅力值 < 0) {
			throw new IllegalArgumentException("基础魅力值不能为负数。");
		}
		if (基础体力 < 0 || 基础体力 > 100) {
			throw new IllegalArgumentException("基础体力必须在 0-100 之间。");
		}
		this.宠物名称 = 名称.trim();
		this.性别 = 性别;
		this.魅力值 = 基础魅力值;
		this.体力 = 基础体力;
		this.宠物类型 = getClass().getSimpleName();
	}

	/**
	 * 返回宠物介绍文本，具体输出交给视图层。
	 */
	public abstract String 介绍();

	/**
	 * 由宠物名录在注册时调用，保证编号只分配一次。
	 */
	public final void 分配编号(int 编号) {
		if (编号 <= 0) {
			throw new IllegalArgumentException("宠物编号必须是正整数。");
		}
		if (this.编号 != 0) {
			throw new IllegalStateException("宠物「" + 宠物名称 + "」已经分配过编号。");
		}
		this.编号 = 编号;
	}

	public final int get编号() {
		return 编号;
	}

	public final String get宠物名称() {
		return 宠物名称;
	}

	public final String get宠物类型() {
		return 宠物类型;
	}

	public final String get性别() {
		return 性别;
	}

	public final int get魅力值() {
		return 魅力值;
	}

	public final int get体力() {
		return 体力;
	}

	public final void 增加魅力值(int 增量) {
		if (增量 < 0) {
			throw new IllegalArgumentException("魅力增量不能为负数。");
		}
		this.魅力值 += 增量;
	}

	public final void 检查体力(int 需求) {
		if (需求 < 0) {
			throw new IllegalArgumentException("体力需求不能为负数。");
		}
		if (this.体力 < 需求) {
			throw new 体力不足异常(this, 需求, this.体力);
		}
	}

	public final void 消耗体力(int 消耗) {
		检查体力(消耗);
		this.体力 -= 消耗;
	}

	public final void 恢复体力(int 恢复) {
		if (恢复 < 0) {
			throw new IllegalArgumentException("体力恢复量不能为负数。");
		}
		this.体力 = Math.min(100, this.体力 + 恢复);
	}

	/**
	 * 读档时使用：校验后直接覆盖魅力值和体力。
	 */
	public final void 应用存档快照(int 魅力值, int 体力) {
		if (魅力值 < 0) {
			throw new IllegalArgumentException("存档魅力值不能为负数。");
		}
		if (体力 < 0 || 体力 > 100) {
			throw new IllegalArgumentException("存档体力必须在 0-100 之间。");
		}
		this.魅力值 = 魅力值;
		this.体力 = 体力;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		return obj instanceof 宠物 other && 宠物名称.equals(other.宠物名称);
	}

	@Override
	public int hashCode() {
		return 宠物名称.hashCode();
	}

	@Override
	public int compareTo(宠物 other) {
		return Integer.compare(this.魅力值, other.魅力值);
	}

	@Override
	public String toString() {
		String 编号文本 = 编号 > 0 ? String.format("%02d", 编号) : "--";
		return String.format("【编号:%s %12s %6s %6s 魅力值:%4d 体力:%3d】",
				编号文本, 宠物名称, 宠物类型, 性别, 魅力值, 体力);
	}
}
