package fun.qvxnt.cinemaroulette.someRandomShit;

import java.util.HashMap;
import java.util.Map;

public class CountryData {
    public static final Map<String, Integer> COUNTRIES = new HashMap<>();
    public static final Map<Integer, String> COUNTRIES_REVERSED = new HashMap<>();

    static {
        COUNTRIES.put("США", 1);
        COUNTRIES.put("Франция", 3);
        COUNTRIES.put("Великобритания", 5);
        COUNTRIES.put("Германия", 9);
        COUNTRIES.put("Италия", 10);
        COUNTRIES.put("Испания", 8);
        COUNTRIES.put("Канада", 14);
        COUNTRIES.put("Япония", 16);
        COUNTRIES.put("Россия", 34);
        COUNTRIES.put("СССР", 33);
        COUNTRIES.put("Китай", 21);
        COUNTRIES.put("Индия", 7);
        COUNTRIES.put("Австралия", 13);
        COUNTRIES.put("Мексика", 15);
        COUNTRIES.put("Аргентина", 24);
        COUNTRIES.put("Бразилия", 30);
        COUNTRIES.put("Швеция", 6);
        COUNTRIES.put("Дания", 17);
        COUNTRIES.put("Норвегия", 22);
        COUNTRIES.put("Финляндия", 25);
        COUNTRIES.put("Польша", 4);
        COUNTRIES.put("Чехия", 18);
        COUNTRIES.put("Венгрия", 48);
        COUNTRIES.put("Турция", 44);
        COUNTRIES.put("Иран", 59);
        COUNTRIES.put("Израиль", 42);
        COUNTRIES.put("ЮАР", 39);
        COUNTRIES.put("Новая Зеландия", 29);
        COUNTRIES.put("Южная Корея", 49);
        COUNTRIES.put("Гонконг", 11);
        COUNTRIES.put("Тайвань", 28);
        COUNTRIES.put("Бельгия", 45);
        COUNTRIES.put("Нидерланды", 23);
        COUNTRIES.put("Австрия", 27);
        COUNTRIES.put("Швейцария", 2);
        COUNTRIES.put("Ирландия", 19);

        COUNTRIES_REVERSED.put(1, "США");
        COUNTRIES_REVERSED.put(3, "Франция");
        COUNTRIES_REVERSED.put(5, "Великобритания");
        COUNTRIES_REVERSED.put(9, "Германия");
        COUNTRIES_REVERSED.put(10, "Италия");
        COUNTRIES_REVERSED.put(8, "Испания");
        COUNTRIES_REVERSED.put(14, "Канада");
        COUNTRIES_REVERSED.put(16, "Япония");
        COUNTRIES_REVERSED.put(34, "Россия");
        COUNTRIES_REVERSED.put(33, "СССР");
        COUNTRIES_REVERSED.put(21, "Китай");
        COUNTRIES_REVERSED.put(7, "Индия");
        COUNTRIES_REVERSED.put(13, "Австралия");
        COUNTRIES_REVERSED.put(15, "Мексика");
        COUNTRIES_REVERSED.put(24, "Аргентина");
        COUNTRIES_REVERSED.put(30, "Бразилия");
        COUNTRIES_REVERSED.put(6, "Швеция");
        COUNTRIES_REVERSED.put(17, "Дания");
        COUNTRIES_REVERSED.put(22, "Норвегия");
        COUNTRIES_REVERSED.put(25, "Финляндия");
        COUNTRIES_REVERSED.put(4, "Польша");
        COUNTRIES_REVERSED.put(18, "Чехия");
        COUNTRIES_REVERSED.put(48, "Венгрия");
        COUNTRIES_REVERSED.put(44, "Турция");
        COUNTRIES_REVERSED.put(59, "Иран");
        COUNTRIES_REVERSED.put(42, "Израиль");
        COUNTRIES_REVERSED.put(39, "ЮАР");
        COUNTRIES_REVERSED.put(29, "Новая Зеландия");
        COUNTRIES_REVERSED.put(49, "Южная Корея");
        COUNTRIES_REVERSED.put(11, "Гонконг");
        COUNTRIES_REVERSED.put(28, "Тайвань");
        COUNTRIES_REVERSED.put(45, "Бельгия");
        COUNTRIES_REVERSED.put(23, "Нидерланды");
        COUNTRIES_REVERSED.put(27, "Австрия");
        COUNTRIES_REVERSED.put(2, "Швейцария");
        COUNTRIES_REVERSED.put(19, "Ирландия");
    }
}
