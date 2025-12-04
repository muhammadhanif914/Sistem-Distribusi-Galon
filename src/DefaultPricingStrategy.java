public class DefaultPricingStrategy implements PricingStrategy {
    @Override
    public double calculateTotal(double unitPrice, int quantity, String role) {
        double total = unitPrice * quantity;
        if (role != null) {
            String r = role.toLowerCase();
            if (r.equals("toko")) {
                total *= 0.95; // 5% discount for toko
            } else if (r.equals("sales")) {
                total *= 0.97; // 3% discount for sales
            }
        }
        return total;
    }
}
