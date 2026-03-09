import java.io.*;
import java.util.*;

public class ReadCSV {

    // Batch size for multi-row INSERT statements
    static final int BATCH_SIZE = 500;

    public static void main(String args[]) {
        artistsInsert();
        songsInsert();
        albumsInsert();
        releasesInsert();
        tracksInsert();
        popInsert("artist");
        popInsert("song");
        popInsert("album");
        chartInsert("artist");
        chartInsert("song");
        chartInsert("album");
    }

    // read file row by row and return arraylist of rows
    public static List<String[]> read(String filename) throws Exception {
        List<String[]> rows = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filename));

        String line;
        while ((line = br.readLine()) != null) {
            rows.add(parse(line));
        }

        br.close();
        return rows;
    }

    // add characters to each line, remove single quotes
    public static String[] parse(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder cur = new StringBuilder();

        line = line.replace("'", ""); // remove single quotes

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            cur.append(c);
        }

        result.add(cur.toString().trim());
        return result.toArray(new String[0]);
    }

    //do inserts in batches
    public static void writeInsertBatch(FileWriter fWriter, String table, List<String[]> processedRows)
            throws Exception {

        int count = 0;

        for (int i = 0; i < processedRows.size(); i++) {

            if (count == 0) {
                fWriter.write("INSERT INTO " + table + " VALUES\n");
            }

            fWriter.write("(" + String.join(", ", processedRows.get(i)) + ")");

            count++;

            if (count == BATCH_SIZE || i == processedRows.size() - 1) {
                fWriter.write(";\n\n"); // End of batch
                count = 0;
            } else {
                fWriter.write(",\n"); // Continue batch
            }
        }
    }

    //write tables into sql files
    public static void artistsInsert() {
        try {
            String artistsCSV = "artists.csv";
            String artistsSQL = "artists.sql";
            String artistsTable = "artists";

            List<String[]> rows = read(artistsCSV);
            FileWriter fWriter = new FileWriter(artistsSQL);

            String[] columnNames = rows.get(0);
            String[] singleName = columnNames[0].split("\\s+");

            fWriter.write("drop table if exists artists;\n");
            fWriter.write("CREATE TABLE " + artistsTable + " (\n");
            fWriter.write("  " + singleName[0] + " VARCHAR(100) primary key,\n");
            fWriter.write("  " + singleName[1] + " VARCHAR(100),\n");
            fWriter.write("  " + singleName[2] + " INT NULL,\n");
            fWriter.write("  " + singleName[3] + " INT NULL,\n");
            fWriter.write("  " + singleName[4] + " VARCHAR(100) NULL,\n");
            fWriter.write("  " + singleName[5] + " VARCHAR(100) NULL,\n");
            fWriter.write("  " + singleName[6] + " VARCHAR(500) NULL,\n");
            fWriter.write("  " + singleName[7] + " VARCHAR(255) NULL\n");
            fWriter.write(");\n\n");

            // Process rows
            List<String[]> batchRows = new ArrayList<>();

            for (int i = 1; i < rows.size(); i++) {
                String[] fields = rows.get(i)[0].split("\\t");
                String[] cleaned = new String[fields.length];

                for (int j = 0; j < fields.length; j++) {
                    fields[j] = fields[j].trim().replace("'", "");
                    if (fields[j].equals("-") || fields[j].equals("[]"))
                        cleaned[j] = "NULL";
                    else if (j == 2 || j == 3)
                        cleaned[j] = fields[j];
                    else
                        cleaned[j] = "'" + fields[j] + "'";
                }

                batchRows.add(cleaned);
            }

            writeInsertBatch(fWriter, artistsTable, batchRows);
            fWriter.close();
            System.out.println("SQL FILE GENERATED " + artistsSQL);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void songsInsert() {
        try {
            String songsCSV = "songs.csv";
            String songsSQL = "songs.sql";
            String songsTable = "songs";

            List<String[]> rows = read(songsCSV);
            FileWriter fWriter = new FileWriter(songsSQL);

            String[] columnNames = rows.get(0);
            String[] singleName = columnNames[0].split("\\t");

            fWriter.write("drop table if exists songs;\n");
            fWriter.write("CREATE TABLE " + songsTable + " (\n");
            fWriter.write("  " + singleName[0] + " VARCHAR(100) primary key,\n");
            fWriter.write("  " + singleName[1] + " VARCHAR(200),\n");
            fWriter.write("  " + singleName[2] + " VARCHAR(150) NULL,\n");
            fWriter.write("  " + singleName[3] + " VARCHAR(700) NULL,\n");
            fWriter.write("  " + singleName[4] + " INT NULL,\n");
            fWriter.write("  " + singleName[5] + " VARCHAR(100) NULL,\n");
            fWriter.write("  " + singleName[6] + " VARCHAR(100) NULL\n");
            fWriter.write(");\n\n");

            List<String[]> batchRows = new ArrayList<>();

            for (int i = 1; i < rows.size(); i++) {
                String[] fields = rows.get(i)[0].split("\\t");
                String[] cleaned = new String[fields.length];

                for (int j = 0; j < fields.length; j++) {
                    fields[j] = fields[j].trim().replace("'", "").replace("{", "").replace("}", "");

                    if (fields[j].equals("-") || fields[j].equals("[]"))
                        cleaned[j] = "NULL";
                    else if (j == 4)
                        cleaned[j] = fields[j];
                    else
                        cleaned[j] = "'" + fields[j] + "'";
                }

                batchRows.add(cleaned);
            }

            writeInsertBatch(fWriter, songsTable, batchRows);
            fWriter.close();
            System.out.println("SQL FILE GENERATED " + songsSQL);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void albumsInsert() {
        try {
            String albumsCSV = "albums.csv";
            String albumsSQL = "albums.sql";
            String albumsTable = "albums";

            List<String[]> rows = read(albumsCSV);
            FileWriter fWriter = new FileWriter(albumsSQL);

            String[] columnNames = rows.get(0);
            String[] singleName = columnNames[0].split("\\t");

            fWriter.write("drop table if exists albums;\n");
            fWriter.write("CREATE TABLE " + albumsTable + " (\n");
            fWriter.write("  " + singleName[0] + " VARCHAR(100) primary key,\n");
            fWriter.write("  " + singleName[1] + " VARCHAR(300),\n");
            fWriter.write("  " + singleName[2] + " VARCHAR(100) NULL,\n");
            fWriter.write("  " + singleName[3] + " VARCHAR(2230) NULL,\n");
            fWriter.write("  " + singleName[4] + " INT NULL,\n");
            fWriter.write("  " + singleName[5] + " INT NULL,\n");
            fWriter.write("  " + singleName[6] + " VARCHAR(100) NULL,\n");
            fWriter.write("  " + singleName[7] + " VARCHAR(100) NULL\n");
            fWriter.write(");\n\n");

            List<String[]> batchRows = new ArrayList<>();

            for (int i = 1; i < rows.size(); i++) {
                String[] fields = rows.get(i)[0].split("\\t");
                String[] cleaned = new String[fields.length];

                for (int j = 0; j < fields.length; j++) {
                    fields[j] = fields[j].trim().replace("'", "").replace("{", "").replace("}", "");

                    if (fields[j].equals("-") || fields[j].equals("[]"))
                        cleaned[j] = "NULL";
                    else if (j == 4 || j == 5)
                        cleaned[j] = fields[j];
                    else
                        cleaned[j] = "'" + fields[j] + "'";
                }

                batchRows.add(cleaned);
            }

            writeInsertBatch(fWriter, albumsTable, batchRows);
            fWriter.close();
            System.out.println("SQL FILE GENERATED " + albumsSQL);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void releasesInsert() {
        try {
            String releasesCSV = "releases.csv";
            String releasesSQL = "releases.sql";
            String releasesTable = "releases";

            List<String[]> rows = read(releasesCSV);
            FileWriter fWriter = new FileWriter(releasesSQL);

            String[] columnNames = rows.get(0);
            String[] singleName = columnNames[0].split("\\t");

            fWriter.write("drop table if exists releases;\n");
            fWriter.write("CREATE TABLE " + releasesTable + " (\n");
            fWriter.write("  " + singleName[0] + " VARCHAR(50),\n");
            fWriter.write("  " + singleName[1] + " VARCHAR(50),\n");
            fWriter.write("  " + singleName[2] + " VARCHAR(50) NULL,\n");
            fWriter.write("  " + singleName[3] + " VARCHAR(50) NULL\n");
            fWriter.write(");\n\n");

            List<String[]> batchRows = new ArrayList<>();

            for (int i = 1; i < rows.size(); i++) {
                String[] fields = rows.get(i)[0].split("\\t");
                String[] cleaned = new String[fields.length];

                for (int j = 0; j < fields.length; j++) {
                    fields[j] = fields[j].trim().replace("'", "").replace("{", "").replace("}", "");
                    if (fields[j].equals("-") || fields[j].equals("[]"))
                        cleaned[j] = "NULL";
                    else
                        cleaned[j] = "'" + fields[j] + "'";
                }

                batchRows.add(cleaned);
            }

            writeInsertBatch(fWriter, releasesTable, batchRows);
            fWriter.close();
            System.out.println("SQL FILE GENERATED " + releasesSQL);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void tracksInsert() {
        try {
            String tracksCSV = "tracks.csv";
            String tracksSQL = "tracks.sql";
            String tracksTable = "tracks";

            List<String[]> rows = read(tracksCSV);
            FileWriter fWriter = new FileWriter(tracksSQL);

            String[] columnNames = rows.get(0);
            String[] singleName = columnNames[0].split("\\t");

            fWriter.write("drop table if exists tracks;\n");
            fWriter.write("CREATE TABLE " + tracksTable + " (\n");
            fWriter.write("  " + singleName[0] + " VARCHAR(50),\n");
            fWriter.write("  " + singleName[1] + " VARCHAR(50),\n");
            fWriter.write("  " + singleName[2] + " INT NULL,\n");
            fWriter.write("  " + singleName[3] + " VARCHAR(50) NULL,\n");
            fWriter.write("  " + singleName[4] + " VARCHAR(50) NULL\n");
            fWriter.write(");\n\n");

            List<String[]> batchRows = new ArrayList<>();

            for (int i = 1; i < rows.size(); i++) {
                String[] fields = rows.get(i)[0].split("\\t");
                String[] cleaned = new String[fields.length];

                for (int j = 0; j < fields.length; j++) {
                    fields[j] = fields[j].trim().replace("'", "").replace("{", "").replace("}", "");

                    if (fields[j].equals("-") || fields[j].equals("[]"))
                        cleaned[j] = "NULL";
                    else if (j == 2)
                        cleaned[j] = fields[j];
                    else
                        cleaned[j] = "'" + fields[j] + "'";
                }

                batchRows.add(cleaned);
            }

            writeInsertBatch(fWriter, tracksTable, batchRows);
            fWriter.close();
            System.out.println("SQL FILE GENERATED " + tracksSQL);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void popInsert(String popType) {
        try {
            String popCSV = popType + "_pop.csv";
            String popSQL = popType + "_pop.sql";
            String popTable = popType + "_pop";

            List<String[]> rows = read(popCSV);
            FileWriter fWriter = new FileWriter(popSQL);

            String[] columnNames = rows.get(0);
            String[] singleName = columnNames[0].split("\\t");

            fWriter.write("drop table if exists " + popTable + ";\n");
            fWriter.write("CREATE TABLE " + popTable + " (\n");
            fWriter.write("  " + singleName[0] + " VARCHAR(50),\n");
            fWriter.write("  " + singleName[1] + " INT,\n");
            fWriter.write("  " + singleName[2] + " VARCHAR(50),\n");
            fWriter.write("  " + singleName[3] + " INT NULL\n");
            fWriter.write(");\n\n");

            List<String[]> batchRows = new ArrayList<>();

            for (int i = 1; i < rows.size(); i++) {
                String[] fields = rows.get(i)[0].split("\\t");
                String[] cleaned = new String[fields.length];

                for (int j = 0; j < fields.length; j++) {
                    fields[j] = fields[j].trim().replace("'", "");
                    if (fields[j].equals("-") || fields[j].equals("[]"))
                        cleaned[j] = "NULL";
                    else if (j == 1 || j == 3)
                        cleaned[j] = fields[j];
                    else
                        cleaned[j] = "'" + fields[j] + "'";
                }

                batchRows.add(cleaned);
            }

            writeInsertBatch(fWriter, popTable, batchRows);
            fWriter.close();
            System.out.println("SQL FILE GENERATED " + popSQL);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void chartInsert(String chartType) {
        try {
            String chartCSV = chartType + "_chart.csv";
            String chartSQL = chartType + "_chart.sql";
            String chartTable = chartType + "_chart";

            List<String[]> rows = read(chartCSV);
            FileWriter fWriter = new FileWriter(chartSQL);

            String[] columnNames = rows.get(0);
            String[] singleName = columnNames[0].split("\\t");

            fWriter.write("drop table if exists " + chartTable + ";\n");
            fWriter.write("CREATE TABLE " + chartTable + " (\n");
            fWriter.write("  " + singleName[0] + " VARCHAR(50),\n");
            fWriter.write("  " + singleName[1] + " INT,\n");
            fWriter.write("  " + singleName[2] + " INT,\n");
            fWriter.write("  " + singleName[3] + " INT NULL,\n");
            fWriter.write("  " + singleName[4] + " DATE\n");
            fWriter.write(");\n\n");

            List<String[]> batchRows = new ArrayList<>();

            for (int i = 1; i < rows.size(); i++) {
                String[] fields = rows.get(i)[0].split("\\t");
                String[] cleaned = new String[fields.length];

                for (int j = 0; j < fields.length; j++) {
                    fields[j] = fields[j].trim().replace("'", "");
                    if (fields[j].equals("-") || fields[j].equals("[]"))
                        cleaned[j] = "NULL";
                    else if (j == 1 || j == 2 || j == 3)
                        cleaned[j] = fields[j];
                    else
                        cleaned[j] = "'" + fields[j] + "'";
                }

                batchRows.add(cleaned);
            }

            writeInsertBatch(fWriter, chartTable, batchRows);
            fWriter.close();
            System.out.println("SQL FILE GENERATED " + chartSQL);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
