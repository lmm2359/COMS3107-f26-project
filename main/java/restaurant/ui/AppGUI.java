package restaurant.ui;

import restaurant.common.*;
import restaurant.data.*;
import restaurant.processor.RestaurantProcessor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class AppGUI extends JFrame {
    // Editorial palette: warm paper, wine red and soft rose.
    private static final Color INK = new Color(45, 35, 33);
    private static final Color MUTED = new Color(113, 99, 92);
    private static final Color WINE = new Color(107, 38, 52);
    private static final Color DEEP_WINE = new Color(76, 26, 38);
    private static final Color CREAM = new Color(247, 242, 234);
    private static final Color WHITE = new Color(255, 253, 249);
    private static final Color LINE = new Color(225, 214, 203);
    private static final Color ROSE = new Color(243, 226, 226);
    private static final Color GOLD = new Color(224, 192, 148);
    private static final Color RED = new Color(155, 49, 40);

    private static final String[] FEATURES = {
            "Restaurant inspection", "Restaurant information", "Neighborhood restaurants",
            "Neighborhood + cuisine", "Best by cuisine", "Neighborhood report", "Price level search"
    };
    private static final String[] DESCRIPTIONS = {
            "Look up a restaurant's health inspection details.",
            "Find ratings, cuisine, price and inspection information.",
            "Explore all restaurants in a neighborhood, alphabetically.",
            "Find restaurants serving your favorite cuisine in a neighborhood.",
            "See the highest-rated restaurants for every cuisine, including ties.",
            "Compare ratings, inspection scores, prices and popular cuisines.",
            "Find restaurants at or below your chosen price level."
    };
    private static final String[] COLUMNS = {
            "Restaurant", "Street", "ZIP", "Cuisine", "Rating", "Price", "Grade", "Score"
    };

    private final RestaurantProcessor processor;
    private int feature = 2;
    private final JButton[] navigation = new JButton[4];
    private final JRadioButton allOption = new JRadioButton("All restaurants");
    private final JRadioButton cuisineOption = new JRadioButton("By cuisine");
    private final JRadioButton priceOption = new JRadioButton("By price");
    private final JRadioButton infoOption = new JRadioButton("Restaurant information");
    private final JRadioButton inspectionOption = new JRadioButton("Health inspection");
    private final JPanel findOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
    private final JPanel lookupOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
    private final JPopupMenu suggestions = new JPopupMenu();
    private JTextField activeSuggestionField;
    private int highlightedSuggestion = -1;
    private boolean choosingSuggestion;
    private final KeyEventDispatcher suggestionKeys = this::handleSuggestionKey;
    private final Map<JTextField, List<String>> suggestionData = new java.util.HashMap<>();
    private final JTextField restaurantField = new JTextField();
    private final JTextField neighborhoodField = new JTextField();
    private final JTextField cuisineField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JPanel restaurantRow = fieldRow("Restaurant name", autocompleteInput(restaurantField));
    private final JPanel neighborhoodRow = fieldRow("Neighborhood", autocompleteInput(neighborhoodField));
    private final JPanel cuisineRow = fieldRow("Cuisine", autocompleteInput(cuisineField));
    private final JPanel priceRow = fieldRow("Maximum price (1-4)", priceField);
    private final JLabel pageTitle = new JLabel();
    private final JLabel pageDescription = new JLabel();
    private final JLabel resultsTitle = new JLabel("Results");
    private final JLabel status = new JLabel(" ");
    private final JPanel results = new JPanel(new CardLayout());
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0);
    private final JTable table = new JTable(tableModel);
    private final JPanel detail = new JPanel();
    private final JPanel welcome = new JPanel(new GridBagLayout());
    private final JLabel welcomeHeadline = new JLabel();
    private final JLabel welcomeSubtitle = new JLabel();
    private final JButton searchButton = actionButton("Discover restaurants", WINE, WHITE);

    public AppGUI(RestaurantProcessor processor, Collection<String> neighborhoods,
                  Collection<String> restaurantNames, Collection<String> cuisines) {
        super("The Borough Table | NYC Restaurant Explorer");
        this.processor = processor;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setupAutocomplete(neighborhoodField, neighborhoods);
        setupAutocomplete(restaurantField, restaurantNames);
        setupAutocomplete(cuisineField, cuisines);
        suggestions.setFocusable(false);
        suggestions.setBackground(WHITE);
        suggestions.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(4, 4, 4, 4)));
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(suggestionKeys);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CREAM);
        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createMainPanel(), BorderLayout.CENTER);
        setContentPane(root);
        selectFeature(2);
        setMinimumSize(new Dimension(800, 620));
        setSize(1130, 800);
        setLocationRelativeTo(null);
    }

    @Override
    public void dispose() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(suggestionKeys);
        super.dispose();
    }

    private JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private Font serif(int size, int style) {
        return new Font("Georgia", style, size).getFamily().equals("Dialog")
                ? new Font(Font.SERIF, style, size)
                : new Font("Georgia", style, size);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DEEP_WINE);

        JPanel branding = new JPanel(new BorderLayout(12, 0));
        branding.setOpaque(false);
        branding.setBorder(new EmptyBorder(19, 36, 19, 36));

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        JLabel wordmark = label("The Borough Table", 34, false, WHITE);
        wordmark.setFont(serif(34, Font.PLAIN));
        identity.add(wordmark);
        identity.add(Box.createVerticalStrut(4));
        identity.add(label("N E W  Y O R K   /   D I N I N G   D I R E C T O R Y", 10, true, GOLD));
        branding.add(identity, BorderLayout.WEST);

        JLabel tagline = label("Discover the city, one table at a time.", 15, false, WHITE);
        tagline.setFont(serif(15, Font.ITALIC));
        branding.add(tagline, BorderLayout.EAST);
        header.add(branding, BorderLayout.NORTH);

        JPanel tabs = new JPanel(new GridLayout(1, 4, 8, 0));
        tabs.setBackground(WHITE);
        tabs.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                new EmptyBorder(8, 36, 8, 36)));
        String[] names = {"Find restaurants", "Top rated by cuisine", "Neighborhood report", "Restaurant lookup"};
        int[] targets = {2, 4, 5, 1};
        for (int i = 0; i < names.length; i++) {
            final int target = targets[i];
            JButton button = actionButton(names[i], WHITE, MUTED);
            button.addActionListener(e -> selectFeature(target));
            navigation[i] = button;
            tabs.add(button);
        }
        header.add(tabs, BorderLayout.CENTER);
        return header;
    }

    private void configureOptions() {
        ButtonGroup findGroup = new ButtonGroup();
        ButtonGroup lookupGroup = new ButtonGroup();
        for (JRadioButton button : new JRadioButton[]{allOption, cuisineOption, priceOption,
                infoOption, inspectionOption}) {
            button.setOpaque(false);
            button.setForeground(INK);
            button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            button.setFocusPainted(true);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        findOptions.setOpaque(false);
        lookupOptions.setOpaque(false);
        for (JRadioButton button : new JRadioButton[]{allOption, cuisineOption, priceOption}) {
            findGroup.add(button);
            findOptions.add(button);
        }
        for (JRadioButton button : new JRadioButton[]{infoOption, inspectionOption}) {
            lookupGroup.add(button);
            lookupOptions.add(button);
        }
        allOption.addActionListener(e -> selectFeature(2));
        cuisineOption.addActionListener(e -> selectFeature(3));
        priceOption.addActionListener(e -> selectFeature(6));
        infoOption.addActionListener(e -> selectFeature(1));
        inspectionOption.addActionListener(e -> selectFeature(0));
    }

    private JPanel createMainPanel() {
        JPanel main = new JPanel(new BorderLayout(0, 20));
        main.setBackground(CREAM);
        main.setBorder(new EmptyBorder(24, 36, 19, 36));
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        pageTitle.setFont(serif(32, Font.PLAIN));
        pageTitle.setForeground(INK);
        pageDescription.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        pageDescription.setForeground(MUTED);
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageDescription.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel section = label("THE CITY  /  EXPLORE", 10, true, WINE);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(section);
        top.add(Box.createVerticalStrut(6));
        top.add(pageTitle);
        top.add(Box.createVerticalStrut(5));
        top.add(pageDescription);
        top.add(Box.createVerticalStrut(14));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE, 1, true),
                new EmptyBorder(12, 18, 10, 18)));
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        configureOptions();
        form.add(findOptions);
        form.add(lookupOptions);
        form.add(restaurantRow);
        form.add(neighborhoodRow);
        form.add(cuisineRow);
        form.add(priceRow);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 6));
        actions.setOpaque(false);
        JButton clear = actionButton("Clear", WHITE, INK);
        JButton search = searchButton;
        clear.addActionListener(e -> clear());
        search.addActionListener(e -> search());
        actions.add(clear);
        actions.add(search);
        form.add(actions);
        top.add(form);
        main.add(top, BorderLayout.NORTH);
        getRootPane().setDefaultButton(search);

        JPanel output = new JPanel(new BorderLayout(0, 10));
        output.setOpaque(false);
        resultsTitle.setFont(serif(24, Font.PLAIN));
        resultsTitle.setForeground(INK);
        output.add(resultsTitle, BorderLayout.NORTH);
        table.setRowHeight(38);
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        table.setForeground(INK);
        table.setGridColor(LINE);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(ROSE);
        table.setSelectionForeground(INK);
        table.setDefaultEditor(Object.class, null);
        table.setAutoCreateRowSorter(false); // Keep the processor's ordering.
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(239, 231, 220));
        table.getTableHeader().setForeground(INK);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer((tbl, value, selected, focused, row, column) -> {
            JLabel heading = label(value.toString(), 12, true, INK);
            heading.setOpaque(true);
            heading.setBackground(new Color(239, 231, 220));
            heading.setBorder(new EmptyBorder(0, 9, 0, 9));
            if (column == 2 || column >= 4) heading.setHorizontalAlignment(SwingConstants.CENTER);
            return heading;
        });
        table.setBackground(WHITE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowHorizontalLines(true);
        table.setDefaultRenderer(Object.class, (tbl, value, selected, focused, row, column) -> {
            JLabel cell = new JLabel(value == null ? "N/A" : value.toString());
            cell.setOpaque(true);
            cell.setBackground(selected ? ROSE : row % 2 == 0 ? WHITE : new Color(250, 246, 240));
            cell.setForeground(column == 0 ? INK : MUTED);
            cell.setFont(new Font(Font.SANS_SERIF, column == 0 ? Font.BOLD : Font.PLAIN, 13));
            cell.setBorder(new EmptyBorder(0, 9, 0, 9));
            cell.setToolTipText(cell.getText());
            if (column == 2 || column >= 4) cell.setHorizontalAlignment(SwingConstants.CENTER);
            return cell;
        });
        table.getColumnModel().getColumn(0).setPreferredWidth(210);
        table.getColumnModel().getColumn(1).setPreferredWidth(155);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        for (int i : new int[]{2,4,5,6,7}) table.getColumnModel().getColumn(i).setPreferredWidth(55);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.getColumnModel().getColumn(0).setPreferredWidth(240);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        for (int i : new int[]{2, 4, 5, 6, 7}) table.getColumnModel().getColumn(i).setPreferredWidth(78);
        table.setFillsViewportHeight(true);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.getViewport().setBackground(WHITE);
        tableScroll.setBorder(BorderFactory.createLineBorder(LINE));
        results.add(tableScroll, "table");
        detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
        detail.setBackground(WHITE);
        detail.setBorder(new EmptyBorder(24, 26, 24, 26));
        JScrollPane detailScroll = new JScrollPane(detail);
        detailScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        detailScroll.getVerticalScrollBar().setUnitIncrement(16);
        detailScroll.setBorder(BorderFactory.createLineBorder(LINE));
        results.add(detailScroll, "detail");
        results.add(createWelcomePanel(), "welcome");
        output.add(results, BorderLayout.CENTER);
        status.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        output.add(status, BorderLayout.SOUTH);
        main.add(output, BorderLayout.CENTER);
        return main;
    }

    // The initial screen is a quiet welcome state, not an empty results box.
    private JPanel createWelcomePanel() {
        welcome.setBackground(CREAM);
        welcome.setBorder(new EmptyBorder(12, 20, 18, 20));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel illustration = new JLabel(createDiningIllustration());
        illustration.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(illustration);
        content.add(Box.createVerticalStrut(10));

        JLabel eyebrow = label("A TASTE OF NEW YORK", 11, true, MUTED);
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(eyebrow);
        content.add(Box.createVerticalStrut(10));

        welcomeHeadline.setFont(serif(30, Font.ITALIC));
        welcomeHeadline.setForeground(DEEP_WINE);
        welcomeHeadline.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeHeadline.setHorizontalAlignment(SwingConstants.CENTER);
        content.add(welcomeHeadline);
        content.add(Box.createVerticalStrut(8));

        welcomeSubtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        welcomeSubtitle.setForeground(MUTED);
        welcomeSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        content.add(welcomeSubtitle);
        content.add(Box.createVerticalStrut(19));

        JPanel rule = new JPanel();
        rule.setBackground(new Color(197, 170, 151));
        rule.setPreferredSize(new Dimension(48, 1));
        rule.setMaximumSize(new Dimension(48, 1));
        rule.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(rule);

        welcome.add(content);
        return welcome;
    }

    // Draw a small, scalable plate-and-cutlery illustration in Java.
    private ImageIcon createDiningIllustration() {
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                240, 200, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.scale(2, 2);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(0.9f));
        g.setColor(LINE);
        g.drawOval(16, 5, 88, 88);
        g.setColor(new Color(157, 107, 101));
        g.setStroke(new BasicStroke(1.25f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(36, 25, 48, 48);
        g.setColor(new Color(195, 162, 154));
        g.setStroke(new BasicStroke(0.8f));
        g.drawOval(42, 31, 36, 36);
        g.setColor(new Color(157, 107, 101));
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        java.awt.geom.Path2D fork = new java.awt.geom.Path2D.Double();
        fork.moveTo(27, 28); fork.lineTo(27, 43);
        fork.quadTo(27, 48, 32, 48); fork.lineTo(32, 72);
        fork.moveTo(32, 28); fork.lineTo(32, 43);
        fork.moveTo(37, 28); fork.lineTo(37, 43);
        fork.quadTo(37, 48, 32, 48);
        g.draw(fork);
        java.awt.geom.Path2D knife = new java.awt.geom.Path2D.Double();
        knife.moveTo(92, 28); knife.quadTo(83, 40, 86, 49);
        knife.lineTo(92, 49); knife.moveTo(92, 28); knife.lineTo(92, 72);
        g.draw(knife);
        g.dispose();
        return new ImageIcon(image.getScaledInstance(108, 90, Image.SCALE_SMOOTH));
    }

    private void showWelcome() {
        resultsTitle.setVisible(false);
        status.setVisible(false);
        status.setText(" ");
        if (feature <= 1) {
            welcomeHeadline.setText("Get to know your next dining spot.");
            welcomeSubtitle.setText("The details that make a meal worth remembering.");
            searchButton.setText(feature == 0 ? "View inspection" : "Find restaurant");
        } else if (feature == 4) {
            welcomeHeadline.setText("The city's finest, by cuisine.");
            welcomeSubtitle.setText("Explore the neighborhood's highest-rated tables.");
            searchButton.setText("Find top rated");
        } else if (feature == 5) {
            welcomeHeadline.setText("A closer look at your neighborhood.");
            welcomeSubtitle.setText("Discover the numbers behind the local dining scene.");
            searchButton.setText("View report");
        } else {
            welcomeHeadline.setText("Find your next favorite table.");
            welcomeSubtitle.setText("Every neighborhood has something to discover.");
            searchButton.setText("Discover restaurants");
        }
        ((CardLayout) results.getLayout()).show(results, "welcome");
        results.revalidate();
        results.repaint();
    }

    private JPanel fieldRow(String text, JComponent input) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 0, 4, 0));
        JLabel caption = label(text, 13, true, INK);
        caption.setPreferredSize(new Dimension(170, 36));
        caption.setLabelFor(input);
        input.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        input.setPreferredSize(new Dimension(240, 38));
        if (input instanceof JTextField field) styleField(field);
        row.add(caption, BorderLayout.WEST);
        row.add(input, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return row;
    }

    private void styleField(JTextField field) {
        field.setBackground(WHITE);
        field.setForeground(INK);
        field.setCaretColor(WINE);
        field.setSelectionColor(ROSE);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(LINE, 1, true), new EmptyBorder(8, 12, 8, 12)));
    }

    private JButton actionButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(new LineBorder(background.equals(WINE) ? WINE : LINE, 1, true),
                new EmptyBorder(10, 14, 10, 14)));
        return button;
    }

    private void selectFeature(int index) {
        hideSuggestions();
        feature = index;
        int tab = index <= 1 ? 3 : index == 4 ? 1 : index == 5 ? 2 : 0;
        for (int i = 0; i < navigation.length; i++) {
            navigation[i].setBackground(i == tab ? ROSE : WHITE);
            navigation[i].setForeground(i == tab ? WINE : MUTED);
            navigation[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, i == tab ? 2 : 1, 0, i == tab ? WINE : LINE),
                    new EmptyBorder(9, 10, 9, 10)));
        }
        findOptions.setVisible(tab == 0);
        lookupOptions.setVisible(tab == 3);
        if (index == 2) allOption.setSelected(true);
        if (index == 3) cuisineOption.setSelected(true);
        if (index == 6) priceOption.setSelected(true);
        if (index == 0) inspectionOption.setSelected(true);
        if (index == 1) infoOption.setSelected(true);
        pageTitle.setText(tab == 0 ? "Find restaurants" : tab == 3 ? "Restaurant lookup" : FEATURES[index]);
        pageDescription.setText(DESCRIPTIONS[index]);
        restaurantRow.setVisible(index <= 1);
        neighborhoodRow.setVisible(index >= 2);
        cuisineRow.setVisible(index == 3);
        priceRow.setVisible(index == 6);
        showWelcome();
        revalidate();
        repaint();
    }

    private void clear() {
        hideSuggestions();
        choosingSuggestion = true;
        restaurantField.setText("");
        neighborhoodField.setText("");
        cuisineField.setText("");
        priceField.setText("");
        choosingSuggestion = false;
        showWelcome();
    }

    // Editable text field plus a dropdown button. Values are never forced: users can
    // enter an unknown name and receive the normal no-results response.
    private JPanel autocompleteInput(JTextField field) {
        JPanel input = new JPanel(new BorderLayout(0, 0));
        input.setOpaque(false);
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        field.setToolTipText("Type to filter suggestions; use Up/Down and Enter to select.");
        styleField(field);
        JButton arrow = actionButton("\u25BE", WHITE, WINE);
        arrow.setFocusable(false);
        arrow.setToolTipText("Show matching suggestions");
        arrow.setPreferredSize(new Dimension(42, 38));
        arrow.setBorder(new LineBorder(LINE, 1, true));
        arrow.addActionListener(e -> {
            if (suggestions.isVisible() && activeSuggestionField == field) {
                hideSuggestions();
            } else {
                field.requestFocusInWindow();
                SwingUtilities.invokeLater(() -> showSuggestions(field));
            }
        });
        input.add(field, BorderLayout.CENTER);
        input.add(arrow, BorderLayout.EAST);
        return input;
    }

    private void setupAutocomplete(JTextField field, Collection<String> values) {
        Set<String> unique = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (String value : values) addSuggestion(unique, value);
        suggestionData.put(field, new ArrayList<>(unique));
        // Undoable edit notifications work for both typed and pasted text. No extra class is needed.
        field.getDocument().addUndoableEditListener(e -> {
            if (!choosingSuggestion && field.isFocusOwner()) {
                SwingUtilities.invokeLater(() -> {
                    if (!choosingSuggestion && field.isFocusOwner()) showSuggestions(field);
                });
            }
        });
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).replace(" ", "").trim();
    }

    private void showSuggestions(JTextField field) {
        if (!field.isShowing()) return;
        String query = normalize(field.getText());
        List<String> matches = new ArrayList<>();
        List<String> contains = new ArrayList<>();
        for (String value : suggestionData.getOrDefault(field, List.of())) {
            String candidate = normalize(value);
            if (candidate.startsWith(query)) matches.add(value);
            else if (candidate.contains(query)) contains.add(value);
        }
        matches.addAll(contains);
        if (matches.isEmpty()) { hideSuggestions(); return; }
        activeSuggestionField = field;
        highlightedSuggestion = -1;
        suggestions.removeAll();
        int limit = Math.min(matches.size(), 9);
        for (int i = 0; i < limit; i++) {
            String value = matches.get(i);
            JMenuItem item = new JMenuItem(value);
            item.setFocusable(false);
            item.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            item.setBackground(WHITE);
            item.setForeground(INK);
            item.setBorder(new EmptyBorder(5, 12, 5, 12));
            item.setPreferredSize(new Dimension(Math.max(field.getWidth(), 240), 34));
            item.addActionListener(e -> chooseSuggestion(field, value));
            suggestions.add(item);
        }
        if (matches.size() > limit) {
            JMenuItem hint = new JMenuItem("Type more to narrow " + matches.size() + " matches");
            hint.setEnabled(false);
            suggestions.add(hint);
        }
        suggestions.pack();
        if (!suggestions.isVisible() || suggestions.getInvoker() != field) {
            suggestions.show(field, 0, field.getHeight());
        }
    }

    private void chooseSuggestion(JTextField field, String value) {
        choosingSuggestion = true;
        hideSuggestions();
        field.setText(value);
        field.setCaretPosition(value.length());
        choosingSuggestion = false;
        field.requestFocusInWindow();
    }

    private void hideSuggestions() {
        suggestions.setVisible(false);
        activeSuggestionField = null;
        highlightedSuggestion = -1;
    }

    private boolean handleSuggestionKey(java.awt.event.KeyEvent event) {
        if (event.getID() != java.awt.event.KeyEvent.KEY_PRESSED) return false;
        Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if (!(focus instanceof JTextField field) || !suggestionData.containsKey(field)) return false;
        int key = event.getKeyCode();
        if (!suggestions.isVisible() && key == java.awt.event.KeyEvent.VK_DOWN) showSuggestions(field);
        if (!suggestions.isVisible() || activeSuggestionField != field) return false;
        if (key == java.awt.event.KeyEvent.VK_ESCAPE || key == java.awt.event.KeyEvent.VK_TAB) {
            hideSuggestions();
            return key == java.awt.event.KeyEvent.VK_ESCAPE;
        }
        if (key == java.awt.event.KeyEvent.VK_UP || key == java.awt.event.KeyEvent.VK_DOWN) {
            int count = 0;
            for (Component c : suggestions.getComponents()) if (c.isEnabled()) count++;
            if (count == 0) return false;
            if (highlightedSuggestion >= 0)
                ((JMenuItem) suggestions.getComponent(highlightedSuggestion)).getModel().setArmed(false);
            if (highlightedSuggestion < 0) highlightedSuggestion = key == java.awt.event.KeyEvent.VK_DOWN ? 0 : count - 1;
            else highlightedSuggestion = Math.floorMod(highlightedSuggestion + (key == java.awt.event.KeyEvent.VK_DOWN ? 1 : -1), count);
            ((JMenuItem) suggestions.getComponent(highlightedSuggestion)).getModel().setArmed(true);
            return true;
        }
        if (key == java.awt.event.KeyEvent.VK_ENTER) {
            if (highlightedSuggestion >= 0) {
                String value = ((JMenuItem) suggestions.getComponent(highlightedSuggestion)).getText();
                chooseSuggestion(field, value);
                return true;
            }
            hideSuggestions();
        }
        return false;
    }

    private void search() {
        String restaurant = restaurantField.getText().trim();
        hideSuggestions();
        String neighborhood = neighborhoodField.getText().trim();
        String cuisine = cuisineField.getText().trim();
        try {
            switch (feature) {
                case 0 -> processor.getInspectionForRestaurant(restaurant).ifPresentOrElse(
                        this::showInspection, () -> noResults("No data found"));
                case 1 -> processor.getRestaurantInfo(restaurant).ifPresentOrElse(
                        r -> showRestaurants(List.of(r), "No data found"), () -> noResults("No data found"));
                case 2 -> showRestaurants(processor.getRestaurantsInNeighborhood(neighborhood), "No data found");
                case 3 -> showRestaurants(processor.getRestaurantsByNeighborhoodAndCuisine(neighborhood, cuisine), "No restaurants found");
                case 4 -> showBestRestaurants(processor.getBestRestaurantsByCuisineInNeighborhood(neighborhood));
                case 5 -> showReport(processor.getNeighborhoodReport(neighborhood));
                case 6 -> searchByPrice(neighborhood);
                default -> showMessage("Invalid selection", "Choose a feature.", true);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            showMessage("Check your input", e.getMessage(), true);
        } catch (RuntimeException e) {
            showMessage("Unable to complete the search", "A data or processing error occurred. See the IntelliJ console.", true);
            e.printStackTrace();
        }
    }

    private void searchByPrice(String neighborhood) {
        int price;
        try {
            price = Integer.parseInt(priceField.getText().trim());
        } catch (NumberFormatException e) {
            invalidPrice();
            return;
        }
        if (price < 1 || price > 4) {
            invalidPrice();
            return;
        }
        showRestaurants(processor.getRestaurantsInNeighborhoodByPriceLevel(neighborhood, price), "No restaurants found");
    }

    private void invalidPrice() {
        showMessage("Invalid selection", "Enter an integer from 1 to 4 and try again.", true);
        priceField.requestFocusInWindow();
        priceField.selectAll();
    }

    private void noResults(String message) {
        showMessage(message, "Check your search terms or choose a matching suggestion, then try again.", false);
    }

    private void showRestaurants(List<RestaurantSummary> restaurants, String emptyMessage) {
        if (restaurants == null || restaurants.isEmpty()) {
            noResults(emptyMessage);
            return;
        }
        tableModel.setRowCount(0);
        for (RestaurantSummary r : restaurants) {
            tableModel.addRow(new Object[]{r.restaurant, r.street, r.zip, r.cuisine,
                    r.rating, r.priceLevel, r.inspectionGrade, r.inspectionScore});
        }
        resultsTitle.setVisible(true);
        status.setVisible(true);
        resultsTitle.setText("Results  /  " + restaurants.size() + (restaurants.size() == 1 ? " restaurant" : " restaurants"));
        status.setForeground(MUTED);
        status.setText("Hover over a cell to read its full value. Scroll to see more columns.");
        ((CardLayout) results.getLayout()).show(results, "table");
        table.scrollRectToVisible(table.getCellRect(0, 0, true));
    }

    private void showBestRestaurants(Map<String, Set<RestaurantSummary>> best) {
        if (best == null || best.isEmpty()) {
            noResults("No restaurants found");
            return;
        }
        List<RestaurantSummary> restaurants = new ArrayList<>();
        for (Set<RestaurantSummary> group : best.values()) restaurants.addAll(group);
        showRestaurants(restaurants, "No restaurants found");
        if (!restaurants.isEmpty()) status.setText("Highest-rated restaurants for each cuisine; ties included.");
    }

    private void beginDetails(String title) {
        detail.removeAll();
        resultsTitle.setVisible(true);
        status.setVisible(true);
        resultsTitle.setText(title);
        status.setText(" ");
        status.setForeground(MUTED);
        ((CardLayout) results.getLayout()).show(results, "detail");
    }

    private void addDetail(String caption, String value) {
        JLabel key = label(caption, 12, true, MUTED);
        key.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(key);
        JTextArea text = new JTextArea(value == null || value.isBlank() ? "N/A" : value);
        text.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 19));
        text.setForeground(INK);
        text.setBackground(WHITE);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.setBorder(new EmptyBorder(3, 0, 9, 0));
        // Limit vertical expansion while allowing long values to wrap.
        text.setSize(Math.max(200, results.getWidth() - 95), Short.MAX_VALUE);
        text.setMaximumSize(new Dimension(Integer.MAX_VALUE, text.getPreferredSize().height));
        detail.add(text);
        detail.add(Box.createVerticalStrut(9));
    }

    private void finishDetails() {
        detail.add(Box.createVerticalGlue());
        detail.revalidate();
        detail.repaint();
        SwingUtilities.invokeLater(() -> {
            if (detail.getParent() instanceof JViewport viewport) {
                viewport.setViewPosition(new Point(0, 0));
            }
        });
    }

    private void showInspection(Inspection inspection) {
        beginDetails("Inspection details");
        addDetail("Restaurant", inspection.restaurant);
        addDetail("Address", inspection.street + ", " + inspection.borough + " " + inspection.zip);
        addDetail("Grade / score", inspection.grade + " / " + inspection.score);
        addDetail("Grade date", inspection.gradeDate);
        addDetail("Critical flag", inspection.flag);
        addDetail("Violation", inspection.violation);
        finishDetails();
    }

    private JPanel metric(String name, String value) {
        JPanel tile = new JPanel();
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBackground(CREAM);
        tile.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        JLabel caption = label(name, 12, true, MUTED);
        JLabel number = label(value, 30, false, WINE);
        number.setFont(serif(30, Font.PLAIN));
        tile.add(caption);
        tile.add(Box.createVerticalStrut(7));
        tile.add(number);
        return tile;
    }

    private void showReport(NeighborhoodReport report) {
        if (report == null) {
            noResults("No restaurants found");
            return;
        }
        beginDetails("Neighborhood overview  /  " + neighborhoodField.getText().trim());
        JPanel metrics = new JPanel(new GridLayout(results.getWidth() >= 920 ? 1 : 2, 0, 12, 12));
        metrics.setOpaque(false);
        metrics.setAlignmentX(Component.LEFT_ALIGNMENT);
        metrics.add(metric("Number of restaurants", String.valueOf(report.restaurantCount)));
        metrics.add(metric("Average review rating", formatAverage(report.averageRating)));
        metrics.add(metric("Average inspection score", formatAverage(report.averageInspectionScore)));
        metrics.add(metric("Average price level", formatAverage(report.averagePriceLevel)));
        metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, metrics.getPreferredSize().height));
        detail.add(metrics);
        detail.add(Box.createVerticalStrut(20));
        addDetail("MOST COMMON CUISINES", report.mostCommonCuisines.isEmpty() ? "N/A" : String.join(", ", report.mostCommonCuisines));
        finishDetails();
    }

    private String formatAverage(double value) {
        return Double.isFinite(value) ? String.format(Locale.ROOT, "%.2f", value) : "N/A";
    }

    private void showMessage(String title, String message, boolean error) {
        beginDetails("Results");
        JLabel heading = label(title, 26, false, error ? RED : WINE);
        heading.setFont(serif(26, Font.PLAIN));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(heading);
        detail.add(Box.createVerticalStrut(12));
        addDetail(error ? "WHAT TO DO" : "SEARCH TIP", message);
        finishDetails();
        status.setForeground(error ? RED : MUTED);
        status.setText(error ? title : " ");
    }

    private static void addSuggestion(Set<String> values, String value) {
        if (value != null && !value.isBlank()) values.add(value.trim());
    }

    public static void main(String[] args) {
        try {
            // Use a consistent Java look and feel so our colors work on macOS too.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("MenuItem.selectionBackground", ROSE);
            UIManager.put("MenuItem.selectionForeground", WINE);
            UIManager.put("Button.select", ROSE);
            UIManager.put("Button.focus", WINE);
            for (String filename : new String[]{"inspections.csv", "ratings.csv", "nyc-zip-codes.csv"}) {
                Path file = Path.of(filename);
                if (!Files.isRegularFile(file) || !Files.isReadable(file) || Files.size(file) == 0) {
                    throw new IllegalStateException("Missing, unreadable or empty file: " + file.toAbsolutePath()
                            + "\nSet the IntelliJ working directory to the project root.");
                }
                System.out.println("Using " + file.toAbsolutePath());
            }
            RestaurantProcessor processor = new RestaurantProcessor(new RatingReader("ratings.csv"),
                    new InspectionReader("inspections.csv"), new ZipCodeReader("nyc-zip-codes.csv"));
            // Populate suggestions from the same CSV readers as the processor.
            Set<String> neighborhoods = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            Set<String> cuisines = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (ZipCode zip : new ZipCodeReader("nyc-zip-codes.csv").readZipCodes())
                addSuggestion(neighborhoods, zip.neighborhood);
            for (Rating rating : new RatingReader("ratings.csv").readRatings()) {
                addSuggestion(names, rating.restaurant);
                addSuggestion(cuisines, rating.cuisine);
            }
            for (Inspection inspection : new InspectionReader("inspections.csv").readInspections())
                addSuggestion(names, inspection.restaurant);
            if (neighborhoods.isEmpty()) throw new IllegalStateException("No neighborhood names were loaded from nyc-zip-codes.csv.");
            System.out.println("Loaded " + neighborhoods.size() + " neighborhoods, " + names.size() + " restaurant names, and " + cuisines.size() + " cuisines.");
            SwingUtilities.invokeLater(() -> new AppGUI(processor, neighborhoods, names, cuisines).setVisible(true));
        } catch (Exception e) {
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Unable to load restaurant data: " + e.getMessage(), "Startup error", JOptionPane.ERROR_MESSAGE));
        }
    }
}
