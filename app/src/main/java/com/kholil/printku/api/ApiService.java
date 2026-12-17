package com.kholil.printku.api;

import com.kholil.printku.model.AdminDashboard;
import com.kholil.printku.model.AdminLaporan;
import com.kholil.printku.model.AdminLayanan;
import com.kholil.printku.model.AdminPelangganDetail;
import com.kholil.printku.model.AdminPelangganItem;
import com.kholil.printku.model.AdminPesananDetail;
import com.kholil.printku.model.AdminPesananItem;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.model.Layanan;
import com.kholil.printku.model.PesananBaru;
import com.kholil.printku.model.PesananDetail;
import com.kholil.printku.model.PesananItem;
import com.kholil.printku.model.User;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PartMap;
import retrofit2.http.Query;

public interface ApiService {
    @GET("layanan.php")
    Call<ApiResponse<List<Layanan>>> getLayanan();

    @POST("login.php")
    Call<ApiResponse<User>> login(@Body Map<String, String> body);

    @POST("register.php")
    Call<ApiResponse<Object>> register(@Body Map<String, String> body);

    @Multipart
    @POST("buat_pesanan.php")
    Call<ApiResponse<PesananBaru>> buatPesanan(@PartMap Map<String, RequestBody> fields,
                                               @Part MultipartBody.Part dokumen);

    @Multipart
    @POST("upload_bukti.php")
    Call<ApiResponse<Object>> uploadBukti(@PartMap Map<String, RequestBody> fields,
                                          @Part MultipartBody.Part bukti);

    @GET("pesanan_user.php")
    Call<ApiResponse<List<PesananItem>>> getPesanan(@Query("id_user") int idUser);

    @GET("detail_pesanan.php")
    Call<ApiResponse<PesananDetail>> getDetailPesanan(@Query("id_user") int idUser,
                                                      @Query("id_pesanan") int idPesanan);

    // ---- Admin: pesanan ----
    @GET("admin_dashboard.php")
    Call<ApiResponse<AdminDashboard>> adminDashboard(@Query("id_admin") int idAdmin);

    @GET("admin_pesanan.php")
    Call<ApiResponse<List<AdminPesananItem>>> adminPesanan(@Query("id_admin") int idAdmin);

    @GET("admin_detail.php")
    Call<ApiResponse<AdminPesananDetail>> adminDetail(@Query("id_admin") int idAdmin,
                                                      @Query("id_pesanan") int idPesanan);

    @POST("admin_verifikasi.php")
    Call<ApiResponse<Object>> adminVerifikasi(@Body Map<String, String> body);

    @POST("admin_status.php")
    Call<ApiResponse<Object>> adminStatus(@Body Map<String, String> body);

    // ---- Admin: layanan ----
    @GET("admin_layanan.php")
    Call<ApiResponse<List<AdminLayanan>>> adminLayananList(@Query("id_admin") int idAdmin);

    @POST("admin_layanan_simpan.php")
    Call<ApiResponse<Object>> adminLayananSimpan(@Body Map<String, String> body);

    @POST("admin_layanan_status.php")
    Call<ApiResponse<Object>> adminLayananStatus(@Body Map<String, String> body);

    @POST("admin_layanan_hapus.php")
    Call<ApiResponse<Object>> adminLayananHapus(@Body Map<String, String> body);

    // ---- Admin: pelanggan ----
    @GET("admin_pelanggan.php")
    Call<ApiResponse<List<AdminPelangganItem>>> adminPelanggan(@Query("id_admin") int idAdmin);

    @GET("admin_pelanggan_detail.php")
    Call<ApiResponse<AdminPelangganDetail>> adminPelangganDetail(@Query("id_admin") int idAdmin,
                                                                 @Query("id_pelanggan") int idPelanggan);

    @POST("admin_pelanggan_simpan.php")
    Call<ApiResponse<Object>> adminPelangganSimpan(@Body Map<String, String> body);

    @GET("admin_pelanggan_pesanan.php")
    Call<ApiResponse<List<AdminPesananItem>>> adminPelangganPesanan(@Query("id_admin") int idAdmin,
                                                                    @Query("id_pelanggan") int idPelanggan);

    // ---- Admin: laporan ----
    @GET("admin_laporan.php")
    Call<ApiResponse<AdminLaporan>> adminLaporan(@Query("id_admin") int idAdmin,
                                                 @Query("periode") String periode);

    // ---- Profil ----
    @GET("profil.php")
    Call<ApiResponse<User>> getProfil(@Query("id_user") int idUser);

    @POST("update_profil.php")
    Call<ApiResponse<Object>> updateProfil(@Body Map<String, String> body);

    // ---- Lupa kata sandi ----
    @POST("lupa_sandi.php")
    Call<ApiResponse<Object>> lupaSandi(@Body Map<String, String> body);
}