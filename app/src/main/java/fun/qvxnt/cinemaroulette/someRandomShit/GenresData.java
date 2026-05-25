package fun.qvxnt.cinemaroulette.someRandomShit;

import java.util.HashMap;
import java.util.Map;

public class GenresData {
    public static final Map<String, Integer> GENRES = new HashMap<>();

    static {
        GENRES.put("Триллер", 1);
        GENRES.put("Драма", 2);
        GENRES.put("Криминал", 3);
        GENRES.put("Мелодрама", 4);
        GENRES.put("Детектив", 5);
        GENRES.put("Фантастика", 6);
        GENRES.put("Приключения", 7);
        GENRES.put("Вестерн", 10);
        GENRES.put("Боевик", 11);
        GENRES.put("Фэнтези", 12);
        GENRES.put("Комедия", 13);
        GENRES.put("Военный", 14);
        GENRES.put("История", 15);
        GENRES.put("Музыка", 16);
        GENRES.put("Ужасы", 17);
        GENRES.put("Мультфильм", 18);
        GENRES.put("Семейный", 19);
        GENRES.put("Мюзикл", 20);
        GENRES.put("Спорт", 21);
        GENRES.put("Документальный", 22);
    }
}
