package com.example.acn4bv_andreani_parcial_2.data;

/**
 * Callback genérico para las operaciones asíncronas de Firebase.
 */
public interface DataCallback<T> {
    void onSuccess(T data);

    void onError(String message);
}
