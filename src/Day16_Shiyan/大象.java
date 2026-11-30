public class 大象 extends 哺乳动物 implements 马戏团专属 {

	public 大象(String 名称, String 性别) {
		super(名称, 性别, 300);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				大象是陆地上体型最大的哺乳动物之一，记忆力强，象鼻灵活有力。
				在马戏团里，大象可以表演卷物、画画和搭建象鼻拱门。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}

	@Override
	public 表演结果 单独表演() {
		return 表演结果.单人(get宠物名称() + "用鼻子卷起画笔，画出一朵花！", 80);
	}

	@Override
	public 表演结果 合作表演(马戏团专属 合作者) {
		return 表演结果.双人("大象和伙伴搭起象鼻拱门，场面十分壮观！", 100, 100);
	}
}
