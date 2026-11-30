public class 猫 extends 哺乳动物 {

	public 猫(String 名称, String 性别) {
		super(名称, 性别, 160);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				猫喜欢晒太阳和观察周围，性格独立，动作轻盈。
				它没有参加马戏团训练，更适合在观赏区悠闲地卖萌。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}
}
