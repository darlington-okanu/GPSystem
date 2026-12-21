package service;

import model.Facility;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FacilityService {

    private static final String DIR = "data";
    private static final String FILE_NAME = "facilities.csv";

    private static final String HEADER =
            "facility_id,name,type,address,postcode,phone,email";

    private Path externalFilePath() {
        return Paths.get(System.getProperty("user.dir"), DIR, FILE_NAME);
    }

    private void ensureExternalFileExists() throws IOException {
        Path filePath = externalFilePath();
        Path dirPath = filePath.getParent();

        if (dirPath != null && !Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        if (!Files.exists(filePath)) {
            Files.writeString(filePath, HEADER + System.lineSeparator(), StandardCharsets.UTF_8);
        } else {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            if (lines.isEmpty() || !stripBom(lines.get(0)).trim().toLowerCase().startsWith("facility_id")) {
                lines.add(0, HEADER);
                Files.write(filePath, lines, StandardCharsets.UTF_8);
            }
        }
    }

    // supports commas inside quotes, keeps empty cells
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

    private String stripBom(String s) {
        if (s != null && !s.isEmpty() && s.charAt(0) == '\uFEFF') return s.substring(1);
        return s;
    }

    public List<Facility> loadFacilities() {
        List<Facility> facilities = new ArrayList<>();

        try {
            ensureExternalFileExists();
            Path filePath = externalFilePath();

            try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                String line;
                boolean first = true;

                while ((line = reader.readLine()) != null) {
                    line = stripBom(line).trim();
                    if (line.isEmpty()) continue;

                    if (first || line.toLowerCase().startsWith("facility_id")) {
                        first = false;
                        continue;
                    }

                    String[] p = splitCsv(line);
                    if (p.length < 7) {
                        System.out.println("Skipping bad facility row (cols=" + p.length + "): " + line);
                        continue;
                    }

                    facilities.add(new Facility(
                            p[0].trim(),      // facility_id
                            p[1].trim(),      // name
                            p[2].trim(),      // type
                            unquote(p[3]),    // address (quoted)
                            p[4].trim(),      // postcode
                            p[5].trim(),      // phone
                            p[6].trim()       // email
                    ));
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading facilities: " + e.getMessage());
        }

        System.out.println("Facilities loaded: " + facilities.size() +
                " (external file -> " + externalFilePath().toAbsolutePath() + ")");
        return facilities;
    }
}