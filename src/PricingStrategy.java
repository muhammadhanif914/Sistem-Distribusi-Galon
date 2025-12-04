public interface PricingStrategy {
    double calculateTotal(double unitPrice, int quantity, String role);
}
