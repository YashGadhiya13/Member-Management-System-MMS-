// LetterTemplates.java
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class LetterTemplates {
    // Generate a text letter and return path
    public static String generateLetterFile(Member member, Performance perf, boolean appreciation) throws IOException {
        String dir = "letters";
        File d = new File(dir);
        if (!d.exists()) d.mkdirs();

        String type = appreciation ? "appreciation" : "reminder";
        String filename = dir + File.separator + member.getId() + "_" + perf.getMonth() + "_" + type + ".txt";
        StringBuilder sb = new StringBuilder();
        sb.append("To: ").append(member.getFullName()).append("\n");
        sb.append("Email: ").append(member.getEmail()).append("\n\n");
        if (appreciation) {
            sb.append("Dear ").append(member.getFirstName()).append(",\n\n");
            sb.append("Congratulations! We are pleased with your performance for ").append(perf.getMonth()).append(".\n");
            sb.append("Keep up the excellent work.\n\n");
        } else {
            sb.append("Dear ").append(member.getFirstName()).append(",\n\n");
            sb.append("We noticed your performance for ").append(perf.getMonth()).append(" needs attention.\n");
            sb.append("Please contact your trainer to improve your progress.\n\n");
        }
        sb.append("Notes: ").append(perf.getNotes()).append("\n\n");
        sb.append("Regards,\nMember Management System\n");

        try (FileWriter fw = new FileWriter(filename)) {
            fw.write(sb.toString());
        }
        return filename;
    }
}
