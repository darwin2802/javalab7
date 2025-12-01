package task_2_1;

import java.util.List;
import java.util.stream.Collectors;

public class DeveloperService {

    public static List<String> getLanguages(List<Developer> team) {
        return team.stream()
                // flatMap для згладжування Set<String> з кожного розробника в єдиний потік String
                .flatMap(developer -> developer.getLanguages().stream())
                // Забезпечуємо унікальність
                .distinct()
                .collect(Collectors.toList());
    }
}