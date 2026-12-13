package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Бизнес-логика приложения «Салон связи».
 * Здесь находятся журнал, проверка добавления, фильтрация и аналитика.
 * Класс не зависит от Swing.
 */
public class SimShopModel {
    private static final LocalDate REFERENCE_DATE = LocalDate.of(2026, 12, 3);
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu");

    private static final Map<String, Integer> TARIFF_PRICES = Map.of(
            "Старт", 300,
            "Оптимум", 500,
            "Безлим", 900,
            "Премиум", 1500
    );

    private final List<SimSale> sales = new ArrayList<>();

    public SimShopModel() {
        loadInitialData();
    }

    private void loadInitialData() {
        addInitial("03.12.2026", "Анна Смирнова", "4512", "123456", "450-001", "+79121234567", "Безлим");
        addInitial("03.12.2026", "Иван Петров", "4512", "234567", "450-002", "+79121234568", "Старт");
        addInitial("03.12.2026", "Ольга Иванова", "4513", "345678", "450-003", "+79031112233", "Оптимум");
        addInitial("01.12.2026", "Пётр Соколов", "4513", "456789", "450-004", "+79031112234", "Премиум");
        addInitial("28.11.2026", "Мария Лебедева", "4514", "567890", "450-005", "+79129998877", "Безлим");
        addInitial("27.11.2026", "Дмитрий Ким", "4514", "678901", "450-006", "+79035556677", "Старт");
        addInitial("20.11.2026", "Сергей Волков", "4515", "789012", "450-007", "+79261112233", "Оптимум");
        addInitial("15.10.2026", "Елена Морозова", "4515", "890123", "450-008", "+79261112234", "Безлим");
        addInitial("05.03.2026", "Анна Смирнова", "4512", "123456", "450-001", "+79121234569", "Премиум");
        addInitial("12.12.2025", "Иван Петров", "4512", "234567", "450-002", "+79121234570", "Старт");
        addInitial("02.12.2026", "Артём Новиков", "4516", "901234", "450-009", "+79811112233", "Оптимум");
        addInitial("03.12.2026", "Артём Новиков", "4516", "901234", "450-009", "+79811112234", "Безлим");
    }

    private void addInitial(String date, String fullName, String series, String number,
                            String code, String phone, String tariff) {
        sales.add(new SimSale(
                LocalDate.parse(date, DATE_FORMAT),
                fullName, series, number, code, phone, tariff,
                TARIFF_PRICES.get(tariff)
        ));
    }

    /**
     * Возвращает записи, подходящие под оба фильтра.
     * Пустое ФИО и тариф «Все» означают отсутствие соответствующего фильтра.
     */
    public List<SimSale> filtered(String tariff, String nameQuery) {
        String normalizedTariff = tariff == null ? "Все" : tariff;
        String normalizedName = nameQuery == null
                ? ""
                : nameQuery.trim().toLowerCase(Locale.ROOT);

        return sales.stream()
                .filter(sale -> normalizedTariff.equals("Все")
                        || normalizedTariff.equals(sale.tariff()))
                .filter(sale -> normalizedName.isEmpty()
                        || sale.fullName().toLowerCase(Locale.ROOT).contains(normalizedName))
                .toList();
    }

    /**
     * Добавляет запись. Возвращает null при успехе или сообщение
     * с названием поля при ошибке.
     * Повтор телефона в журнале запрещён.
     */
    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        if (!Validators.isValidFullName(fullName)) {
            return "Поле «ФИО» заполнено неверно";
        }
        if (!Validators.isValidPassportSeries(series)) {
            return "Поле «Серия паспорта» должно содержать 4 цифры";
        }
        if (!Validators.isValidPassportNumber(number)) {
            return "Поле «Номер паспорта» должно содержать 6 цифр";
        }
        if (!Validators.isValidDepartmentCode(code)) {
            return "Поле «Код подразделения» должно иметь формат 000-000";
        }
        if (!Validators.isValidPhone(phone)) {
            return "Поле «Телефон» должно начинаться с +7 и содержать 10 цифр после него";
        }
        if (!Validators.isValidDate(dateText)) {
            return "Поле «Дата оформления» должно содержать существующую дату в формате ДД.ММ.ГГГГ";
        }
        if (tariff == null || !TARIFF_PRICES.containsKey(tariff)) {
            return "Поле «Тариф» заполнено неверно";
        }
        if (sales.stream().anyMatch(sale -> sale.phone().equals(phone))) {
            return "Поле «Телефон»: такой номер уже есть в журнале";
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText, DATE_FORMAT);
        } catch (DateTimeParseException exception) {
            // Защита на случай расхождения формата между проверкой и разбором.
            return "Поле «Дата оформления» заполнено неверно";
        }

        sales.add(new SimSale(date, fullName, series, number, code, phone,
                tariff, TARIFF_PRICES.get(tariff)));
        return null;
    }

    public int countPeriod(List<SimSale> list, String period) {
        List<SimSale> safeList = safeList(list);
        return (int) safeList.stream()
                .filter(sale -> switch (period == null ? "" : period) {
                    case "День" -> sale.date().equals(REFERENCE_DATE);
                    case "Неделя" -> !sale.date().isBefore(LocalDate.of(2026, 11, 27))
                            && !sale.date().isAfter(REFERENCE_DATE);
                    case "Месяц" -> sale.date().getYear() == 2026
                            && sale.date().getMonthValue() == 12;
                    case "Год" -> sale.date().getYear() == 2026;
                    default -> false;
                })
                .count();
    }

    public int revenue(List<SimSale> list) {
        return safeList(list).stream().mapToInt(SimSale::price).sum();
    }

    public String average(List<SimSale> list) {
        List<SimSale> safeList = safeList(list);
        if (safeList.isEmpty()) {
            return "—";
        }
        double average = (double) revenue(safeList) / safeList.size();
        return String.format(Locale.ROOT, "%.2f", average);
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        if (tariff == null) {
            return 0;
        }
        return safeList(list).stream()
                .filter(sale -> sale.tariff().equals(tariff))
                .mapToInt(SimSale::price)
                .sum();
    }

    /**
     * Сортировка: количество по убыванию, при равенстве — тариф по алфавиту.
     */
    public List<String> top3(List<SimSale> list) {
        Map<String, Long> counts = new LinkedHashMap<>();
        safeList(list).forEach(sale ->
                counts.merge(sale.tariff(), 1L, Long::sum));

        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .map(entry -> entry.getKey() + " — " + entry.getValue())
                .toList();
    }

    /**
     * Уникальный клиент определяется парой серия паспорта + номер паспорта.
     */
    public int uniqueClients(List<SimSale> list) {
        return (int) safeList(list).stream()
                .map(sale -> sale.passportSeries() + ":" + sale.passportNumber())
                .distinct()
                .count();
    }

    /** Возвращает копию полного журнала; удобно для проверки и отладки. */
    public List<SimSale> allSales() {
        return List.copyOf(sales);
    }

    private List<SimSale> safeList(List<SimSale> list) {
        return list == null ? List.of() : list;
    }
}
