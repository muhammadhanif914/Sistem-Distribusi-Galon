public class SummaryReportDecorator extends ReportDecorator {
    private final BarangService barangService;
    private final PesananService pesananService;

    public SummaryReportDecorator(BarangService bs, PesananService ps) {
        this.barangService = bs;
        this.pesananService = ps;
    }

    @Override
    public String decorate(String baseReport) {
        int totalBarang = 0;
        int totalPesanan = 0;
        try {
            totalBarang = barangService.getAllBarang().size();
        } catch (Exception ignored) {}
        try {
            totalPesanan = pesananService.getAllPesanan().size();
        } catch (Exception ignored) {}
        String summary = String.format("%n--- Ringkasan ---%nTotal Barang: %d%nTotal Pesanan: %d%n", totalBarang, totalPesanan);
        return baseReport + summary;
    }
}
