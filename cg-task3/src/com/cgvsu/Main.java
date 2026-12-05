
package com.cgvsu;

import com.cgvsu.math.AffineTransform;
import com.cgvsu.math.Matrix4x4;
import com.cgvsu.model.Model;
import com.cgvsu.obj.ObjReader;
import com.cgvsu.obj.ObjWriter;
import com.cgvsu.math.Vector3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {

        // Пути к OBJ-файлам
        Path inputPath = Path.of(
                "tests/resources/3DModels/CaracalCube/caracal_cube.obj"
        );

        Path outputPath = Path.of("transformed_cube.obj");

        try {
            // 1. Загрузка модели
            System.out.println("=== AFFINE TRANSFORMATIONS ===");

            String fileContent = Files.readString(inputPath);
            Model model = ObjReader.read(fileContent);

            System.out.println("\nМодель успешно загружена!");
            System.out.println("Количество вершин: "
                    + model.getVertices().size());
            System.out.println("Количество нормалей: "
                    + model.getNormals().size());
            System.out.println("Количество полигонов: "
                    + model.getPolygons().size());

            // 2. Вывод вершин до преобразований
            printVertices("ВЕРШИНЫ ДО ПРЕОБРАЗОВАНИЙ", model);

            // 3. Масштабирование
            System.out.println("\n=== SCALING ===");

            Matrix4x4 scaling =
                    AffineTransform.scaling(1.5f, 1.0f, 0.8f);

            AffineTransform.apply(model, scaling);

            System.out.println("Масштабирование выполнено.");

            // 4. Поворот
            System.out.println("\n=== ROTATION ===");

            Matrix4x4 rotationX =
                    AffineTransform.rotationX(30.0f);

            Matrix4x4 rotationY =
                    AffineTransform.rotationY(45.0f);

            Matrix4x4 rotationZ =
                    AffineTransform.rotationZ(60.0f);

            AffineTransform.apply(model, rotationX);
            AffineTransform.apply(model, rotationY);
            AffineTransform.apply(model, rotationZ);

            System.out.println("Повороты выполнены.");

            // 5. Перемещение
            System.out.println("\n=== TRANSLATION ===");

            Matrix4x4 translation =
                    AffineTransform.translation(2.0f, 3.0f, 1.0f);

            AffineTransform.apply(model, translation);

            System.out.println("Перемещение выполнено.");

            // 6. Вывод вершин после преобразований
            printVertices("ВЕРШИНЫ ПОСЛЕ ПРЕОБРАЗОВАНИЙ", model);

            // 7. Сохранение модели
            System.out.println("\n=== SAVE MODEL ===");

            String result = ObjWriter.write(model, 6);
            Files.writeString(outputPath, result);

            System.out.println("Преобразованная модель сохранена!");
            System.out.println("Путь: "
                    + outputPath.toAbsolutePath());

        } catch (IOException e) {
            System.out.println("Ошибка работы с файлом: "
                    + e.getMessage());

        } catch (IllegalArgumentException | ArithmeticException e) {
            System.out.println("Ошибка преобразования: "
                    + e.getMessage());

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // Вывод всех вершин модели
    private static void printVertices(String title, Model model) {

        System.out.println("\n=== " + title + " ===");

        for (int i = 0; i < model.getVertices().size(); i++) {
            Vector3 vertex = model.getVertices().get(i);

            System.out.println(
                    "Вершина " + (i + 1) + ": " + vertex
            );
        }
    }
}
