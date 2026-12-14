
package com.cgvsu.obj;

import com.cgvsu.math.AffineTransform;
import com.cgvsu.math.Vector3;
import com.cgvsu.model.Model;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AffineTransformIntegrationTest {

    private static final float EPS = 1e-5f;

    @Test
    void transformedModelCanBeSavedAndLoadedAgain() {

        String objContent =
                "v 0 0 0\n" +
                        "v 1 0 0\n" +
                        "v 0 1 0\n" +
                        "f 1 2 3\n";

        // Загрузка модели
        Model model = ObjReader.read(objContent);

        // Создание преобразования
        AffineTransform transform = new AffineTransform();

        // Перемещение
        transform.setTranslation(2, 3, 4);
        transform.apply(model);

        // Масштабирование
        transform.setTranslation(0, 0, 0);
        transform.setScale(2, 2, 2);
        transform.apply(model);

        // Сохранение
        String savedContent = ObjWriter.write(model, 6);

        // Повторная загрузка
        Model loadedModel = ObjReader.read(savedContent);

        // Проверка результата
        assertEquals(3, loadedModel.getVertices().size());
        assertEquals(1, loadedModel.getPolygons().size());

        // Проверка всех вершин
        assertVectorEquals(
                new Vector3(4, 6, 8),
                loadedModel.getVertices().get(0)
        );

        assertVectorEquals(
                new Vector3(6, 6, 8),
                loadedModel.getVertices().get(1)
        );

        assertVectorEquals(
                new Vector3(4, 8, 8),
                loadedModel.getVertices().get(2)
        );
    }

    private void assertVectorEquals(Vector3 expected, Vector3 actual) {
        assertEquals(expected.x, actual.x, EPS);
        assertEquals(expected.y, actual.y, EPS);
        assertEquals(expected.z, actual.z, EPS);
    }
}
