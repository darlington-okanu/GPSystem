package service;

import model.Clinician;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClinicianService {

    private static final String DIR = "data";
    private static final String FILE_NAME = "clinicians.csv";
    private static final String RESOURCE_PATH = "data/clinicians.csv";

    private static final String HEADER =
            "clinician_id,first_name,last_name,title,speciality,gmc_number,phone_number,email," +
            "workplace_id,workplace_type,employment_status,start_date";

    private Path externalFilePath() {
        String base = System.getProperty("user.dir");
        return Paths.get(base, DIR, FILE_NAME);
    }

    private String stripBom(String s) {
        if (s != null && !s.isEmpty() && s.charAt(0) == '\uFEFF') return s.substring(1);
        return s;
    }

    private String[] splitCsv(String line) {
        return line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
    }

    private String unquote(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length() - 1);
        }
        return s.replace("\"\"", "\"").trim();
    }

    public List<Clinician> loadClinicians() {
        List<Clinician> clinicians = new ArrayList<>();
        BufferedReader reader = null;
        String source = "";

        try {
            Path ext = externalFilePath();

            if (Files.exists(ext)) {
                reader = Files.newBufferedReader(ext, StandardCharsets.UTF_8);
                source = "external file -> " + ext.toAbsolutePath();
            } else {
                InputStream is = getClass().getClassLoader().getResourceAsStream(RESOURCE_PATH);
                if (is == null) {
                    System.out.println("ERROR: Cannot find clinicians.csv in external path OR classpath.");
                    System.out.println("Expected external: " + ext.toAbsolutePath());
                    return clinicians;
                }
                reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                source = "classpath resource -> " + RESOURCE_PATH;
            }

            String line;
            boolean first = true;

            while ((line = reader.readLine()) != null) {
                line = stripBom(line).trim();
                if (line.isEmpty()) continue;

                if (first || line.toLowerCase().startsWith("clinician_id")) {
                    first = false;
                    continue;
                }

                String[] p = splitCsv(line);
                if (p.length < 12) {
                    System.out.println("Skipping bad clinician row (cols=" + p.length + "): " + line);
                    continue;
                }

                clinicians.add(new Clinician(
                        p[0].trim(),                 // clinician_id
                        unquote(p[1]),               // first_name (handles "Dr. David")
                        p[2].trim(),                 // last_name
                        p[3].trim(),                 // title
                        p[4].trim(),                 // speciality
                        p[5].trim(),                 // gmc_number
                        p[6].trim(),                 // phone_number
                        p[7].trim(),                 // email
                        p[8].trim(),                 // workplace_id
                        p[9].trim(),                 // workplace_type
                        p[10].trim(),                // employment_status
                        LocalDate.parse(p[11].trim())// start_date
                ));
            }

        } catch (Exception e) {
            System.out.println("Error loading clinicians: " + e.getMessage());
        } finally {
            try { if (reader != null) reader.close(); } catch (IOException ignored) {}
        }

        System.out.println("Clinicians loaded: " + clinicians.size() + " (" + source + ")");
        return clinicians;
    }
}