package app;

import gui.AuctionGUI;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;

/** Starts the program: loads the data and opens the window. */
public class AuctionMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AuctionSystem system = new AuctionSystem(AuctionSystem.DEFAULT_DATA_DIR);
            try {
                system.start();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "The saved data could not be loaded:\n" + e.getMessage(),
                        "Cannot start", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }
            new AuctionGUI(new AuctionManager(system)).setVisible(true);
        });
    }
}
