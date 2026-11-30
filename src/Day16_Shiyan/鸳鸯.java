public class 鸳鸯 extends 鸟 implements 马戏团专属 {

	public 鸳鸯(String 名称, String 性别) {
		super(名称, 性别, 220);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				鸳鸯常成对活动，羽毛鲜艳，喜欢在安静的水面上游弋。
				在马戏团里，鸳鸯可以表演水上芭蕾和双人游弋。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}

	@Override
	public 表演结果 单独表演() {
		return 表演结果.单人(get宠物名称() + "在水面上划出一圈漂亮的波纹！", 60);
	}

	@Override
	public 表演结果 合作表演(马戏团专属 合作者) {
		int 发起者增量 = 100;
		int 合作者增量 = 100;
		String 描述 = "鸳鸯和伙伴表演水上双人舞，姿态优美！";
		if (合作者 instanceof 鸳鸯 另一只鸳鸯) {
			if (!get性别().equals(另一只鸳鸯.get性别())) {
				发起者增量 += 150;
				合作者增量 += 150;
				描述 = "一雄一雌的鸳鸯结成伴侣，水上双人舞获得额外观众祝福！";
			} else {
				发起者增量 += 100;
				合作者增量 += 100;
				描述 = "两只同性鸳鸯也能配合，但异性成双的羁绊更受观众喜爱。";
			}
		}
		return 表演结果.双人(描述, 发起者增量, 合作者增量);
	}
}
