import java.util.ArrayList;
import java.util.List;

/**
 * 一局游戏的状态：天数、行动点、资金、观众人气和演出日志。
 */
public class 游戏状态 {
	public static final int 赛季天数 = 10;
	public static final int 每日行动点 = 3;
	public static final int 通关人气 = 200;

	private int 当前天数 = 1;
	private int 剩余行动点 = 每日行动点;
	private int 资金 = 200;
	private int 观众人气 = 0;
	private int 当日表演次数 = 0;
	private final List<String> 演出日志 = new ArrayList<>();

	public int get当前天数() {
		return 当前天数;
	}

	public int get剩余行动点() {
		return 剩余行动点;
	}

	public int get资金() {
		return 资金;
	}

	public int get观众人气() {
		return 观众人气;
	}

	public int get当日表演次数() {
		return 当日表演次数;
	}

	public void 检查行动点(int 需要) {
		if (需要 < 0) {
			throw new IllegalArgumentException("行动点消耗不能为负数。");
		}
		if (剩余行动点 < 需要) {
			throw new 行动点不足异常(需要, 剩余行动点);
		}
	}

	public void 扣除行动点(int 需要) {
		检查行动点(需要);
		剩余行动点 -= 需要;
	}

	public void 检查资金(int 需要) {
		if (需要 < 0) {
			throw new IllegalArgumentException("资金消耗不能为负数。");
		}
		if (资金 < 需要) {
			throw new 资金不足异常(需要, 资金);
		}
	}

	public void 扣除资金(int 需要) {
		检查资金(需要);
		资金 -= 需要;
	}

	public void 增加资金(int 增加) {
		if (增加 < 0) {
			throw new IllegalArgumentException("资金增加量不能为负数。");
		}
		资金 += 增加;
	}

	public void 增加观众人气(int 增加) {
		if (增加 < 0) {
			throw new IllegalArgumentException("人气增加量不能为负数。");
		}
		观众人气 += 增加;
	}

	public void 记录一次表演() {
		当日表演次数++;
	}

	public void 记录日志(String 内容) {
		演出日志.add("第 " + 当前天数 + " 天：" + 内容);
		if (演出日志.size() > 60) {
			演出日志.remove(0);
		}
	}

	public String 最近一条日志() {
		return 演出日志.isEmpty() ? null : 演出日志.get(演出日志.size() - 1);
	}

	public List<String> get演出日志() {
		return List.copyOf(演出日志);
	}

	public String 状态摘要() {
		return String.format("第 %d/%d 天 | 行动点 %d/%d | 资金 %d | 观众人气 %d/%d",
				当前天数, 赛季天数, 剩余行动点, 每日行动点, 资金, 观众人气, 通关人气);
	}

	/**
	 * 读档时使用：先校验全部数值，再一次性覆盖当前状态。
	 */
	public void 应用存档(int 天数, int 行动点, int 资金, int 观众人气, int 当日表演次数) {
		if (天数 < 1 || 天数 > 赛季天数) {
			throw new IllegalArgumentException("存档天数超出范围：" + 天数);
		}
		if (行动点 < 0 || 行动点 > 每日行动点) {
			throw new IllegalArgumentException("存档行动点超出范围：" + 行动点);
		}
		if (资金 < 0) {
			throw new IllegalArgumentException("存档资金不能为负数。");
		}
		if (观众人气 < 0) {
			throw new IllegalArgumentException("存档观众人气不能为负数。");
		}
		if (当日表演次数 < 0 || 当日表演次数 > 每日行动点) {
			throw new IllegalArgumentException("存档当日表演次数超出范围：" + 当日表演次数);
		}
		this.当前天数 = 天数;
		this.剩余行动点 = 行动点;
		this.资金 = 资金;
		this.观众人气 = 观众人气;
		this.当日表演次数 = 当日表演次数;
		this.演出日志.clear();
	}

	/**
	 * 进入下一天。返回 true 表示 10 天赛季已经结束。
	 */
	public boolean 进入下一天() {
		当前天数++;
		当日表演次数 = 0;
		if (当前天数 > 赛季天数) {
			剩余行动点 = 0;
			return true;
		}
		剩余行动点 = 每日行动点;
		return false;
	}

	public boolean 赛季结束() {
		return 当前天数 > 赛季天数;
	}

	public boolean 是否通关() {
		return 观众人气 >= 通关人气;
	}
}
