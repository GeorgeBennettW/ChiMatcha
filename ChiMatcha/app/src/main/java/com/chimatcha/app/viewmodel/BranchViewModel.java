package com.chimatcha.app.viewmodel;

import android.app.Application;
import androidx.lifecycle.*;
import com.chimatcha.app.data.db.AppDatabase;
import com.chimatcha.app.data.db.BranchDao;
import com.chimatcha.app.data.entity.Branch;
import java.util.List;
import java.util.concurrent.Executors;

public class BranchViewModel extends AndroidViewModel {
    private final BranchDao dao;

    public BranchViewModel(Application app) {
        super(app);
        dao = AppDatabase.getInstance(app).branchDao();
    }

    public LiveData<List<Branch>> getAll() {
        return dao.getAll();
    }

    public void fetchById(int id, androidx.lifecycle.Observer<Branch> observer) {
        Executors.newSingleThreadExecutor().execute(() -> {
            Branch b = dao.getById(id);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> observer.onChanged(b));
        });
    }
}
