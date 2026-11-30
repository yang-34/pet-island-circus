public class 变色龙 extends 爬行动物 {

	public 变色龙(String 名称, String 性别) {
		super(名称, 性别, 260);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				变色龙可以根据环境和情绪改变体色，两只眼睛还能独立转动。
				它没有参加马戏团训练，更喜欢待在枝叶间安静地观察。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}
}
