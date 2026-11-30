import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * v2.0 星光导演核心引擎（纯领域与数值结算，不依赖 Swing）。
 * 所有前置规则与资源消耗均先完整校验后再提交状态变更，保证强异常安全。
 */
public class 导演引擎 {

	public enum 阶段 {
		编排中, 幕间商店, 通关胜利, 破产失败
	}

	public enum 聚光灯等级 {
		完美("PERFECT", 1.5),
		优秀("GREAT", 1.2),
		普通("GOOD", 1.0);

		private final String 英文名;
		private final double 倍率;

		聚光灯等级(String 英文名, double 倍率) {
			this.英文名 = 英文名;
			this.倍率 = 倍率;
		}

		public String get英文名() {
			return 英文名;
		}

		public double get倍率() {
			return 倍率;
		}
	}

	public record 结算事件(
			String 标题,
			String 说明,
			int 基础分变化,
			double 倍率增量,
			double 倍率乘数,
			int 当前基础分,
			double 当前总倍率,
			int 关联宠物编号,
			String 类型) {
	}

	public record 演出结算报告(
			List<结算事件> 事件列表,
			int 最终基础分,
			double 最终倍率,
			int 本场票房,
			int 本晚累计票房,
			int 目标KPI,
			boolean 已达标,
			String 评级,
			int 获得金币,
			List<String> 新解锁成就,
			List<Integer> 上场宠物编号) {
	}

	public record 羁绊预览(List<String> 激活标签, String 摘要说明) {
	}

	public interface 商店商品 {
		String 名称();

		int 价格();

		String 描述();
	}

	public record 秘宝商品(导演词条.星光秘宝 秘宝) implements 商店商品 {
		@Override
		public String 名称() {
			return 秘宝.get名称();
		}

		@Override
		public int 价格() {
			return 秘宝.get价格();
		}

		@Override
		public String 描述() {
			return 秘宝.get描述();
		}
	}

	public record 补给商品(String 名称, int 价格, String 描述, String 类型) implements 商店商品 {
	}

	public static final int 总夜数 = 8;
	public static final int 每夜演出次数 = 2;
	public static final int 秘宝上限 = 5;
	public static final int 全队休息费用 = 45;
	public static final int 刷新商店费用 = 25;

	private static final Path 生涯档案路径 = Path.of(
			System.getProperty("user.home"), ".pet-island-circus", "director_records.txt");

	private final 宠物名录 名录;
	private final Random 随机;
	private final List<导演词条.星光秘宝> 已持秘宝 = new ArrayList<>();
	private final List<商店商品> 商店货架 = new ArrayList<>();
	private final Set<Integer> 上场演员编号 = new HashSet<>();
	private final Set<String> 本局触发羁绊 = new LinkedHashSet<>();
	private final Set<String> 本局成就 = new LinkedHashSet<>();

	private int 当前夜 = 1;
	private int 本夜剩余演出 = 每夜演出次数;
	private int 本夜累计票房 = 0;
	private int 金币 = 120;
	private int 本局总票房 = 0;
	private int 最高单场票房 = 0;
	private int 历史最高单场 = 0;
	private int 历史最高总票房 = 0;
	private int 完美聚光灯次数 = 0;
	private double 今晚KPI倍率 = 1.0;
	private double 下场临时倍率加成 = 0.0;
	private double 今晚票房乘数 = 1.0;
	private int 今晚额外体力耗 = 0;
	private 舞台规则.夜晚关卡 当前关卡;
	private 阶段 当前阶段 = 阶段.编排中;

	public 导演引擎(宠物名录 名录) {
		this(名录, new Random());
	}

	public 导演引擎(宠物名录 名录, Random 随机) {
		this.名录 = 名录;
		this.随机 = 随机;
		读取生涯记录();
		this.当前关卡 = 舞台规则.构建关卡(1, this.随机.nextInt(100));
		刷新货架内部();
	}

	public 宠物名录 get名录() {
		return 名录;
	}

	public int get当前夜() {
		return 当前夜;
	}

	public int get本夜剩余演出() {
		return 本夜剩余演出;
	}

	public int get本夜累计票房() {
		return 本夜累计票房;
	}

	public int get金币() {
		return 金币;
	}

	public int get本局总票房() {
		return 本局总票房;
	}

	public int get最高单场票房() {
		return 最高单场票房;
	}

	public int get历史最高单场() {
		return Math.max(历史最高单场, 最高单场票房);
	}

	public int get历史最高总票房() {
		return Math.max(历史最高总票房, 本局总票房);
	}

	public 舞台规则.夜晚关卡 get当前关卡() {
		return 当前关卡;
	}

	public int get当前目标KPI() {
		return (int) Math.round(当前关卡.目标KPI() * 今晚KPI倍率);
	}

	public 阶段 get当前阶段() {
		return 当前阶段;
	}

	public List<导演词条.星光秘宝> get已持秘宝() {
		return List.copyOf(已持秘宝);
	}

	public List<商店商品> get商店货架() {
		return List.copyOf(商店货架);
	}

	public Set<Integer> get上场演员编号() {
		return Set.copyOf(上场演员编号);
	}

	public Set<String> get本局触发羁绊() {
		return Set.copyOf(本局触发羁绊);
	}

	public Set<String> get本局成就() {
		return Set.copyOf(本局成就);
	}

	public int 计算上场体力消耗(宠物 演员, List<宠物> 后台) {
		int 消耗 = 导演词条.基础体力消耗(演员);
		boolean 有兔子 = 后台.stream().anyMatch(p -> p != null && "兔子".equals(p.get宠物类型()));
		boolean 有苍华 = 后台.stream().anyMatch(p -> p != null && "苍华".equals(p.get宠物名称()));
		if (有兔子) {
			消耗 -= 10;
		}
		if (已持秘宝.contains(导演词条.星光秘宝.高能坚果礼盒)) {
			消耗 -= 8;
		}
		if (当前关卡.暴雨减益() && !有苍华) {
			消耗 += 8;
		}
		if (当前关卡.终极盛典() && !有苍华) {
			消耗 += 10;
		}
		消耗 += 今晚额外体力耗;
		return Math.max(8, 消耗);
	}

	public void 校验舞台入位(List<宠物> 当前舞台, int 目标槽位, 宠物 候选) {
		if (候选 == null) {
			throw new 宠物岛异常("请选择一只宠物。");
		}
		if (!(候选 instanceof 马戏团专属)) {
			throw new 宠物无表演能力异常(候选);
		}
		for (int i = 0; i < 当前舞台.size(); i++) {
			if (i != 目标槽位 && 当前舞台.get(i) != null && 当前舞台.get(i).get编号() == 候选.get编号()) {
				throw new 自我合作异常(候选);
			}
		}
	}

	public void 校验后台入位(List<宠物> 当前后台, int 目标槽位, 宠物 候选) {
		if (候选 == null) {
			throw new 宠物岛异常("请选择一只宠物。");
		}
		if (候选 instanceof 马戏团专属) {
			throw new 宠物岛异常("「" + 候选.get宠物名称() + "」是舞台表演明星，不能放入观赏后台光环位；请安排它上台演出！");
		}
		for (int i = 0; i < 当前后台.size(); i++) {
			if (i != 目标槽位 && 当前后台.get(i) != null && 当前后台.get(i).get编号() == 候选.get编号()) {
				throw new 宠物岛异常("「" + 候选.get宠物名称() + "」已在另一个后台光环位中，不能重复放置。");
			}
		}
	}

	public 羁绊预览 预览羁绊(List<宠物> 舞台, List<宠物> 后台) {
		List<宠物> 有效舞台 = 舞台.stream().filter(p -> p != null).toList();
		List<宠物> 有效后台 = 后台.stream().filter(p -> p != null).toList();
		List<String> 标签 = new ArrayList<>();
		if (有效舞台.isEmpty()) {
			return new 羁绊预览(List.of(), "从左侧挑选 3 位表演明星登台（可带 0~2 位观赏型宠物做后台光环）");
		}
		boolean 有变色龙 = 有效后台.stream().anyMatch(p -> "变色龙".equals(p.get宠物类型()));
		boolean 有猫 = 有效后台.stream().anyMatch(p -> "猫".equals(p.get宠物类型()));
		boolean 有兔子 = 有效后台.stream().anyMatch(p -> "兔子".equals(p.get宠物类型()));
		boolean 有苍华 = 有效后台.stream().anyMatch(p -> "苍华".equals(p.get宠物名称()));
		boolean 有西华 = 有效后台.stream().anyMatch(p -> "西华".equals(p.get宠物名称()));
		boolean 有龙威 = 有效后台.stream().anyMatch(p -> "龙与地下城".equals(p.get宠物名称()));

		if (舞台.size() >= 1 && 舞台.get(0) != null && "猴子".equals(舞台.get(0).get宠物类型())) {
			标签.add("热场顽童(+0.6x)");
		}
		long 狗数 = 有效舞台.stream().filter(p -> "狗狗".equals(p.get宠物类型())).count();
		if (狗数 >= 3 || (有变色龙 && 狗数 >= 1 && 有效舞台.size() == 3)) {
			标签.add("汪汪三连(×2.4)");
		} else if (狗数 >= 1) {
			标签.add("汪汪特攻(×1.35^" + 狗数 + ")");
		}
		if (存在鸳鸯伴侣(有效舞台, 有变色龙)) {
			标签.add("比翼双飞(×2.2)");
		}
		boolean 有海豚 = 有效舞台.stream().anyMatch(p -> "海豚".equals(p.get宠物类型()));
		boolean 有鸟类 = 有效舞台.stream().anyMatch(p -> p instanceof 鸟);
		if (有海豚 && (有鸟类 || 有变色龙)) {
			标签.add("海空奇观(×1.6)");
		}
		if (舞台.size() >= 3 && 舞台.get(2) != null && "大象".equals(舞台.get(2).get宠物类型())) {
			标签.add("压轴巨星(吸50%且×1.5)");
		}
		for (int i = 1; i < Math.min(3, 舞台.size()); i++) {
			if (舞台.get(i) != null && "八哥".equals(舞台.get(i).get宠物类型()) && 舞台.get(i - 1) != null) {
				标签.add("妙语复读(复制前幕×1.4)");
				break;
			}
		}
		if (有效舞台.stream().anyMatch(p -> "猕猴".equals(p.get宠物类型()))) {
			标签.add("齐天协同");
		}
		if (有效舞台.stream().anyMatch(p -> "马".equals(p.get宠物类型()) && p.get体力() >= 80)) {
			标签.add("一马当先(双倍分)");
		}
		if (有效舞台.stream().anyMatch(p -> "企鹅".equals(p.get宠物类型()) && p.get体力() <= 55)) {
			标签.add("冰面逆袭(×1.85)");
		}
		if (有变色龙) {
			标签.add("光环·拟态大师");
		}
		if (有猫 && 有效舞台.size() == 3 && 统计不同物种数(有效舞台) == 3) {
			标签.add("光环·高冷吸睛(×1.65)");
		}
		if (有兔子) {
			标签.add("光环·元气后勤");
		}
		if (有苍华) {
			标签.add("光环·冷血护盾");
		}
		if (有西华) {
			标签.add("光环·潜伏压轴(+180)");
		}
		if (有龙威) {
			标签.add("光环·龙威助阵");
		}
		if (标签.isEmpty()) {
			return new 羁绊预览(List.of(), "尚未激活联动词条，试试：鸳鸯异性配、三狗、猴子开场+大象压轴、或后台带变色龙！");
		}
		return new 羁绊预览(标签, "已就绪 " + 标签.size() + " 项联动增益，按「开演」进入聚光灯判定！");
	}

	public 演出结算报告 执行演出(List<宠物> 舞台, List<宠物> 后台, 聚光灯等级 聚光灯) {
		if (当前阶段 != 阶段.编排中) {
			throw new 宠物岛异常("当前处于「" + 当前阶段 + "」阶段，请先进入下一晚或重开新局。");
		}
		if (本夜剩余演出 <= 0) {
			throw new 宠物岛异常("今晚演出场次已用完。");
		}
		if (舞台 == null || 舞台.size() != 3 || 舞台.get(0) == null || 舞台.get(1) == null || 舞台.get(2) == null) {
			throw new 宠物岛异常("请排满 3 幕演出阵容（开场、暖场、压轴）再开演！");
		}

		// 全前置校验：类型、重复、体力（强异常安全：全部通过才改状态）
		Set<Integer> 舞台ID检查 = new HashSet<>();
		for (宠物 演员 : 舞台) {
			if (!(演员 instanceof 马戏团专属)) {
				throw new 宠物无表演能力异常(演员);
			}
			if (!舞台ID检查.add(演员.get编号())) {
				throw new 自我合作异常(演员);
			}
		}
		List<宠物> 有效后台 = 后台 == null ? List.of()
				: 后台.stream().filter(p -> p != null).toList();
		for (宠物 嘉宾 : 有效后台) {
			if (嘉宾 instanceof 马戏团专属) {
				throw new 宠物岛异常("后台光环只能放置观赏型宠物：「" + 嘉宾.get宠物名称() + "」不应在后台。");
			}
		}

		int[] 体力消耗数组 = new int[3];
		for (int i = 0; i < 3; i++) {
			体力消耗数组[i] = 计算上场体力消耗(舞台.get(i), 有效后台);
			舞台.get(i).检查体力(体力消耗数组[i]);
		}

		// 开始逐幕计算结算事件（先在局部计算完毕）
		List<结算事件> 事件 = new ArrayList<>();
		int 基础分 = 0;
		double 倍率 = 1.0;

		boolean 有变色龙 = 有效后台.stream().anyMatch(p -> "变色龙".equals(p.get宠物类型()));
		boolean 有猫 = 有效后台.stream().anyMatch(p -> "猫".equals(p.get宠物类型()));
		boolean 有兔子 = 有效后台.stream().anyMatch(p -> "兔子".equals(p.get宠物类型()));
		boolean 有苍华 = 有效后台.stream().anyMatch(p -> "苍华".equals(p.get宠物名称()));
		boolean 有西华 = 有效后台.stream().anyMatch(p -> "西华".equals(p.get宠物名称()));
		boolean 有龙威 = 有效后台.stream().anyMatch(p -> "龙与地下城".equals(p.get宠物名称()));

		if (已持秘宝.contains(导演词条.星光秘宝.狂热节拍器)) {
			double 加成 = 本夜剩余演出 == 1 ? 0.9 : 0.5;
			倍率 += 加成;
			事件.add(new 结算事件("秘宝·狂热节拍器",
					(本夜剩余演出 == 1 ? "夜末返场加速" : "节拍升温") + "，基础倍率 +" + 格式化倍率(加成),
					0, 加成, 1.0, 基础分, 倍率, -1, "RELIC"));
		}

		if (已持秘宝.contains(导演词条.星光秘宝.幸运门票)) {
			基础分 += 120;
			事件.add(new 结算事件("秘宝·幸运门票", "爆满预售票直接注入 +120 基础分",
					120, 0, 1.0, 基础分, 倍率, -1, "RELIC"));
		}

		if (当前关卡.暴雨减益() && !有苍华) {
			基础分 += 90;
			事件.add(new 结算事件("场地·暴雨湿滑台", "暴雨冒雨演出，观众同情票基础分 +90",
					90, 0, 1.0, 基础分, 倍率, -1, "RULE"));
		}

		int[] 单幕产出 = new int[3];
		int 激活羁绊数 = 0;
		String[] 幕名 = { "第一幕·开场", "第二幕·暖场", "第三幕·压轴" };

		for (int i = 0; i < 3; i++) {
			宠物 演员 = 舞台.get(i);
			int 演员分 = 演员.get魅力值();
			StringBuilder 备注 = new StringBuilder(演员.get宠物名称() + " 登场基础魅力 " + 演员分);

			if ("猕猴".equals(演员.get宠物类型())) {
				演员分 += 150;
				备注.append("，齐天协同 +150");
			}
			if ("马".equals(演员.get宠物类型()) && 演员.get体力() >= 80) {
				int 溢流 = Math.max(0, 演员.get体力() - 50) * 2;
				演员分 = 演员分 * 2 + 溢流;
				备注.append("，一马当先双倍冲刺并转化体力 +" + 溢流);
			}
			if (i == 2 && "大象".equals(演员.get宠物类型())) {
				int 吸收 = (单幕产出[0] + 单幕产出[1]) / 2;
				演员分 += 吸收;
				备注.append("，压轴吸收前两幕 50%(+" + 吸收 + ")");
			}
			if (i > 0 && "八哥".equals(演员.get宠物类型())) {
				int 复制 = 单幕产出[i - 1];
				演员分 += 复制;
				备注.append("，妙语复读上一幕(+" + 复制 + ")");
			}
			if (i == 2 && 有西华) {
				演员分 += 180;
				备注.append("，西华后台打光 +180");
			}
			if (当前关卡.防腻惩罚() && 上场演员编号.contains(演员.get编号()) && !有苍华) {
				int 削减 = (int) Math.round(演员分 * 0.4);
				演员分 = Math.max(20, 演员分 - 削减);
				备注.append("，【BOSS防腻】连续登台 -" + 削减);
			}
			if (i == 2 && 已持秘宝.contains(导演词条.星光秘宝.双倍安可铃)) {
				演员分 = (int) Math.round(演员分 * 1.5);
				备注.append("，双倍安可铃 ×1.5");
			}

			单幕产出[i] = 演员分;
			基础分 += 演员分;
			事件.add(new 结算事件(幕名[i] + " · " + 演员.get宠物名称(), 备注.toString(),
					演员分, 0, 1.0, 基础分, 倍率, 演员.get编号(), "ACT"));

			// 位置或单人实时倍率词条
			if (i == 0 && "猴子".equals(演员.get宠物类型())) {
				倍率 += 0.6;
				激活羁绊数++;
				本局触发羁绊.add("热场顽童");
				事件.add(new 结算事件("词条·热场顽童", 演员.get宠物名称() + " 抢占开场，总倍率 +0.6",
						0, 0.6, 1.0, 基础分, 倍率, 演员.get编号(), "SYNERGY"));
			}
			if (i > 0 && "八哥".equals(演员.get宠物类型())) {
				倍率 *= 1.4;
				激活羁绊数++;
				本局触发羁绊.add("妙语复读");
				事件.add(new 结算事件("词条·妙语复读", 演员.get宠物名称() + " 精准接梗，总倍率 ×1.4",
						0, 0, 1.4, 基础分, 倍率, 演员.get编号(), "SYNERGY"));
			}
			if (i == 2 && "大象".equals(演员.get宠物类型())) {
				倍率 *= 1.5;
				激活羁绊数++;
				本局触发羁绊.add("压轴巨星");
				事件.add(new 结算事件("词条·压轴巨星", 演员.get宠物名称() + " 压轴登场气场全开，总倍率 ×1.5",
						0, 0, 1.5, 基础分, 倍率, 演员.get编号(), "SYNERGY"));
			}
			if ("企鹅".equals(演员.get宠物类型())) {
				if (演员.get体力() <= 55) {
					倍率 *= 1.85;
					激活羁绊数++;
					本局触发羁绊.add("冰面滑行逆袭");
					事件.add(new 结算事件("词条·冰面逆袭", 演员.get宠物名称() + " 低体力滑稽翻滚，总倍率 ×1.85！",
							0, 0, 1.85, 基础分, 倍率, 演员.get编号(), "SYNERGY"));
				} else {
					倍率 += 0.3;
					事件.add(new 结算事件("词条·企鹅摇摆", 演员.get宠物名称() + " 稳健登场，总倍率 +0.3",
							0, 0.3, 1.0, 基础分, 倍率, 演员.get编号(), "ACT"));
				}
			}
		}

		// 场上联动羁绊
		if (有变色龙) {
			本局触发羁绊.add("拟态大师");
			事件.add(new 结算事件("后台·拟态大师", "变色龙启动全舞台物种拟态，跨物种联动全解锁！",
					0, 0, 1.0, 基础分, 倍率, -1, "AURA"));
		}

		// 猕猴协同
		for (宠物 演员 : 舞台) {
			if ("猕猴".equals(演员.get宠物类型())) {
				int 伙伴数 = 0;
				for (宠物 其他 : 舞台) {
					if (其他 != 演员 && (有变色龙 || "猴子".equals(其他.get宠物类型())
							|| "猕猴".equals(其他.get宠物类型())
							|| 演员.get性别().equals(其他.get性别()))) {
						伙伴数++;
					}
				}
				if (伙伴数 > 0) {
					double 加成 = 0.7 * 伙伴数;
					倍率 += 加成;
					激活羁绊数++;
					本局触发羁绊.add("齐天协同");
					事件.add(new 结算事件("羁绊·齐天协同",
							演员.get宠物名称() + " 与 " + 伙伴数 + " 位伙伴共鸣，总倍率 +" + 格式化倍率(加成),
							0, 加成, 1.0, 基础分, 倍率, 演员.get编号(), "SYNERGY"));
				}
			}
		}

		// 狗狗军团
		long 狗数 = 舞台.stream().filter(p -> "狗狗".equals(p.get宠物类型())).count();
		if (狗数 > 0) {
			boolean 三连 = 狗数 >= 3 || (有变色龙 && 狗数 >= 1);
			if (三连) {
				倍率 *= 2.4;
				激活羁绊数++;
				本局触发羁绊.add("汪汪三连");
				事件.add(new 结算事件("羁绊·汪汪三连",
						"三犬齐鸣！（狗狗永久魅力 +15）总倍率 ×2.4！",
						0, 0, 2.4, 基础分, 倍率, -1, "SYNERGY"));
			} else {
				double 乘数 = Math.pow(1.35, 狗数);
				倍率 *= 乘数;
				激活羁绊数++;
				本局触发羁绊.add("汪汪特攻");
				事件.add(new 结算事件("羁绊·汪汪特攻",
						狗数 + " 只狗狗合力冲锋，总倍率 ×" + 格式化倍率(乘数),
						0, 0, 乘数, 基础分, 倍率, -1, "SYNERGY"));
			}
		}

		// 鸳鸯伴侣
		boolean 触发鸳鸯 = 存在鸳鸯伴侣(舞台, 有变色龙);
		if (触发鸳鸯) {
			倍率 *= 2.2;
			激活羁绊数++;
			本局触发羁绊.add("比翼双飞");
			事件.add(new 结算事件("羁绊·比翼双飞",
					"一雄一雌鸳鸯浪漫共舞！双方永久魅力 +40，总倍率 ×2.2！",
					0, 0, 2.2, 基础分, 倍率, -1, "SYNERGY"));
		}

		// 海豚海空奇观
		boolean 有海豚 = 舞台.stream().anyMatch(p -> "海豚".equals(p.get宠物类型()));
		boolean 有鸟类 = 舞台.stream().anyMatch(p -> p instanceof 鸟);
		if (有海豚 && (有鸟类 || 有变色龙)) {
			倍率 *= 1.6;
			激活羁绊数++;
			本局触发羁绊.add("海空奇观");
			事件.add(new 结算事件("羁绊·海空奇观", "海豚跃水配合飞鸟振翅，总倍率 ×1.6！",
					0, 0, 1.6, 基础分, 倍率, -1, "SYNERGY"));
		}

		// 鹦鹉全场模仿
		if (舞台.stream().anyMatch(p -> "鹦鹉".equals(p.get宠物类型()))) {
			int 大类数 = 统计动物大类数(舞台, 有效后台);
			double 加成 = 0.45 * 大类数;
			倍率 += 加成;
			激活羁绊数++;
			本局触发羁绊.add("全场模仿");
			事件.add(new 结算事件("羁绊·全场模仿",
					"鹦鹉模仿全场 " + 大类数 + " 大动物门类，总倍率 +" + 格式化倍率(加成),
					0, 加成, 1.0, 基础分, 倍率, -1, "SYNERGY"));
		}

		// 后台观赏光环结算
		if (有猫 && 统计不同物种数(舞台) == 3) {
			倍率 *= 1.65;
			激活羁绊数++;
			本局触发羁绊.add("高冷吸睛");
			事件.add(new 结算事件("光环·高冷吸睛", "三幕全不同物种，猫主子引爆全场尖叫，总倍率 ×1.65！",
					0, 0, 1.65, 基础分, 倍率, -1, "AURA"));
		}
		if (有兔子) {
			int 满体人数 = (int) 舞台.stream().filter(p -> p.get体力() >= 90).count();
			if (满体人数 > 0) {
				double 加成 = 0.35 * 满体人数;
				倍率 += 加成;
				本局触发羁绊.add("元气后勤");
				事件.add(new 结算事件("光环·元气后勤",
						"兔子后勤保障到位（" + 满体人数 + " 人满状态），总倍率 +" + 格式化倍率(加成),
						0, 加成, 1.0, 基础分, 倍率, -1, "AURA"));
			}
		}
		if (有龙威) {
			int 雄性数 = (int) 舞台.stream().filter(p -> "雄性".equals(p.get性别())).count();
			if (雄性数 > 0) {
				double 加成 = 0.35 * 雄性数;
				倍率 += 加成;
				本局触发羁绊.add("龙威助阵");
				事件.add(new 结算事件("光环·龙威助阵",
						"龙与地下城鼓舞 " + 雄性数 + " 位雄性演员，总倍率 +" + 格式化倍率(加成),
						0, 加成, 1.0, 基础分, 倍率, -1, "AURA"));
			}
		}

		// 秘宝附加
		if (已持秘宝.contains(导演词条.星光秘宝.玫瑰花束)) {
			int 换种 = 0;
			if (!舞台.get(1).get宠物类型().equals(舞台.get(0).get宠物类型())) {
				换种++;
			}
			if (!舞台.get(2).get宠物类型().equals(舞台.get(1).get宠物类型())) {
				换种++;
			}
			if (换种 > 0) {
				double 加成 = 0.35 * 换种;
				倍率 += 加成;
				事件.add(new 结算事件("秘宝·玫瑰花束", "节奏变换 " + 换种 + " 次，总倍率 +" + 格式化倍率(加成),
						0, 加成, 1.0, 基础分, 倍率, -1, "RELIC"));
			}
		}
		if (已持秘宝.contains(导演词条.星光秘宝.驯兽师秘籍) && 激活羁绊数 > 0) {
			double 加成 = 0.35 * 激活羁绊数;
			倍率 += 加成;
			事件.add(new 结算事件("秘宝·驯兽师秘籍",
					"激活 " + 激活羁绊数 + " 次羁绊，总倍率 +" + 格式化倍率(加成),
					0, 加成, 1.0, 基础分, 倍率, -1, "RELIC"));
		}

		// 夜晚规则修正
		if (当前关卡.鸟语加成()) {
			int 鸟数 = (int) 舞台.stream().filter(p -> p instanceof 鸟).count();
			if (鸟数 > 0) {
				double 加成 = 0.35 * 鸟数;
				倍率 += 加成;
				事件.add(new 结算事件("场地·星光鸟语夜", 鸟数 + " 只鸟类助兴，总倍率 +" + 格式化倍率(加成),
						0, 加成, 1.0, 基础分, 倍率, -1, "RULE"));
			}
		}
		if (当前关卡.混搭偏爱() && 统计不同物种数(舞台) == 3) {
			倍率 += 0.4;
			事件.add(new 结算事件("场地·混搭狂欢夜", "全异物种阵容迎合混搭夜，总倍率 +0.4",
					0, 0.4, 1.0, 基础分, 倍率, -1, "RULE"));
		}
		if (!当前关卡.是Boss夜() && "黄金返场夜".equals(当前关卡.规则名称()) && 激活羁绊数 > 0) {
			double 加成 = 0.25 * 激活羁绊数;
			倍率 += 加成;
			事件.add(new 结算事件("场地·黄金返场夜", "观众鼓掌返场，总倍率 +" + 格式化倍率(加成),
					0, 加成, 1.0, 基础分, 倍率, -1, "RULE"));
		}
		if (当前关卡.终极盛典() && 激活羁绊数 > 0) {
			double 加成 = 0.4 * 激活羁绊数;
			倍率 += 加成;
			事件.add(new 结算事件("BOSS·终极星光盛典", "盛典高光联动放大！总倍率 +" + 格式化倍率(加成),
					0, 加成, 1.0, 基础分, 倍率, -1, "RULE"));
		}
		if (当前关卡.压轴门槛() && 单幕产出[2] < 280) {
			倍率 *= 0.65;
			事件.add(new 结算事件("BOSS·压轴评审惩罚",
					"第 3 幕产出仅 " + 单幕产出[2] + "（<280），评审压低倍率 ×0.65！",
					0, 0, 0.65, 基础分, 倍率, 舞台.get(2).get编号(), "PENALTY"));
		}

		if (下场临时倍率加成 > 0.001) {
			double 士气 = 下场临时倍率加成;
			倍率 += 士气;
			事件.add(new 结算事件("事件·全员士气高昂", "后台安抚生效，额外 +" + 格式化倍率(士气) + " 倍率",
					0, 士气, 1.0, 基础分, 倍率, -1, "RULE"));
		}
		if (今晚票房乘数 > 1.001) {
			倍率 *= 今晚票房乘数;
			事件.add(new 结算事件("事件·纪录片曝光", "电视转播热度加持，总倍率 ×" + 格式化倍率(今晚票房乘数),
					0, 0, 今晚票房乘数, 基础分, 倍率, -1, "RULE"));
		}

		// 聚光灯 QTE 暴击
		double 聚光灯实际倍率 = 聚光灯.get倍率()
				+ (已持秘宝.contains(导演词条.星光秘宝.黄金聚光灯) ? 0.35 : 0.0);
		if (聚光灯 == 聚光灯等级.完美) {
			完美聚光灯次数++;
		}
		if (聚光灯实际倍率 > 1.001) {
			倍率 *= 聚光灯实际倍率;
			事件.add(new 结算事件("聚光灯·" + 聚光灯.get英文名(),
					"精准捕捉主光束！终极乘区 ×" + 格式化倍率(聚光灯实际倍率),
					0, 0, 聚光灯实际倍率, 基础分, 倍率, -1, "CRIT"));
		} else {
			事件.add(new 结算事件("聚光灯·GOOD", "稳稳完赛（×1.0）",
					0, 0, 1.0, 基础分, 倍率, -1, "ACT"));
		}

		// ====== 所有校验与计算完毕，开始原子提交状态 ======
		int 目标KPI = get当前目标KPI();
		下场临时倍率加成 = 0.0;
		int 本场票房 = (int) Math.round(基础分 * 倍率);
		for (int i = 0; i < 3; i++) {
			舞台.get(i).消耗体力(体力消耗数组[i]);
			舞台.get(i).增加魅力值(12 + i * 6);
		}
		if (已持秘宝.contains(导演词条.星光秘宝.高能坚果礼盒)) {
			名录.全部().forEach(p -> p.恢复体力(5));
		}
		if (触发鸳鸯) {
			舞台.stream().filter(p -> "鸳鸯".equals(p.get宠物类型()))
					.forEach(p -> p.增加魅力值(40));
		}
		if (狗数 >= 3 || (有变色龙 && 狗数 >= 1)) {
			舞台.stream().filter(p -> "狗狗".equals(p.get宠物类型()))
					.forEach(p -> p.增加魅力值(15));
		}

		上场演员编号.clear();
		舞台.forEach(p -> 上场演员编号.add(p.get编号()));

		本夜剩余演出--;
		本夜累计票房 += 本场票房;
		本局总票房 += 本场票房;
		if (本场票房 > 最高单场票房) {
			最高单场票房 = 本场票房;
		}

		String 评级 = 评定星级(本场票房, 目标KPI);
		int 获得金币 = 35 + (本场票房 >= 目标KPI ? 35 : 15)
				+ (聚光灯 == 聚光灯等级.完美 ? 20 : 0)
				+ (已持秘宝.contains(导演词条.星光秘宝.幸运门票) ? 25 : 0);
		金币 += 获得金币;

		boolean 已达标 = 本夜累计票房 >= 目标KPI;
		if (已达标) {
			if (当前夜 >= 总夜数) {
				当前阶段 = 阶段.通关胜利;
			} else {
				当前阶段 = 阶段.幕间商店;
				刷新货架内部();
			}
		} else if (本夜剩余演出 == 0) {
			当前阶段 = 阶段.破产失败;
		}

		List<String> 新成就 = 解锁本场成就(本场票房, 聚光灯, 有变色龙, 触发鸳鸯);
		保存生涯记录();

		List<Integer> 上场ID = 舞台.stream().map(宠物::get编号).toList();
		return new 演出结算报告(事件, 基础分, 倍率, 本场票房, 本夜累计票房,
				目标KPI, 已达标, 评级, 获得金币, 新成就, 上场ID);
	}

	public void 进入下一夜() {
		if (当前阶段 != 阶段.幕间商店) {
			throw new 宠物岛异常("当前尚未通过本晚 KPI，无法开启下一晚。");
		}
		当前夜++;
		本夜剩余演出 = 每夜演出次数;
		本夜累计票房 = 0;
		今晚KPI倍率 = 1.0;
		下场临时倍率加成 = 0.0;
		今晚票房乘数 = 1.0;
		今晚额外体力耗 = 0;
		当前关卡 = 舞台规则.构建关卡(当前夜, 随机.nextInt(100));
		当前阶段 = 阶段.编排中;
		// 每晚自动恢复全员 35 点基础休整体力，保持策略张力但避免死锁
		名录.全部().forEach(p -> p.恢复体力(35));
	}

	public 导演事件.事件实例 抽取突发事件() {
		if (当前夜 == 2 || 当前夜 == 4 || 当前夜 == 5 || 当前夜 == 7) {
			return 导演事件.按索引获取(随机.nextInt(导演事件.全部事件().size()));
		}
		return null;
	}

	public String 处理事件抉择(导演事件.事件实例 事件, boolean 选A) {
		return switch (事件.id()) {
			case "SPONSOR" -> {
				if (选A) {
					金币 += 110;
					今晚KPI倍率 = 1.20;
					yield "接受黄金赞助对赌：金币 +110，今晚目标 KPI 提升至 " + get当前目标KPI() + "！";
				} else {
					名录.全部().forEach(p -> p.恢复体力(25));
					yield "稳妥婉拒赞助商：全岛宠物额外恢复 25 点体力。";
				}
			}
			case "BOOTCAMP" -> {
				if (选A) {
					名录.全部().forEach(p -> {
						int 扣 = Math.min(25, p.get体力());
						if (扣 > 0) {
							p.消耗体力(扣);
						}
						if (p instanceof 马戏团专属) {
							p.增加魅力值(35);
						}
					});
					yield "魔鬼加练完成：全体表演宠物魅力永久 +35，全员消耗最多 25 体力！";
				} else {
					名录.全部().stream().filter(p -> p instanceof 马戏团专属)
							.forEach(p -> p.增加魅力值(12));
					yield "轻度热身结束：全体表演宠物魅力永久 +12。";
				}
			}
			case "BLACK_MARKET" -> {
				if (选A) {
					if (金币 < 65) {
						throw new 资金不足异常(65, 金币);
					}
					List<导演词条.星光秘宝> 可抽 = new ArrayList<>();
					for (导演词条.星光秘宝 m : 导演词条.星光秘宝.values()) {
						if (!已持秘宝.contains(m)) {
							可抽.add(m);
						}
					}
					if (可抽.isEmpty() || 已持秘宝.size() >= 秘宝上限) {
						throw new 宠物岛异常("秘宝槽位已满或已收集全部秘宝，无法继续开盲盒。");
					}
					金币 -= 65;
					导演词条.星光秘宝 抽中 = 可抽.get(随机.nextInt(可抽.size()));
					已持秘宝.add(抽中);
					yield "黑市开箱成功！花费 65 金币获得秘宝「" + 抽中.get名称() + "」！";
				} else {
					金币 += 25;
					yield "拒绝黑市投机，收到热心观众打赏 +25 金币。";
				}
			}
			case "DIVA_PET" -> {
				if (选A) {
					if (金币 < 40) {
						throw new 资金不足异常(40, 金币);
					}
					金币 -= 40;
					名录.全部().forEach(p -> p.恢复体力(50));
					下场临时倍率加成 += 0.4;
					yield "重金安抚成功（-40 金）：全员恢复 50 体力，今晚首场额外 +0.40x 士气！";
				} else {
					yield "严厉训话后直接准备开演，未额外消耗资金。";
				}
			}
			default -> {
				if (选A) {
					今晚票房乘数 = 1.15;
					今晚额外体力耗 += 5;
					yield "全力配合纪录片拍摄：今晚所有演出票房 ×1.15，上场体力消耗 +5。";
				} else {
					金币 += 40;
					yield "改为幕后访谈，获得宣传补贴 +40 金币。";
				}
			}
		};
	}

	public String 购买商品(int 货架下标) {
		if (货架下标 < 0 || 货架下标 >= 商店货架.size()) {
			throw new 宠物岛异常("商品序号无效。");
		}
		商店商品 商品 = 商店货架.get(货架下标);
		if (金币 < 商品.价格()) {
			throw new 资金不足异常(商品.价格(), 金币);
		}
		if (商品 instanceof 秘宝商品 秘宝货) {
			if (已持秘宝.size() >= 秘宝上限) {
				throw new 宠物岛异常("星光秘宝槽位已满（上限 " + 秘宝上限 + " 件）。");
			}
			金币 -= 商品.价格();
			已持秘宝.add(秘宝货.秘宝());
			商店货架.remove(货架下标);
			return "购入秘宝「" + 商品.名称() + "」！";
		} else if (商品 instanceof 补给商品 补给) {
			金币 -= 商品.价格();
			商店货架.remove(货架下标);
			if ("FEAST".equals(补给.类型())) {
				名录.全部().forEach(p -> p.恢复体力(45));
				return "全员享用特级体能盛宴，全岛宠物恢复 45 点体力！";
			} else {
				名录.全部().stream().filter(p -> p instanceof 马戏团专属)
						.forEach(p -> p.增加魅力值(25));
				return "特训导师指导结束，全体表演宠物基础魅力永久 +25！";
			}
		}
		throw new 宠物岛异常("未知商品类型。");
	}

	public void 刷新商店() {
		if (金币 < 刷新商店费用) {
			throw new 资金不足异常(刷新商店费用, 金币);
		}
		金币 -= 刷新商店费用;
		刷新货架内部();
	}

	public String 后台休整恢复() {
		if (金币 < 全队休息费用) {
			throw new 资金不足异常(全队休息费用, 金币);
		}
		boolean 需要恢复 = 名录.全部().stream().anyMatch(p -> p.get体力() < 100);
		if (!需要恢复) {
			throw new 宠物岛异常("全岛宠物体力均已满格，无需花钱休整！");
		}
		金币 -= 全队休息费用;
		名录.全部().forEach(p -> p.恢复体力(40));
		return "全岛安排休整加餐（-" + 全队休息费用 + " 金币），全体恢复 40 点体力！";
	}

	private void 刷新货架内部() {
		商店货架.clear();
		List<导演词条.星光秘宝> 候选 = new ArrayList<>();
		for (导演词条.星光秘宝 m : 导演词条.星光秘宝.values()) {
			if (!已持秘宝.contains(m)) {
				候选.add(m);
			}
		}
		Collections.shuffle(候选, 随机);
		for (int i = 0; i < Math.min(2, 候选.size()); i++) {
			商店货架.add(new 秘宝商品(候选.get(i)));
		}
		商店货架.add(随机.nextBoolean()
				? new 补给商品("特级体能盛宴", 45, "全体宠物立刻恢复 45 点体力", "FEAST")
				: new 补给商品("明星特训券", 65, "全体 14 只表演宠物魅力永久 +25", "TRAIN"));
	}

	private boolean 存在鸳鸯伴侣(List<宠物> 舞台, boolean 有变色龙) {
		List<宠物> 鸳鸯们 = 舞台.stream().filter(p -> "鸳鸯".equals(p.get宠物类型())).toList();
		if (鸳鸯们.isEmpty()) {
			return false;
		}
		boolean 有雄 = 舞台.stream().anyMatch(p -> "雄性".equals(p.get性别()));
		boolean 有雌 = 舞台.stream().anyMatch(p -> "雌性".equals(p.get性别()));
		if (有变色龙 && 有雄 && 有雌) {
			return true;
		}
		boolean 鸳鸯雄 = 鸳鸯们.stream().anyMatch(p -> "雄性".equals(p.get性别()));
		boolean 鸳鸯雌 = 鸳鸯们.stream().anyMatch(p -> "雌性".equals(p.get性别()));
		return 鸳鸯雄 && 鸳鸯雌;
	}

	private int 统计不同物种数(List<宠物> 舞台) {
		Set<String> 物种 = new HashSet<>();
		for (宠物 p : 舞台) {
			物种.add(p.get宠物类型());
		}
		return 物种.size();
	}

	private int 统计动物大类数(List<宠物> 舞台, List<宠物> 后台) {
		Set<String> 类 = new HashSet<>();
		for (宠物 p : 舞台) {
			类.add(大类名(p));
		}
		for (宠物 p : 后台) {
			类.add(大类名(p));
		}
		return 类.size();
	}

	private String 大类名(宠物 p) {
		if (p instanceof 哺乳动物) {
			return "哺乳";
		}
		if (p instanceof 鸟) {
			return "鸟";
		}
		return "爬行";
	}

	private String 评定星级(int 票房, int 目标) {
		if (票房 >= 目标 * 1.8 && 票房 >= 2000) {
			return "S+";
		}
		if (票房 >= 目标) {
			return "S";
		}
		if (票房 >= 目标 * 0.65) {
			return "A";
		}
		if (票房 >= 目标 * 0.4) {
			return "B";
		}
		return "C";
	}

	private List<String> 解锁本场成就(int 本场票房, 聚光灯等级 聚光灯, boolean 有变色龙, boolean 触发鸳鸯) {
		List<String> 新增 = new ArrayList<>();
		尝试解锁("首场爆满 · 破千票房", 本场票房 >= 1000, 新增);
		尝试解锁("星光传奇 · 单场破 5000", 本场票房 >= 5000, 新增);
		尝试解锁("神之一手 · 3 次完美聚光灯", 完美聚光灯次数 >= 3, 新增);
		尝试解锁("拟态炼金术 · 变色龙激活跨种共鸣", 有变色龙 && 触发鸳鸯, 新增);
		尝试解锁("秘宝收藏家 · 集齐 3 件星光秘宝", 已持秘宝.size() >= 3, 新增);
		尝试解锁("星光总导演 · 通关全部 8 晚巡演", 当前阶段 == 阶段.通关胜利, 新增);
		return 新增;
	}

	private void 尝试解锁(String 名称, boolean 条件, List<String> 新增) {
		if (条件 && 本局成就.add(名称)) {
			新增.add(名称);
		}
	}

	private String 格式化倍率(double 值) {
		return String.format("%.2f", 值).replaceAll("0+$", "").replaceAll("\\.$", "");
	}

	private void 读取生涯记录() {
		if (!Files.isRegularFile(生涯档案路径)) {
			return;
		}
		try {
			Map<String, String> map = new HashMap<>();
			for (String 行 : Files.readAllLines(生涯档案路径, StandardCharsets.UTF_8)) {
				int idx = 行.indexOf('=');
				if (idx > 0) {
					map.put(行.substring(0, idx).trim(), 行.substring(idx + 1).trim());
				}
			}
			历史最高单场 = Integer.parseInt(map.getOrDefault("最高单场", "0"));
			历史最高总票房 = Integer.parseInt(map.getOrDefault("最高总票房", "0"));
		} catch (Exception ignored) {
		}
	}

	private void 保存生涯记录() {
		历史最高单场 = Math.max(历史最高单场, 最高单场票房);
		历史最高总票房 = Math.max(历史最高总票房, 本局总票房);
		try {
			Files.createDirectories(生涯档案路径.getParent());
			List<String> 行 = List.of(
					"最高单场=" + 历史最高单场,
					"最高总票房=" + 历史最高总票房);
			Files.write(生涯档案路径, 行, StandardCharsets.UTF_8);
		} catch (IOException ignored) {
		}
	}
}
