package ru.ssau.city_guide.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.city_guide.model.Sight;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class SightRepositoryTest {

    @Autowired
    private SightRepository sightRepository;

    @Test
    public void testFindSightsInRadius() {
        // Очищаем БД
        sightRepository.deleteAll();

        // Добавляем тестовые данные
        Sight s1 = new Sight();
        s1.setName("Близкая достопримечательность");
        s1.setCategory("Музеи");
        s1.setLatitude(53.2012);
        s1.setLongitude(50.0995);
        sightRepository.save(s1);

        Sight s2 = new Sight();
        s2.setName("Далекая достопримечательность");
        s2.setCategory("Парки");
        // Эти координаты находятся на расстоянии более 10 км от (53.2, 50.1)
        s2.setLatitude(53.5012);
        s2.setLongitude(50.5995);
        sightRepository.save(s2);

        // Ищем в радиусе 10 км от (53.2012, 50.0995)
        List<SightDistanceProjection> result = sightRepository.findSightsInRadiusNative(53.2012, 50.0995, 10.0);

        // Должна найтись только близкая достопримечательность
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Близкая достопримечательность");
    }
}
