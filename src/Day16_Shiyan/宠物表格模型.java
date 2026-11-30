import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

/**
 * Swing 图鉴表格模型，只读取宠物领域对象，不修改业务状态。
 */
public class 宠物表格模型 extends AbstractTableModel {
	private static final long serialVersionUID = 1L;
	private static final String[] 列名 = { "编号", "名称", "类型", "性别", "魅力", "体力", "定位" };

	private List<宠物> 数据 = new ArrayList<>();

	public void 设置宠物列表(List<宠物> 列表) {
		数据 = new ArrayList<>(列表);
		fireTableDataChanged();
	}

	public 宠物 get宠物At(int row) {
		return 数据.get(row);
	}

	@Override
	public int getRowCount() {
		return 数据.size();
	}

	@Override
	public int getColumnCount() {
		return 列名.length;
	}

	@Override
	public String getColumnName(int column) {
		return 列名[column];
	}

	@Override
	public Class<?> getColumnClass(int column) {
		return switch (column) {
			case 0, 4, 5 -> Integer.class;
			default -> String.class;
		};
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		宠物 宠物 = 数据.get(rowIndex);
		return switch (columnIndex) {
			case 0 -> 宠物.get编号();
			case 1 -> 宠物.get宠物名称();
			case 2 -> 宠物.get宠物类型();
			case 3 -> 宠物.get性别();
			case 4 -> 宠物.get魅力值();
			case 5 -> 宠物.get体力();
			case 6 -> 宠物 instanceof 马戏团专属 ? "表演" : "观赏";
			default -> "";
		};
	}
}
