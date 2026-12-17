package com.kholil.printku.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.model.AdminLayanan;
import com.kholil.printku.util.Format;

import java.util.ArrayList;
import java.util.List;

public class AdminLayananAdapter extends RecyclerView.Adapter<AdminLayananAdapter.VH> {

    public interface Aksi {
        void edit(AdminLayanan l);
        void ubahStatus(AdminLayanan l, boolean aktif);
    }

    private final List<AdminLayanan> semua = new ArrayList<>();
    private final List<AdminLayanan> tampil = new ArrayList<>();
    private final Aksi aksi;
    private String query = "";

    public AdminLayananAdapter(Aksi aksi) {
        this.aksi = aksi;
    }

    public void setData(List<AdminLayanan> data) {
        semua.clear();
        semua.addAll(data);
        filter(query);
    }

    public void filter(String q) {
        query = q == null ? "" : q.toLowerCase().trim();
        tampil.clear();
        for (AdminLayanan l : semua) {
            if (query.isEmpty() || l.nama_layanan.toLowerCase().contains(query)) tampil.add(l);
        }
        notifyDataSetChanged();
    }

    public int jumlahTampil() {
        return tampil.size();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_layanan, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AdminLayanan l = tampil.get(position);
        boolean aktif = "aktif".equals(l.status);

        h.tvNama.setText(l.nama_layanan);
        h.tvKet.setText(keterangan(l));
        h.tvHarga.setText(Format.rupiah(l.harga));
        h.tvLabelStatus.setText(aktif ? "Aktif" : "Nonaktif");
        h.itemView.setAlpha(aktif ? 1f : 0.6f);

        h.sw.setOnCheckedChangeListener(null); // cegah pemicu palsu saat daur ulang tampilan
        h.sw.setChecked(aktif);
        h.sw.setOnCheckedChangeListener((b, checked) -> {
            l.status = checked ? "aktif" : "nonaktif";
            h.tvLabelStatus.setText(checked ? "Aktif" : "Nonaktif");
            h.itemView.setAlpha(checked ? 1f : 0.6f);
            aksi.ubahStatus(l, checked);
        });

        h.tvEdit.setOnClickListener(v -> aksi.edit(l));
        h.itemView.setOnClickListener(v -> aksi.edit(l));
    }

    @Override
    public int getItemCount() {
        return tampil.size();
    }

    private String keterangan(AdminLayanan l) {
        List<String> p = new ArrayList<>();
        if (l.ukuran_kertas != null && !l.ukuran_kertas.isEmpty()) p.add(l.ukuran_kertas);
        if (l.jenis_kertas != null && !l.jenis_kertas.isEmpty()) p.add(l.jenis_kertas);
        if (l.satuan != null && !l.satuan.isEmpty()) p.add("per " + l.satuan);
        return p.isEmpty() ? "-" : android.text.TextUtils.join(" · ", p);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvNama, tvKet, tvHarga, tvLabelStatus, tvEdit;
        SwitchCompat sw;

        VH(@NonNull View v) {
            super(v);
            tvNama = v.findViewById(R.id.tvNama);
            tvKet = v.findViewById(R.id.tvKet);
            tvHarga = v.findViewById(R.id.tvHarga);
            tvLabelStatus = v.findViewById(R.id.tvLabelStatus);
            tvEdit = v.findViewById(R.id.tvEdit);
            sw = v.findViewById(R.id.swAktif);
        }
    }
}