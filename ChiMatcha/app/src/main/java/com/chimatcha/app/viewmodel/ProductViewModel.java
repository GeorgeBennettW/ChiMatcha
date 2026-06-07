package com.chimatcha.app.viewmodel;

import android.app.Application;
import androidx.lifecycle.*;
import com.chimatcha.app.data.db.AppDatabase;
import com.chimatcha.app.data.db.ProductDao;
import com.chimatcha.app.data.entity.Product;
import java.util.List;
import java.util.concurrent.Executors;

public class ProductViewModel extends AndroidViewModel {
    private final ProductDao dao;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>("All");

    public ProductViewModel(Application app) {
        super(app);
        dao = AppDatabase.getInstance(app).productDao();
    }

    public LiveData<List<Product>> getAll() {
        return dao.getAll();
    }

    public LiveData<List<Product>> getByCategory(String category) {
        if (category == null || category.equals("All")) return dao.getAll();
        return dao.getByCategory(category);
    }

    public LiveData<List<Product>> search(String query) {
        return dao.search(query);
    }

    public Product getById(int id) {
        return dao.getById(id);
    }

    public void fetchById(int id, androidx.lifecycle.Observer<Product> observer) {
        Executors.newSingleThreadExecutor().execute(() -> {
            Product p = dao.getById(id);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> observer.onChanged(p));
        });
    }
}
