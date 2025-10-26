// Main.java
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        MemberRepository repo = new MemberRepository();
        // try load default files if present
        try {
            repo.loadFromFile("member_data.csv");
            System.out.println("Loaded member_data.csv");
        } catch (Exception e) {
            System.out.println("No default members loaded: " + e.getMessage());
        }
        // CLI to choose mode
        String[] options = {"GUI", "TextUI", "Exit"};
        int sel = JOptionPane.showOptionDialog(null, "Choose interface mode", "MMS Launcher",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (sel == 0) {
            // GUI
            SwingUtilities.invokeLater(() -> {
                GUIManager gui = new GUIManager(repo);
                gui.initGUI();
            });
        } else if (sel == 1) {
            // Text UI
            TextUI tui = new TextUI(repo);
            tui.run();
            System.exit(0);
        } else {
            System.exit(0);
        }
    }
}
