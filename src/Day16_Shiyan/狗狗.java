public class 狗狗 extends 哺乳动物 implements 马戏团专属 {

	public 狗狗(String 名称, String 性别) {
		super(名称, 性别, 150);
	}

	@Override
	public String 介绍() {
		return """
				我叫%s，是一只活泼的%s%s。
				狗狗是人类最忠诚的伙伴之一，嗅觉灵敏、服从性强，喜欢和主人一起奔跑、接飞盘。
				经过训练，狗狗可以完成跳圈、握手、寻物等表演。
				""".formatted(get宠物名称(), get性别(), get宠物类型());
	}

	@Override
	public 表演结果 单独表演() {
		return 表演结果.单人(get宠物名称() + "飞快地钻过火圈，尾巴摇得像小风扇！", 60);
	}

	@Override
	public 表演结果 合作表演(马戏团专属 合作者) {
		return 表演结果.双人("狗狗和伙伴完成接力跳跃，配合天衣无缝！", 100, 100);
	}
}
