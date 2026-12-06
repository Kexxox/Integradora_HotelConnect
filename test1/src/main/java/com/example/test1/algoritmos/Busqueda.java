package com.example.test1.algoritmos;

import java.util.Comparator;

public class Busqueda {


    public static <T> int binaria(T[] datos, T clave, Comparator<T> comparador) {
        int inicio = 0;
        int fin = datos.length - 1;
        int encontrado = -1;

        while (inicio <= fin) {
            int medio = inicio + (fin - inicio) / 2;
            int resultado = comparador.compare(datos[medio], clave);

            if (resultado == 0) {
                encontrado = medio;
                fin = medio - 1;
            } else if (resultado < 0) {
                inicio = medio + 1;
            } else {
                fin = medio - 1;
            }
        }
        return encontrado;
    }
}
