package com.kholil.printku.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.model.AdminPesananItem;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.StatusUi;

import java.util.ArrayList;
import java.util.List;

public class AdminPesananAdapter extends RecyclerView.Adapter<AdminPesananAdapter.VH> {

    public interface OnItemClick {
        void onClick(AdminPesananItem p);
    }

    private final List<AdminPesananItem> data = new ArrayList<>();
    private final OnItemClick listener;

    public AdminPesananAdapter(OnItemClick listener) {
        this.listener = listener;
    }

    public void setData(List<AdminPesananItem> baru) {
        data.clear();
        data.addAll(baru);
        notifyDataSetChanged();
    }

    /** Dipakai juga oleh dashboard untuk mengisi kartu pesanan terbaru. */
    public static void isi(View v, AdminPesananItem p, boolean ringkas) {
        ((TextView) v.findViewById(R.id.tvKode)).setText("#" + p.kode_pesanan);
        StatusUi.pasang((TextView) v.findViewById(R.id.tvBadge), p.status_pesanan);
        ((TextView) v.findViewById(R.id.tvNama)).setText(p.nama == null ? "-" : p.nama);

        String ket;
        if (ringkas) {
            ket = p.layanan == null ? "-" : p.layanan;
        } else {
            ket = p.jumlah_halaman + " halaman"
                    + (p.ukuran_kertas != null ? " · " + p.ukuran_kertas : "")
                    + (p.jenis_cetak != null ? " · " + p.jenis_cetak : "");
        }
        ((TextView) v.findViewById(R.id.tvKet)).setText(ket);
        ((TextView) v.findViewById(R.id.tvHarga)).setText(Format.rupiah(p.total_biaya));
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_pesanan, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AdminPesananItem p = data.get(position);
        isi(h.itemView, p, false);
        h.itemView.setOnClickListener(v -> listener.onClick(p));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        VH(@NonNull View v) {
            super(v);
        }
    }
}