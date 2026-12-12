package pl.polsl.main;

import javax.swing.SwingUtilities;
import lombok.NoArgsConstructor;
import pl.polsl.controller.MainController;
import pl.polsl.model.JiraManager;
import pl.polsl.view.MainFrame;

/**
 * Starts the Jira Swing application.
 *
 * @author Oleksandr Holobokov
 * @version 1.2
 */
@NoArgsConstructor
public class Main {

    /**
     * Starts the Swing window. Model objects are created by GUI actions.
     *
     * @param args optional command-line arguments (unused in GUI mode)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JiraManager manager = new JiraManager();
            MainFrame frame = new MainFrame();
            new MainController(frame, manager);
            frame.setVisible(true);
        });
    }
}
