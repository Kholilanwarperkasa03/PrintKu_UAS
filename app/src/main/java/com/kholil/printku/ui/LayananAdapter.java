package com.kholil.printku.ui;

import com.kholil.printku.util.Ikon;
import android.widget.ImageView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.model.Layanan;
import com.kholil.printku.util.Format;

import java.util.ArrayList;
import java.util.List;

public class LayananAdapter extends RecyclerView.Adapter<LayananAdapter.VH> {

    public interface OnItemClick {
        void onClick(Layanan l);
    }

    private final List<Layanan> semua = new ArrayList<>();
    private final List<Layanan> tampil = new ArrayList<>();
    private final OnItemClick listener;

    public LayananAdapter(OnItemClick listener) {
        this.listener = listener;
    }

    public void setData(List<Layanan> data) {
        semua.clear();
        semua.addAll(data);
        filter("");
    }

    public void filter(String q) {
        String k = q.toLowerCase().trim();
        tampil.clear();
        for (Layanan l : semua) {
            if (k.isEmpty() || l.nama_layanan.toLowerCase().contains(k)) tampil.add(l);
        }
        notifyDataSetChanged();
    }

    public int jumlahTampil() {
        return tampil.size();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_layanan, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Layanan l = tampil.get(position);
        h.ivIkon.setImageResource(Ikon.layanan(l.nama_layanan, l.kategori));
        h.tvNama.setText(l.nama_layanan);
        h.tvKet.setText(Format.keterangan(l));
        h.tvHarga.setText(Format.rupiah(l.harga));
        h.itemView.setOnClickListener(v -> listener.onClick(l));
    }

    @Override
    public int getItemCount() {
        return tampil.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivIkon;
        TextView tvNama, tvKet, tvHarga;

        VH(@NonNull View v) {
            super(v);
            ivIkon = v.findViewById(R.id.ivIkon);
            tvNama = v.findViewById(R.id.tvNama);
            tvKet = v.findViewById(R.id.tvKet);
            tvHarga = v.findViewById(R.id.tvHarga);
        }
    }
}