// GUIManager.java
// Creative GUI with Sorting + Searching + Performance Tabs
// Assumes MemberRepository, Member, TrainerMember, Performance, LetterTemplates exist.

import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class GUIManager {
    private final MemberRepository repo;
    private JFrame frame;

    // Form fields
    private JTextField idField, fnField, lnField, emailField, feeField, perfField, trainerField, monthField, searchField;
    private JCheckBox achievedChk;
    private JTextArea notesArea;

    // Tables
    private DefaultTableModel membersModel;
    private JTable membersTable;
    private DefaultTableModel perfModel;
    private JTable perfTable;

    // Status
    private JLabel statusLabel;
    private JLabel clockLabel;

    public GUIManager(MemberRepository repo) {
        this.repo = repo;
    }

    public void initGUI() {
        frame = new JFrame("Member Management System – Creative GUI (With Sorting)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 760);
        frame.setLayout(new BorderLayout(8, 8));
        frame.getContentPane().setBackground(Color.WHITE);

        // ------------------ Toolbar ------------------
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBorder(new EmptyBorder(6,6,6,6));

        JButton loadBtn = makeToolButton("Load", UIManager.getIcon("FileView.directoryIcon"), "Ctrl+L");
        JButton saveBtn = makeToolButton("Save", UIManager.getIcon("FileView.floppyDriveIcon"), "Ctrl+S");
        JButton addBtn = makeToolButton("Add", UIManager.getIcon("FileChooser.newFolderIcon"), "Ctrl+N");
        JButton searchBtn = makeToolButton("Search", UIManager.getIcon("FileView.fileIcon"), "Enter");

        toolBar.add(loadBtn);
        toolBar.add(saveBtn);
        toolBar.addSeparator();
        toolBar.add(addBtn);
        toolBar.addSeparator();

        toolBar.add(new JLabel(" Quick Search: "));
        searchField = new JTextField(18);
        toolBar.add(searchField);
        toolBar.add(searchBtn);

        // Sorting dropdown
        toolBar.addSeparator();
        toolBar.add(new JLabel(" Sort: "));
        String[] sortOptions = {"None", "By ID", "By Name", "By Performance"};
        JComboBox<String> sortBox = new JComboBox<>(sortOptions);
        toolBar.add(sortBox);

        // ------------------ Left: Form ------------------
        JPanel leftPanel = new JPanel(new BorderLayout(6,6));
        leftPanel.setBorder(new EmptyBorder(6,6,6,6));
        leftPanel.setPreferredSize(new Dimension(340, 0));

        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createTitledBorder("Member & Performance"));
        formCard.setBackground(Color.WHITE);

        idField = labeledField(formCard, "ID:");
        fnField = labeledField(formCard, "First name:");
        lnField = labeledField(formCard, "Last name:");
        emailField = labeledField(formCard, "Email:");
        feeField = labeledField(formCard, "Base Fee:");
        perfField = labeledField(formCard, "Performance (0-100):");
        trainerField = labeledField(formCard, "Trainer:");
        monthField = labeledField(formCard, "Month (YYYY-MM):");

        achievedChk = new JCheckBox("Goal Achieved");
        achievedChk.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(achievedChk);
        formCard.add(Box.createVerticalStrut(8));

        JLabel notesLbl = new JLabel("Notes:");
        notesLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(notesLbl);
        notesArea = new JTextArea(4, 20);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        formCard.add(notesScroll);

        leftPanel.add(formCard, BorderLayout.CENTER);

        // ------------------ Center: Tabbed Tables ------------------
        JTabbedPane centerTabs = new JTabbedPane();

        membersModel = new DefaultTableModel(new Object[]{"ID","First","Last","Email","Fee","Perf","Type","Trainer"},0) {
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        membersTable = new JTable(membersModel);
        membersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane membersScroll = new JScrollPane(membersTable);
        centerTabs.addTab("Members", membersScroll);

        perfModel = new DefaultTableModel(new Object[]{"PID","MemberID","Month","Achieved","Notes"},0) {
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        perfTable = new JTable(perfModel);
        JScrollPane perfScroll = new JScrollPane(perfTable);
        centerTabs.addTab("Performance", perfScroll);

        // ------------------ Right: Actions ------------------
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(new EmptyBorder(12,12,12,12));
        rightPanel.setPreferredSize(new Dimension(220, 0));
        rightPanel.setBackground(Color.WHITE);

        JButton addMemberBtn = fancyButton("Add Member", "Add new member");
        JButton updateMemberBtn = fancyButton("Update Member", "Modify existing member");
        JButton deleteMemberBtn = fancyButton("Delete Member", "Remove selected member");
        JButton addPerfBtn = fancyButton("Add Performance", "Record performance");
        JButton genLetterBtn = fancyButton("Generate Letter", "Appreciation or Reminder");
        JButton exportBtn = fancyButton("Export CSV", "Export all records");

        rightPanel.add(addMemberBtn);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(updateMemberBtn);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(deleteMemberBtn);
        rightPanel.add(Box.createVerticalStrut(16));
        rightPanel.add(addPerfBtn);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(genLetterBtn);
        rightPanel.add(Box.createVerticalStrut(16));
        rightPanel.add(exportBtn);
        rightPanel.add(Box.createVerticalGlue());

        // ------------------ Bottom: Status & Clock ------------------
        JPanel bottomBar = new JPanel(new BorderLayout(6,6));
        bottomBar.setBorder(new EmptyBorder(6,6,6,6));
        statusLabel = new JLabel("Ready.");
        clockLabel = new JLabel();
        bottomBar.add(statusLabel, BorderLayout.WEST);
        bottomBar.add(clockLabel, BorderLayout.EAST);
        startClock();

        // ------------------ Assemble ------------------
        frame.add(toolBar, BorderLayout.NORTH);
        frame.add(leftPanel, BorderLayout.WEST);
        frame.add(centerTabs, BorderLayout.CENTER);
        frame.add(rightPanel, BorderLayout.EAST);
        frame.add(bottomBar, BorderLayout.SOUTH);

        // ------------------ Event Handling ------------------
        loadBtn.addActionListener(e -> doLoad());
        saveBtn.addActionListener(e -> doSave());
        addBtn.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Use the left form to add a member."));
        searchBtn.addActionListener(e -> doQuickSearch());

        addMemberBtn.addActionListener(e -> doAdd());
        updateMemberBtn.addActionListener(e -> doUpdate());
        deleteMemberBtn.addActionListener(e -> doDelete());
        addPerfBtn.addActionListener(e -> doAddPerformance());
        genLetterBtn.addActionListener(e -> doGenerateLetter());
        exportBtn.addActionListener(e -> doExport());

        membersTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount()==2) populateFormFromTable();
            }
        });

        // Sorting
        sortBox.addActionListener(e -> {
            String sel = (String) sortBox.getSelectedItem();
            if (sel == null) return;
            switch (sel) {
                case "By ID":
                    repo.sortById();
                    setStatus("Sorted by ID");
                    break;
                case "By Name":
                    repo.sortByFirstName();
                    setStatus("Sorted by Name");
                    break;
                case "By Performance":
                    repo.sortByPerformanceDesc();
                    setStatus("Sorted by Performance");
                    break;
                default:
                    setStatus("No sorting applied");
            }
            refreshMembers();
        });

        refreshMembers();
        refreshPerformance();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ---------- Backend Calls ----------
    private void doLoad() {
        String f = JOptionPane.showInputDialog(frame, "Load file (member_data.csv):");
        if (f==null || f.trim().isEmpty()) return;
        try { repo.loadFromFile(f.trim()); refreshMembers(); refreshPerformance(); setStatus("Loaded "+f); }
        catch (Exception ex) { showError("Load failed: "+ex.getMessage()); }
    }

    private void doSave() {
        String f = JOptionPane.showInputDialog(frame, "Save file (members_out.csv):");
        if (f==null || f.trim().isEmpty()) return;
        try { repo.saveToFile(f.trim()); setStatus("Saved to "+f); }
        catch (Exception ex) { showError("Save failed: "+ex.getMessage()); }
    }

    private void doQuickSearch() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) { setStatus("Enter ID to search."); return; }
        Member m = repo.findById(q);
        if (m==null) { setStatus("Not found: "+q); JOptionPane.showMessageDialog(frame, "Member not found."); }
        else { setStatus("Found: "+m.getFullName()); selectMemberInTable(m.getId()); }
    }

    private void doAdd() {
        try {
            String id=idField.getText().trim(), fn=fnField.getText().trim(), ln=lnField.getText().trim(), email=emailField.getText().trim();
            double fee=Double.parseDouble(feeField.getText().trim());
            int perf=Integer.parseInt(perfField.getText().trim());
            String trainer=trainerField.getText().trim();
            if (id.isEmpty()||fn.isEmpty()||ln.isEmpty()) { showError("ID, First, Last required."); return; }
            if (repo.findById(id)!=null) { showError("Duplicate ID."); return; }
            Member m = trainer.isEmpty() ? new RegularMember(id,fn,ln,email,fee,perf)
                                         : new TrainerMember(id,fn,ln,email,fee,perf,trainer);
            repo.addMember(m);
            refreshMembers();
            setStatus("Added "+id);
        } catch (NumberFormatException ex) { showError("Invalid number."); }
    }

    private void doUpdate() {
        try {
            String id=idField.getText().trim();
            Member m=repo.findById(id);
            if (m==null) { showError("Member not found."); return; }
            m.setFirstName(fnField.getText().trim());
            m.setLastName(lnField.getText().trim());
            m.setEmail(emailField.getText().trim());
            m.setBaseFee(Double.parseDouble(feeField.getText().trim()));
            m.setPerformanceRating(Integer.parseInt(perfField.getText().trim()));
            if (m instanceof TrainerMember) ((TrainerMember)m).setTrainerName(trainerField.getText().trim());
            repo.updateMember(m);
            refreshMembers();
            setStatus("Updated "+id);
        } catch (NumberFormatException ex) { showError("Invalid number format."); }
    }

    private void doDelete() {
        String id=idField.getText().trim();
        if (id.isEmpty()) { showError("Enter ID."); return; }
        if (repo.deleteMember(id)) { refreshMembers(); setStatus("Deleted "+id); }
        else showError("Not found.");
    }

    private void doAddPerformance() {
        String id=idField.getText().trim(), month=monthField.getText().trim();
        if (id.isEmpty()||month.isEmpty()) { showError("ID & Month required."); return; }
        Performance p=new Performance(id,month,achievedChk.isSelected(),notesArea.getText().trim());
        repo.addPerformanceRecord(id,p);
        refreshPerformance();
        setStatus("Performance added for "+id);
    }

    private void doGenerateLetter() {
        String id=idField.getText().trim(), month=monthField.getText().trim();
        if (id.isEmpty()||month.isEmpty()) { showError("ID & Month required."); return; }
        int opt=JOptionPane.showConfirmDialog(frame,"Generate Appreciation? (Yes=Appreciation, No=Reminder)","Letter Type",JOptionPane.YES_NO_CANCEL_OPTION);
        if (opt==JOptionPane.CANCEL_OPTION) return;
        boolean app=opt==JOptionPane.YES_OPTION;
        try {
            String path=repo.generateLetter(id,month,app);
            JOptionPane.showMessageDialog(frame,"Letter created:\n"+path);
            setStatus("Letter created: "+path);
        } catch (Exception ex) { showError("Letter generation failed: "+ex.getMessage()); }
    }

    private void doExport() {
        String f=JOptionPane.showInputDialog(frame,"Export filename:");
        if (f==null || f.trim().isEmpty()) return;
        try { repo.saveToFile(f.trim()); setStatus("Exported to "+f); }
        catch (Exception ex) { showError("Export failed: "+ex.getMessage()); }
    }

    // ---------- Helpers ----------
    private JTextField labeledField(JPanel parent, String label) {
        JPanel p=new JPanel(new BorderLayout(6,6));
        p.setOpaque(false);
        JLabel l=new JLabel(label);
        JTextField tf=new JTextField();
        l.setPreferredSize(new Dimension(120,18));
        p.add(l,BorderLayout.WEST);
        p.add(tf,BorderLayout.CENTER);
        parent.add(p);
        parent.add(Box.createVerticalStrut(6));
        return tf;
    }

    private JButton makeToolButton(String txt, Icon icon, String tooltip) {
        JButton b=new JButton(txt,icon);
        b.setFocusable(false);
        b.setToolTipText(tooltip);
        return b;
    }

    private JButton fancyButton(String text,String tip){
        JButton b=new JButton(text);
        b.setToolTipText(tip);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setPreferredSize(new Dimension(180,40));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        b.setBackground(new Color(60,120,200));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private void startClock(){
        Timer t=new Timer(1000,e->clockLabel.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())));
        t.start();
    }

    private void showError(String msg){ JOptionPane.showMessageDialog(frame,msg,"Error",JOptionPane.ERROR_MESSAGE); setStatus("Error: "+msg); }
    private void setStatus(String s){ statusLabel.setText("["+new SimpleDateFormat("HH:mm:ss").format(new Date())+"] "+s); }

    private void populateFormFromTable(){
        int r=membersTable.getSelectedRow();
        if (r<0) return;
        String id=membersModel.getValueAt(r,0).toString();
        Member m=repo.findById(id);
        if (m==null) return;
        idField.setText(m.getId());
        fnField.setText(m.getFirstName());
        lnField.setText(m.getLastName());
        emailField.setText(m.getEmail());
        feeField.setText(String.valueOf(m.getBaseFee()));
        perfField.setText(String.valueOf(m.getPerformanceRating()));
        trainerField.setText(m instanceof TrainerMember ? ((TrainerMember)m).getTrainerName() : "");
    }

    private void selectMemberInTable(String id){
        for(int i=0;i<membersModel.getRowCount();i++){
            if(membersModel.getValueAt(i,0).toString().equalsIgnoreCase(id)){
                membersTable.setRowSelectionInterval(i,i);
                membersTable.scrollRectToVisible(membersTable.getCellRect(i,0,true));
                return;
            }
        }
    }

    private void refreshMembers(){
        membersModel.setRowCount(0);
        for(Member m:repo.getMembers()){
            if(m instanceof TrainerMember)
                membersModel.addRow(new Object[]{m.getId(),m.getFirstName(),m.getLastName(),m.getEmail(),m.getBaseFee(),m.getPerformanceRating(),"Trainer",((TrainerMember)m).getTrainerName()});
            else
                membersModel.addRow(new Object[]{m.getId(),m.getFirstName(),m.getLastName(),m.getEmail(),m.getBaseFee(),m.getPerformanceRating(),"Regular",""});
        }
    }

    private void refreshPerformance(){
        perfModel.setRowCount(0);
        int pid=1;
        for(Member m:repo.getMembers()){
            List<Performance> hist=repo.getPerformanceHistory(m.getId());
            if(hist==null) continue;
            for(Performance p:hist)
                perfModel.addRow(new Object[]{"P"+String.format("%03d",pid++),p.getMemberId(),p.getMonth(),p.isGoalAchieved(),p.getNotes()});
        }
    }
}
