package com.chimatcha.app.ui.detail;

import android.os.Bundle;

public class DetailFragmentArgs {
    private final int productId;

    private DetailFragmentArgs(int productId) {
        this.productId = productId;
    }

    public static DetailFragmentArgs fromBundle(Bundle bundle) {
        int id = 0;
        if (bundle != null) id = bundle.getInt("productId", 0);
        return new DetailFragmentArgs(id);
    }

    public int getProductId() {
        return productId;
    }
}
