
package com.cgvsu.math;

import com.cgvsu.model.Model;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AffineTransformTest {

    private static final float EPS = 1e-5f;

    // создаёт новую модель и добавляет одну вершину
    private Model createModel(Vector3 vertex) {
        Model model = new Model();
        model.addVertex(vertex);
        return model;
    }

    // сравнение векторов
    private void assertVectorEquals(
            Vector3 expected, Vector3 actual) {

        assertEquals(expected.x, actual.x, EPS);
        assertEquals(expected.y, actual.y, EPS);
        assertEquals(expected.z, actual.z, EPS);
    }

    // ТЕСТЫ ПЕРЕМЕЩЕНИЯ

    @Test
    void translationMovesVertexCorrectly() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform.apply(
                model,
                AffineTransform.translation(5, -2, 4)
        );

        assertVectorEquals(
                new Vector3(6, 0, 7),
                model.getVertices().get(0)
        );
    }

    @Test
    void translationWithZeroVectorDoesNotChangeVertex() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform.apply(
                model,
                AffineTransform.translation(0, 0, 0)
        );

        assertVectorEquals(
                new Vector3(1, 2, 3),
                model.getVertices().get(0)
        );
    }

    @Test
    void translationDoesNotChangeNormals() {
        Model model = createModel(new Vector3(1, 2, 3));
        model.addNormal(new Vector3(0, 1, 0));

        AffineTransform.apply(
                model,
                AffineTransform.translation(10, 20, 30)
        );

        assertVectorEquals(
                new Vector3(0, 1, 0),
                model.getNormals().get(0)
        );
    }

    // ТЕСТЫ ПОВОРОТА

    @Test
    void rotationAroundXAxisWorksCorrectly() {
        Model model = createModel(new Vector3(0, 1, 0));

        AffineTransform.apply(
                model,
                AffineTransform.rotationX(90)
        );

        assertVectorEquals(
                new Vector3(0, 0, 1),
                model.getVertices().get(0)
        );
    }

    @Test
    void rotationAroundYAxisWorksCorrectly() {
        Model model = createModel(new Vector3(1, 0, 0));

        AffineTransform.apply(
                model,
                AffineTransform.rotationY(90)
        );

        assertVectorEquals(
                new Vector3(0, 0, -1),
                model.getVertices().get(0)
        );
    }

    @Test
    void rotationAroundZAxisWorksCorrectly() {
        Model model = createModel(new Vector3(1, 0, 0));

        AffineTransform.apply(
                model,
                AffineTransform.rotationZ(90)
        );

        assertVectorEquals(
                new Vector3(0, 1, 0),
                model.getVertices().get(0)
        );
    }

    @Test
    void rotationByZeroDegreesDoesNotChangeVertex() {
        Model model = createModel(new Vector3(2, 3, 4));

        AffineTransform.apply(
                model,
                AffineTransform.rotationX(0)
        );

        assertVectorEquals(
                new Vector3(2, 3, 4),
                model.getVertices().get(0)
        );
    }

    @Test
    void fullRotationReturnsVertexToOriginalPosition() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform.apply(
                model,
                AffineTransform.rotationZ(360)
        );

        assertVectorEquals(
                new Vector3(1, 2, 3),
                model.getVertices().get(0)
        );
    }

    // ТЕСТЫ МАСШТАБИРОВАНИЯ

    @Test
    void scalingWorksCorrectlyAlongAllAxes() {
        Model model = createModel(new Vector3(2, 3, 4));

        AffineTransform.apply(
                model,
                AffineTransform.scaling(2, 3, 0.5f)
        );

        assertVectorEquals(
                new Vector3(4, 9, 2),
                model.getVertices().get(0)
        );
    }

    @Test
    void scalingByOneDoesNotChangeVertex() {
        Model model = createModel(new Vector3(2, 3, 4));

        AffineTransform.apply(
                model,
                AffineTransform.scaling(1, 1, 1)
        );

        assertVectorEquals(
                new Vector3(2, 3, 4),
                model.getVertices().get(0)
        );
    }

    @Test
    void scalingByNegativeValuesWorksCorrectly() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform.apply(
                model,
                AffineTransform.scaling(-1, 2, -1)
        );

        assertVectorEquals(
                new Vector3(-1, 4, -3),
                model.getVertices().get(0)
        );
    }

    @Test
    void scalingByZeroThrowsException() {
        Model model = createModel(new Vector3(1, 2, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> AffineTransform.apply(
                        model,
                        AffineTransform.scaling(0, 1, 1)
                )
        );
    }

    @Test
    void zeroScalingDoesNotModifyVertices() {
        Model model = createModel(new Vector3(1, 2, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> AffineTransform.apply(
                        model,
                        AffineTransform.scaling(1, 0, 1)
                )
        );

        assertVectorEquals(
                new Vector3(1, 2, 3),
                model.getVertices().get(0)
        );
    }

    // ТЕСТЫ НОРМАЛЕЙ

    // при масштабировании нормаль правильно преобразуется с помощью
    // обратной транспонированной матрицы, а затем нормализуется (её длина становится равна 1

    @Test
    void normalsAreNormalizedAfterTransformation() {
        Model model = createModel(new Vector3(1, 1, 1));
        model.addNormal(new Vector3(1, 1, 0));

        AffineTransform.apply(
                model,
                AffineTransform.scaling(2, 1, 1)
        );

        Vector3 normal = model.getNormals().get(0);

        float expectedX = 1.0f / (float) Math.sqrt(5);
        float expectedY = 2.0f / (float) Math.sqrt(5);

        assertEquals(expectedX, normal.x, EPS);
        assertEquals(expectedY, normal.y, EPS);
        assertEquals(0, normal.z, EPS);

        assertEquals(1.0f, normal.length(), EPS);
    }

    // масштабирование с нулевым коэффициентом запрещено даже тогда, когда у модели есть нормали

    @Test
    void zeroScalingIsRejectedEvenWhenModelHasNormals() {
        Model model = createModel(new Vector3(1, 2, 3));
        model.addNormal(new Vector3(0, 1, 0));

        assertThrows(
                IllegalArgumentException.class,
                () -> AffineTransform.apply(
                        model,
                        AffineTransform.scaling(1, 0, 1)
                )
        );

        assertVectorEquals(
                new Vector3(0, 1, 0),
                model.getNormals().get(0)
        );
    }

    // ОБЩИЕ ГРАНИЧНЫЕ СЛУЧАИ

    @Test
    void nullModelThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> AffineTransform.apply(
                        null,
                        Matrix4x4.identity()
                )
        );
    }

    @Test
    void nullMatrixThrowsException() {
        Model model = createModel(new Vector3(1, 2, 3));

        assertThrows(
                IllegalArgumentException.class,
                () -> AffineTransform.apply(model, null)
        );
    }

    @Test
    void emptyModelCanBeTransformed() {
        Model model = new Model();

        assertDoesNotThrow(
                () -> AffineTransform.apply(
                        model,
                        AffineTransform.translation(1, 2, 3)
                )
        );

        assertTrue(model.getVertices().isEmpty());
    }

    // что каждая вершина сдвинулась на (1, 1, 1), независимо от остальных
    @Test
    void transformationCanBeAppliedToMultipleVertices() {
        Model model = new Model();

        model.addVertex(new Vector3(1, 0, 0));
        model.addVertex(new Vector3(0, 1, 0));
        model.addVertex(new Vector3(0, 0, 1));

        AffineTransform.apply(
                model,
                AffineTransform.translation(1, 1, 1)
        );

        assertVectorEquals(
                new Vector3(2, 1, 1),
                model.getVertices().get(0)
        );

        assertVectorEquals(
                new Vector3(1, 2, 1),
                model.getVertices().get(1)
        );

        assertVectorEquals(
                new Vector3(1, 1, 2),
                model.getVertices().get(2)
        );
    }

    // После правок

    // Проверка поворота по всем трём осям одновременно
    @Test
    void rotationAroundAllAxesWorksCorrectly() {
        Vector4 point = new Vector4(1, 0, 0, 1);

        Matrix4x4 rotation = AffineTransform.rotation(90, 90, 90);

        Vector4 result = rotation.multiply(point);

        assertEquals(0, result.x, EPS);
        assertEquals(0, result.y, EPS);
        assertEquals(-1, result.z, EPS);
        assertEquals(1, result.w, EPS);
    }

    // Проверка поворота на нулевые углы
    @Test
    void rotationByZeroAnglesReturnsIdentityMatrix() {
        Matrix4x4 rotation = AffineTransform.rotation(0, 0, 0);

        Matrix4x4 identity = Matrix4x4.identity();

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(identity.data[i][j], rotation.data[i][j], EPS);
            }
        }
    }

    // Проверка порядка поворотов X → Y → Z
    @Test
    void rotationUsesCorrectOrderOfAxes() {
        Vector4 point = new Vector4(1, 0, 0, 1);

        Matrix4x4 rotation = AffineTransform.rotation(90, 0, 90);

        Vector4 result = rotation.multiply(point);

        assertEquals(0, result.x, EPS);
        assertEquals(1, result.y, EPS);
        assertEquals(0, result.z, EPS);
    }

    // Проверка одновременного применения всех преобразований
    @Test
    void getMatrixCombinesTranslationRotationAndScaling() {
        AffineTransform transform = new AffineTransform();

        transform.translationX = 10;
        transform.translationY = 20;
        transform.translationZ = 30;

        transform.scaleX = 2;
        transform.scaleY = 3;
        transform.scaleZ = 1;

        transform.rotationZ = 90;

        Matrix4x4 matrix = transform.getMatrix();

        Vector4 result = matrix.multiply(new Vector4(1, 0, 0, 1));

        assertEquals(10, result.x, EPS);
        assertEquals(22, result.y, EPS);
        assertEquals(30, result.z, EPS);
        assertEquals(1, result.w, EPS);
    }
}
