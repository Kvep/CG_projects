
package com.cgvsu.math;

import com.cgvsu.model.Model;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AffineTransformTest {

    private static final float EPS = 1e-5f;

    private Model createModel(Vector3 vertex) {
        Model model = new Model();
        model.addVertex(vertex);
        return model;
    }

    private void assertVectorEquals(
            Vector3 expected, Vector3 actual) {

        assertEquals(expected.x, actual.x, EPS);
        assertEquals(expected.y, actual.y, EPS);
        assertEquals(expected.z, actual.z, EPS);
    }

    // ==============================
    // ТЕСТЫ ПЕРЕМЕЩЕНИЯ
    // ==============================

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

    // ==============================
    // ТЕСТЫ ПОВОРОТА
    // ==============================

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

    // ==============================
    // ТЕСТЫ МАСШТАБИРОВАНИЯ
    // ==============================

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

    // ==============================
    // ТЕСТЫ НОРМАЛЕЙ
    // ==============================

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

    // ==============================
    // ОБЩИЕ ГРАНИЧНЫЕ СЛУЧАИ
    // ==============================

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
}
