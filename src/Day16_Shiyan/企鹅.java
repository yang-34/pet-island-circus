public class 企鹅 extends 鸟 implements 马戏团专属 {

	public 企鹅(String 名称, String 性别) {
		super(名称, 性别, 240);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				企鹅不会飞，却是游泳和行走的高手，走路时摇摇摆摆十分可爱。
				在马戏团里，企鹅可以表演摇摆舞和滑行。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}

	@Override
	public 表演结果 单独表演() {
		return 表演结果.单人(get宠物名称() + "挺着白肚皮跳起摇摆舞，观众直呼可爱！", 65);
	}

	@Override
	public 表演结果 合作表演(马戏团专属 合作者) {
		return 表演结果.双人("企鹅和伙伴排成队列滑行，动作整齐划一！", 100, 100);
	}
}
