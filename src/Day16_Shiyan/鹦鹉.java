public class 鹦鹉 extends 鸟 implements 马戏团专属 {

	public 鹦鹉(String 名称, String 性别) {
		super(名称, 性别, 230);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				鹦鹉羽毛色彩丰富，善于模仿声音，还能完成简单的道具互动。
				在马戏团里，鹦鹉可以表演学舌、叼旗和飞旋。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}

	@Override
	public 表演结果 单独表演() {
		return 表演结果.单人(get宠物名称() + "展开彩色翅膀，绕场飞旋一圈！", 55);
	}

	@Override
	public 表演结果 合作表演(马戏团专属 合作者) {
		return 表演结果.双人("鹦鹉和伙伴一递一接，完成空中叼旗表演！", 100, 100);
	}
}
