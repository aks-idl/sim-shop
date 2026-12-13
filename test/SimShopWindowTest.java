import model.SimSale;
import model.SimShopModel;
import view.SimShopWindow;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class SimShopWindowTest {
    private static final String[] VALID = {
            "Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"
    };
    private static int assertions;

    public static void main(String[] args) throws Exception {
        Path screenshots = args.length == 0 ? null : Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(() -> {
            SimShopWindow window = Main.createWindow(new SimShopModel());
            try {
                window.setVisible(true);
                checkWindow(window, screenshots);
                checkStub();
            } finally {
                window.dispose();
            }
        });
        System.out.println("Проверки Swing и MVP пройдены: " + assertions);
    }

    private static void checkWindow(SimShopWindow window, Path screenshots) {
        JTable table = find(window, "journal", JTable.class);
        JTextField name = find(window, "filterName", JTextField.class);
        check(table.getRowCount(), 12, "Стартовые строки");
        check(table.getColumnCount(), 7, "Столбцы журнала");
        check(table.isCellEditable(0, 0), false, "Модель только для чтения");
        check(table.editCellAt(0, 2), false, "Таблица не открывает редактор");
        check(table.getValueAt(0, 1), "03.12.2026", "Дата в журнале");
        check(table.getValueAt(0, 6), "4512 123456", "Паспорт в журнале");
        checkStatus(window, 12, 12, "9000", "750.00", 9);
        checkTop(window, "Безлим — 4", "Оптимум — 3", "Старт — 3");
        check(label(window, "tariffRevenue"), "3600 ₽", "Стартовая выручка по Безлиму");
        String[] periods = {"День", "Неделя", "Месяц", "Год"};
        int[] counts = {4, 8, 6, 11};
        for (int i = 0; i < periods.length; i++) {
            select(window, "statPeriod", periods[i]);
            check(label(window, "periodCount"), Integer.toString(counts[i]), periods[i]);
        }
        capture(window, screenshots, "01-no-filters.png");

        name.setText("анна");
        check(table.getRowCount(), 2, "Автофильтр при вводе");
        check(table.getValueAt(0, 0), 1, "Номер первой записи");
        check(table.getValueAt(1, 0), 9, "Номер второй записи");
        checkStatus(window, 2, 12, "2400", "1200.00", 1);
        checkTop(window, "Безлим — 1", "Премиум — 1");
        check(label(window, "periodCount"), "2", "Год с фильтром");
        check(label(window, "tariffRevenue"), "900 ₽", "Безлим с фильтром");
        capture(window, screenshots, "02-anna-filter.png");
        name.setText("АННА");
        check(table.getRowCount(), 2, "Поиск без учёта регистра");
        select(window, "statPeriod", "День");
        check(label(window, "periodCount"), "1", "Смена периода с фильтром");
        select(window, "statTariff", "Премиум");
        check(label(window, "tariffRevenue"), "1500 ₽", "Смена тарифа выручки с фильтром");
        select(window, "filterTariff", "Безлим");
        check(table.getRowCount(), 1, "Совместное действие двух фильтров");
        checkStatus(window, 1, 12, "900", "900.00", 1);
        check(label(window, "tariffRevenue"), "0 ₽", "Выбранный тариф вне выборки");
        checkTop(window, "Безлим — 1");

        name.setText("яяяя");
        check(table.getRowCount(), 0, "Пустая таблица");
        checkStatus(window, 0, 12, "0", "—", 0);
        check(label(window, "periodCount"), "0", "Пустой период");
        check(label(window, "tariffRevenue"), "0 ₽", "Пустая выручка");
        checkTop(window);
        name.setText("");
        check(table.getRowCount(), 4, "Автофильтр при удалении текста");
        select(window, "filterTariff", "Все");

        select(window, "formTariff", "Оптимум");
        fill(window);
        String[] invalid = {"Егор1", "451", "12345", "450010", "89812223344", "32.12.2026"};
        String[] fields = {"ФИО", "Серия паспорта", "Номер паспорта", "Код подразделения",
                "Телефон", "Дата оформления"};
        for (int i = 0; i < invalid.length; i++) {
            JTextField field = find(window, "form" + i, JTextField.class);
            field.setText(invalid[i]);
            clickAdd(window);
            check(label(window, "error").contains("«" + fields[i] + "»"), true, fields[i]);
            check(table.getRowCount(), 12, "Журнал после отклонения " + fields[i]);
            if (i == 5) {
                JLabel error = find(window, "error", JLabel.class);
                Color color = error.getForeground();
                check(color.getRed() > color.getGreen() * 2, true, "Сообщение красное");
            }
            field.setText(VALID[i]);
        }

        JTextField date = find(window, "form5", JTextField.class);
        for (String invalidDate : List.of("03.12.+12026", "03.12.0000")) {
            date.setText(invalidDate);
            clickAdd(window);
            check(label(window, "error").contains("«Дата оформления»"), true,
                    "Ошибка даты " + invalidDate);
            check(table.getRowCount(), 12, "Журнал после даты " + invalidDate);
            if (invalidDate.equals("03.12.+12026")) {
                capture(window, screenshots, "03-invalid-date.png");
            }
        }

        // Дубль проверяется во всём журнале даже при скрытой строке.
        name.setText("егор");
        fill(window);
        find(window, "form4", JTextField.class).setText("+79121234567");
        clickAdd(window);
        check(label(window, "error").contains("Телефон") &&
                label(window, "error").contains("уже есть"), true, "Повтор телефона вне выборки");
        checkStatus(window, 0, 12, "0", "—", 0);

        fill(window);
        clickAdd(window);
        check(label(window, "error").isBlank(), true, "Ошибка исчезает после успешной записи");
        check(table.getRowCount(), 1, "Новая запись в активной выборке");
        check(table.getValueAt(0, 0), 13, "Сквозной номер новой записи");
        check(table.getValueAt(0, 4), "Оптимум", "Тариф из формы");
        check(table.getValueAt(0, 5), 500, "Цена тарифа");
        checkStatus(window, 1, 13, "500", "500.00", 1);
        check(label(window, "periodCount"), "1", "Период обновился после добавления");
        checkTop(window, "Оптимум — 1");
        select(window, "statTariff", "Оптимум");
        check(label(window, "tariffRevenue"), "500 ₽", "Выручка нового тарифа");
        name.setText("");
        checkStatus(window, 13, 13, "9500", "730.77", 10);

        int startWidth = table.getWidth();
        int startHeight = table.getParent().getHeight();
        window.setSize(window.getWidth() + 100, window.getHeight() + 60);
        window.validate();
        check(table.getWidth() > startWidth, true, "Таблица растёт по ширине");
        check(table.getParent().getHeight() > startHeight, true, "Журнал растёт по высоте");
        window.setSize(window.getMinimumSize());
        window.validate();
        check(table.getParent().getHeight() > 0, true, "Журнал виден в минимальном окне");
        check(find(window, "statTariff", JComboBox.class).getWidth() > 0, true,
                "Комбобокс виден в минимальном окне");
    }

    private static void checkStub() {
        List<SimSale> sample = List.of(new SimSale(LocalDate.of(2026, 12, 3),
                "Егор Орлов", "4517", "012345", "450-010", "+79812223344", "Старт", 300));
        SimShopModel stub = new SimShopModel() {
            @Override public List<SimSale> filtered(String tariff, String query) { return sample; }
            @Override public List<SimSale> allSales() { return sample; }
        };
        SimShopWindow window = Main.createWindow(stub);
        try {
            window.setVisible(true);
            check(find(window, "journal", JTable.class).getRowCount(), 1, "Запуск с моделью-заглушкой");
            checkStatus(window, 1, 1, "300", "300.00", 1);
        } finally {
            window.dispose();
        }
    }

    private static void fill(SimShopWindow window) {
        for (int i = 0; i < VALID.length; i++) {
            find(window, "form" + i, JTextField.class).setText(VALID[i]);
        }
    }

    private static void clickAdd(SimShopWindow window) {
        find(window, "add", JButton.class).doClick(0);
    }

    private static void select(SimShopWindow window, String control, String value) {
        find(window, control, JComboBox.class).setSelectedItem(value);
    }

    private static String label(SimShopWindow window, String name) {
        return find(window, name, JLabel.class).getText();
    }

    private static void checkStatus(SimShopWindow window, int shown, int total,
                                    String revenue, String average, int unique) {
        check(label(window, "shown"), "Показано %d из %d записей".formatted(shown, total),
                "Счётчик фильтра");
        String averageText = average.equals("—") ? average : average + " ₽";
        check(label(window, "status"), "Записей: %d     Выручка: %s ₽     Средний чек: %s"
                .formatted(shown, revenue, averageText), "Строка состояния");
        check(label(window, "unique"), "Уникальных клиентов: " + unique, "Уникальные паспорта");
    }

    private static void checkTop(SimShopWindow window, String... expected) {
        ListModel<?> list = find(window, "top", JList.class).getModel();
        check(list.getSize(), expected.length, "Размер топ-3");
        for (int i = 0; i < expected.length; i++) {
            check(list.getElementAt(i), expected[i], "Строка топ-3 " + (i + 1));
        }
    }

    private static <T extends Component> T find(Container container, String name, Class<T> type) {
        Component result = findComponent(container, name);
        if (!type.isInstance(result)) {
            throw new AssertionError("Не найден элемент " + name);
        }
        return type.cast(result);
    }

    private static Component findComponent(Component component, String name) {
        if (name.equals(component.getName())) {
            return component;
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                Component result = findComponent(child, name);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private static void capture(SimShopWindow window, Path directory, String file) {
        if (directory == null) {
            return;
        }
        JRootPane content = window.getRootPane();
        window.validate();
        BufferedImage image = new BufferedImage(content.getWidth() * 2, content.getHeight() * 2,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.scale(2, 2);
            content.printAll(graphics);
            ImageIO.write(image, "png", directory.resolve(file).toFile());
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        } finally {
            graphics.dispose();
        }
    }

    private static void check(Object actual, Object expected, String description) {
        assertions++;
        if (!Objects.equals(actual, expected)) {
            throw new AssertionError(description + ". Ожидалось: " + expected + ". Получено: " + actual);
        }
    }
}
