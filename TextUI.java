// TextUI.java
import java.util.List;
import java.util.Scanner;

public class TextUI {
    private MemberRepository repo;
    private Scanner sc = new Scanner(System.in);

    public TextUI(MemberRepository repo) {
        this.repo = repo;
    }

    public void run() {
        System.out.println("Member Management System - Text UI");
        boolean running = true;
        while (running) {
            System.out.println("\nMenu: 1-Load 2-List 3-Add 4-Update 5-Delete 6-Search 7-AddPerf 8-GenLetter 9-Save 0-Exit");
            System.out.print("Choice: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1": doLoad(); break;
                case "2": listMembers(); break;
                case "3": doAdd(); break;
                case "4": doUpdate(); break;
                case "5": doDelete(); break;
                case "6": doSearch(); break;
                case "7": doAddPerf(); break;
                case "8": doGenLetter(); break;
                case "9": doSave(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid choice");
            }
        }
        System.out.println("Exiting TextUI.");
    }

    private void doLoad() {
        System.out.print("Filename to load (members): ");
        String f = sc.nextLine().trim();
        try {
            repo.loadFromFile(f);
            System.out.println("Loaded " + repo.getMembers().size() + " members");
        } catch (Exception e) { System.out.println("Load failed: " + e.getMessage()); }
    }

    private void listMembers() {
        List<Member> list = repo.getMembers();
        System.out.printf("%-8s %-12s %-12s %-6s %-4s %-8s%n","ID","First","Last","Fee","Perf","Type");
        for (Member m : list) {
            String type = (m instanceof TrainerMember) ? "Trainer" : "Regular";
            System.out.printf("%-8s %-12s %-12s %-6.2f %-4d %-8s%n", m.getId(), m.getFirstName(), m.getLastName(), m.getBaseFee(), m.getPerformanceRating(), type);
        }
    }

    private void doAdd() {
        try {
            System.out.print("ID: "); String id = sc.nextLine().trim();
            System.out.print("First: "); String fn = sc.nextLine().trim();
            System.out.print("Last: "); String ln = sc.nextLine().trim();
            System.out.print("Email: "); String email = sc.nextLine().trim();
            System.out.print("Base Fee: "); double fee = Double.parseDouble(sc.nextLine().trim());
            System.out.print("Performance (0-100): "); int pr = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Trainer name (leave blank for regular): "); String tr = sc.nextLine().trim();
            Member m = tr.isEmpty() ? new RegularMember(id,fn,ln,email,fee,pr) : new TrainerMember(id,fn,ln,email,fee,pr,tr);
            repo.addMember(m);
            System.out.println("Added: " + id);
        } catch (Exception e) { System.out.println("Add failed: " + e.getMessage()); }
    }

    private void doUpdate() {
        try {
            System.out.print("ID to update: "); String id = sc.nextLine().trim();
            Member m = repo.findById(id);
            if (m == null) { System.out.println("Not found"); return; }
            System.out.print("First ("+m.getFirstName()+"): "); String fn = sc.nextLine().trim(); if(!fn.isEmpty()) m.setFirstName(fn);
            System.out.print("Last ("+m.getLastName()+"): "); String ln = sc.nextLine().trim(); if(!ln.isEmpty()) m.setLastName(ln);
            System.out.print("Email ("+m.getEmail()+"): "); String em = sc.nextLine().trim(); if(!em.isEmpty()) m.setEmail(em);
            System.out.print("BaseFee ("+m.getBaseFee()+"): "); String bf = sc.nextLine().trim(); if(!bf.isEmpty()) m.setBaseFee(Double.parseDouble(bf));
            System.out.print("Perf ("+m.getPerformanceRating()+"): "); String pr = sc.nextLine().trim(); if(!pr.isEmpty()) m.setPerformanceRating(Integer.parseInt(pr));
            if (m instanceof TrainerMember) {
                System.out.print("Trainer ("+((TrainerMember)m).getTrainerName()+"): ");
                String tn = sc.nextLine().trim(); if(!tn.isEmpty()) ((TrainerMember)m).setTrainerName(tn);
            }
            repo.updateMember(m);
            System.out.println("Updated: " + id);
        } catch (Exception e) { System.out.println("Update failed: " + e.getMessage()); }
    }

    private void doDelete() {
        System.out.print("ID to delete: ");
        String id = sc.nextLine().trim();
        if (repo.deleteMember(id)) System.out.println("Deleted: " + id); else System.out.println("Not found");
    }

    private void doSearch() {
        System.out.print("ID to search: ");
        String id = sc.nextLine().trim();
        Member m = repo.findById(id);
        if (m == null) System.out.println("Not found"); else System.out.println("Found: " + m.getFullName());
    }

    private void doAddPerf() {
        try {
            System.out.print("Member ID: "); String id = sc.nextLine().trim();
            System.out.print("Month (YYYY-MM): "); String month = sc.nextLine().trim();
            System.out.print("Goal achieved? (y/n): "); String g = sc.nextLine().trim();
            boolean achieved = "y".equalsIgnoreCase(g);
            System.out.print("Notes: "); String notes = sc.nextLine().trim();
            Performance p = new Performance(id, month, achieved, notes);
            repo.addPerformanceRecord(id, p);
            System.out.println("Performance added for " + id);
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }

    private void doGenLetter() {
        try {
            System.out.print("Member ID: "); String id = sc.nextLine().trim();
            System.out.print("Month (YYYY-MM): "); String month = sc.nextLine().trim();
            System.out.print("Appreciation? (y/n): "); String a = sc.nextLine().trim();
            boolean app = "y".equalsIgnoreCase(a);
            String path = repo.generateLetter(id, month, app);
            System.out.println("Letter created: " + path);
        } catch (Exception e) { System.out.println("Letter failed: " + e.getMessage()); }
    }

    private void doSave() {
        System.out.print("Filename to save: ");
        String f = sc.nextLine().trim();
        try { repo.saveToFile(f); System.out.println("Saved to " + f); } catch (Exception e) { System.out.println("Save failed: " + e.getMessage()); }
    }
}
