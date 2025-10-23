package main.java.models;

import java.util.function.Function;

import javafx.collections.ObservableList;

public class SymbolConverter {

    /**
     * Преобразует список ObservableList<T> в массив String[] с использованием функции преобразования.
     *
     * @param <T>         Тип элементов в списке
     * @param items       Список объектов любого типа
     * @param extractor   Функция для извлечения символов
     * @return Массив строк, полученных с помощью функции преобразования
     */
    public static <T> String[] convertToSymbolsArray(ObservableList<T> items, Function<T, String> extractor) {
        // Проверяем, что список не null и не пустой
        if (items == null || items.isEmpty()) {
            return new String[0];
        }

        // Создаем массив строк и заполняем его значениями из списка
        String[] symbols = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            symbols[i] = extractor.apply(items.get(i)); // Применяем функцию преобразования
        }

        return symbols;
    }
}