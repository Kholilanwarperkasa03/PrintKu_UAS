package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kholil.printku.MainActivity;
import com.kholil.printku.R;
import com.kholil.printku.util.SessionManager;
import com.kholil.printku.util.OrderDraft;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);
        SessionManager session = new SessionManager(requireContext());

        TextView tvSalam = v.findViewById(R.id.tvSalam);
        tvSalam.setText(session.isLoggedIn()
                ? "Halo, " + session.getNama()
                : "Halo, selamat datang");

        v.findViewById(R.id.tvJudulHome).setOnClickListener(x ->
                Toast.makeText(requireContext(), "Belum ada notifikasi", Toast.LENGTH_SHORT).show());

        v.findViewById(R.id.btnMulaiCetak).setOnClickListener(x -> {
            if (!session.isLoggedIn()) {
                startActivity(new Intent(requireContext(), LoginActivity.class));
            } else {
                OrderDraft.get().reset();
                startActivity(new Intent(requireContext(), UnggahActivity.class));
            }
        });

        v.findViewById(R.id.tvSemuaLayanan).setOnClickListener(x ->
                ((MainActivity) requireActivity()).pindahTab(R.id.nav_layanan));

        return v;
    }
}