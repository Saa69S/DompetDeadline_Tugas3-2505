package com.dompetdeadline.service;

import com.dompetdeadline.model.Task;
import com.dompetdeadline.repository.FinanceRepository;
import com.dompetdeadline.util.DateUtil;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class ReminderService {
    private final FinanceRepository repository;
    private final JFrame parent;
    private final Map<Integer,LocalDate> notifiedOnDate=new HashMap<>();
    private final java.util.Timer timer;
    private TrayIcon trayIcon;

    public ReminderService(FinanceRepository repository,JFrame parent){
        this.repository=repository;this.parent=parent;
        timer=new java.util.Timer("deadline-reminder",true);
    }

    public void start(){
        installTray();
        timer.scheduleAtFixedRate(new TimerTask(){
            @Override public void run(){checkDeadlines();}
        },1000,60_000);
    }

    private void installTray(){
        if(!SystemTray.isSupported())return;
        try{
            SystemTray tray=SystemTray.getSystemTray();
            Image image=Toolkit.getDefaultToolkit().createImage(new byte[]{});
            // Gunakan ikon bawaan sederhana agar tidak bergantung pada file eksternal.
            trayIcon=new TrayIcon(createTrayImage(),"Dompet Deadline");
            trayIcon.setImageAutoSize(true);
            tray.add(trayIcon);
        }catch(Exception ex){trayIcon=null;}
    }

    private Image createTrayImage(){
        java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(16,16,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=img.createGraphics();g.setColor(new Color(48,151,139));g.fillOval(1,1,14,14);
        g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,11));g.drawString("D",4,12);g.dispose();return img;
    }

    private void checkDeadlines(){
        try{
            LocalDate today=LocalDate.now();
            List<Task> due=repository.tasksDueWithin24Hours();
            for(Task task:due){
                boolean first;
                synchronized(notifiedOnDate){
                    first=!today.equals(notifiedOnDate.get(task.getId()));
                    if(first) notifiedOnDate.put(task.getId(),today);
                }
                if(first) notifyUser(task);
            }
        }catch(Exception ex){ex.printStackTrace();}
    }
    
    private void notifyUser(Task task){
        String message="Tugas "+task.getTitle()+" memiliki tenggat "+DateUtil.toDisplay(task.getDueDate())+".";
        SwingUtilities.invokeLater(()->{
            if(trayIcon!=null){
                trayIcon.displayMessage("Pengingat tenggat",message,TrayIcon.MessageType.WARNING);
            }else{
                JOptionPane.showMessageDialog(parent,message,"Pengingat tenggat",JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}
