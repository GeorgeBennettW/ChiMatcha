package com.chimatcha.app;

import android.app.Application;
import com.chimatcha.app.data.DatabaseSeeder;

public class ChiMatchaApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        DatabaseSeeder.seedIfEmpty(this);
        DatabaseSeeder.clearPreparingOrders(this);
    }
}
