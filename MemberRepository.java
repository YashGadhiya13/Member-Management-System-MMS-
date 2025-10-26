// MemberRepository.java
import java.io.*;
import java.util.*;

public class MemberRepository {
    private List<Member> members = new ArrayList<>();
    private Map<String, Member> idIndex = new HashMap<>();
    private Map<String, List<Performance>> perfMap = new HashMap<>();

    public MemberRepository() {
        // optionally pre-load default files
    }

    // ---------------- Basic accessors ----------------
    public List<Member> getMembers() { return members; }

    public Member findById(String id) {
        if (id == null) return null;
        return idIndex.get(id.trim());
    }

    // ---------------- CRUD ----------------
    public void addMember(Member m) {
        members.add(m);
        idIndex.put(m.getId(), m);
    }

    public boolean updateMember(Member m) {
        if (!idIndex.containsKey(m.getId())) return false;
        idIndex.put(m.getId(), m);
        return true;
    }

    public boolean deleteMember(String id) {
        Member m = idIndex.remove(id);
        if (m == null) return false;
        return members.remove(m);
    }

    // ---------------- Sorting ----------------
    public void sortById() {
        Collections.sort(members, Comparator.comparing(Member::getId, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortByFirstName() {
        Collections.sort(members, Comparator.comparing(Member::getFirstName, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortByPerformanceDesc() {
        Collections.sort(members, Comparator.comparingInt(Member::getPerformanceRating).reversed());
    }

    // ---------------- Searching ----------------
    public Member linearSearchById(String id) {
        if (id == null) return null;
        String q = id.trim();
        for (Member m : members) if (m.getId().equalsIgnoreCase(q)) return m;
        return null;
    }

    public Member binarySearchById(String id) {
        if (id == null) return null;
        sortById();
        int low = 0, high = members.size() - 1;
        String q = id.trim();
        while (low <= high) {
            int mid = (low + high) >>> 1;
            String midId = members.get(mid).getId();
            int cmp = midId.compareToIgnoreCase(q);
            if (cmp == 0) return members.get(mid);
            if (cmp < 0) low = mid + 1; else high = mid - 1;
        }
        return null;
    }

    // ---------------- Performance ----------------
    public void addPerformanceRecord(String memberId, Performance p) {
        List<Performance> list = perfMap.computeIfAbsent(memberId, k -> new ArrayList<>());
        list.add(p);
        // optionally persist immediately
        try { appendPerformanceToFile("performance_data.csv", p); } catch (Exception ignored) {}
    }

    public List<Performance> getPerformanceHistory(String memberId) {
        return perfMap.getOrDefault(memberId, new ArrayList<>());
    }

    // ---------------- File I/O ----------------
    // member CSV format: id,first,last,email,baseFee,performanceRating,type,trainerName(optional)
    public void loadFromFile(String filename) throws Exception {
        members.clear();
        idIndex.clear();
        perfMap.clear();
        File f = new File(filename);
        if (!f.exists()) throw new FileNotFoundException(filename + " not found");
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = splitCsvLine(line);
                // flexible parsing: handle 6 or 8 fields
                String id = parts.length > 0 ? parts[0] : "";
                String fn = parts.length > 1 ? parts[1] : "";
                String ln = parts.length > 2 ? parts[2] : "";
                String email = parts.length > 3 ? parts[3] : "";
                double fee = parts.length > 4 ? safeParseDouble(parts[4]) : 0.0;
                int perf = parts.length > 5 ? safeParseInt(parts[5]) : 0;
                String type = parts.length > 6 ? parts[6] : "";
                String trainer = parts.length > 7 ? parts[7] : "";
                Member m;
                if ("Trainer".equalsIgnoreCase(type)) m = new TrainerMember(id, fn, ln, email, fee, perf, trainer);
                else m = new RegularMember(id, fn, ln, email, fee, perf);
                members.add(m);
                idIndex.put(id, m);
            }
        }
        // optionally load performance_data.csv if exists
        File pf = new File("performance_data.csv");
        if (pf.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(pf))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] pparts = splitCsvLine(line);
                    // expected: memberId,month,achieved(1/0),notes
                    String mid = pparts.length>0?pparts[0]:"";
                    String month = pparts.length>1?pparts[1]:"";
                    boolean achieved = pparts.length>2 && ("1".equals(pparts[2]) || "true".equalsIgnoreCase(pparts[2]));
                    String notes = pparts.length>3?pparts[3]:"";
                    Performance p = new Performance(mid, month, achieved, notes);
                    perfMap.computeIfAbsent(mid, k -> new ArrayList<>()).add(p);
                }
            }
        }
    }

    public void saveToFile(String filename) throws Exception {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (Member m : members) {
                String type = (m instanceof TrainerMember) ? "Trainer" : "Regular";
                String trainer = (m instanceof TrainerMember) ? ((TrainerMember)m).getTrainerName() : "";
                // escape commas in fields (replace with space)
                String line = String.join(",",
                        safe(m.getId()), safe(m.getFirstName()), safe(m.getLastName()), safe(m.getEmail()),
                        String.valueOf(m.getBaseFee()), String.valueOf(m.getPerformanceRating()), type, safe(trainer)
                );
                bw.write(line);
                bw.newLine();
            }
        }
    }

    private void appendPerformanceToFile(String filename, Performance p) throws Exception {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename, true))) {
            bw.write(p.toString());
            bw.newLine();
        }
    }

    // ---------------- Letter generation ----------------
    public String generateLetter(String memberId, String month, boolean appreciation) throws Exception {
        Member m = findById(memberId);
        if (m == null) throw new Exception("Member not found: " + memberId);
        List<Performance> history = getPerformanceHistory(memberId);
        Performance target = null;
        for (Performance p : history) if (p.getMonth().equalsIgnoreCase(month)) { target = p; break; }
        if (target == null) {
            // create a placeholder performance if missing
            target = new Performance(memberId, month, false, "No specific notes");
            // optionally add it to history
            addPerformanceRecord(memberId, target);
        }
        String path = LetterTemplates.generateLetterFile(m, target, appreciation);
        return path;
    }

    // ---------------- Utilities ----------------
    private String[] splitCsvLine(String line) {
        // simple split, keep minimal escaping: we replace commas inside quotes is not required for coursework
        return line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)", -1);
    }

    private double safeParseDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0.0; }
    }

    private int safeParseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }

    private String safe(String s) {
        if (s == null) return "";
        return s.replace(",", " ");
    }
}
