package view;

import model.SimSale;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;

final class SimSaleTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"№", "Дата", "ФИО", "Телефон", "Тариф", "Цена ₽", "Паспорт"};
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.uuuu");

    private List<SimSale> sales = List.of();
    private List<SimSale> journal = List.of();

    void setSales(List<SimSale> sales, List<SimSale> journal) {
        this.sales = List.copyOf(sales);
        this.journal = List.copyOf(journal);
        fireTableDataChanged();
    }

    @Override public int getRowCount() { return sales.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int column) { return COLUMNS[column]; }
    @Override public boolean isCellEditable(int row, int column) { return false; }

    @Override
    public Object getValueAt(int row, int column) {
        SimSale sale = sales.get(row);
        return switch (column) {
            case 0 -> journal.indexOf(sale) + 1;
            case 1 -> DATE_FORMAT.format(sale.date());
            case 2 -> sale.fullName();
            case 3 -> sale.phone();
            case 4 -> sale.tariff();
            case 5 -> sale.price();
            case 6 -> sale.passportSeries() + " " + sale.passportNumber();
            default -> throw new IndexOutOfBoundsException(column);
        };
    }
}
