public class 海豚 extends 哺乳动物 implements 马戏团专属 {

	public 海豚(String 名称, String 性别) {
		super(名称, 性别, 280);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				海豚是聪明的水生哺乳动物，擅长用回声定位，喜欢和同伴一起跃出水面。
				在马戏团里，海豚可以表演顶球、钻圈和同步跳跃。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}

	@Override
	public 表演结果 单独表演() {
		return 表演结果.单人(get宠物名称() + "跃出水面，稳稳顶中彩球！", 80);
	}

	@Override
	public 表演结果 合作表演(马戏团专属 合作者) {
		return 表演结果.双人("海豚和伙伴同步跃出水面，划出两道漂亮弧线！", 100, 100);
	}
}
