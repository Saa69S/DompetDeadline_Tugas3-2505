package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.repository.FinanceRepository;
import com.dompetdeadline.service.*;
import com.dompetdeadline.util.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.time.YearMonth;
import java.util.*;
import java.util.List;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class MainFrame extends JFrame {
    private static final Color NAVY = new Color(32, 54, 83);
    private static final Color NAVY_ACTIVE = new Color(50, 79, 117);
    private static final Color BG = new Color(243, 246, 250);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color CARD_BALANCE_BG = new Color(225, 245, 242);
    private static final Color CARD_BALANCE_BORDER = new Color(168, 222, 214);
    private static final Color CARD_COST_BG = new Color(255, 238, 224);
    private static final Color CARD_COST_BORDER = new Color(242, 204, 174);
    private static final Color CARD_PERIOD_BG = new Color(227, 238, 252);
    private static final Color CARD_PERIOD_BORDER = new Color(177, 204, 238);

    private static final Color TEAL = new Color(27, 133, 121);
    private static final Color WARM_AMBER = new Color(196, 108, 36);
    private static final Color ROYAL_BLUE = new Color(46, 98, 168);
    private static final Color TEXT = new Color(33, 47, 65);
    private static final Color MUTED = new Color(105, 120, 138);
    private static final Color BORDER = new Color(221, 228, 237);

    private static final String DISPLAY_FONT = "Georgia";
    private static final String BODY_FONT = "Trebuchet MS";

    private final FinanceRepository repo;
    private final DashboardService dashboard;

    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);

    private final JLabel balanceValue = new JLabel("Rp0");
    private final JLabel activeCostValue = new JLabel("Rp0");
    private final JLabel periodValue = new JLabel(YearMonth.now().toString());

    private final JPanel upcomingList = new JPanel();

    private final DefaultTableModel transactionModel = model(
        "Tanggal", "Jenis", "Kategori", "Jumlah",
        "Tugas terkait", "Catatan", "ID"
    );

    private final DefaultTableModel taskModel = model(
        "Judul", "Mata Kuliah", "Tenggat", "Prioritas",
        "Status", "Total Biaya", "ID"
    );

    private final JTable transactionTable = new JTable(transactionModel);
    private final JTable taskTable = new JTable(taskModel);

    private final ChartPanel chart = new ChartPanel();
    private YearMonth selectedMonth = YearMonth.now();
    private JToggleButton currentMonthBtn;
    private JToggleButton prevMonthBtn;
    private JButton customMonthBtn;

    private final DefaultListModel<Category> incomeModel =
        new DefaultListModel<>();

    private final DefaultListModel<Category> expenseModel =
        new DefaultListModel<>();

    private final Map<String, JButton> nav = new LinkedHashMap<>();

    private boolean loading = false;

    public MainFrame(FinanceRepository repo, DashboardService dashboard) {
        this.repo = repo;
        this.dashboard = dashboard;

        setTitle("Dompet Deadline");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setMinimumSize(new Dimension(980, 650));
        setSize(1180, 760);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(sidebar(), BorderLayout.WEST);

        pages.setBackground(BG);

        pages.add(dashboardPage(), "home");
        pages.add(transactionPage(), "transactions");
        pages.add(taskPage(), "tasks");
        pages.add(categoryPage(), "categories");

        add(pages, BorderLayout.CENTER);

        navigate("home");
        refreshAll();
    }

    private static Font displayFont(int style, int size) {
        Font f = new Font(DISPLAY_FONT, style, size);
        return f.getFamily().equalsIgnoreCase(DISPLAY_FONT)
            ? f
            : new Font("Serif", style, size);
    }

    private static Font bodyFont(int style, int size) {
        Font f = new Font(BODY_FONT, style, size);
        return f.getFamily().equalsIgnoreCase(BODY_FONT)
            ? f
            : new Font("SansSerif", style, size);
    }

    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private JPanel sidebar() {
        JPanel p = new JPanel();

        p.setBackground(NAVY);
        p.setPreferredSize(new Dimension(224, 700));
        p.setBorder(new EmptyBorder(28, 17, 20, 17));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("◈ Dompet Deadline");
        brand.setForeground(Color.WHITE);
        brand.setFont(displayFont(Font.BOLD, 19));

        p.add(brand);

        JLabel sub = new JLabel("PERSONAL FINANCE");
        sub.setForeground(new Color(180, 198, 216));
        sub.setFont(bodyFont(Font.BOLD, 10));
        sub.setBorder(new EmptyBorder(8, 3, 34, 0));

        p.add(sub);

        addNav(p, "Dashboard", "home");
        addNav(p, "Transaksi", "transactions");
        addNav(p, "Daftar Tugas", "tasks");
        addNav(p, "Kategori", "categories");

        p.add(Box.createVerticalGlue());

        JLabel foot = new JLabel("Kelola uang, atur tenggat.");
        foot.setForeground(new Color(180, 198, 216));
        foot.setFont(bodyFont(Font.ITALIC, 11));

        p.add(foot);

        return p;
    }

    private void addNav(JPanel p, String label, String key) {
        JButton b = new JButton(label);

        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(192, 44));
        b.setPreferredSize(new Dimension(192, 44));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(Color.WHITE);
        b.setBackground(NAVY);
        b.setFont(bodyFont(Font.BOLD, 12));
        b.setBorder(new EmptyBorder(12, 12, 12, 8));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        b.addActionListener(e -> navigate(key));

        nav.put(key, b);

        p.add(b);
        p.add(Box.createVerticalStrut(7));
    }

    private void navigate(String key) {
        cards.show(pages, key);

        nav.forEach((k, b) ->
            b.setBackground(k.equals(key) ? NAVY_ACTIVE : NAVY)
        );

        refreshAll();
    }

    private JPanel page(String title, String desc) {
        JPanel p = new JPanel(new BorderLayout(0, 18));

        p.setBackground(BG);
        p.setBorder(new EmptyBorder(26, 28, 26, 28));

        JPanel h = new JPanel();
        h.setOpaque(false);
        h.setLayout(new BoxLayout(h, BoxLayout.Y_AXIS));

        JLabel t = new JLabel(title);
        t.setFont(displayFont(Font.BOLD, 27));
        t.setForeground(TEXT);

        JLabel d = new JLabel(desc);
        d.setFont(bodyFont(Font.PLAIN, 12));
        d.setForeground(MUTED);

        h.add(t);
        h.add(Box.createVerticalStrut(4));
        h.add(d);

        p.add(h, BorderLayout.NORTH);

        return p;
    }

    private JPanel card() {
        return roundedCard(CARD_WHITE, BORDER, 20, 18);
    }

    private JPanel roundedCard(
        Color bgColor,
        Color borderColor,
        int arc,
        int pad
    ) {
        JPanel p = new JPanel(new BorderLayout(10, 12)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                int w = getWidth();
                int h = getHeight();

                Shape shape = new RoundRectangle2D.Float(
                    1f,
                    1f,
                    Math.max(1f, w - 2f),
                    Math.max(1f, h - 2f),
                    arc,
                    arc
                );

                g2.setColor(bgColor);
                g2.fill(shape);

                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(shape);

                g2.dispose();
                super.paintComponent(graphics);
            }
        };

        p.setOpaque(false);
        p.setBorder(new EmptyBorder(pad, pad, pad, pad));

        return p;
    }

    private JPanel stat(
        String heading,
        JLabel value,
        String hint,
        Color accent,
        Color bgColor,
        Color borderColor
    ) {
        JPanel p = roundedCard(bgColor, borderColor, 22, 18);

        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        JLabel h = new JLabel(heading);
        h.setFont(bodyFont(Font.BOLD, 10));
        h.setForeground(MUTED);

        value.setFont(displayFont(Font.BOLD, 24));
        value.setForeground(accent);

        JLabel x = new JLabel(hint);
        x.setFont(bodyFont(Font.PLAIN, 11));
        x.setForeground(MUTED);

        c.add(h);
        c.add(Box.createVerticalStrut(11));
        c.add(value);
        c.add(Box.createVerticalStrut(7));
        c.add(x);

        p.add(c);

        return p;
    }

    private JToggleButton periodPill(String text) {
        JToggleButton btn = new JToggleButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                boolean active = isSelected();
                int w = getWidth();
                int h = getHeight();
                int r = h;

                Shape pill = new RoundRectangle2D.Float(
                    1f,
                    1f,
                    Math.max(1f, w - 2f),
                    Math.max(1f, h - 2f),
                    r,
                    r
                );

                g2.setColor(active ? NAVY : new Color(246, 248, 251));
                g2.fill(pill);

                g2.setColor(active ? NAVY : BORDER);
                g2.draw(pill);

                g2.setColor(active ? Color.WHITE : TEXT);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), tx, ty);

                g2.dispose();
            }
        };

        btn.setFont(bodyFont(Font.BOLD, 11));
        btn.setPreferredSize(new Dimension(92, 30));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return btn;
    }

    private JButton calendarPillButton() {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                int w = getWidth();
                int h = getHeight();
                Shape pill = new RoundRectangle2D.Float(
                    1f,
                    1f,
                    Math.max(1f, w - 2f),
                    Math.max(1f, h - 2f),
                    h,
                    h
                );

                g2.setColor(new Color(246, 248, 251));
                g2.fill(pill);
                g2.setColor(BORDER);
                g2.draw(pill);

                int ix = (w - 14) / 2;
                int iy = (h - 14) / 2;
                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(ix, iy + 1, 14, 12, 3, 3);
                g2.drawLine(ix, iy + 5, ix + 14, iy + 5);
                g2.drawLine(ix + 4, iy, ix + 4, iy + 2);
                g2.drawLine(ix + 10, iy, ix + 10, iy + 2);

                g2.dispose();
            }
        };

        btn.setToolTipText("Pilih bulan dan tahun lain");
        btn.setPreferredSize(new Dimension(36, 30));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return btn;
    }

    private void chooseCustomMonth() {
        int currentYear = selectedMonth.getYear();
        Integer[] years = new Integer[7];
        for (int i = 0; i < years.length; i++) {
            years[i] = currentYear - 4 + i;
        }

        String[] months = {
            "01 - Januari", "02 - Februari", "03 - Maret", "04 - April",
            "05 - Mei", "06 - Juni", "07 - Juli", "08 - Agustus",
            "09 - September", "10 - Oktober", "11 - November", "12 - Desember"
        };

        JComboBox<Integer> yearBox = new JComboBox<>(years);
        yearBox.setSelectedItem(selectedMonth.getYear());

        JComboBox<String> monthBox = new JComboBox<>(months);
        monthBox.setSelectedIndex(selectedMonth.getMonthValue() - 1);

        JPanel panel = form(
            new String[] {"Tahun", "Bulan"},
            new JComponent[] {yearBox, monthBox}
        );

        int res = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Pilih Periode Grafik",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (res == JOptionPane.OK_OPTION) {
            Integer y = (Integer) yearBox.getSelectedItem();
            int m = monthBox.getSelectedIndex() + 1;
            if (y != null) {
                selectedMonth = YearMonth.of(y, m);
                YearMonth now = YearMonth.now();
                if (selectedMonth.equals(now)) {
                    currentMonthBtn.setSelected(true);
                    customMonthBtn.setToolTipText("Bulan terpilih: " + selectedMonth);
                } else if (selectedMonth.equals(now.minusMonths(1))) {
                    prevMonthBtn.setSelected(true);
                    customMonthBtn.setToolTipText("Bulan terpilih: " + selectedMonth);
                } else {
                    customMonthBtn.setToolTipText("Bulan terpilih: " + selectedMonth);
                }
                refreshChart();
            }
        }
    }

    private JPanel dashboardPage() {
        JPanel p = page(
            "Dashboard",
            "Ringkasan keuangan dan aktivitas akademikmu."
        );

        JPanel body = new JPanel(new BorderLayout(0, 15));
        body.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);

        stats.add(
            stat(
                "SISA UANG BULAN INI",
                balanceValue,
                "Pemasukan dikurangi pengeluaran",
                TEAL,
                CARD_BALANCE_BG,
                CARD_BALANCE_BORDER
            )
        );

        stats.add(
            stat(
                "BIAYA TUGAS AKTIF",
                activeCostValue,
                "Total pengeluaran pada tugas aktif",
                WARM_AMBER,
                CARD_COST_BG,
                CARD_COST_BORDER
            )
        );

        periodValue.setText(YearMonth.now().toString());
        stats.add(
            stat(
                "PERIODE",
                periodValue,
                "Bulan yang sedang berjalan",
                ROYAL_BLUE,
                CARD_PERIOD_BG,
                CARD_PERIOD_BORDER
            )
        );

        body.add(stats, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 14, 0));
        lower.setOpaque(false);

        JPanel graph = card();

        JPanel gh = new JPanel();
        gh.setOpaque(false);
        gh.setLayout(new BoxLayout(gh, BoxLayout.Y_AXIS));

        JLabel gt = new JLabel("Pengeluaran per Kategori");
        gt.setFont(displayFont(Font.BOLD, 17));
        gt.setForeground(TEXT);

        JLabel gs = new JLabel(
            "Rincian pengeluaran berdasarkan kategori"
        );
        gs.setForeground(MUTED);
        gs.setFont(bodyFont(Font.PLAIN, 11));

        gh.add(gt);
        gh.add(Box.createVerticalStrut(4));
        gh.add(gs);
        gh.add(Box.createVerticalStrut(11));

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 6, 0)
        );
        controls.setOpaque(false);

        currentMonthBtn = periodPill("Bulan Ini");
        prevMonthBtn = periodPill("Bulan Lalu");
        customMonthBtn = calendarPillButton();

        ButtonGroup periodGroup = new ButtonGroup();
        periodGroup.add(currentMonthBtn);
        periodGroup.add(prevMonthBtn);
        currentMonthBtn.setSelected(true);

        currentMonthBtn.addActionListener(e -> {
            selectedMonth = YearMonth.now();
            refreshChart();
        });

        prevMonthBtn.addActionListener(e -> {
            selectedMonth = YearMonth.now().minusMonths(1);
            refreshChart();
        });

        customMonthBtn.addActionListener(e -> chooseCustomMonth());

        controls.add(currentMonthBtn);
        controls.add(prevMonthBtn);
        controls.add(customMonthBtn);

        gh.add(controls);

        graph.add(gh, BorderLayout.NORTH);
        graph.add(chart, BorderLayout.CENTER);

        JPanel due = card();

        JPanel dueHeader = new JPanel();
        dueHeader.setOpaque(false);
        dueHeader.setLayout(
            new BoxLayout(dueHeader, BoxLayout.Y_AXIS)
        );

        JLabel dt = new JLabel("3 Tenggat Terdekat");
        dt.setFont(displayFont(Font.BOLD, 17));
        dt.setForeground(NAVY);

        JLabel dueSubtitle = new JLabel(
            "Tugas aktif yang perlu kamu perhatikan"
        );
        dueSubtitle.setFont(bodyFont(Font.PLAIN, 11));
        dueSubtitle.setForeground(MUTED);

        dueHeader.add(dt);
        dueHeader.add(Box.createVerticalStrut(4));
        dueHeader.add(dueSubtitle);

        due.add(dueHeader, BorderLayout.NORTH);

        upcomingList.setOpaque(false);
        upcomingList.setLayout(
            new BoxLayout(upcomingList, BoxLayout.Y_AXIS)
        );
        upcomingList.setBorder(new EmptyBorder(10, 0, 5, 0));

        JScrollPane dueScroll = new JScrollPane(upcomingList);
        dueScroll.setBorder(null);
        dueScroll.setOpaque(false);
        dueScroll.getViewport().setOpaque(false);
        dueScroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        dueScroll.getVerticalScrollBar().setUnitIncrement(15);

        due.add(dueScroll, BorderLayout.CENTER);

        lower.add(graph);
        lower.add(due);

        body.add(lower, BorderLayout.CENTER);

        p.add(body, BorderLayout.CENTER);

        return p;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);

        b.setFont(bodyFont(Font.BOLD, 11));
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 12, 9, 12));
        b.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return b;
    }

    private JPanel transactionPage() {
        JPanel p = page(
            "Transaksi",
            "Catat dan kelola pemasukan maupun pengeluaran."
        );

        JPanel c = card();

        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);

        JLabel title = new JLabel("Riwayat transaksi");
        title.setFont(displayFont(Font.BOLD, 16));
        title.setForeground(TEXT);

        h.add(title, BorderLayout.WEST);

        JPanel a = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 7, 0)
        );
        a.setOpaque(false);

        JButton add = button("+ Tambah transaksi", TEAL);
        JButton edit = button("Ubah", NAVY);
        JButton del = button("Hapus", new Color(185, 80, 80));
        JButton csv = button("Ekspor CSV", ROYAL_BLUE);

        add.addActionListener(e -> transactionDialog(null));
        edit.addActionListener(e -> editTransaction());
        del.addActionListener(e -> deleteTransaction());
        csv.addActionListener(e -> exportCsv());

        a.add(add);
        a.add(edit);
        a.add(del);
        a.add(csv);

        h.add(a, BorderLayout.EAST);

        c.add(h, BorderLayout.NORTH);

        styleTable(transactionTable);

        c.add(
            new JScrollPane(transactionTable),
            BorderLayout.CENTER
        );

        p.add(c, BorderLayout.CENTER);

        return p;
    }

    private JPanel taskPage() {
        JPanel p = page(
            "Daftar Tugas",
            "Kelola judul, mata kuliah, tenggat, prioritas, dan biaya tugas."
        );

        JPanel c = card();

        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);

        JLabel title = new JLabel("Semua tugas");
        title.setFont(displayFont(Font.BOLD, 16));
        title.setForeground(TEXT);

        h.add(title, BorderLayout.WEST);

        JPanel a = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 7, 0)
        );
        a.setOpaque(false);

        JButton add = button("+ Tambah tugas", TEAL);
        JButton edit = button("Ubah", NAVY);
        JButton status = button("Tandai selesai / aktif", ROYAL_BLUE);
        JButton del = button("Hapus", new Color(185, 80, 80));

        add.addActionListener(e -> taskDialog(null));
        edit.addActionListener(e -> editTask());
        status.addActionListener(e -> toggleTask());
        del.addActionListener(e -> deleteTask());

        a.add(add);
        a.add(edit);
        a.add(status);
        a.add(del);

        h.add(a, BorderLayout.EAST);

        c.add(h, BorderLayout.NORTH);

        styleTable(taskTable);

        c.add(
            new JScrollPane(taskTable),
            BorderLayout.CENTER
        );

        p.add(c, BorderLayout.CENTER);

        return p;
    }

    private JPanel categoryPage() {
        JPanel p = page(
            "Kategori",
            "Kelola kategori pemasukan dan pengeluaran."
        );

        JPanel lists = new JPanel(new GridLayout(1, 2, 14, 0));
        lists.setOpaque(false);

        lists.add(categoryCard("Pemasukan", incomeModel));
        lists.add(categoryCard("Pengeluaran", expenseModel));

        p.add(lists, BorderLayout.CENTER);

        return p;
    }

    private JPanel categoryCard(
        String type,
        DefaultListModel<Category> model
    ) {
        JPanel c = card();

        JLabel title = new JLabel(type);
        title.setFont(displayFont(Font.BOLD, 16));
        title.setForeground(TEXT);

        c.add(title, BorderLayout.NORTH);

        JList<Category> list = new JList<>(model);
        list.setFont(bodyFont(Font.PLAIN, 13));
        list.setFixedCellHeight(34);

        c.add(new JScrollPane(list), BorderLayout.CENTER);

        JButton add = button("+ Tambah kategori", TEAL);
        add.addActionListener(e -> addCategory(type));

        c.add(add, BorderLayout.SOUTH);

        return c;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(34);
        t.setFont(bodyFont(Font.PLAIN, 12));

        t.getTableHeader().setFont(bodyFont(Font.BOLD, 12));
        t.getTableHeader().setBackground(new Color(239, 243, 247));
        t.getTableHeader().setForeground(TEXT);
        t.setGridColor(new Color(235, 239, 243));

        t.setSelectionBackground(new Color(220, 240, 237));
        t.setSelectionForeground(TEXT);
        t.setAutoCreateRowSorter(true);
    }

    private void hideId(JTable t, int col) {
        if (t.getColumnModel().getColumnCount() > col) {
            t.getColumnModel().getColumn(col).setMinWidth(0);
            t.getColumnModel().getColumn(col).setMaxWidth(0);
            t.getColumnModel().getColumn(col).setWidth(0);
        }
    }

    private Integer selectedId(JTable t) {
        int row = t.getSelectedRow();

        if (row < 0) {
            warn("Pilih data terlebih dahulu.");
            return null;
        }

        row = t.convertRowIndexToModel(row);

        return Integer.parseInt(
            t.getModel().getValueAt(
                row,
                t.getModel().getColumnCount() - 1
            ).toString()
        );
    }

    private void refreshAll() {
        if (loading) return;

        loading = true;

        new SwingWorker<Void, Void>() {

            List<Transaction> transactions;
            List<Task> tasks;
            List<Category> incomes, expenses;

            Map<Integer, Long> costs;

            long balance, activeCosts;

            List<Task> upcoming;
            Map<String, Long> chartData;

            @Override
            protected Void doInBackground() throws Exception {
                transactions = repo.getTransactions();
                tasks = repo.getTasks(false);

                incomes = repo.getCategories("Pemasukan");
                expenses = repo.getCategories("Pengeluaran");

                costs = repo.taskCosts();

                balance = dashboard.currentBalance();
                activeCosts = dashboard.activeTaskExpenses();

                upcoming = dashboard.upcomingTasks();

                chartData = repo.expensesByCategory(selectedMonth.toString());

                return null;
            }

            @Override
            protected void done() {
                loading = false;

                try {
                    get();

                    transactionModel.setRowCount(0);

                    for (Transaction t : transactions) {
                        transactionModel.addRow(
                            new Object[] {
                                DateUtil.toDisplay(t.getDate()),
                                t.getType(),
                                t.getCategory(),
                                Format.rupiah(t.getAmount()),
                                t.getTaskTitle(),
                                t.getNote(),
                                t.getId()
                            }
                        );
                    }

                    hideId(transactionTable, 6);

                    taskModel.setRowCount(0);

                    for (Task t : tasks) {
                        taskModel.addRow(
                            new Object[] {
                                t.getTitle(),
                                t.getCourse(),
                                DateUtil.toDisplay(t.getDueDate()),
                                t.getPriority(),
                                t.isCompleted() ? "Selesai" : "Aktif",
                                Format.rupiah(
                                    costs.getOrDefault(t.getId(), 0L)
                                ),
                                t.getId()
                            }
                        );
                    }

                    hideId(taskTable, 6);

                    incomeModel.clear();

                    for (Category c : incomes) {
                        incomeModel.addElement(c);
                    }

                    expenseModel.clear();

                    for (Category c : expenses) {
                        expenseModel.addElement(c);
                    }

                    balanceValue.setText(Format.rupiah(balance));
                    activeCostValue.setText(Format.rupiah(activeCosts));
                    periodValue.setText(YearMonth.now().toString());

                    upcomingList.removeAll();

                    if (upcoming.isEmpty()) {
                        JLabel empty = new JLabel(
                            "Belum ada tugas aktif."
                        );
                        empty.setFont(bodyFont(Font.PLAIN, 12));
                        empty.setForeground(MUTED);
                        upcomingList.add(empty);

                    } else {
                        for (int i = 0; i < upcoming.size(); i++) {
                            upcomingList.add(upcomingRow(upcoming.get(i)));
                            if (i < upcoming.size() - 1) {
                                upcomingList.add(Box.createVerticalStrut(8));
                            }
                        }
                    }

                    upcomingList.revalidate();
                    upcomingList.repaint();

                    chart.setValues(chartData);

                } catch (Exception ex) {
                    showError(root(ex));
                }
            }

        }.execute();
    }

    private JPanel clockBadge(Color accentColor) {
        JPanel badge = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                int size = 24;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;

                g2.setColor(new Color(
                    accentColor.getRed(),
                    accentColor.getGreen(),
                    accentColor.getBlue(),
                    28
                ));
                g2.fillOval(x, y, size, size);

                int cx = x + size / 2;
                int cy = y + size / 2;
                int r = 8;

                g2.setColor(accentColor);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawOval(cx - r, cy - r, r * 2, r * 2);
                g2.drawLine(cx, cy, cx, cy - 5);
                g2.drawLine(cx, cy, cx + 4, cy + 2);

                g2.dispose();
            }
        };

        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(28, 28));
        badge.setMinimumSize(new Dimension(28, 28));
        badge.setMaximumSize(new Dimension(28, 28));

        return badge;
    }

    private JPanel upcomingRow(Task t) {
        Color priorityColor;

        switch (t.getPriority()) {
            case "Tinggi":
                priorityColor = new Color(204, 68, 68);
                break;

            case "Sedang":
                priorityColor = WARM_AMBER;
                break;

            default:
                priorityColor = TEAL;
                break;
        }

        JPanel row = roundedCard(CARD_WHITE, BORDER, 16, 12);

        row.add(clockBadge(priorityColor), BorderLayout.WEST);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(
            new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel(t.getTitle());
        title.setFont(displayFont(Font.BOLD, 14));
        title.setForeground(TEXT);

        JLabel course = new JLabel(t.getCourse());
        course.setFont(bodyFont(Font.PLAIN, 11));
        course.setForeground(MUTED);

        JLabel priority = new JLabel(
            "Prioritas: " + t.getPriority()
        );
        priority.setFont(bodyFont(Font.BOLD, 10));
        priority.setForeground(priorityColor);

        details.add(title);
        details.add(Box.createVerticalStrut(3));
        details.add(course);
        details.add(Box.createVerticalStrut(5));
        details.add(priority);

        row.add(details, BorderLayout.CENTER);

        JPanel deadlinePanel = new JPanel();
        deadlinePanel.setOpaque(false);
        deadlinePanel.setLayout(
            new BoxLayout(deadlinePanel, BoxLayout.Y_AXIS)
        );

        JLabel date = new JLabel(
            DateUtil.toDisplay(t.getDueDate())
        );
        date.setFont(bodyFont(Font.BOLD, 11));
        date.setForeground(NAVY);
        date.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel remaining = new JLabel(
            deadlineRemaining(t.getDueDate())
        );
        remaining.setFont(bodyFont(Font.PLAIN, 10));
        remaining.setForeground(priorityColor);
        remaining.setAlignmentX(Component.RIGHT_ALIGNMENT);

        deadlinePanel.add(date);
        deadlinePanel.add(Box.createVerticalStrut(5));
        deadlinePanel.add(remaining);

        row.add(deadlinePanel, BorderLayout.EAST);

        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        row.setPreferredSize(new Dimension(400, 96));

        return row;
    }

    private String deadlineRemaining(String dueDate) {
        try {
            LocalDate deadline = LocalDate.parse(dueDate);
            LocalDate today = LocalDate.now();

            long days = ChronoUnit.DAYS.between(today, deadline);

            if (days < 0) {
                return "Terlambat " + Math.abs(days) + " hari";
            }

            if (days == 0) {
                return "Hari ini";
            }

            if (days == 1) {
                return "Besok";
            }

            return days + " hari lagi";

        } catch (Exception e) {
            return "Tanggal tidak valid";
        }
    }

    
private void refreshChart() {
    if (loading) return;

    final String month = selectedMonth.toString();

    new SwingWorker<Map<String, Long>, Void>() {

        @Override
        protected Map<String, Long> doInBackground()
            throws Exception {

            return repo.expensesByCategory(month);
        }

        @Override
        protected void done() {
            try {
                chart.setValues(get());

            } catch (Exception ex) {
                showError(root(ex));
            }
        }

    }.execute();
}


    private JPanel form(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());

        GridBagConstraints g = new GridBagConstraints();

        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;

        for (int i = 0; i < labels.length; i++) {

            g.gridx = 0;
            g.gridy = i;
            g.weightx = 0;
            g.fill = GridBagConstraints.NONE;

            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(bodyFont(Font.BOLD, 12));
            p.add(lbl, g);

            g.gridx = 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;

            p.add(fields[i], g);
        }

        return p;
    }

    private void transactionDialog(Transaction old) {
        try {
            JComboBox<String> type = new JComboBox<>(
                new String[] {"Pemasukan", "Pengeluaran"}
            );

            if (old != null) {
                type.setSelectedItem(old.getType());
            }

            JComboBox<Category> category = new JComboBox<>();

            Runnable load = () -> {
                category.removeAllItems();

                try {
                    for (Category c : repo.getCategories(
                        (String) type.getSelectedItem()
                    )) {
                        category.addItem(c);
                    }

                } catch (Exception ex) {
                    showError(ex);
                }
            };

            type.addActionListener(e -> load.run());

            load.run();

            JTextField date = new JTextField(
                old == null
                    ? DateUtil.today()
                    : DateUtil.toDisplay(old.getDate()),
                14
            );

            JTextField amount = new JTextField(
                old == null ? "" : Long.toString(old.getAmount()),
                14
            );

            JTextField note = new JTextField(
                old == null ? "" : old.getNote(),
                18
            );

            JComboBox<Task> task = new JComboBox<>();

            task.addItem(null);

            for (Task t : repo.getTasks(false)) {
                task.addItem(t);
            }

            if (old != null) {

                for (int i = 0; i < category.getItemCount(); i++) {
                    if (
                        category.getItemAt(i).getId()
                            == old.getCategoryId()
                    ) {
                        category.setSelectedIndex(i);
                    }
                }

                for (int i = 0; i < task.getItemCount(); i++) {
                    Task t = task.getItemAt(i);

                    if (
                        t != null
                            && Objects.equals(t.getId(), old.getTaskId())
                    ) {
                        task.setSelectedIndex(i);
                    }
                }
            }

            JPanel panel = form(
                new String[] {
                    "Jenis",
                    "Tanggal (DD-MM-YYYY)",
                    "Jumlah (Rupiah)",
                    "Kategori",
                    "Tugas terkait (opsional)",
                    "Catatan"
                },
                new JComponent[] {
                    type, date, amount, category, task, note
                }
            );

            if (
                JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    old == null ? "Tambah transaksi" : "Ubah transaksi",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
                ) != JOptionPane.OK_OPTION
            ) {
                return;
            }

            long value;

            try {
                value = Long.parseLong(amount.getText().trim());

            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(
                    "Jumlah harus berupa angka bulat positif tanpa titik/koma."
                );
            }

            if (value <= 0) {
                throw new IllegalArgumentException(
                    "Jumlah harus lebih dari 0."
                );
            }

            String dbDate = DateUtil.toDatabase(date.getText());

            Category selected = (Category) category.getSelectedItem();

            if (selected == null) {
                throw new IllegalArgumentException(
                    "Pilih kategori terlebih dahulu."
                );
            }

            Task selectedTask = (Task) task.getSelectedItem();

            repo.saveTransaction(
                old == null ? null : old.getId(),
                dbDate,
                value,
                selected.getId(),
                (String) type.getSelectedItem(),
                selectedTask == null ? null : selectedTask.getId(),
                note.getText().trim()
            );

            refreshAll();

            info("Transaksi berhasil disimpan.");

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void editTransaction() {
        Integer id = selectedId(transactionTable);

        if (id == null) return;

        try {
            for (Transaction t : repo.getTransactions()) {
                if (t.getId() == id) {
                    transactionDialog(t);
                    return;
                }
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteTransaction() {
        Integer id = selectedId(transactionTable);

        if (id == null) return;

        if (confirm("Hapus transaksi yang dipilih?")) {
            try {
                repo.deleteTransaction(id);

                refreshAll();

                info("Transaksi berhasil dihapus.");

            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void taskDialog(Task old) {
        JTextField title = new JTextField(
            old == null ? "" : old.getTitle(),
            18
        );

        JTextField course = new JTextField(
            old == null ? "" : old.getCourse(),
            18
        );

        JTextField due = new JTextField(
            old == null
                ? DateUtil.afterDays(7)
                : DateUtil.toDisplay(old.getDueDate()),
            18
        );

        JComboBox<String> priority = new JComboBox<>(
            new String[] {"Tinggi", "Sedang", "Rendah"}
        );

        if (old != null) {
            priority.setSelectedItem(old.getPriority());
        }

        JPanel panel = form(
            new String[] {
                "Judul tugas",
                "Mata kuliah",
                "Tenggat (DD-MM-YYYY)",
                "Prioritas"
            },
            new JComponent[] {
                title, course, due, priority
            }
        );

        if (
            JOptionPane.showConfirmDialog(
                this,
                panel,
                old == null ? "Tambah tugas" : "Ubah tugas",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            ) != JOptionPane.OK_OPTION
        ) {
            return;
        }

        try {
            if (
                title.getText().trim().isEmpty()
                    || course.getText().trim().isEmpty()
            ) {
                throw new IllegalArgumentException(
                    "Judul dan mata kuliah wajib diisi."
                );
            }

            String dbDue = DateUtil.toDatabase(due.getText());

            repo.saveTask(
                old == null ? null : old.getId(),
                title.getText().trim(),
                course.getText().trim(),
                dbDue,
                (String) priority.getSelectedItem(),
                old != null && old.isCompleted()
            );

            refreshAll();

            info("Tugas berhasil disimpan.");

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void editTask() {
        Integer id = selectedId(taskTable);

        if (id == null) return;

        try {
            for (Task t : repo.getTasks(false)) {
                if (t.getId() == id) {
                    taskDialog(t);
                    return;
                }
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void toggleTask() {
        Integer id = selectedId(taskTable);

        if (id == null) return;

        try {
            for (Task t : repo.getTasks(false)) {
                if (t.getId() == id) {
                    repo.saveTask(
                        t.getId(),
                        t.getTitle(),
                        t.getCourse(),
                        t.getDueDate(),
                        t.getPriority(),
                        !t.isCompleted()
                    );

                    break;
                }
            }

            refreshAll();

            info("Status tugas berhasil diperbarui.");

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteTask() {
        Integer id = selectedId(taskTable);

        if (id == null) return;

        if (
            confirm(
                "Hapus tugas yang dipilih? Transaksi terkait tetap tersimpan tanpa relasi tugas."
            )
        ) {
            try {
                repo.deleteTask(id);

                refreshAll();

                info("Tugas berhasil dihapus.");

            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void addCategory(String type) {
        JTextField name = new JTextField(18);

        if (
            JOptionPane.showConfirmDialog(
                this,
                form(
                    new String[] {"Nama kategori"},
                    new JComponent[] {name}
                ),
                "Tambah kategori " + type,
                JOptionPane.OK_CANCEL_OPTION
            ) != JOptionPane.OK_OPTION
        ) {
            return;
        }

        String value = name.getText().trim();

        if (value.isEmpty()) {
            warn("Nama kategori tidak boleh kosong.");
            return;
        }

        try {
            repo.addCategory(value, type);

            refreshAll();

            info("Kategori berhasil ditambahkan.");

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Simpan ekspor transaksi");

        chooser.setSelectedFile(
            new File("transaksi-dompet-deadline.csv")
        );

        if (
            chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION
        ) {
            return;
        }

        File f = chooser.getSelectedFile();

        if (
            !f.getName().toLowerCase(Locale.ROOT).endsWith(".csv")
        ) {
            f = new File(
                f.getParentFile(),
                f.getName() + ".csv"
            );
        }

        final File target = f;

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {
                CsvExporter.export(
                    target,
                    repo.getTransactions()
                );

                return null;
            }

            @Override
            protected void done() {
                try {
                    get();

                    info(
                        "Ekspor CSV berhasil disimpan di:\n"
                            + target.getAbsolutePath()
                    );

                } catch (Exception ex) {
                    showError(root(ex));
                }
            }

        }.execute();
    }

    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(
            this,
            msg,
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        ) == JOptionPane.YES_OPTION;
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(
            this,
            msg,
            "Dompet Deadline",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(
            this,
            msg,
            "Periksa input",
            JOptionPane.WARNING_MESSAGE
        );
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            ex.getMessage() == null ? ex.toString() : ex.getMessage(),
            "Terjadi kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private Exception root(Exception ex) {
        Throwable t = ex;

        while (t.getCause() != null) {
            t = t.getCause();
        }

        return t instanceof Exception ? (Exception) t : ex;
    }
}