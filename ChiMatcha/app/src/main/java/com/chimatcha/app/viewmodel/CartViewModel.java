package com.chimatcha.app.viewmodel;

import android.app.Application;
import androidx.lifecycle.*;
import com.chimatcha.app.data.db.AppDatabase;
import com.chimatcha.app.data.db.CartDao;
import com.chimatcha.app.data.entity.CartItem;
import java.util.List;
import java.util.concurrent.Executors;

public class CartViewModel extends AndroidViewModel {
    private final CartDao dao;

    public CartViewModel(Application app) {
        super(app);
        dao = AppDatabase.getInstance(app).cartDao();
    }

    public LiveData<List<CartItem>> getCart() {
        return dao.getAll();
    }

    public LiveData<Integer> getSubtotal() {
        return dao.getSubtotal();
    }

    public LiveData<Integer> getCount() {
        return dao.getCount();
    }

    public void insert(CartItem item) {
        Executors.newSingleThreadExecutor().execute(() -> dao.insert(item));
    }

    public void update(CartItem item) {
        Executors.newSingleThreadExecutor().execute(() -> dao.update(item));
    }

    public void delete(CartItem item) {
        Executors.newSingleThreadExecutor().execute(() -> dao.delete(item));
    }

    public void clearAll() {
        Executors.newSingleThreadExecutor().execute(dao::clearAll);
    }

    public void updateQtyAndPrice(int itemId, int qty, int price) {
        Executors.newSingleThreadExecutor().execute(() -> dao.updateQtyAndPrice(itemId, qty, price));
    }

    public void fetchById(int id, java.util.function.Consumer<CartItem> callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            CartItem item = dao.fetchById(id);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> callback.accept(item));
        });
    }

    public void deleteById(int id, Runnable callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            CartItem stub = new CartItem();
            stub.id = id;
            dao.delete(stub);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(callback);
        });
    }

    public void replaceAll(List<CartItem> items, Runnable callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            dao.clearAll();
            dao.insertAll(items);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(callback);
        });
    }
}
