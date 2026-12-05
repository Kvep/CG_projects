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

        // Загрузка
        Model model = ObjReader.read(objContent);

        // Перемещение
        AffineTransform.apply(
                model,
                AffineTransform.translation(2, 3, 4)
        );

        // Масштабирование
        AffineTransform.apply(
                model,
                AffineTransform.scaling(2, 2, 2)
        );

        // Сохранение
        String savedContent = ObjWriter.write(model, 6);

        // Повторная загрузка
        Model loadedModel = ObjReader.read(savedContent);

        // Проверка результата
        assertEquals(3, loadedModel.getVertices().size());
        assertEquals(1, loadedModel.getPolygons().size());

        Vector3 firstVertex = loadedModel.getVertices().get(0);

        assertEquals(4, firstVertex.x, EPS);
        assertEquals(6, firstVertex.y, EPS);
        assertEquals(8, firstVertex.z, EPS);
    }
}
