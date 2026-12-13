import model.SimSale;
import model.SimShopModel;
import model.Validators;

import java.util.List;

/**
 * Самопроверка без JUnit и внешних библиотек.
 * Запускать с включёнными assertions: java -ea SimShopModelTest
 */
public class SimShopModelTest {
    public static void main(String[] args) {
        testValidators();
        testDateRegistration();

        SimShopModel model = new SimShopModel();
        List<SimSale> all = model.filtered("Все", "");

        check(all.size() == 12, "Всего должно быть 12 записей");
        check(model.revenue(all) == 9000, "Выручка должна быть 9000");
        check(model.average(all).equals("750.00"), "Средний чек должен быть 750.00");
        check(model.countPeriod(all, "День") == 4, "День должен быть 4");
        check(model.countPeriod(all, "Неделя") == 8, "Неделя должна быть 8");
        check(model.countPeriod(all, "Месяц") == 6, "Месяц должен быть 6");
        check(model.countPeriod(all, "Год") == 11, "Год должен быть 11");
        check(model.uniqueClients(all) == 9, "Уникальных клиентов должно быть 9");
        check(model.top3(all).equals(List.of(
                "Безлим — 4", "Оптимум — 3", "Старт — 3"
        )), "Топ-3 не совпал");

        List<SimSale> anna = model.filtered("Все", "анна");
        check(anna.size() == 2, "Фильтр анна должен вернуть 2 записи");
        check(model.revenue(anna) == 2400, "Выручка по анна должна быть 2400");
        check(model.average(anna).equals("1200.00"), "Средний чек анна должен быть 1200.00");
        check(model.uniqueClients(anna) == 1, "У Анны должен быть 1 уникальный клиент");

        List<SimSale> empty = model.filtered("Все", "яяяя");
        check(empty.isEmpty(), "Пустой фильтр должен вернуть 0 записей");
        check(model.revenue(empty) == 0, "Выручка пустой выборки должна быть 0");
        check(model.average(empty).equals("—"), "Средний чек пустой выборки должен быть прочерком");
        check(model.countPeriod(empty, "День") == 0, "Период пустой выборки должен быть 0");

        String success = model.tryAdd(
                "Егор Орлов", "4517", "012345", "450-010",
                "+79812223344", "03.12.2026", "Оптимум"
        );
        check(success == null, "Корректная запись должна добавиться");
        List<SimSale> afterAdd = model.filtered("Все", "");
        check(afterAdd.size() == 13, "После добавления должно быть 13 записей");
        check(model.revenue(afterAdd) == 9500, "После добавления выручка должна быть 9500");
        check(model.average(afterAdd).equals("730.77"), "После добавления средний чек должен быть 730.77");
        check(model.countPeriod(afterAdd, "День") == 5, "После добавления за день должно быть 5");

        String duplicate = model.tryAdd(
                "Егор Орлов", "4517", "012345", "450-010",
                "+79121234567", "03.12.2026", "Оптимум"
        );
        check(duplicate != null && duplicate.contains("Телефон"),
                "Дубликат телефона должен быть отклонён");
        check(model.allSales().size() == 13, "Дубликат не должен менять журнал");

        System.out.println("Все проверки пройдены.");
    }

    private static void testValidators() {
        check(Validators.isValidFullName("Анна Смирнова"), "Корректное ФИО");
        check(!Validators.isValidFullName("Анна1"), "ФИО с цифрой отклоняется");
        check(Validators.isValidPassportSeries("4512"), "Серия из 4 цифр");
        check(!Validators.isValidPassportSeries("451"), "Короткая серия отклоняется");
        check(Validators.isValidPassportNumber("012345"), "Номер из 6 цифр");
        check(!Validators.isValidPassportNumber("12345"), "Короткий номер отклоняется");
        check(Validators.isValidDepartmentCode("450-001"), "Код с дефисом");
        check(!Validators.isValidDepartmentCode("450001"), "Код без дефиса отклоняется");
        check(Validators.isValidPhone("+79121234567"), "Телефон с +7");
        check(!Validators.isValidPhone("89121234567"), "Телефон без +7 отклоняется");
        check(!Validators.isValidPhone("+7912123456"), "Короткий телефон отклоняется");
        check(Validators.isValidDate("03.12.2026"), "Существующая дата");
        check(!Validators.isValidDate("2026-12-03"), "Неверный формат даты");
        check(!Validators.isValidDate("32.12.2026"), "Несуществующая дата");
        check(!Validators.isValidDate(null), "Дата обязательна");
        check(!Validators.isValidDate("3.12.2026"), "День из одной цифры");
        check(!Validators.isValidDate("03.12.+12026"), "Год со знаком и пятью цифрами");
        check(!Validators.isValidDate("03.12.0000"), "Нулевой год");
        check(!Validators.isValidDate("29.02.2026"), "Февраль невисокосного года");
        check(Validators.isValidDate("29.02.2024"), "Високосная дата");
        check(Validators.isValidDate("01.01.0001"), "Первый допустимый год");
        check(Validators.isValidDate("31.12.9999"), "Последний допустимый год");
    }

    private static void testDateRegistration() {
        SimShopModel model = new SimShopModel();
        for (String date : List.of("03.12.+12026", "03.12.0000", "29.02.2026")) {
            String error = model.tryAdd("Егор Орлов", "4517", "012345", "450-010",
                    "+79812223344", date, "Старт");
            check(error != null && error.contains("Дата оформления"), "Ошибка даты " + date);
            check(model.allSales().size() == 12, "Неверная дата не меняет журнал");
        }
        String success = model.tryAdd("Егор Орлов", "4517", "012345", "450-010",
                "+79812223344", "29.02.2024", "Старт");
        check(success == null && model.allSales().size() == 13, "Високосная дата сохраняется");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
