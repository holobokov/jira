
package pl.polsl.main;

import pl.polsl.view.MainFrame;
import javax.swing.SwingUtilities;
import pl.polsl.controller.MainController;
import pl.polsl.model.JiraManager;
import pl.polsl.view.MainFrame;

/**
 * Starts the Jira Swing application.
 *
 * @author Oleksandr Holobokov
 * @version 1.1
 */
public class Main {

    /**
     * Creates the application entry-point object.
     */
    public Main() {
    }

    /**
     * Starts the Swing window. Model objects are created by GUI actions.
     *
     * @param args command-line arguments in the documented order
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
