import javax.swing.JPanel;

public class PanelFactory {
    public static JPanel createForRole(String role, MainGUI gui) {
        if (role != null && role.equalsIgnoreCase("distributor")) {
            return gui.createDistributorPanel();
        }
        return gui.createCustomerPanel();
    }
}
