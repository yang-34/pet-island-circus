public class 兔子 extends 哺乳动物 {

	public 兔子(String 名称, String 性别) {
		super(名称, 性别, 90);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				兔子耳朵长、动作快，喜欢吃胡萝卜和苜蓿。
				它没有参加马戏团训练，但凭借可爱的外表成为观赏区的明星。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}
}
