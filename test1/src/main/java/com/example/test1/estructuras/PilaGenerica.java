package com.example.test1.estructuras;

import java.util.ArrayList;
import java.util.List;


public class PilaGenerica<T> {

    private class Nodo {
        T dato;
        Nodo abajo;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo tope;
    private int tamano;

    public void push(T dato) {
        Nodo nuevo = new Nodo(dato);
        nuevo.abajo = tope;
        tope = nuevo;
        tamano++;
    }

    public T pop() {
        if (isEmpty()) {
            throw new IllegalStateException("La pila está vacía");
        }
        T dato = tope.dato;
        tope = tope.abajo;
        tamano--;
        return dato;
    }

    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("La pila está vacía");
        }
        return tope.dato;
    }

    public boolean isEmpty() {
        return tope == null;
    }

    public int size() {
        return tamano;
    }

    public void clear() {
        tope = null;
        tamano = 0;
    }

    public List<T> aListaDesdeCima() {
        List<T> resultado = new ArrayList<>();
        Nodo actual = tope;
        while (actual != null) {
            resultado.add(actual.dato);
            actual = actual.abajo;
        }
        return resultado;
    }
}
