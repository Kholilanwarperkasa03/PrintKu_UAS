package com.kholil.printku.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kholil.printku.R;

public class PlaceholderFragment extends Fragment {

    private static final String ARG_JUDUL = "judul";

    public static PlaceholderFragment baru(String judul) {
        PlaceholderFragment f = new PlaceholderFragment();
        Bundle b = new Bundle();
        b.putString(ARG_JUDUL, judul);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_placeholder, container, false);
        TextView tv = v.findViewById(R.id.tvJudul);
        if (getArguments() != null) {
            tv.setText(getArguments().getString(ARG_JUDUL));
        }
        return v;
    }
}