public class 马 extends 哺乳动物 implements 马戏团专属 {

	public 马(String 名称, String 性别) {
		super(名称, 性别, 180);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				马善于奔跑，听觉和嗅觉灵敏，能记住熟悉的路线和声音。
				在马戏团里，马可以完成绕场奔跑、盛装舞步和骑乘配合。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}

	@Override
	public 表演结果 单独表演() {
		return 表演结果.单人(get宠物名称() + "绕场奔跑，鬃毛随风飘扬！", 70);
	}

	@Override
	public 表演结果 合作表演(马戏团专属 合作者) {
		return 表演结果.双人("马和伙伴完成骑乘配合，观众欢呼不断！", 100, 100);
	}
}
