package view;

import model.SimSale;
import presenter.SimShopListener;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;
import java.util.function.Supplier;

public final class SimShopWindow extends JFrame implements SimShopView {
    private static final Color BACKGROUND = new Color(0xEEF2F6);
    private static final Color BORDER = new Color(0xB9C5D1);
    private static final Color TEXT = new Color(0x202B39);
    private static final Color MUTED = new Color(0x526378);
    private static final Color BLUE = new Color(0x2868A7);
    private static final Color ERROR = new Color(0xB42318);
    private static final String[] TARIFFS = {"Старт", "Оптимум", "Безлим", "Премиум"};
    private static final String[] FORM_LABELS = {
            "ФИО клиента", "Серия паспорта", "Номер паспорта", "Код подразделения",
            "Номер телефона", "Дата оформления"
    };

    private final JTextField[] form = new JTextField[FORM_LABELS.length];
    private final JComboBox<String> saleTariff = combo("formTariff", TARIFFS);
    private final JButton add = new JButton("Оформить");
    private final JTextField nameFilter = new JTextField(16);
    private final JComboBox<String> tariffFilter =
            combo("filterTariff", "Все", "Старт", "Оптимум", "Безлим", "Премиум");
    private final JComboBox<String> period = combo("statPeriod", "День", "Неделя", "Месяц", "Год");
    private final JComboBox<String> revenueTariff = combo("statTariff", TARIFFS);

    private final JLabel error = label(" ");
    private final JLabel shown = label("");
    private final JLabel status = label("");
    private final JLabel unique = label("");
    private final JLabel periodCount = metric();
    private final JLabel tariffRevenue = metric();
    private final DefaultListModel<String> topEntries = new DefaultListModel<>();
    private final SimSaleTableModel tableModel = new SimSaleTableModel();
    private final Supplier<List<SimSale>> journal;

    public SimShopWindow(Supplier<List<SimSale>> journal) {
        super("Салон связи — оформление SIM-карт");
        this.journal = journal;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 690));

        period.setSelectedItem("Год");
        revenueTariff.setSelectedItem("Безлим");
        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBorder(new EmptyBorder(10, 12, 10, 12));
        root.setBackground(BACKGROUND);
        root.add(stack(registrationPanel(), filterPanel()), BorderLayout.NORTH);
        root.add(journalPanel(), BorderLayout.CENTER);
        root.add(stack(statisticsPanel(), statusPanel()), BorderLayout.SOUTH);
        setContentPane(root);
        setSize(1160, 780);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(add);
    }

    public void bind(SimShopListener listener) {
        add.addActionListener(event -> listener.onAdd());
        tariffFilter.addActionListener(event -> listener.onFilterChanged());
        period.addActionListener(event -> listener.onPeriodChanged());
        revenueTariff.addActionListener(event -> listener.onStatTariffChanged());
        nameFilter.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { listener.onFilterChanged(); }
            @Override public void removeUpdate(DocumentEvent event) { listener.onFilterChanged(); }
            @Override public void changedUpdate(DocumentEvent event) { listener.onFilterChanged(); }
        });
    }

    private JPanel registrationPanel() {
        JPanel panel = card("Новое оформление");
        JPanel rows = new JPanel(new GridLayout(2, 1, 0, 8));
        rows.setOpaque(false);
        JPanel first = new JPanel(new GridLayout(1, 4, 12, 0));
        JPanel second = new JPanel(new GridLayout(1, 4, 12, 0));
        first.setOpaque(false);
        second.setOpaque(false);
        for (int i = 0; i < form.length; i++) {
            JTextField field = new JTextField();
            field.setName("form" + i);
            form[i] = field;
            (i < 4 ? first : second).add(labeled(FORM_LABELS[i], field));
        }
        second.add(labeled("Тариф", saleTariff));
        add.setName("add");
        add.setBackground(BLUE);
        add.setForeground(Color.WHITE);
        add.setOpaque(true);
        add.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BLUE.darker()), new EmptyBorder(5, 10, 5, 10)));
        add.setFont(add.getFont().deriveFont(Font.BOLD));
        JPanel action = new JPanel(new BorderLayout());
        action.setOpaque(false);
        action.add(add, BorderLayout.SOUTH);
        second.add(action);

        rows.add(first);
        rows.add(second);
        panel.add(rows, BorderLayout.CENTER);
        error.setName("error");
        error.setForeground(ERROR);
        panel.add(error, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel filterPanel() {
        JPanel panel = card(null);
        nameFilter.setName("filterName");
        JPanel controls = new JPanel(new GridLayout(1, 2, 12, 0));
        controls.setOpaque(false);
        controls.add(labeled("Тариф", tariffFilter));
        controls.add(labeled("ФИО содержит", nameFilter));
        panel.add(controls, BorderLayout.WEST);
        shown.setName("shown");
        shown.setHorizontalAlignment(SwingConstants.RIGHT);
        shown.setFont(shown.getFont().deriveFont(Font.BOLD));
        panel.add(shown, BorderLayout.CENTER);
        return panel;
    }

    private JPanel journalPanel() {
        JPanel panel = card("Журнал оформлений (только чтение)");
        JTable table = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component cell = super.prepareRenderer(renderer, row, column);
                if (!isCellSelected(row, column)) {
                    cell.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF5F8FB));
                    cell.setForeground(TEXT);
                }
                return cell;
            }
        };
        table.setName("journal");
        table.setRowHeight(25);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setGridColor(BACKGROUND);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setBackground(new Color(0xE2E9F0));
        header.setForeground(TEXT);
        header.setFont(table.getFont().deriveFont(Font.BOLD));
        header.setBorder(new EmptyBorder(5, 6, 5, 6));
        table.getTableHeader().setDefaultRenderer(header);
        int[] widths = {40, 100, 235, 155, 110, 75, 135};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel statisticsPanel() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.setOpaque(false);
        cards.add(metricPanel("Оформлено за период", "Период", period, periodCount,
                "номеров за выбранный период", "periodCount"));
        cards.add(metricPanel("Выручка по тарифу", "Тариф", revenueTariff, tariffRevenue,
                "выручка по выбранному тарифу", "tariffRevenue"));

        JPanel top = card("Топ-3 тарифа");
        JList<String> ranking = new JList<>(topEntries);
        ranking.setName("top");
        ranking.setFocusable(false);
        ranking.setFixedCellHeight(25);
        ranking.setSelectionModel(new DefaultListSelectionModel() {
            @Override public void setSelectionInterval(int first, int last) {}
        });
        top.add(ranking, BorderLayout.CENTER);
        cards.add(top);
        return cards;
    }

    private static JPanel metricPanel(String title, String controlTitle, JComboBox<String> control,
                                      JLabel value, String caption, String name) {
        JPanel panel = card(null);
        panel.add(stack(heading(title), labeled(controlTitle, control)), BorderLayout.NORTH);
        value.setName(name);
        value.setBorder(new EmptyBorder(2, 0, 2, 0));
        panel.add(value, BorderLayout.CENTER);
        JLabel text = label(caption);
        text.setForeground(MUTED);
        text.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(text, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel statusPanel() {
        JPanel panel = card(null);
        panel.setBackground(new Color(0xE2E9F0));
        status.setName("status");
        status.setFont(status.getFont().deriveFont(Font.BOLD));
        unique.setName("unique");
        unique.setForeground(MUTED);
        panel.add(status, BorderLayout.WEST);
        panel.add(unique, BorderLayout.EAST);
        return panel;
    }

    private static JPanel card(String title) {
        JPanel panel = new JPanel(new BorderLayout(8, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(8, 11, 8, 11)));
        if (title != null) {
            panel.add(heading(title), BorderLayout.NORTH);
        }
        return panel;
    }

    private static JPanel stack(JComponent first, JComponent second) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.add(first, BorderLayout.NORTH);
        panel.add(second, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel labeled(String title, JComponent control) {
        JPanel panel = new JPanel(new BorderLayout(0, 3));
        panel.setOpaque(false);
        JLabel caption = label(title);
        caption.setForeground(MUTED);
        caption.setLabelFor(control);
        panel.add(caption, BorderLayout.NORTH);
        panel.add(control, BorderLayout.CENTER);
        return panel;
    }

    private static JComboBox<String> combo(String name, String... options) {
        JComboBox<String> box = new JComboBox<>(options);
        box.setName(name);
        return box;
    }

    private static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        return label;
    }

    private static JLabel heading(String text) {
        JLabel label = label(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));
        return label;
    }

    private static JLabel metric() {
        JLabel label = label("0");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setForeground(BLUE);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 32f));
        return label;
    }

    @Override
    public String[] formValues() {
        String[] values = new String[form.length];
        for (int i = 0; i < form.length; i++) {
            values[i] = form[i].getText();
        }
        return values;
    }

    public String formTariff() { return (String) saleTariff.getSelectedItem(); }
    @Override public String filterTariff() { return (String) tariffFilter.getSelectedItem(); }
    @Override public String filterName() { return nameFilter.getText(); }
    @Override public String statPeriod() { return (String) period.getSelectedItem(); }
    @Override public String statTariff() { return (String) revenueTariff.getSelectedItem(); }

    @Override public void showTable(List<SimSale> list) { tableModel.setSales(list, journal.get()); }

    @Override
    public void showStatus(int shown, int total, int revenue, String average) {
        this.shown.setText("Показано %d из %d записей".formatted(shown, total));
        String averageText = average.equals("—") ? average : average + " ₽";
        status.setText("Записей: %d     Выручка: %d ₽     Средний чек: %s"
                .formatted(shown, revenue, averageText));
    }

    @Override public void showPeriodCount(int n) { periodCount.setText(Integer.toString(n)); }
    @Override public void showTariffRevenue(int sum) { tariffRevenue.setText(sum + " ₽"); }

    @Override
    public void showTop3(List<String> lines) {
        topEntries.clear();
        topEntries.addAll(lines);
    }

    @Override public void showUnique(int n) { unique.setText("Уникальных клиентов: " + n); }
    @Override public void showError(String message) { error.setText(message); }
    @Override public void clearError() { error.setText(" "); }
}
