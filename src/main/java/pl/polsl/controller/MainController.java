package pl.polsl.controller;

import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.table.TableModel;
import pl.polsl.enums.IssueStatus;
import pl.polsl.enums.Priority;
import pl.polsl.exceptions.InvalidModelException;
import pl.polsl.main.BoardTableModel;
import pl.polsl.main.MainFrame;
import pl.polsl.model.Issue;
import pl.polsl.model.JiraManager;
import pl.polsl.model.Project;
import pl.polsl.model.User;

/**
 * Coordinates interactions between {@link MainFrame}, {@link JiraManager}, and
 * {@link BoardTableModel} following the MVC pattern.
 *
 * @author Oleksandr Holobokov
 * @version 1.0
 */
public class MainController {

    /** Main application window. */
    private final MainFrame view;
    /** Central in-memory domain manager. */
    private final JiraManager manager;
    /** Table model backing the Kanban board. */
    private final BoardTableModel boardTableModel;

    /**
     * Creates a controller bound to the given view and domain manager.
     *
     * @param view main application frame
     * @param manager domain state manager
     */
    public MainController(MainFrame view, JiraManager manager) {
        this.view = view;
        this.manager = manager;
        this.boardTableModel = new BoardTableModel();

        initBoardTable();
        initPriorityComboBox();
        initListeners();
        refreshAllComboBoxes();
        refreshBoard();
    }

    /**
     * Attaches {@link BoardTableModel} to the board table component.
     */
    private void initBoardTable() {
        view.getBoardTable().setModel(boardTableModel);
    }

    /**
     * Populates the priority combo box with {@link Priority} enum values.
     */
    @SuppressWarnings("unchecked")
    private void initPriorityComboBox() {
        JComboBox rawCombo = view.getIssuePriorityComboBox();
        rawCombo.setModel(new DefaultComboBoxModel<>(Priority.values()));
    }

    /**
     * Registers event listeners for view buttons and combo boxes.
     */
    private void initListeners() {
        view.getCreateProjectButton().addActionListener(e -> handleCreateProject());
        view.getCreateUserButton().addActionListener(e -> handleCreateUser());
        view.getCreateUserFromTableButton().addActionListener(e -> handleCreateUserFromTable());
        view.getAssignUserToProjectButton().addActionListener(e -> handleAssignUserToProject());
        view.getCreateIssueButton().addActionListener(e -> handleCreateIssue());
        view.getChooseProjectBoardComboBox().addActionListener(e -> refreshBoard());
        view.getEditIssueButton().addActionListener(e -> handleEditIssue());
    }

    /**
     * Handles creating a new project from the Projects tab fields.
     */
    private void handleCreateProject() {
        try {
            String key = view.getProjectKeyField().getText();
            String name = view.getProjectNameField().getText();
            manager.addProject(key, name);

            view.getProjectKeyField().setText("");
            view.getProjectNameField().setText("");
            refreshAllComboBoxes();
            refreshBoard();
        } catch (InvalidModelException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Handles creating a new user from the Users tab fields.
     */
    private void handleCreateUser() {
        try {
            String username = view.getUsernameField().getText();
            String fullName = view.getFullnameField().getText();
            manager.addUser(username, fullName);

            view.getUsernameField().setText("");
            view.getFullnameField().setText("");
            refreshAllComboBoxes();
        } catch (InvalidModelException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Handles creating a new user from a row in {@code usersTable}.
     */
    private void handleCreateUserFromTable() {
        try {
            int row = view.getUsersTable().getSelectedRow();
            TableModel model = view.getUsersTable().getModel();
            if (row < 0) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    Object u = model.getValueAt(i, 0);
                    Object f = model.getValueAt(i, 1);
                    if ((u != null && !u.toString().isBlank()) || (f != null && !f.toString().isBlank())) {
                        row = i;
                    }
                }
            }
            if (row < 0) {
                showError("Enter username and full name in the table first.");
                return;
            }

            Object rawUsername = model.getValueAt(row, 0);
            Object rawFullName = model.getValueAt(row, 1);
            String username = rawUsername != null ? rawUsername.toString() : "";
            String fullName = rawFullName != null ? rawFullName.toString() : "";

            manager.addUser(username, fullName);
            refreshAllComboBoxes();
        } catch (InvalidModelException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Handles assigning a selected user to a selected project.
     */
    private void handleAssignUserToProject() {
        try {
            Project project = (Project) view.getChooseProjectComboBox().getSelectedItem();
            User user = (User) view.getChooseUserComboBox().getSelectedItem();
            manager.assignUserToProject(project, user);
            JOptionPane.showMessageDialog(view, "User assigned to project.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidModelException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Handles creating a new issue from the Issues tab controls.
     */
    private void handleCreateIssue() {
        try {
            Project project = (Project) view.getIssueProjectComboBox().getSelectedItem();
            String title = view.getIssueTitleField().getText();
            Priority priority = (Priority) view.getIssuePriorityComboBox().getSelectedItem();
            User assignee = (User) view.getIssueAssigneeComboBox().getSelectedItem();

            manager.addIssue(project, title, priority, assignee);
            view.getIssueTitleField().setText("");
            refreshBoard();
        } catch (InvalidModelException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Handles editing status and assignee of the selected issue on the board.
     */
    private void handleEditIssue() {
        int viewRow = view.getBoardTable().getSelectedRow();
        int viewCol = view.getBoardTable().getSelectedColumn();
        if (viewRow < 0 || viewCol < 0) {
            showError("Select an issue cell on the board first.");
            return;
        }

        int modelCol = view.getBoardTable().convertColumnIndexToModel(viewCol);
        Issue selectedIssue = boardTableModel.getIssueAt(viewRow, modelCol);
        if (selectedIssue == null) {
            showError("Selected cell does not contain an issue.");
            return;
        }

        IssueStatus newStatus = (IssueStatus) JOptionPane.showInputDialog(
                view,
                "Choose new status:",
                "Edit Issue Status",
                JOptionPane.PLAIN_MESSAGE,
                null,
                IssueStatus.values(),
                selectedIssue.getStatus()
        );
        if (newStatus != null) {
            selectedIssue.setStatus(newStatus);
        }

        Project issueProject = selectedIssue.getProject();
        List<User> projectMembers = issueProject != null ? issueProject.getMembers() : List.of();
        if (projectMembers.isEmpty()) {
            JOptionPane.showMessageDialog(view, "No users assigned to this project.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        } else {
            User newAssignee = (User) JOptionPane.showInputDialog(
                    view,
                    "Choose assignee:",
                    "Edit Issue Assignee",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    projectMembers.toArray(),
                    selectedIssue.getAssignee()
            );
            if (newAssignee != null) {
                selectedIssue.setAssignee(newAssignee);
            }
        }

        refreshBoard();
    }

    /**
 * Refreshes all project and user combo boxes across tabs.
 */
    @SuppressWarnings("unchecked")
    private void refreshAllComboBoxes() {
        Object currentSelected = view.getChooseProjectBoardComboBox().getSelectedItem();
        Project selectedBoardProject = (currentSelected instanceof Project p) ? p : null;

        Project[] projectsArray = manager.getProjects().toArray(Project[]::new);

        JComboBox boardCombo = view.getChooseProjectBoardComboBox();
        boardCombo.setModel(new DefaultComboBoxModel<>(projectsArray));
        if (selectedBoardProject != null) {
            boardCombo.setSelectedItem(selectedBoardProject);
        }

        JComboBox issueProjectCombo = view.getIssueProjectComboBox();
        issueProjectCombo.setModel(new DefaultComboBoxModel<>(projectsArray));

        JComboBox assignProjectCombo = view.getChooseProjectComboBox();
        assignProjectCombo.setModel(new DefaultComboBoxModel<>(projectsArray));

        List<User> usersWithNull = new ArrayList<>();
        usersWithNull.add(null);
        usersWithNull.addAll(manager.getUsers());
        User[] usersWithNullArray = usersWithNull.toArray(User[]::new);
        User[] usersArray = manager.getUsers().toArray(User[]::new);

        JComboBox issueAssigneeCombo = view.getIssueAssigneeComboBox();
        issueAssigneeCombo.setModel(new DefaultComboBoxModel<>(usersWithNullArray));

        JComboBox assignUserCombo = view.getChooseUserComboBox();
        assignUserCombo.setModel(new DefaultComboBoxModel<>(usersArray));
    }

    /**
     * Refreshes the Kanban board for the project currently selected on the Board tab.
     */
    private void refreshBoard() {
        Project selectedProject = (Project) view.getChooseProjectBoardComboBox().getSelectedItem();
        if (selectedProject == null || selectedProject.getBoard() == null) {
            boardTableModel.setData(List.of(), List.of(), List.of(), List.of());
            return;
        }

        List<Issue> toDo = new ArrayList<>();
        List<Issue> inProgress = new ArrayList<>();
        List<Issue> inReview = new ArrayList<>();
        List<Issue> done = new ArrayList<>();

        for (Issue issue : selectedProject.getBoard().getIssues()) {
            switch (issue.getStatus()) {
                case TO_DO -> toDo.add(issue);
                case IN_PROGRESS -> inProgress.add(issue);
                case IN_REVIEW -> inReview.add(issue);
                case DONE -> done.add(issue);
            }
        }

        boardTableModel.setData(toDo, inProgress, inReview, done);
    }

    /**
     * Displays an error dialog with the given message.
     *
     * @param message error message to show
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}