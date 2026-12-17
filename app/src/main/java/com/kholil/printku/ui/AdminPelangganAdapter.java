package com.kholil.printku.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.model.AdminPelangganItem;

import java.util.ArrayList;
import java.util.List;

public class AdminPelangganAdapter extends RecyclerView.Adapter<AdminPelangganAdapter.VH> {

    public interface OnItemClick {
        void onClick(AdminPelangganItem p);
    }

    private final List<AdminPelangganItem> semua = new ArrayList<>();
    private final List<AdminPelangganItem> tampil = new ArrayList<>();
    private final OnItemClick listener;
    private String query = "";
    private int status = 0; // 0 = semua, 1 = aktif, 2 = nonaktif

    public AdminPelangganAdapter(OnItemClick listener) {
        this.listener = listener;
    }

    public void setData(List<AdminPelangganItem> data) {
        semua.clear();
        semua.addAll(data);
        filter(query);
    }

    public void setStatus(int s) {
        status = s;
        filter(query);
    }

    public void filter(String q) {
        query = q == null ? "" : q.toLowerCase().trim();
        tampil.clear();
        for (AdminPelangganItem p : semua) {
            if (status != 0 && ("aktif".equals(p.status_akun)) != (status == 1)) continue;
            if (query.isEmpty()
                    || cocok(p.nama, query) || cocok(p.email, query) || cocok(p.no_telepon, query)) {
                tampil.add(p);
            }
        }
        notifyDataSetChanged();
    }

    private boolean cocok(String s, String q) {
        return s != null && s.toLowerCase().contains(q);
    }

    public int total() {
        return semua.size();
    }

    public int jumlahTampil() {
        return tampil.size();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_pelanggan, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AdminPelangganItem p = tampil.get(position);
        boolean aktif = "aktif".equals(p.status_akun);

        h.tvNama.setText(p.nama);
        h.tvEmail.setText(p.email);
        h.tvJumlah.setText(p.jumlah_pesanan + " pesanan");

        h.tvBadge.setText(aktif ? "Aktif" : "Nonaktif");
        h.tvBadge.setBackgroundResource(aktif ? R.drawable.bg_info : R.drawable.bg_badge_merah);
        h.tvBadge.setTextColor(h.itemView.getContext().getColor(aktif ? R.color.teal : R.color.merah));
        float d = h.itemView.getResources().getDisplayMetrics().density;
        h.tvBadge.setPadding((int) (12 * d), (int) (5 * d), (int) (12 * d), (int) (5 * d));

        h.itemView.setAlpha(aktif ? 1f : 0.7f);
        h.itemView.setOnClickListener(v -> listener.onClick(p));
    }

    @Override
    public int getItemCount() {
        return tampil.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvNama, tvEmail, tvJumlah, tvBadge;

        VH(@NonNull View v) {
            super(v);
            tvNama = v.findViewById(R.id.tvNama);
            tvEmail = v.findViewById(R.id.tvEmail);
            tvJumlah = v.findViewById(R.id.tvJumlah);
            tvBadge = v.findViewById(R.id.tvBadge);
        }
    }
}