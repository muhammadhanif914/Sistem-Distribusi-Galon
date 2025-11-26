import java.time.LocalDateTime;
import java.io.Serializable;

public class Pesanan implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int barangId;
    private int jumlah;
    private String status;
    private String pemesan; // username pemesan
    private LocalDateTime waktu;

    public Pesanan(int id, int barangId, int jumlah, String pemesan) {
        this.id = id;
        this.barangId = barangId;
        this.jumlah = jumlah;
        this.pemesan = pemesan;
        this.status = "Pending";
        this.waktu = LocalDateTime.now();
    }

    public int getId() { return id; }
    public int getBarangId() { return barangId; }
    public int getJumlah() { return jumlah; }
    public String getPemesan() { return pemesan; }
    public String getStatus() { return status; }
    public LocalDateTime getWaktu() { return waktu; }

    public void setStatus(String status) { this.status = status; }
}
