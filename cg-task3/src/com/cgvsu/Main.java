
package com.cgvsu;

import com.cgvsu.math.AffineTransform;
import com.cgvsu.math.Matrix4x4;
import com.cgvsu.math.Vector3;
import com.cgvsu.model.Model;
import com.cgvsu.obj.ObjReader;
import com.cgvsu.obj.ObjWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {

        // Пути к OBJ-файлам — оставлены без изменений.
        Path inputPath = Path.of(
                "tests/resources/3DModels/CaracalCube/caracal_cube.obj"
        );

        Path outputPath = Path.of("transformed_cube.obj");

        try {
            System.out.println("=== AFFINE TRANSFORMATIONS ===");

            // 1. Загрузка модели.
            String fileContent = Files.readString(inputPath);
            Model model = ObjReader.read(fileContent);

            System.out.println("\nМодель успешно загружена!");
            System.out.println("Количество вершин: "
                    + model.getVertices().size());
            System.out.println("Количество нормалей: "
                    + model.getNormals().size());
            System.out.println("Количество полигонов: "
                    + model.getPolygons().size());

            // 2. Вывод исходных вершин.
            printVertices("ВЕРШИНЫ ДО ПРЕОБРАЗОВАНИЙ", model);

            // 3. Создание объекта аффинного преобразования.
            AffineTransform transform = new AffineTransform();

            // Перемещение.
            transform.translationX = 2.0f;
            transform.translationY = 3.0f;
            transform.translationZ = 1.0f;

            // Поворот вокруг трех осей.
            transform.rotationX = 30.0f;
            transform.rotationY = 45.0f;
            transform.rotationZ = 60.0f;

            // Масштабирование.
            transform.scaleX = 1.75f;
            transform.scaleY = 1.0f;
            transform.scaleZ = 0.8f;

            // 4. Получение общей матрицы преобразования.
            System.out.println("\n=== TRANSFORMATION MATRIX ===");

            Matrix4x4 transformationMatrix = transform.getMatrix();

            transformationMatrix.print();

            // 5. Применение преобразования к модели.
            AffineTransform.apply(model, transformationMatrix);

            System.out.println("\nПреобразования успешно выполнены!");

            System.out.println("Перемещение: (2, 3, 1)");
            System.out.println("Поворот: (30, 45, 60) градусов");
            System.out.println("Масштабирование: (1.5, 1.0, 0.8)");

            // 6. Вывод преобразованных вершин.
            printVertices("ВЕРШИНЫ ПОСЛЕ ПРЕОБРАЗОВАНИЙ", model);

            // 7. Сохранение модели.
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

    // Вывод вершин модели.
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
