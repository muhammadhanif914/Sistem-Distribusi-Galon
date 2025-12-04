import java.time.LocalDateTime;
import java.io.Serializable;

public class Pesanan implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int barangId;
    private int jumlah;
    private String status;
    private String detailStatus;
    private String pemesan; // username pemesan
    private LocalDateTime waktu;
    private LocalDateTime waktuUpdate;

    public Pesanan(int id, int barangId, int jumlah, String pemesan) {
        this.id = id;
        this.barangId = barangId;
        this.jumlah = jumlah;
        this.pemesan = pemesan;
        this.status = "Pending";
        this.detailStatus = "Pesanan diterima, menunggu pemrosesan distributor";
        this.waktu = LocalDateTime.now();
        this.waktuUpdate = LocalDateTime.now();
    }

    public int getId() { return id; }
    public int getBarangId() { return barangId; }
    public int getJumlah() { return jumlah; }
    public String getPemesan() { return pemesan; }
    public String getStatus() { return status; }
    public String getDetailStatus() { return detailStatus; }
    public LocalDateTime getWaktu() { return waktu; }
    public LocalDateTime getWaktuUpdate() { return waktuUpdate; }

    public void setStatus(String status) { 
        this.status = status;
        this.waktuUpdate = LocalDateTime.now();
    }
    
    public void setDetailStatus(String detailStatus) {
        this.detailStatus = detailStatus;
        this.waktuUpdate = LocalDateTime.now();
    }
    
    public void updateStatus(String status, String detailStatus) {
        this.status = status;
        this.detailStatus = detailStatus;
        this.waktuUpdate = LocalDateTime.now();
    }
}
