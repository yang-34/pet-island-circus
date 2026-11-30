public class 八哥 extends 鸟 implements 马戏团专属 {

	public 八哥(String 名称, String 性别) {
		super(名称, 性别, 210);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				八哥聪明机灵，经过训练可以模仿简单的人声和口哨。
				在马戏团里，八哥可以表演报幕和模仿秀。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}

	@Override
	public 表演结果 单独表演() {
		return 表演结果.单人(get宠物名称() + "清脆地喊出“欢迎光临”，观众笑成一片！", 50);
	}

	@Override
	public 表演结果 合作表演(马戏团专属 合作者) {
		return 表演结果.双人("八哥和伙伴一唱一和，完成了一场模仿秀！", 100, 100);
	}
}
