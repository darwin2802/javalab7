package task_1_1;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class AbbrivationBuilder {

    public static String build(List<String> list) {
        // implement function body in order all tests to complete successfully
        if (list == null || list.isEmpty()) {
            return "";
        }

        return list.stream()
                // Фільтруємо null або порожні рядки
                .filter(s -> s != null && !s.trim().isEmpty())
                // Отримуємо перший символ, перетворюємо його на рядок у верхньому регістрі
                .map(s -> String.valueOf(s.trim().charAt(0)).toUpperCase())
                // Об'єднуємо символи в один рядок
                .collect(Collectors.joining());
    }

}