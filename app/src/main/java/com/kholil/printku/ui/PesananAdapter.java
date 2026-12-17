package com.kholil.printku.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.model.PesananItem;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.StatusUi;

import java.util.ArrayList;
import java.util.List;

public class PesananAdapter extends RecyclerView.Adapter<PesananAdapter.VH> {

    public interface OnItemClick {
        void onClick(PesananItem p);
    }

    private final List<PesananItem> semua = new ArrayList<>();
    private final List<PesananItem> tampil = new ArrayList<>();
    private final OnItemClick listener;
    private int mode = 0; // 0 = semua, 1 = aktif, 2 = selesai

    public PesananAdapter(OnItemClick listener) {
        this.listener = listener;
    }

    public void setData(List<PesananItem> data) {
        semua.clear();
        semua.addAll(data);
        terapkan();
    }

    public void setMode(int m) {
        mode = m;
        terapkan();
    }

    public int jumlahTampil() {
        return tampil.size();
    }

    private void terapkan() {
        tampil.clear();
        for (PesananItem p : semua) {
            boolean aktif = StatusUi.aktif(p.status_pesanan);
            if (mode == 0 || (mode == 1 && aktif) || (mode == 2 && !aktif)) tampil.add(p);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pesanan, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        PesananItem p = tampil.get(position);
        h.tvKode.setText("#" + p.kode_pesanan);
        h.tvTanggal.setText(Format.tanggal(p.tanggal_pesanan));
        h.tvNamaFile.setText(p.nama_file == null ? "(dokumen)" : p.nama_file);
        h.tvKet.setText(p.jumlah_halaman + " halaman · " + (p.layanan == null ? "-" : p.layanan));
        h.tvHarga.setText(Format.rupiah(p.total_biaya));
        StatusUi.pasang(h.tvBadge, p.status_pesanan);
        h.itemView.setOnClickListener(v -> listener.onClick(p));
    }

    @Override
    public int getItemCount() {
        return tampil.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvKode, tvTanggal, tvNamaFile, tvKet, tvHarga, tvBadge;

        VH(@NonNull View v) {
            super(v);
            tvKode = v.findViewById(R.id.tvKode);
            tvTanggal = v.findViewById(R.id.tvTanggal);
            tvNamaFile = v.findViewById(R.id.tvNamaFile);
            tvKet = v.findViewById(R.id.tvKet);
            tvHarga = v.findViewById(R.id.tvHarga);
            tvBadge = v.findViewById(R.id.tvBadge);
        }
    }
}