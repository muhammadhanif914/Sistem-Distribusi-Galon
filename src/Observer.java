public interface Observer {
    // event: short event name, data: optional payload (Barang, Pesanan, etc.)
    void update(String event, Object data);
}
