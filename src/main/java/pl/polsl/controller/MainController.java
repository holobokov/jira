package pl.polsl.controller;

import java.awt.Component;
import java.awt.Container;
import java.awt.FocusTraversalPolicy;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableModel;
import pl.polsl.enums.IssueStatus;
import pl.polsl.enums.Priority;
import pl.polsl.exceptions.InvalidModelException;
import pl.polsl.model.Issue;
import pl.polsl.model.JiraManager;
import pl.polsl.model.Project;
import pl.polsl.model.User;
import pl.polsl.view.BoardTableModel;
import pl.polsl.view.MainFrame;

/**
 * Coordinates interactions between {@link MainFrame}, {@link JiraManager}, and
 * {@link BoardTableModel} following the MVC pattern.
 *
 * @author Oleksandr Holobokov
 * @version 1.1
 */
public class MainController {

    /** Display label used for unassigned user options in combo boxes. */
    private static final String UNASSIGNED_LABEL = "-- Unassigned --";

    /** Main application window. */
    private final MainFrame view;
    /** Central in-memory domain manager. */
    private final JiraManager manager;
    /** Table model backing the Kanban board. */
    private final BoardTableModel boardTableModel;
    /** Suppresses cascading combo box listeners while models are being rebuilt. */
    private boolean refreshingModels;

    /**
     * Creates a controller bound to the given view and domain manager.
     *
     * @param view main application frame
     * @param manager domain state manager
     */
    public MainController(MainFrame view, JiraManager manager) {
        this.view = Objects.requireNonNull(view, "View must not be null.");
        this.manager = Objects.requireNonNull(manager, "Manager must not be null.");
        this.boardTableModel = new BoardTableModel();

        initTables();
        initComboBoxRenderers();
        initPriorityComboBox();
        refreshAllComboBoxes();
        refreshBoard();
        initListeners();
        initMainAccessibility();
        initProjectsAccessibility();
        initUsersAccessibility();
        initIssuesAccessibility();
        initBoardAccessibility();
    }

    /**
     * Configures table models, selection modes, and inline editor focus behavior.
     */
    private void initTables() {
        view.getBoardTable().setModel(boardTableModel);

        JTable usersTable = view.getUsersTable();
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        usersTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
    }

    /**
     * Attaches custom cell renderers to project and user combo boxes so presentation
     * formatting stays decoupled from domain {@code toString()} implementations.
     */
    private void initComboBoxRenderers() {
        ListCellRenderer<? super Project> projectRenderer = createProjectRenderer();
        view.getChooseProjectComboBox().setRenderer(projectRenderer);
        view.getIssueProjectComboBox().setRenderer(projectRenderer);
        view.getChooseProjectBoardComboBox().setRenderer(projectRenderer);

        view.getChooseUserComboBox().setRenderer(createUserRenderer(""));
        view.getIssueAssigneeComboBox().setRenderer(createUserRenderer(UNASSIGNED_LABEL));
    }

    /**
     * Creates a renderer displaying projects as {@code KEY - Name}.
     *
     * @return list cell renderer for projects
     */
    private ListCellRenderer<Object> createProjectRenderer() {
        return new DefaultListCellRenderer() {
            /**
             * Configures the renderer label to display a project as {@code KEY - Name},
             * or an empty string when {@code value} is {@code null}.
             *
             * @param list list being painted
             * @param value item value to render
             * @param index cell index
             * @param isSelected {@code true} if the specified cell is selected
             * @param cellHasFocus {@code true} if the specified cell has focus
             * @return component used to draw the list cell
             */
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("");
                } else if (value instanceof Project p) {
                    setText(p.getKey() + " - " + p.getName());
                }
                return this;
            }
        };
    }

    /**
     * Creates a renderer displaying users as {@code username (Full Name)} and
     * rendering {@code null} entries with the supplied placeholder text.
     *
     * @param nullPlaceholder label rendered when an item is {@code null}
     * @return list cell renderer for users
     */
    private ListCellRenderer<Object> createUserRenderer(String nullPlaceholder) {
        return new DefaultListCellRenderer() {
            /**
             * Configures the renderer label to display a user as {@code username (Full Name)},
             * or the placeholder label when {@code value} is {@code null}.
             *
             * @param list list being painted
             * @param value item value to render
             * @param index cell index
             * @param isSelected {@code true} if the specified cell is selected
             * @param cellHasFocus {@code true} if the specified cell has focus
             * @return component used to draw the list cell
             */
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText(nullPlaceholder);
                } else if (value instanceof User u) {
                    setText(u.getUsername() + " (" + u.getFullName() + ")");
                }
                return this;
            }
        };
    }

    /**
     * Populates the priority combo box with {@link Priority} enum values.
     */
    private void initPriorityComboBox() {
        view.getIssuePriorityComboBox().setModel(new DefaultComboBoxModel<>(Priority.values()));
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
        view.getIssueProjectComboBox().addActionListener(e -> {
            if (!refreshingModels) {
                refreshIssueAssigneeComboBox();
            }
        });
        view.getChooseProjectBoardComboBox().addActionListener(e -> {
            if (!refreshingModels) {
                refreshBoard();
            }
        });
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
     * Handles creating a new user from a row in {@code usersTable}, committing
     * any active cell editor first and clearing the processed row on success.
     */
    private void handleCreateUserFromTable() {
        try {
            JTable table = view.getUsersTable();
            if (table.isEditing() && !table.getCellEditor().stopCellEditing()) {
                return;
            }

            TableModel model = table.getModel();
            int viewRow = table.getSelectedRow();
            int row = viewRow >= 0 ? table.convertRowIndexToModel(viewRow) : -1;

            if (row >= 0 && !isRowPopulated(model, row)) {
                row = -1;
            }
            if (row < 0) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (isRowPopulated(model, i)) {
                        row = i;
                        break;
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
            model.setValueAt(null, row, 0);
            model.setValueAt(null, row, 1);
            table.clearSelection();
            refreshAllComboBoxes();
        } catch (InvalidModelException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Checks whether at least one cell in the given {@code usersTable} row contains text.
     *
     * @param model table model to inspect
     * @param row model row index
     * @return {@code true} if username or full name cell is non-blank
     */
    private boolean isRowPopulated(TableModel model, int row) {
        Object u = model.getValueAt(row, 0);
        Object f = model.getValueAt(row, 1);
        return (u != null && !u.toString().isBlank())
                || (f != null && !f.toString().isBlank());
    }

    /**
     * Handles assigning a selected user to a selected project.
     */
    private void handleAssignUserToProject() {
        try {
            Project project = getSelectedProject(view.getChooseProjectComboBox());
            User user = getSelectedUser(view.getChooseUserComboBox());
            manager.assignUserToProject(project, user);
            refreshIssueAssigneeComboBox();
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
            Project project = getSelectedProject(view.getIssueProjectComboBox());
            String title = view.getIssueTitleField().getText();
            Priority priority = (view.getIssuePriorityComboBox().getSelectedItem() instanceof Priority p)
                    ? p : null;
            User assignee = getSelectedUser(view.getIssueAssigneeComboBox());

            manager.addIssue(project, title, priority, assignee);
            view.getIssueTitleField().setText("");
            refreshBoard();
        } catch (InvalidModelException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Handles editing status and assignee of the selected issue on the board
     * through a single consolidated dialog and delegates persistence to {@link JiraManager}.
     */
    private void handleEditIssue() {
        JTable boardTable = view.getBoardTable();
        int viewRow = boardTable.getSelectedRow();
        int viewCol = boardTable.getSelectedColumn();
        if (viewRow < 0 || viewCol < 0) {
            showError("Select an issue cell on the board first.");
            return;
        }

        int modelRow = boardTable.convertRowIndexToModel(viewRow);
        int modelCol = boardTable.convertColumnIndexToModel(viewCol);
        Issue selectedIssue = boardTableModel.getIssueAt(modelRow, modelCol);
        if (selectedIssue == null) {
            showError("Selected cell does not contain an issue.");
            return;
        }

        JComboBox<IssueStatus> statusBox = new JComboBox<>(IssueStatus.values());
        statusBox.setSelectedItem(selectedIssue.getStatus());
        statusBox.setToolTipText("Select updated workflow status");
        statusBox.getAccessibleContext().setAccessibleName("Issue status");
        statusBox.getAccessibleContext().setAccessibleDescription("Combo box for changing the issue status");

        List<User> assigneeOptions = new ArrayList<>();
        assigneeOptions.add(null);
        Project issueProject = selectedIssue.getProject();
        if (issueProject != null) {
            assigneeOptions.addAll(issueProject.getMembers());
        }
        JComboBox<User> assigneeBox = new JComboBox<>(assigneeOptions.toArray(User[]::new));
        assigneeBox.setRenderer(createUserRenderer(UNASSIGNED_LABEL));
        assigneeBox.setSelectedItem(selectedIssue.getAssignee());
        assigneeBox.setToolTipText("Select a project member or leave unassigned");
        assigneeBox.getAccessibleContext().setAccessibleName("Issue assignee");
        assigneeBox.getAccessibleContext().setAccessibleDescription(
                "Combo box for assigning the issue to a project member or unassigning it");

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setDisplayedMnemonic(KeyEvent.VK_S);
        statusLabel.setLabelFor(statusBox);

        JLabel assigneeLabel = new JLabel("Assignee:");
        assigneeLabel.setDisplayedMnemonic(KeyEvent.VK_A);
        assigneeLabel.setLabelFor(assigneeBox);

        JPanel editPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        editPanel.add(statusLabel);
        editPanel.add(statusBox);
        editPanel.add(assigneeLabel);
        editPanel.add(assigneeBox);

        int result = JOptionPane.showConfirmDialog(
                view,
                editPanel,
                "Edit Issue " + selectedIssue.getIssueKey(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                IssueStatus newStatus = (statusBox.getSelectedItem() instanceof IssueStatus s) ? s : null;
                User newAssignee = (assigneeBox.getSelectedItem() instanceof User u) ? u : null;
                manager.updateIssue(selectedIssue, newStatus, newAssignee);
                refreshBoard();
            } catch (InvalidModelException ex) {
                showError(ex.getMessage());
            }
        }
    }

    /**
     * Safely extracts the selected {@link Project} from a combo box.
     *
     * @param comboBox project combo box
     * @return selected project or {@code null}
     */
    private Project getSelectedProject(JComboBox<Project> comboBox) {
        return (comboBox.getSelectedItem() instanceof Project p) ? p : null;
    }

    /**
     * Safely extracts the selected {@link User} from a combo box.
     *
     * @param comboBox user combo box
     * @return selected user or {@code null}
     */
    private User getSelectedUser(JComboBox<User> comboBox) {
        return (comboBox.getSelectedItem() instanceof User u) ? u : null;
    }

    /**
     * Replaces a combo box model while preserving its previously selected item
     * whenever that item remains present in the new model.
     *
     * @param <T> element type of the combo box
     * @param comboBox target combo box
     * @param items replacement items
     * @param allowNullSelection whether {@code null} is a valid explicit choice
     */
    private <T> void updateComboBoxModel(JComboBox<T> comboBox, T[] items, boolean allowNullSelection) {
        Object previous = comboBox.getSelectedItem();
        DefaultComboBoxModel<T> model = new DefaultComboBoxModel<>(items);
        comboBox.setModel(model);
        if (previous != null && model.getIndexOf(previous) >= 0) {
            comboBox.setSelectedItem(previous);
        } else if (previous == null && allowNullSelection && items.length > 0 && items[0] == null) {
            comboBox.setSelectedItem(null);
        }
    }

    /**
     * Refreshes all project and user combo boxes across tabs while preserving
     * existing user selections.
     */
    private void refreshAllComboBoxes() {
        refreshingModels = true;
        try {
            Project[] projectsArray = manager.getProjects().toArray(Project[]::new);
            updateComboBoxModel(view.getChooseProjectBoardComboBox(), projectsArray, false);
            updateComboBoxModel(view.getIssueProjectComboBox(), projectsArray, false);
            updateComboBoxModel(view.getChooseProjectComboBox(), projectsArray, false);

            User[] usersArray = manager.getUsers().toArray(User[]::new);
            updateComboBoxModel(view.getChooseUserComboBox(), usersArray, false);

            refreshIssueAssigneeComboBox();
        } finally {
            refreshingModels = false;
        }
    }

    /**
     * Populates {@code issueAssigneeComboBox} with {@code null} (unassigned) followed
     * by the members belonging to the currently selected project on the Issues tab.
     */
    private void refreshIssueAssigneeComboBox() {
        Project selectedIssueProject = getSelectedProject(view.getIssueProjectComboBox());
        List<User> eligibleAssignees = new ArrayList<>();
        eligibleAssignees.add(null);
        if (selectedIssueProject != null) {
            eligibleAssignees.addAll(selectedIssueProject.getMembers());
        }
        updateComboBoxModel(
                view.getIssueAssigneeComboBox(),
                eligibleAssignees.toArray(User[]::new),
                true
        );
    }

    /**
     * Refreshes the Kanban board for the project currently selected on the Board tab.
     */
    private void refreshBoard() {
        Project selectedProject = getSelectedProject(view.getChooseProjectBoardComboBox());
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
     * Configures accessibility, tab tooltips, and {@code Alt+1..4} mnemonics
     * on the top-level tabbed pane.
     */
    private void initMainAccessibility() {
        JTabbedPane tabs = view.getMainTabbedPane();
        tabs.getAccessibleContext().setAccessibleName("Application sections");
        tabs.getAccessibleContext().setAccessibleDescription(
                "Tabbed navigation between Projects, Users, Issues, and Board views");

        tabs.setToolTipTextAt(0, "Create projects and assign members (Alt+1)");
        tabs.setToolTipTextAt(1, "Register application users (Alt+2)");
        tabs.setToolTipTextAt(2, "Create issues for projects (Alt+3)");
        tabs.setToolTipTextAt(3, "View and edit issues on the Kanban board (Alt+4)");

        tabs.setMnemonicAt(0, KeyEvent.VK_1);
        tabs.setMnemonicAt(1, KeyEvent.VK_2);
        tabs.setMnemonicAt(2, KeyEvent.VK_3);
        tabs.setMnemonicAt(3, KeyEvent.VK_4);
    }

    /**
     * Configures accessibility, tooltips on interactive controls, label links,
     * and Tab order for the Issues tab.
     */
    private void initIssuesAccessibility() {
        view.getIssueTitleField().setToolTipText("Short summary of the task or bug");
        view.getIssuePriorityComboBox().setToolTipText("Select issue priority level");
        view.getIssueAssigneeComboBox().setToolTipText("Optional project member assigned to the issue");
        view.getIssueProjectComboBox().setToolTipText("Target project where the issue will be created");
        view.getCreateIssueButton().setToolTipText("Create a new issue (Alt+I)");

        view.getIssueTitleField().getAccessibleContext().setAccessibleName("Issue title");
        view.getIssueTitleField().getAccessibleContext()
                .setAccessibleDescription("Text field for entering the title of the new issue");

        view.getIssuePriorityComboBox().getAccessibleContext().setAccessibleName("Issue priority");
        view.getIssuePriorityComboBox().getAccessibleContext()
                .setAccessibleDescription("Combo box for selecting issue priority");

        view.getIssueAssigneeComboBox().getAccessibleContext().setAccessibleName("Issue assignee");
        view.getIssueAssigneeComboBox().getAccessibleContext()
                .setAccessibleDescription("Combo box for choosing an assigned project member or leaving unassigned");

        view.getIssueProjectComboBox().getAccessibleContext().setAccessibleName("Issue project");
        view.getIssueProjectComboBox().getAccessibleContext()
                .setAccessibleDescription("Combo box for selecting the project owning the issue");

        view.getCreateIssueButton().getAccessibleContext().setAccessibleName("Create issue");
        view.getCreateIssueButton().getAccessibleContext()
                .setAccessibleDescription("Creates the issue with the entered details");

        view.getIssueTitleLabel().setDisplayedMnemonic(KeyEvent.VK_T);
        view.getIssueTitleLabel().setLabelFor(view.getIssueTitleField());

        view.getIssuePriorityLabel().setDisplayedMnemonic(KeyEvent.VK_R);
        view.getIssuePriorityLabel().setLabelFor(view.getIssuePriorityComboBox());

        view.getIssueAssigneeLabel().setDisplayedMnemonic(KeyEvent.VK_A);
        view.getIssueAssigneeLabel().setLabelFor(view.getIssueAssigneeComboBox());

        view.getIssueProjectLabel().setDisplayedMnemonic(KeyEvent.VK_P);
        view.getIssueProjectLabel().setLabelFor(view.getIssueProjectComboBox());

        view.getCreateIssueButton().setMnemonic(KeyEvent.VK_I);

        installTabOrder(view.getIssuesPanel(), List.of(
                view.getIssueTitleField(),
                view.getIssuePriorityComboBox(),
                view.getIssueAssigneeComboBox(),
                view.getIssueProjectComboBox(),
                view.getCreateIssueButton()
        ));
    }

    /**
     * Configures accessibility, tooltips, label links, and Tab order
     * for the Board tab.
     */
    private void initBoardAccessibility() {
        view.getChooseProjectBoardComboBox().setToolTipText("Select a project to view its Kanban board");
        view.getBoardTable().setToolTipText(
                "Kanban board displaying issues by status (use Ctrl+Tab to move focus out of table)");
        view.getEditIssueButton().setToolTipText("Edit the selected issue (Alt+E)");

        view.getChooseProjectBoardComboBox().getAccessibleContext().setAccessibleName("Board project");
        view.getChooseProjectBoardComboBox().getAccessibleContext()
                .setAccessibleDescription("Combo box for selecting which project's board to display");

        view.getBoardTable().getAccessibleContext().setAccessibleName("Kanban board table");
        view.getBoardTable().getAccessibleContext().setAccessibleDescription(
                "Table containing issues categorized into TO DO, IN PROGRESS, IN REVIEW, and DONE columns. "
                + "Use Ctrl+Tab or Ctrl+Shift+Tab to move focus outside the table");

        view.getEditIssueButton().getAccessibleContext().setAccessibleName("Edit issue");
        view.getEditIssueButton().getAccessibleContext().setAccessibleDescription(
                "Opens a dialog to edit the status and assignee of the issue selected in the table");

        view.getChooseProjectBoardLabel().setDisplayedMnemonic(KeyEvent.VK_P);
        view.getChooseProjectBoardLabel().setLabelFor(view.getChooseProjectBoardComboBox());

        view.getEditIssueButton().setMnemonic(KeyEvent.VK_E);

        installTabOrder(view.getBoardPanel(), List.of(
                view.getChooseProjectBoardComboBox(),
                view.getBoardTable(),
                view.getEditIssueButton()
        ));
    }

    /**
     * Configures accessibility, tooltips, label links, and Tab order
     * for the Projects tab.
     */
    private void initProjectsAccessibility() {
        view.getProjectNameField().setToolTipText("Enter the full name of the project");
        view.getProjectKeyField().setToolTipText("Enter a unique short key for the project (e.g. WEB)");
        view.getCreateProjectButton().setToolTipText("Create a new project (Alt+C)");
        view.getChooseUserComboBox().setToolTipText("Select a user to assign to a project");
        view.getChooseProjectComboBox().setToolTipText("Select a project for user assignment");
        view.getAssignUserToProjectButton().setToolTipText("Assign the selected user to the project (Alt+A)");

        view.getProjectNameField().getAccessibleContext().setAccessibleName("Project name");
        view.getProjectNameField().getAccessibleContext()
                .setAccessibleDescription("Text field for entering the full name of the new project");

        view.getProjectKeyField().getAccessibleContext().setAccessibleName("Project key");
        view.getProjectKeyField().getAccessibleContext()
                .setAccessibleDescription("Text field for entering a unique short identifier for the project");

        view.getCreateProjectButton().getAccessibleContext().setAccessibleName("Create project");
        view.getCreateProjectButton().getAccessibleContext()
                .setAccessibleDescription("Creates the project with the entered name and key");

        view.getChooseUserComboBox().getAccessibleContext().setAccessibleName("Choose user");
        view.getChooseUserComboBox().getAccessibleContext()
                .setAccessibleDescription("Combo box for selecting a user to assign to the project");

        view.getChooseProjectComboBox().getAccessibleContext().setAccessibleName("Choose project");
        view.getChooseProjectComboBox().getAccessibleContext()
                .setAccessibleDescription("Combo box for selecting the target project");

        view.getAssignUserToProjectButton().getAccessibleContext().setAccessibleName("Assign user to project");
        view.getAssignUserToProjectButton().getAccessibleContext()
                .setAccessibleDescription("Assigns the selected user to the selected project");

        view.getProjectNameLabel().setDisplayedMnemonic(KeyEvent.VK_N);
        view.getProjectNameLabel().setLabelFor(view.getProjectNameField());

        view.getProjectKeyLabel().setDisplayedMnemonic(KeyEvent.VK_K);
        view.getProjectKeyLabel().setLabelFor(view.getProjectKeyField());

        view.getCreateProjectButton().setMnemonic(KeyEvent.VK_C);

        view.getChooseUserLabel().setDisplayedMnemonic(KeyEvent.VK_U);
        view.getChooseUserLabel().setLabelFor(view.getChooseUserComboBox());

        view.getChooseProjectLabel().setDisplayedMnemonic(KeyEvent.VK_P);
        view.getChooseProjectLabel().setLabelFor(view.getChooseProjectComboBox());

        view.getAssignUserToProjectButton().setMnemonic(KeyEvent.VK_A);

        installTabOrder(view.getProjectsPanel(), List.of(
                view.getProjectNameField(),
                view.getProjectKeyField(),
                view.getCreateProjectButton(),
                view.getChooseUserComboBox(),
                view.getChooseProjectComboBox(),
                view.getAssignUserToProjectButton()
        ));
    }

    /**
     * Configures accessibility, tooltips, label links, and Tab order
     * for the Users tab.
     */
    private void initUsersAccessibility() {
        view.getUsernameField().setToolTipText("Enter a unique username");
        view.getFullnameField().setToolTipText("Enter the user's full name");
        view.getCreateUserButton().setToolTipText("Create a new user (Alt+C)");
        view.getUsersTable().setToolTipText(
                "Table for inline user entry (use Ctrl+Tab to move focus out of table)");
        view.getCreateUserFromTableButton().setToolTipText(
                "Create user from the selected or first populated table row (Alt+T)");

        view.getUsernameField().getAccessibleContext().setAccessibleName("Username");
        view.getUsernameField().getAccessibleContext()
                .setAccessibleDescription("Text field for entering the new user's username");

        view.getFullnameField().getAccessibleContext().setAccessibleName("Full name");
        view.getFullnameField().getAccessibleContext()
                .setAccessibleDescription("Text field for entering the new user's full name");

        view.getCreateUserButton().getAccessibleContext().setAccessibleName("Create user");
        view.getCreateUserButton().getAccessibleContext()
                .setAccessibleDescription("Creates a new user using the text fields above");

        view.getUsersTable().getAccessibleContext().setAccessibleName("Users data entry table");
        view.getUsersTable().getAccessibleContext().setAccessibleDescription(
                "Table allowing inline entry of usernames and full names. "
                + "Use Ctrl+Tab or Ctrl+Shift+Tab to move focus outside the table");

        view.getCreateUserFromTableButton().getAccessibleContext().setAccessibleName("Create user from table");
        view.getCreateUserFromTableButton().getAccessibleContext().setAccessibleDescription(
                "Commits any active table edit and creates a user from the selected or first populated row");

        view.getUsernameLabel().setDisplayedMnemonic(KeyEvent.VK_U);
        view.getUsernameLabel().setLabelFor(view.getUsernameField());

        view.getFullnameLabel().setDisplayedMnemonic(KeyEvent.VK_F);
        view.getFullnameLabel().setLabelFor(view.getFullnameField());

        view.getCreateUserButton().setMnemonic(KeyEvent.VK_C);
        view.getCreateUserFromTableButton().setMnemonic(KeyEvent.VK_T);

        installTabOrder(view.getUsersPanel(), List.of(
                view.getUsernameField(),
                view.getFullnameField(),
                view.getCreateUserButton(),
                view.getUsersTable(),
                view.getCreateUserFromTableButton()
        ));
    }

    /**
     * Installs an {@link OrderedFocusTraversalPolicy} on a tab panel acting as
     * a focus traversal policy provider.
     *
     * @param panel target panel container
     * @param tabOrder ordered list of interactive components
     */
    private void installTabOrder(JPanel panel, List<Component> tabOrder) {
        panel.setFocusTraversalPolicyProvider(true);
        panel.setFocusTraversalPolicy(new OrderedFocusTraversalPolicy(tabOrder));
    }

    /**
     * Displays an error dialog with the given message.
     *
     * @param message error message to show
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Deterministic focus traversal policy for a {@code FocusTraversalPolicyProvider}
     * container that resolves child editor subcomponents, skips disabled or hidden
     * controls, and returns {@code null} at panel boundaries so keyboard focus can
     * return to the enclosing {@link JTabbedPane}.
     */
    private static final class OrderedFocusTraversalPolicy extends FocusTraversalPolicy {

        /** Ordered focusable components managed by this policy. */
        private final List<Component> order;

        /**
         * Creates a policy for the given component sequence.
         *
         * @param order ordered components
         */
        OrderedFocusTraversalPolicy(List<Component> order) {
            this.order = List.copyOf(order);
        }

        /**
         * Finds the index of {@code comp} or its nearest ancestor belonging to {@link #order}.
         *
         * @param root policy provider container
         * @param comp currently focused component
         * @return index in {@link #order}, or {@code -1} if outside the ordered list
         */
        private int resolveIndex(Container root, Component comp) {
            Component curr = comp;
            while (curr != null && curr != root) {
                int idx = order.indexOf(curr);
                if (idx >= 0) {
                    return idx;
                }
                curr = curr.getParent();
            }
            return -1;
        }

        /**
         * Checks whether a component can currently receive keyboard focus.
         *
         * @param root policy provider container
         * @param component candidate component
         * @return {@code true} if visible, enabled, focusable, and displayable when {@code root} is realized
         */
        private boolean isAcceptable(Container root, Component component) {
            return component != null
                    && component.isVisible()
                    && (root == null || !root.isDisplayable() || component.isDisplayable())
                    && component.isEnabled()
                    && component.isFocusable();
        }

        /**
         * Returns the next acceptable component after {@code comp} in the configured
         * traversal order, or {@code null} when reaching the end of the panel so focus
         * can advance to the enclosing container.
         *
         * @param root focus traversal policy provider container
         * @param comp component currently holding focus
         * @return next focusable component, or {@code null} at the end of the sequence
         */
        @Override
        public Component getComponentAfter(Container root, Component comp) {
            int start = resolveIndex(root, comp);
            if (start < 0) {
                return getFirstComponent(root);
            }
            for (int i = start + 1; i < order.size(); i++) {
                if (isAcceptable(root, order.get(i))) {
                    return order.get(i);
                }
            }
            return null;
        }

        /**
         * Returns the previous acceptable component before {@code comp} in the configured
         * traversal order, or {@code null} when reaching the start of the panel so focus
         * can move back to the enclosing container.
         *
         * @param root focus traversal policy provider container
         * @param comp component currently holding focus
         * @return previous focusable component, or {@code null} at the start of the sequence
         */
        @Override
        public Component getComponentBefore(Container root, Component comp) {
            int start = resolveIndex(root, comp);
            if (start < 0) {
                return getLastComponent(root);
            }
            for (int i = start - 1; i >= 0; i--) {
                if (isAcceptable(root, order.get(i))) {
                    return order.get(i);
                }
            }
            return null;
        }

        /**
         * Returns the first acceptable component in the configured traversal order.
         *
         * @param root focus traversal policy provider container
         * @return first focusable component, or {@code null} if none is acceptable
         */
        @Override
        public Component getFirstComponent(Container root) {
            for (Component component : order) {
                if (isAcceptable(root, component)) {
                    return component;
                }
            }
            return null;
        }

        /**
         * Returns the last acceptable component in the configured traversal order.
         *
         * @param root focus traversal policy provider container
         * @return last focusable component, or {@code null} if none is acceptable
         */
        @Override
        public Component getLastComponent(Container root) {
            for (int i = order.size() - 1; i >= 0; i--) {
                if (isAcceptable(root, order.get(i))) {
                    return order.get(i);
                }
            }
            return null;
        }

        /**
         * Returns the default component to focus when entering the container.
         *
         * @param root focus traversal policy provider container
         * @return default focusable component, or {@code null} if none is acceptable
         */
        @Override
        public Component getDefaultComponent(Container root) {
            return getFirstComponent(root);
        }
    }
}
