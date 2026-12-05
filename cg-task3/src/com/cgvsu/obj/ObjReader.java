package com.cgvsu.obj;

import com.cgvsu.math.Vector2;
import com.cgvsu.math.Vector3;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ObjReader {
	public static Model read(String fileContent) {
		Model result = new Model();

		int lineInd = 0;
		try (Scanner scanner = new Scanner(fileContent)) {
			while (scanner.hasNextLine()) {
				String line = scanner.nextLine();
				++lineInd;
				int commentStart = line.indexOf('#');
				if (commentStart >= 0) {
					line = line.substring(0, commentStart);
				}
				line = line.trim();
				if (line.isEmpty()) {
					continue;
				}

				ArrayList<String> wordsInLine = new ArrayList<>(Arrays.asList(line.split("\\s+")));
				String token = wordsInLine.remove(0);

				switch (token) {
				// Для структур типа вершин методы написаны так, чтобы ничего не знать о внешней среде.
				// Они принимают только то, что им нужно для работы, а возвращают только то, что могут создать.
				// Исключение - индекс строки. Он прокидывается, чтобы выводить сообщение об ошибке.
				// Могло быть иначе. Например, метод parseVertex мог вместо возвращения вершины принимать вектор вершин
				// модели или сам класс модели, работать с ним.
				// Но такой подход может привести к большему количеству ошибок в коде. Например, в нем что-то может
				// тайно сделаться с классом модели.
				// А еще это портит читаемость
				// И не стоит забывать про тесты. Чем проще вам задать данные для теста, проверить, что метод рабочий,
				// тем лучше.
					case Obj.VERTEX_TOKEN -> result.addVertex(parseVertex(wordsInLine, lineInd));
					case Obj.TEXTURE_TOKEN -> result.addTextureVertex(parseTextureVertex(wordsInLine, lineInd));
					case Obj.NORMAL_TOKEN -> result.addNormal(parseNormal(wordsInLine, lineInd));
                    case Obj.FACE_TOKEN -> result.addPolygon(parseFace(wordsInLine, lineInd,
                            result.getVertices().size(),
                            result.getTextureVertices().size(),
                            result.getNormals().size()));
					default -> {}
				}
			}
		}
        // Проверка на пустую модель
        if (result.getVertices().isEmpty()) {
            throw new ObjReaderException("Model has no vertices.", lineInd);
        }
        if (result.getPolygons().isEmpty()) {
            throw new ObjReaderException("Model has no polygons.", lineInd);
        }

		return result;
	}

	// Всем методам кроме основного я поставил модификатор доступа protected, чтобы обращаться к ним в тестах
	protected static Vector3 parseVertex(List<String> wordsInLineWithoutToken, int lineInd) {
		if (wordsInLineWithoutToken.size() > 3) {
			throw new ObjReaderException("Too many vertex arguments.", lineInd);
		}

		try {
			return new Vector3(
					Float.parseFloat(wordsInLineWithoutToken.get(0)),
					Float.parseFloat(wordsInLineWithoutToken.get(1)),
					Float.parseFloat(wordsInLineWithoutToken.get(2)));

		} catch(NumberFormatException e) {
			throw new ObjReaderException("Failed to parse float value.", lineInd);

		} catch(IndexOutOfBoundsException e) {
			throw new ObjReaderException("Too few vertex arguments.", lineInd);
		}
	}

	protected static Vector2 parseTextureVertex(List<String> wordsInLineWithoutToken, int lineInd) {
		try {
			return new Vector2(
					Float.parseFloat(wordsInLineWithoutToken.get(0)),
					Float.parseFloat(wordsInLineWithoutToken.get(1)));

		} catch(NumberFormatException e) {
			throw new ObjReaderException("Failed to parse float value.", lineInd);

		} catch(IndexOutOfBoundsException e) {
			throw new ObjReaderException("Too few texture vertex arguments.", lineInd);
		}
	}

	protected static Vector3 parseNormal(List<String> wordsInLineWithoutToken, int lineInd) {
		try {
			return new Vector3(
					Float.parseFloat(wordsInLineWithoutToken.get(0)),
					Float.parseFloat(wordsInLineWithoutToken.get(1)),
					Float.parseFloat(wordsInLineWithoutToken.get(2)));

		} catch(NumberFormatException e) {
			throw new ObjReaderException("Failed to parse float value.", lineInd);

		} catch(IndexOutOfBoundsException e) {
			throw new ObjReaderException("Too few normal arguments.", lineInd);
		}
	}

	protected static Polygon parseFace(List<String> wordsInLineWithoutToken, int lineInd,
                                       int verticesCount, int texturesCount, int normalsCount) {
		List<Integer> onePolygonVertexIndices = new ArrayList<>();
		List<Integer> onePolygonTextureVertexIndices = new ArrayList<>();
		List<Integer> onePolygonNormalIndices = new ArrayList<>();

		for (String s : wordsInLineWithoutToken) {
            parseFaceWord(s, onePolygonVertexIndices, onePolygonTextureVertexIndices, onePolygonNormalIndices,
                    lineInd, verticesCount, texturesCount, normalsCount);
		}

		return new Polygon(
				onePolygonVertexIndices,
				onePolygonTextureVertexIndices,
				onePolygonNormalIndices);
	}

	// Обратите внимание, что для чтения полигонов я выделил еще один вспомогательный метод.
	// Это бывает очень полезно и с точки зрения структурирования алгоритма в голове, и с точки зрения тестирования.
	// В радикальных случаях не бойтесь выносить в отдельные методы и тестировать код из одной-двух строчек.
	protected static void parseFaceWord(
            String wordInLine,
            List<Integer> onePolygonVertexIndices,
            List<Integer> onePolygonTextureVertexIndices,
            List<Integer> onePolygonNormalIndices,
            int lineInd, int verticesCount, int texturesCount, int normalsCount) {
		try {
			String[] wordIndices = wordInLine.split("/");
            switch (wordIndices.length) {
                case 1 -> {
                    onePolygonVertexIndices.add(parseIndex(wordIndices[0], verticesCount, "Vertex", lineInd));
                }
                case 2 -> {
                    onePolygonVertexIndices.add(parseIndex(wordIndices[0], verticesCount, "Vertex", lineInd));
                    onePolygonTextureVertexIndices.add(parseIndex(wordIndices[1], texturesCount, "Texture", lineInd));
                }
                case 3 -> {
                    onePolygonVertexIndices.add(parseIndex(wordIndices[0], verticesCount, "Vertex", lineInd));
                    onePolygonNormalIndices.add(parseIndex(wordIndices[2], normalsCount, "Normal", lineInd));
                    if (!wordIndices[1].isEmpty()) {
                        onePolygonTextureVertexIndices.add(parseIndex(wordIndices[1], texturesCount, "Texture", lineInd));
                    }
                }
                default -> {
                    throw new ObjReaderException("Invalid element size.", lineInd);
                }
            }

		} catch(NumberFormatException e) {
			throw new ObjReaderException("Failed to parse int value.", lineInd);

		} catch(IndexOutOfBoundsException e) {
			throw new ObjReaderException("Too few arguments.", lineInd);
		}
	}

    // Вспомогательный метод для парсинга индекса (с поддержкой отрицательных значений)
    private static int parseIndex(String indexStr, int maxCount, String type, int lineInd) {
        int index = Integer.parseInt(indexStr);
        if (index == 0) {
            throw new ObjReaderException(type + " index cannot be zero.", lineInd);
        }
        // Обработка отрицательных индексов (относительно конца списка)
        index = index < 0 ? maxCount + index + 1 : index;

        // Проверка выхода за границы
        if (index < 1 || index > maxCount) {
            throw new ObjReaderException(type + " index out of bounds.", lineInd);
        }
        // Возвращаем 0-based индекс для хранения в модели
        return index - 1;
    }
}
