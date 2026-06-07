package com.chimatcha.app.util;

import java.text.NumberFormat;
import java.util.Locale;

public class PriceFormatter {
    public static String format(int idr) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        return "Rp " + nf.format(idr);
    }
}
