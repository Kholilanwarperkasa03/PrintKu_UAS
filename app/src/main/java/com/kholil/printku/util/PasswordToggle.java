package com.kholil.printku.util;

import com.kholil.printku.R;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.EditText;
import android.widget.TextView;

public class PasswordToggle {

    public static void pasang(EditText et, TextView toggle) {
        toggle.setOnClickListener(v -> {
            boolean sedangTampil = et.getTransformationMethod() instanceof HideReturnsTransformationMethod;
            et.setTransformationMethod(sedangTampil
                    ? PasswordTransformationMethod.getInstance()
                    : HideReturnsTransformationMethod.getInstance());
            toggle.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    sedangTampil ? R.drawable.ic_mata : R.drawable.ic_mata_tutup, 0, 0, 0);
            toggle.setContentDescription(
                    sedangTampil ? "Tampilkan kata sandi" : "Sembunyikan kata sandi");
            et.setSelection(et.getText().length());
        });
    }
}