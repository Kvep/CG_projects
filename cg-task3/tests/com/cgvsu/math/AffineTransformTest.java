
package com.cgvsu.math;

import com.cgvsu.model.Model;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AffineTransformTest {

    private static final float EPS = 1e-5f;

    // Создаёт модель с одной вершиной
    private Model createModel(Vector3 vertex) {
        Model model = new Model();
        model.addVertex(vertex);
        return model;
    }

    // Сравнение векторов
    private void assertVectorEquals(Vector3 expected, Vector3 actual) {
        assertEquals(expected.x, actual.x, EPS);
        assertEquals(expected.y, actual.y, EPS);
        assertEquals(expected.z, actual.z, EPS);
    }

    // ТЕСТЫ ПЕРЕМЕЩЕНИЯ

    @Test
    void translationMovesVertexCorrectly() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform transform = new AffineTransform();
        transform.setTranslation(5, -2, 4);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(6, 0, 7),
                model.getVertices().get(0)
        );
    }

    @Test
    void translationWithZeroVectorDoesNotChangeVertex() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform transform = new AffineTransform();
        transform.setTranslation(0, 0, 0);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(1, 2, 3),
                model.getVertices().get(0)
        );
    }

    @Test
    void translationDoesNotChangeNormals() {
        Model model = createModel(new Vector3(1, 2, 3));
        model.addNormal(new Vector3(0, 1, 0));

        AffineTransform transform = new AffineTransform();
        transform.setTranslation(10, 20, 30);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(0, 1, 0),
                model.getNormals().get(0)
        );
    }

    // ТЕСТЫ ПОВОРОТА

    @Test
    void rotationAroundXAxisWorksCorrectly() {
        Model model = createModel(new Vector3(0, 1, 0));

        AffineTransform transform = new AffineTransform();
        transform.setRotation(90, 0, 0);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(0, 0, 1),
                model.getVertices().get(0)
        );
    }

    @Test
    void rotationAroundYAxisWorksCorrectly() {
        Model model = createModel(new Vector3(1, 0, 0));

        AffineTransform transform = new AffineTransform();
        transform.setRotation(0, 90, 0);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(0, 0, -1),
                model.getVertices().get(0)
        );
    }

    @Test
    void rotationAroundZAxisWorksCorrectly() {
        Model model = createModel(new Vector3(1, 0, 0));

        AffineTransform transform = new AffineTransform();
        transform.setRotation(0, 0, 90);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(0, 1, 0),
                model.getVertices().get(0)
        );
    }

    @Test
    void rotationByZeroDegreesDoesNotChangeVertex() {
        Model model = createModel(new Vector3(2, 3, 4));

        AffineTransform transform = new AffineTransform();
        transform.setRotation(0, 0, 0);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(2, 3, 4),
                model.getVertices().get(0)
        );
    }

    @Test
    void fullRotationReturnsVertexToOriginalPosition() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform transform = new AffineTransform();
        transform.setRotation(0, 0, 360);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(1, 2, 3),
                model.getVertices().get(0)
        );
    }

    @Test
    void rotationAroundAllAxesWorksCorrectly() {
        Model model = createModel(new Vector3(1, 0, 0));

        AffineTransform transform = new AffineTransform();
        transform.setRotation(90, 90, 90);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(0, 0, -1),
                model.getVertices().get(0)
        );
    }

    @Test
    void rotationUsesCorrectOrderOfAxes() {
        Model model = createModel(new Vector3(1, 0, 0));

        AffineTransform transform = new AffineTransform();
        transform.setRotation(90, 0, 90);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(0, 1, 0),
                model.getVertices().get(0)
        );
    }

    // ТЕСТЫ МАСШТАБИРОВАНИЯ

    @Test
    void scalingWorksCorrectlyAlongAllAxes() {
        Model model = createModel(new Vector3(2, 3, 4));

        AffineTransform transform = new AffineTransform();
        transform.setScale(2, 3, 0.5f);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(4, 9, 2),
                model.getVertices().get(0)
        );
    }

    @Test
    void scalingByOneDoesNotChangeVertex() {
        Model model = createModel(new Vector3(2, 3, 4));

        AffineTransform transform = new AffineTransform();
        transform.setScale(1, 1, 1);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(2, 3, 4),
                model.getVertices().get(0)
        );
    }

    @Test
    void scalingByNegativeValuesWorksCorrectly() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform transform = new AffineTransform();
        transform.setScale(-1, 2, -1);
        transform.apply(model);

        assertVectorEquals(
                new Vector3(-1, 4, -3),
                model.getVertices().get(0)
        );
    }

    @Test
    void scalingByZeroThrowsException() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform transform = new AffineTransform();
        transform.setScale(0, 1, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> transform.apply(model)
        );
    }

    @Test
    void zeroScalingDoesNotModifyVertices() {
        Model model = createModel(new Vector3(1, 2, 3));

        AffineTransform transform = new AffineTransform();
        transform.setScale(1, 0, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> transform.apply(model)
        );

        assertVectorEquals(
                new Vector3(1, 2, 3),
                model.getVertices().get(0)
        );
    }

    // ТЕСТЫ НОРМАЛЕЙ

    @Test
    void normalsAreNormalizedAfterTransformation() {
        Model model = createModel(new Vector3(1, 1, 1));
        model.addNormal(new Vector3(1, 1, 0));

        AffineTransform transform = new AffineTransform();
        transform.setScale(2, 1, 1);
        transform.apply(model);

        Vector3 normal = model.getNormals().get(0);

        float expectedX = 1.0f / (float) Math.sqrt(5);
        float expectedY = 2.0f / (float) Math.sqrt(5);

        assertEquals(expectedX, normal.x, EPS);
        assertEquals(expectedY, normal.y, EPS);
        assertEquals(0, normal.z, EPS);

        assertEquals(1.0f, normal.length(), EPS);
    }

    @Test
    void zeroScalingIsRejectedEvenWhenModelHasNormals() {
        Model model = createModel(new Vector3(1, 2, 3));
        model.addNormal(new Vector3(0, 1, 0));

        AffineTransform transform = new AffineTransform();
        transform.setScale(1, 0, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> transform.apply(model)
        );

        assertVectorEquals(
                new Vector3(0, 1, 0),
                model.getNormals().get(0)
        );
    }

    // ОБЩИЕ ГРАНИЧНЫЕ СЛУЧАИ

    @Test
    void nullModelThrowsException() {
        AffineTransform transform = new AffineTransform();

        assertThrows(
                IllegalArgumentException.class,
                () -> transform.apply(null)
        );
    }

    @Test
    void emptyModelCanBeTransformed() {
        Model model = new Model();

        AffineTransform transform = new AffineTransform();
        transform.setTranslation(1, 2, 3);

        assertDoesNotThrow(
                () -> transform.apply(model)
        );

        assertTrue(model.getVertices().isEmpty());
    }

    @Test
    void transformationCanBeAppliedToMultipleVertices() {
        Model model = new Model();

        model.addVertex(new Vector3(1, 0, 0));
        model.addVertex(new Vector3(0, 1, 0));
        model.addVertex(new Vector3(0, 0, 1));

        AffineTransform transform = new AffineTransform();
        transform.setTranslation(1, 1, 1);
        transform.apply(model);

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

    // ТЕСТЫ GETMATRIX И СЕТТЕРОВ

    @Test
    void getMatrixCombinesTranslationRotationAndScaling() {
        AffineTransform transform = new AffineTransform();

        transform.setTranslation(10, 20, 30);
        transform.setScale(2, 3, 1);
        transform.setRotation(0, 0, 90);

        Matrix4x4 matrix = transform.getMatrix();

        Vector4 result = matrix.multiply(
                new Vector4(1, 0, 0, 1)
        );

        assertEquals(10, result.x, EPS);
        assertEquals(22, result.y, EPS);
        assertEquals(30, result.z, EPS);
        assertEquals(1, result.w, EPS);
    }

    @Test
    void setRotationDoesNotChangeTranslation() {
        AffineTransform transform = new AffineTransform();

        transform.setTranslation(3, 4, 5);
        transform.setRotation(30, 45, 60);

        Matrix4x4 matrix = transform.getMatrix();

        assertEquals(3, matrix.data[0][3], EPS);
        assertEquals(4, matrix.data[1][3], EPS);
        assertEquals(5, matrix.data[2][3], EPS);
    }
}
