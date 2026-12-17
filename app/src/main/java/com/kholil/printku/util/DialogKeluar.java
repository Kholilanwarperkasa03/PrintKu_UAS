package com.kholil.printku.util;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

import com.kholil.printku.R;

/** Dialog "Keluar dari akun?" sesuai mockup. */
public class DialogKeluar {

    public static void tampilkan(Context c, Runnable keluar) {
        View v = LayoutInflater.from(c).inflate(R.layout.dialog_keluar, null);
        AlertDialog d = new AlertDialog.Builder(c).setView(v).create();
        v.findViewById(R.id.btnBatal).setOnClickListener(x -> d.dismiss());
        v.findViewById(R.id.btnYaKeluar).setOnClickListener(x -> {
            d.dismiss();
            keluar.run();
        });
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        d.show();
    }
}
