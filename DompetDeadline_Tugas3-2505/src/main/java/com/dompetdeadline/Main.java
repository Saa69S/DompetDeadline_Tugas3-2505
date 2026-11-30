package com.dompetdeadline;

import com.dompetdeadline.repository.Database;
import com.dompetdeadline.repository.FinanceRepository;
import com.dompetdeadline.service.DashboardService;
import com.dompetdeadline.service.ReminderService;
import com.dompetdeadline.view.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            Database.initialize();
            SwingUtilities.invokeLater(() -> {
                FinanceRepository repository = new FinanceRepository();
                DashboardService dashboard = new DashboardService(repository);
                MainFrame frame = new MainFrame(repository, dashboard);
                frame.setVisible(true);
                new ReminderService(repository, frame).start();
            });

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Aplikasi gagal dimulai: " + ex.getMessage(),
                "Dompet Deadline", JOptionPane.ERROR_MESSAGE);
        }
    }
}