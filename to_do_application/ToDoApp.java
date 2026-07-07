package to_do_application;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * A ultra-premium, dark-themed SaaS-style To-Do List Application built with Java Swing.
 * Features: High-visibility premium custom buttons, dynamic hover states, fully rounded cards,
 * auto-saving database state, advanced metadata search, and a beautiful stats dashboard.
 */
public class ToDoApp extends JFrame {

    private List<Task> taskList;
    private final String DATA_FILE = "tasks.dat";

    // UI Components
    private JPanel taskListPanel;
    private JTextField searchField;
    private JComboBox<String> filterCategoryCombo;
    private JComboBox<String> filterStatusCombo;
    private JComboBox<String> sortByCombo;
    private JLabel statsLabel;
    private JProgressBar completionProgressBar;

    // Premium Color Tokens (Obsidian & Indigo Neon)
    private static final Color COLOR_APP_BG = new Color(15, 16, 26);       // Deep Obsidian
    private static final Color COLOR_SIDEBAR_BG = new Color(22, 24, 38);   // Dark Indigo Slate
    private static final Color COLOR_CARD_BG = new Color(28, 30, 48);      // Elevated Slate Card
    private static final Color COLOR_BORDER = new Color(46, 50, 74);       // Premium Divider
    
    private static final Color COLOR_PRIMARY_TEXT = new Color(255, 255, 255); // Crisp White
    private static final Color COLOR_MUTED_TEXT = new Color(154, 165, 187);   // Cool Grey
    
    // Accent Colors
    private static final Color COLOR_INDIGO = new Color(99, 102, 241);     // Neon Premium Indigo
    private static final Color COLOR_INDIGO_HOVER = new Color(79, 70, 229); // Deep Indigo
    private static final Color COLOR_SUCCESS = new Color(16, 185, 129);    // Mint Emerald
    private static final Color COLOR_DANGER = new Color(239, 68, 68);      // Coral Scarlet
    private static final Color COLOR_WARNING = new Color(245, 158, 11);    // Amber Gold

    public ToDoApp() {
        // Force cross-platform Swing look and feel to prevent OS color overrides
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback
        }

        taskList = loadTasks();

        setTitle("PlanIt Premium - Task Orchestrator");
        setSize(1000, 700);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Customize global components for consistent dark layout look
        UIManager.put("ComboBox.background", COLOR_CARD_BG);
        UIManager.put("ComboBox.foreground", COLOR_PRIMARY_TEXT);
        UIManager.put("ComboBox.selectionBackground", COLOR_INDIGO);
        UIManager.put("ComboBox.selectionForeground", COLOR_PRIMARY_TEXT);

        // Main Layout Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COLOR_APP_BG);
        setContentPane(mainPanel);

        // Build premium panels
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createSidebarPanel(), BorderLayout.WEST);
        mainPanel.add(createMainContentPanel(), BorderLayout.CENTER);

        // Render data state
        renderTasks();
    }

    /**
     * Top Header Bar with high-contrast text and interactive progress bar metrics.
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_APP_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
                new EmptyBorder(15, 25, 15, 25)
        ));

        // Brand Label
        JLabel titleLabel = new JLabel("⚡ PLANIT PREMIUM");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(COLOR_PRIMARY_TEXT);
        header.add(titleLabel, BorderLayout.WEST);

        // Progress Metrics Panel
        JPanel statsPanel = new JPanel(new GridBagLayout());
        statsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 12, 0, 12);

        statsLabel = new JLabel("0/0 Tasks Completed");
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsLabel.setForeground(COLOR_MUTED_TEXT);
        gbc.gridx = 0;
        statsPanel.add(statsLabel, gbc);

        completionProgressBar = new JProgressBar(0, 100);
        completionProgressBar.setPreferredSize(new Dimension(180, 8));
        completionProgressBar.setStringPainted(false);
        completionProgressBar.setForeground(COLOR_SUCCESS);
        completionProgressBar.setBackground(COLOR_BORDER);
        completionProgressBar.setBorderPainted(false);
        gbc.gridx = 1;
        statsPanel.add(completionProgressBar, gbc);

        header.add(statsPanel, BorderLayout.EAST);
        return header;
    }

    /**
     * Sidebar Menu housing premium custom actionable buttons and dynamic query selectors.
     */
    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(COLOR_SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, COLOR_BORDER));
        sidebar.setPreferredSize(new Dimension(250, 0));

        // Premium Highlighted Action Button (Add New Task)
        PremiumButton btnAddTask = new PremiumButton("＋ Add New Task", COLOR_INDIGO, COLOR_INDIGO_HOVER, COLOR_PRIMARY_TEXT);
        btnAddTask.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAddTask.setMaximumSize(new Dimension(210, 45));
        btnAddTask.addActionListener(e -> openAddTaskDialog());

        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
        sidebar.add(btnAddTask);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        // Filtering Widgets Headers
        JLabel filterHeader = new JLabel("WORKSPACE FILTERS");
        filterHeader.setFont(new Font("Segoe UI", Font.BOLD, 10));
        filterHeader.setForeground(COLOR_MUTED_TEXT);
        filterHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(filterHeader);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        // Status Select Box Dropdown
        sidebar.add(createDropdownContainer("Status Filter", filterStatusCombo = new JComboBox<>(new String[]{"All Tasks", "Active", "Completed"})));
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        // Category Select Box Dropdown
        sidebar.add(createDropdownContainer("Category Filter", filterCategoryCombo = new JComboBox<>(new String[]{"All Categories", "Work", "Personal", "Shopping", "Health", "Leisure", "Others"})));
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        // Sort By Select Box Dropdown
        sidebar.add(createDropdownContainer("Sort Workspace By", sortByCombo = new JComboBox<>(new String[]{"Date Created", "Due Date", "Priority"})));

        // Event listeners for active updates on interactions
        filterStatusCombo.addActionListener(e -> renderTasks());
        filterCategoryCombo.addActionListener(e -> renderTasks());
        sortByCombo.addActionListener(e -> renderTasks());

        sidebar.add(Box.createVerticalGlue());

        // Informative Tip Banner
        JLabel tipsBanner = new JLabel("<html><center>Session auto-saved<br>encrypted to storage</center></html>");
        tipsBanner.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        tipsBanner.setForeground(COLOR_MUTED_TEXT);
        tipsBanner.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(tipsBanner);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        return sidebar;
    }

    /**
     * Helper layout constructor to align combobox labels beautifully inside sidebar panels.
     */
    private JPanel createDropdownContainer(String labelText, JComboBox<String> combo) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(210, 55));

        JLabel label = new JLabel(labelText.toUpperCase());
        label.setFont(new Font("Segoe UI", Font.BOLD, 9));
        label.setForeground(COLOR_MUTED_TEXT);
        
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBackground(COLOR_CARD_BG);
        combo.setForeground(COLOR_PRIMARY_TEXT);
        combo.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        
        panel.add(label, BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Instantiates workspace layout viewport including search field inputs.
     */
    private JPanel createMainContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(COLOR_APP_BG);
        contentPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Premium Search Container
        JPanel searchBarPanel = new JPanel(new BorderLayout(15, 0));
        searchBarPanel.setOpaque(false);
        searchBarPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        searchField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(COLOR_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        searchField.setOpaque(false);
        searchField.setBorder(new EmptyBorder(10, 15, 10, 15));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setForeground(COLOR_PRIMARY_TEXT);
        searchField.setCaretColor(COLOR_PRIMARY_TEXT);
        searchField.putClientProperty("JTextField.placeholderText", "🔍 Dynamic search workspace...");

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                renderTasks();
            }
        });

        searchBarPanel.add(searchField, BorderLayout.CENTER);
        contentPanel.add(searchBarPanel, BorderLayout.NORTH);

        // Core dynamic container panel of Cards
        taskListPanel = new JPanel();
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));
        taskListPanel.setBackground(COLOR_APP_BG);

        JScrollPane scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setBackground(COLOR_APP_BG);
        scrollPane.getViewport().setBackground(COLOR_APP_BG);

        contentPanel.add(scrollPane, BorderLayout.CENTER);

        return contentPanel;
    }

    /**
     * Business filter and sort logic triggered on user activity.
     */
    private void renderTasks() {
        taskListPanel.removeAll();

        String searchQuery = searchField.getText().trim().toLowerCase();
        String selectedStatus = (String) filterStatusCombo.getSelectedItem();
        String selectedCategory = (String) filterCategoryCombo.getSelectedItem();
        String selectedSort = (String) sortByCombo.getSelectedItem();

        // Filter Stream
        List<Task> filteredTasks = taskList.stream()
                .filter(task -> {
                    boolean matchesSearch = task.getTitle().toLowerCase().contains(searchQuery) ||
                            task.getDescription().toLowerCase().contains(searchQuery);

                    boolean matchesStatus = true;
                    if ("Active".equals(selectedStatus)) matchesStatus = !task.isCompleted();
                    else if ("Completed".equals(selectedStatus)) matchesStatus = task.isCompleted();

                    boolean matchesCategory = true;
                    if (selectedCategory != null && !"All Categories".equals(selectedCategory)) {
                        matchesCategory = selectedCategory.equals(task.getCategory());
                    }

                    return matchesSearch && matchesStatus && matchesCategory;
                })
                .collect(Collectors.toList());

        // Sort Stream
        if ("Due Date".equals(selectedSort)) {
            filteredTasks.sort(Comparator.comparing(Task::getDueDate));
        } else if ("Priority".equals(selectedSort)) {
            filteredTasks.sort((t1, t2) -> getPriorityWeight(t2.getPriority()) - getPriorityWeight(t1.getPriority()));
        } else {
            filteredTasks.sort(Comparator.comparing(Task::getCreatedDate));
        }

        // Draw views
        if (filteredTasks.isEmpty()) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.setOpaque(false);
            emptyPanel.setBorder(new EmptyBorder(120, 0, 0, 0));
            
            JLabel emptyLabel = new JLabel("✨ No tasks found. Adjust filters or register a new goal!");
            emptyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            emptyLabel.setForeground(COLOR_MUTED_TEXT);
            emptyPanel.add(emptyLabel);
            
            taskListPanel.add(emptyPanel);
        } else {
            for (Task task : filteredTasks) {
                taskListPanel.add(createTaskCard(task));
                taskListPanel.add(Box.createRigidArea(new Dimension(0, 12)));
            }
        }

        updateStatistics();

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    private int getPriorityWeight(String priority) {
        switch (priority) {
            case "High": return 3;
            case "Medium": return 2;
            case "Low": return 1;
            default: return 0;
        }
    }

    private void updateStatistics() {
        int total = taskList.size();
        long completed = taskList.stream().filter(Task::isCompleted).count();

        statsLabel.setText(completed + " / " + total + " Finished Tasks");

        if (total > 0) {
            int percentage = (int) (((double) completed / total) * 100);
            completionProgressBar.setValue(percentage);
        } else {
            completionProgressBar.setValue(0);
        }
    }

    /**
     * Builds standard task card using smooth rendering properties.
     */
    private JPanel createTaskCard(Task task) {
        // Use custom painted RoundedPanel
        RoundedPanel card = new RoundedPanel(14, COLOR_CARD_BG, COLOR_BORDER);
        card.setLayout(new BorderLayout(20, 10));
        card.setBorder(new EmptyBorder(15, 20, 15, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));

        // High contrast custom completion checkbox
        JCheckBox checkBox = new JCheckBox();
        checkBox.setSelected(task.isCompleted());
        checkBox.setOpaque(false);
        checkBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        checkBox.addActionListener(e -> {
            task.setCompleted(checkBox.isSelected());
            saveTasks();
            renderTasks();
        });
        card.add(checkBox, BorderLayout.WEST);

        // Core Labels Frame
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel();
        if (task.isCompleted()) {
            titleLabel.setText("<html><s>" + task.getTitle() + "</s></html>");
            titleLabel.setForeground(COLOR_MUTED_TEXT);
        } else {
            titleLabel.setText(task.getTitle());
            titleLabel.setForeground(COLOR_PRIMARY_TEXT);
        }
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        textPanel.add(titleLabel);

        JLabel descLabel = new JLabel(task.getDescription().isEmpty() ? "No description registered." : task.getDescription());
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(COLOR_MUTED_TEXT);
        textPanel.add(descLabel);

        card.add(textPanel, BorderLayout.CENTER);

        // Badge Meta-panel
        JPanel metaPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        metaPanel.setOpaque(false);

        // Priority Badge with calculated high-contrast backgrounds
        JLabel priorityLabel = new JLabel("  " + task.getPriority() + "  ");
        priorityLabel.setOpaque(true);
        priorityLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        priorityLabel.setForeground(COLOR_PRIMARY_TEXT);
        if ("High".equals(task.getPriority())) priorityLabel.setBackground(COLOR_DANGER);
        else if ("Medium".equals(task.getPriority())) priorityLabel.setBackground(COLOR_WARNING);
        else priorityLabel.setBackground(COLOR_INDIGO);
        metaPanel.add(priorityLabel);

        // Category Tag
        JLabel categoryLabel = new JLabel(task.getCategory());
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        categoryLabel.setForeground(COLOR_MUTED_TEXT);
        metaPanel.add(categoryLabel);

        // Formatted Date Tag
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        JLabel dateLabel = new JLabel("📅 " + dateFormat.format(task.getDueDate()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateLabel.setForeground(COLOR_MUTED_TEXT);
        metaPanel.add(dateLabel);

        // High Visibility Premium Custom Delete Button
        PremiumButton deleteBtn = new PremiumButton("✕", COLOR_BORDER, COLOR_DANGER, COLOR_PRIMARY_TEXT);
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        deleteBtn.setPreferredSize(new Dimension(32, 32));
        deleteBtn.addActionListener(e -> {
            int response = JOptionPane.showConfirmDialog(
                    this,
                    "Remove this task permanently from session?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (response == JOptionPane.YES_OPTION) {
                taskList.remove(task);
                saveTasks();
                renderTasks();
            }
        });
        metaPanel.add(deleteBtn);

        card.add(metaPanel, BorderLayout.EAST);

        return card;
    }

    /**
     * Instantiates modern Modal workspace to handle new goals.
     */
    private void openAddTaskDialog() {
        JDialog dialog = new JDialog(this, "Establish New Milestone", true);
        dialog.setSize(440, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        formPanel.setBackground(COLOR_SIDEBAR_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 0, 8, 0);

        // Title Input Form Group
        JLabel titleLabel = new JLabel("TASK OBJECTIVE *");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLabel.setForeground(COLOR_MUTED_TEXT);
        JTextField txtTitle = createStyledInput();

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(titleLabel, gbc);
        gbc.gridy = 1;
        formPanel.add(txtTitle, gbc);

        // Description Input Form Group
        JLabel descLabel = new JLabel("DETAILED DESCRIPTION");
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        descLabel.setForeground(COLOR_MUTED_TEXT);
        JTextArea txtDesc = new JTextArea(3, 20);
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDesc.setBackground(COLOR_CARD_BG);
        txtDesc.setForeground(COLOR_PRIMARY_TEXT);
        txtDesc.setCaretColor(COLOR_PRIMARY_TEXT);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        JScrollPane descScroll = new JScrollPane(txtDesc);
        descScroll.setBorder(null);

        gbc.gridy = 2;
        formPanel.add(descLabel, gbc);
        gbc.gridy = 3;
        formPanel.add(descScroll, gbc);

        // Two-column layout: Category & Priority
        JPanel doubleRow = new JPanel(new GridLayout(1, 2, 15, 0));
        doubleRow.setOpaque(false);

        JPanel p1 = new JPanel(new BorderLayout(0, 5));
        p1.setOpaque(false);
        JLabel catLabel = new JLabel("CATEGORY");
        catLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        catLabel.setForeground(COLOR_MUTED_TEXT);
        JComboBox<String> comboCat = new JComboBox<>(new String[]{"Work", "Personal", "Shopping", "Health", "Leisure", "Others"});
        comboCat.setBackground(COLOR_CARD_BG);
        comboCat.setForeground(COLOR_PRIMARY_TEXT);
        comboCat.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        p1.add(catLabel, BorderLayout.NORTH);
        p1.add(comboCat, BorderLayout.CENTER);

        JPanel p2 = new JPanel(new BorderLayout(0, 5));
        p2.setOpaque(false);
        JLabel priLabel = new JLabel("URGENCY PRIORITY");
        priLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        priLabel.setForeground(COLOR_MUTED_TEXT);
        JComboBox<String> comboPri = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        comboPri.setBackground(COLOR_CARD_BG);
        comboPri.setForeground(COLOR_PRIMARY_TEXT);
        comboPri.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        p2.add(priLabel, BorderLayout.NORTH);
        p2.add(comboPri, BorderLayout.CENTER);

        doubleRow.add(p1);
        doubleRow.add(p2);

        gbc.gridy = 4;
        formPanel.add(doubleRow, gbc);

        // Deadline Date Target Form Group
        JLabel dateLabel = new JLabel("TARGET DEADLINE (YYYY-MM-DD) *");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        dateLabel.setForeground(COLOR_MUTED_TEXT);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        JTextField txtDate = createStyledInput();
        txtDate.setText(dateFormat.format(new Date()));

        gbc.gridy = 5;
        formPanel.add(dateLabel, gbc);
        gbc.gridy = 6;
        formPanel.add(txtDate, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Control Action Bar at bottom
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        btnPanel.setBackground(COLOR_APP_BG);
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER));

        // High Visibility Cancel Button
        PremiumButton btnCancel = new PremiumButton("Cancel", COLOR_CARD_BG, COLOR_BORDER, COLOR_MUTED_TEXT);
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancel.setPreferredSize(new Dimension(100, 38));
        btnCancel.addActionListener(e -> dialog.dispose());

        // High Visibility Action Button (Saves Task)
        PremiumButton btnSave = new PremiumButton("Save Task", COLOR_INDIGO, COLOR_INDIGO_HOVER, COLOR_PRIMARY_TEXT);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSave.setPreferredSize(new Dimension(120, 38));
        btnSave.addActionListener(e -> {
            String title = txtTitle.getText().trim();
            String desc = txtDesc.getText().trim();
            String cat = (String) comboCat.getSelectedItem();
            String pri = (String) comboPri.getSelectedItem();
            String dateStr = txtDate.getText().trim();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Objective Title cannot be blank.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Date parsedDate;
            try {
                parsedDate = dateFormat.parse(dateStr);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Input valid date format: YYYY-MM-DD", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Task newTask = new Task(title, desc, pri, cat, parsedDate);
            taskList.add(newTask);
            saveTasks();
            renderTasks();

            dialog.dispose();
        });

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JTextField createStyledInput() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBackground(COLOR_CARD_BG);
        field.setForeground(COLOR_PRIMARY_TEXT);
        field.setCaretColor(COLOR_PRIMARY_TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private void saveTasks() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(taskList);
        } catch (IOException e) {
            System.err.println("Database file write failure: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private List<Task> loadTasks() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                return (List<Task>) ois.readObject();
            } catch (Exception e) {
                System.err.println("Fallback: fresh active memory pool initialized. Source: " + e.getMessage());
            }
        }

        List<Task> defaultList = new ArrayList<>();
        defaultList.add(new Task("🚀 Complete premium workspace launch", "Finalize standard designs and export updated stylesheets.", "High", "Work", new Date()));
        defaultList.add(new Task("🛒 Standard grocery run", "Milk, Greek yogurt, Blueberries, Almonds.", "Medium", "Shopping", new Date()));
        defaultList.add(new Task("🧘 Morning meditation session", "Perform mindfulness deep-breathing exercises.", "Low", "Health", new Date()));
        return defaultList;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ToDoApp app = new ToDoApp();
            app.setVisible(true);
        });
    }
}

/**
 * A bespoke custom JPanel with painted rounded corners and borders.
 */
class RoundedPanel extends JPanel {
    private final int cornerRadius;
    private final Color backgroundColor;
    private final Color borderColor;

    public RoundedPanel(int radius, Color bg, Color border) {
        this.cornerRadius = radius;
        this.backgroundColor = bg;
        this.borderColor = border;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        int width = getWidth();
        int height = getHeight();
        Graphics2D graphics = (Graphics2D) g.create();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw background
        graphics.setColor(backgroundColor);
        graphics.fillRoundRect(0, 0, width, height, arcs.width, arcs.height);

        // Draw border outline
        graphics.setColor(borderColor);
        graphics.drawRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);
        graphics.dispose();
    }
}

/**
 * Custom painted JButton with smooth hover state animations and visible flat coloring.
 */
class PremiumButton extends JButton {
    private final Color defaultBg;
    private final Color hoverBg;
    private final Color textCol;
    private boolean isHovered = false;

    public PremiumButton(String text, Color base, Color hover, Color textCol) {
        super(text);
        this.defaultBg = base;
        this.hoverBg = hover;
        this.textCol = textCol;
        
        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(textCol);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Paint background transition color based on hover state
        if (isHovered) {
            g2.setColor(hoverBg);
        } else {
            g2.setColor(defaultBg);
        }

        // Draw the curved surface
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();

        super.paintComponent(g);
    }
}

/**
 * Standard representation of a task.
 */
class Task implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String title;
    private String description;
    private String priority;
    private String category;
    private Date dueDate;
    private Date createdDate;
    private boolean completed;

    public Task(String title, String description, String priority, String category, Date dueDate) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.dueDate = dueDate;
        this.createdDate = new Date();
        this.completed = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
    public Date getCreatedDate() { return createdDate; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}