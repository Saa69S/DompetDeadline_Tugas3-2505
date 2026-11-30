package com.dompetdeadline.service;

import com.dompetdeadline.model.Task;
import com.dompetdeadline.repository.FinanceRepository;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.*;

public class DashboardService {
    private final FinanceRepository repository;
    public DashboardService(FinanceRepository repository){this.repository=repository;}
    public long currentBalance() throws SQLException {
        String month=YearMonth.now().toString();
        return repository.sum("Pemasukan",month)-repository.sum("Pengeluaran",month);
    }

    public long activeTaskExpenses() throws SQLException {
        Map<Integer,Long> costs=repository.taskCosts(); long total=0;
        for(Task t:repository.getTasks(true)) total=Math.addExact(total,costs.getOrDefault(t.getId(),0L));
        return total;
    }
    
    public List<Task> upcomingTasks() throws SQLException {return repository.upcomingTasks(3);}
}