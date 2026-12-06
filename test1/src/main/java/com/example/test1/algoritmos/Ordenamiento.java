package com.example.test1.algoritmos;

import java.util.Comparator;

public class Ordenamiento {

    public static <T> void insercion(T[] datos, Comparator<T> comparador) {
        for (int i = 1; i < datos.length; i++) {
            T actual = datos[i];
            int j = i - 1;
            while (j >= 0 && comparador.compare(datos[j], actual) > 0) {
                datos[j + 1] = datos[j];
                j--;
            }
            datos[j + 1] = actual;
        }
    }
}
