package com.chimatcha.app.viewmodel;

import android.app.Application;
import androidx.lifecycle.*;
import com.chimatcha.app.data.db.AppDatabase;
import com.chimatcha.app.data.db.OrderDao;
import com.chimatcha.app.data.entity.Order;
import java.util.List;
import java.util.concurrent.Executors;

public class OrderViewModel extends AndroidViewModel {
    private final OrderDao dao;

    public OrderViewModel(Application app) {
        super(app);
        dao = AppDatabase.getInstance(app).orderDao();
    }

    public LiveData<List<Order>> getAll() {
        return dao.getAll();
    }

    public LiveData<List<Order>> getByStatus(String status) {
        return dao.getByStatus(status);
    }

    public void insert(Order order, java.util.function.Consumer<Long> callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            long id = dao.insert(order);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> callback.accept(id));
        });
    }

    public void fetchById(int id, androidx.lifecycle.Observer<Order> observer) {
        Executors.newSingleThreadExecutor().execute(() -> {
            Order o = dao.getById(id);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> observer.onChanged(o));
        });
    }
}
