
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.Properties;
import java.util.Scanner;

class DatabaseMethods  {
    private Connection connection;
    private boolean databaseCleared = false;

    public DatabaseMethods(Connection conn) {
        this.connection = conn;
    }

    public static void main(String[] args) {
        // --- Load username/password ---
        Properties prop = new Properties();
        try (FileInputStream configFile = new FileInputStream("auth.cfg")) {
            prop.load(configFile);
        } catch (IOException e) {
            System.out.println("Error reading config file.");
            System.exit(1);
        }

        String username = prop.getProperty("username");
        String password = prop.getProperty("password");

        if (username == null || password == null) {
            System.out.println("Username or password not provided.");
            System.exit(1);
        }

        // --- Connect to SQL Server ---
        String connectionUrl =
                "jdbc:sqlserver://uranium.cs.umanitoba.ca:1433;"
                + "database=cs3380;"
                + "user=" + "huangyw" + ";"
                + "password="+ "7866313" +";"
                + "encrypt=false;"
                + "trustServerCertificate=false;"
                + "loginTimeout=30;";

        Connection conn = null;
        try {
            conn = DriverManager.getConnection(connectionUrl);
            System.out.println("Connection established successfully!");
        } catch (SQLException e) {
            System.out.println("Database connection failed.");
            e.printStackTrace();
            System.exit(1);
        }


        // --- Start console ---
        DatabaseMethods dbMethods = new DatabaseMethods(conn);
        dbMethods.runConsole();
    }

    public void runConsole() {
        try (Scanner scanner = new Scanner(System.in)) {
            String input;
            printHelp();

            while (true) {
                System.out.print("db > ");
                input = scanner.nextLine().trim();
                if (input.isEmpty()) continue;

                String[] tokens = input.split("\\s+");
                String cmd = tokens[0];

                try {
                    switch (cmd) {
                        case "h": printHelp(); break;
                        case "q": System.out.println("Quitting Program"); return;
                        case "d": deleteAllData(); break;
                        case "l": loadAndRepopulateDatabase(); break;
                        case "showt": 
                            if(databaseCleared){
                                System.out.println("Database is empty. You must reload database (command 'l') before using table options.");
                            }else {
                                printTableOptions();

                            } break;
                        case "showc": 
                            if(databaseCleared){
                                System.out.println("Database is empty. You must reload database (command 'l') before using table options.");
                            }else {
                                complexQueryOptions();

                            } break;
                        case "art": printTableCommand("art",scanner); break;
                        case "alb": printTableCommand("alb",scanner); break;
                        case "s": printTableCommand("s",scanner); break;
                        case "artp": printTableCommand("artp", scanner); break;
                        case "artc": printTableCommand("artc", scanner); break;
                        case "albc": printTableCommand("albc",scanner); break;
                        case "albp": printTableCommand("albp",scanner); break;
                        case "sc": printTableCommand("sc",scanner); break;
                        case "sp": printTableCommand("sp",scanner); break;
                        case "r": printTableCommand("r",scanner); break;
                        case "lc": printTableCommand("lc", scanner); break;
                        case "artgen": printTableCommand("artgen", scanner); break;
                        case "topart": printTableCommand("topart", scanner); break;

                        case "ea":
                            if (tokens.length >= 2)
                                try {
                                    int minExplicit = Integer.parseInt(tokens[1]);
                                    if (minExplicit > 20) {
                                        System.out.println("Maximum number of explicit songs is 20. Please enter a value between 1 and 20.");
                                    } else {
                                        albumsWithExplicitSongs(minExplicit, scanner);
                                    }
                                } catch (NumberFormatException e) {
                                    System.out.println("Invalid number format. Try again.");
                                }
                            else
                                System.out.println("Require an argument for this command");
                            break;
                        case "pa":
                            if (tokens.length >= 2){
                               try {
                                    int popularityThreshold = Integer.parseInt(tokens[1]);
                                    if (popularityThreshold > 115282) {
                                        System.out.println("Maximum year-end score is 115282. Please enter a value between 1 and 115282.");
                                    } else {
                                        albumsByPopularArtists(popularityThreshold, scanner);
                                    }
                                } catch (NumberFormatException e) {
                                    System.out.println("Invalid number format. Try again.");
                                }
                            }else{
                               System.out.println("Require an argument for this command");
                            }break;
                        case "artnot":
                            if (tokens.length >= 2)
                                artistsWithNoTopSongs(Integer.parseInt(tokens[1]), scanner);
                            else
                                System.out.println("Require an argument for this command");
                            break;
                        case "pi":
                            if (tokens.length >= 3)
                                try {
                                int year1 = Integer.parseInt(tokens[1]);
                                int year2 = Integer.parseInt(tokens[2]);
                                if (year1 < 1964 || year1 > 2018 || year2 < 1964 || year2 > 2018) {
                                    System.out.println("Please enter years between 1964 and 2018.");
                                } else {        
                                popularityIncreaseBetweenYears(Integer.parseInt(tokens[1]), Integer.parseInt(tokens[2]), scanner);
                                }
                                } catch (NumberFormatException e) {
                                    System.out.println("Invalid year format. Try again.");
                                }
                            else
                                System.out.println("Require an argument for this command");
                            break;
                        case "albcl":
                            if (tokens.length >= 3)
                                albumsInChartPositionForWeeks(Integer.parseInt(tokens[1]), Integer.parseInt(tokens[2]), scanner);
                            else
                                System.out.println("Require an argument for this command");
                            break;
                        default:
                            System.out.println("Unknown command. Type 'h' for help.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number format. Try again.");
                } catch (Exception e) {
                    System.out.println("Unexpected error: " + e.getMessage());
                }
            }
        }
    }
    
    private static void printHelp() {
        System.out.println("------------------- Music Database -------------------");
        System.out.println("Main menu:");
        System.out.println("  h                - Show help menu");
        System.out.println("  q                - Quit program");
        System.out.println("  d                - Delete all data in the database");
        System.out.println("  l                - Load and repopulate the database");
        System.out.println("  showt            - Show print table options");
        System.out.println("  showc            - Show complex query options");
        System.out.println("------------------------------------------------------------");
   }

   public void deleteAllData() {
        String[] dropTables = {
        "DROP TABLE IF EXISTS album_chart",
        "DROP TABLE IF EXISTS album_pop",
        "DROP TABLE IF EXISTS albums",
        "DROP TABLE IF EXISTS artist_chart",
        "DROP TABLE IF EXISTS artist_pop",
        "DROP TABLE IF EXISTS artists",
        "DROP TABLE IF EXISTS releases",
        "DROP TABLE IF EXISTS song_chart",
        "DROP TABLE IF EXISTS song_pop",
        "DROP TABLE IF EXISTS songs",
        "DROP TABLE IF EXISTS tracks" };

        try (Statement st = connection.createStatement()) {
            for (String sql : dropTables) {
                st.execute(sql);
            }
            databaseCleared = true;
            System.out.println("All tables dropped. Music data no longer accessible");
        } catch (SQLException e) {
            System.out.println("deleteAllData(): error - " + e.getMessage());
        }
    }

    private void sqlFile(String filename) {
        try {
            String sql = new String(Files.readAllBytes(Paths.get(filename)));
            String[] statements = sql.split(";"); // split on semicolon

            try (Statement st = connection.createStatement()) {
                for (String s : statements) {
                    String trimmed = s.trim();
                    if (!trimmed.isEmpty()) {
                        st.execute(trimmed);
                    }
                }
            }
            System.out.println(filename + " table loaded.");

        } catch (IOException | SQLException e) {
            System.out.println("Error loading " + filename + ": " + e.getMessage());
        }
    }

    public void loadAndRepopulateDatabase() {
        System.out.println("Database repopulation in progress...");

        String[] files = {
            "albums.sql",
            "album_pop.sql",
            "album_chart.sql",
            "artists.sql",
            "artist_pop.sql",
            "artist_chart.sql",
            "songs.sql",
            "song_pop.sql",
            "song_chart.sql",
            "releases.sql",
            "tracks.sql"
        };

        for (String file : files) {
            sqlFile(file);
        }

        databaseCleared = false;
        System.out.println("Database repopulated.");
    }
    public void printTableOptions() {
          // Implementation for printing table options
            System.out.println("-------------- Print Table Commands ------------------------");
            System.out.println("  art              - List all artists");
            System.out.println("  artp             - List all artist popularity");
            System.out.println("  artc             - List all artist chart");
            System.out.println("  alb              - List all albums");
            System.out.println("  albc             - List all album chart history");
            System.out.println("  albp             - List all album popularity records");
            System.out.println("  s                - List all songs");
            System.out.println("  sc               - List all song chart history");
            System.out.println("  sp               - List all song popularity records");
            System.out.println("  r                - List all releases");
            System.out.println("Enter 'h' to return to main menu");
            System.out.println("------------------------------------------------------------"); 
    }
    public void complexQueryOptions() {
          // Implementation for complex query options
        System.out.println("------------------ Complex Query Commands -----------------");
        System.out.println("  ea <x>                     - Albums with more than x number of explicit songs, please enter x between 1 and 19");
        System.out.println("  pa <x>                     - Albums released by artists whose year end score is greater than x, please enter x between 1 and 115282");
        System.out.println("  topart                     - Top 10 artists who have the most followers");
        System.out.println("  pi <year1> <year2>         - Artists whose year-end popularity score increased between 2 years, please enter years between 1964 and 2018");
        System.out.println("  artnot <x>                 - Artists who have never released an album with a song in a top [x] position, highest position is 100");
        System.out.println("  lc                         - Each artist's max number of weeks ever on the chart");
        System.out.println("  artgen                     - Most popular genres + # of artists with that main genre");
        System.out.println("  albcl <chart pos> <weeks>  - Albums in specific chart position or higher for a duration of weeks, max chart position is 200, max weeks is 940");
        System.out.println("Enter 'h' to return to main menu");
        System.out.println("--------------------------------------------------------------");
    }   

    public void printTableCommand(String tableName, Scanner consoleScanner) {
        String sqlQuery = null;

        // queries not requiring user input
        switch (tableName.toLowerCase()) {
            case "art":  sqlQuery = "SELECT * FROM artists;"; break;
            case "artp": sqlQuery = "SELECT * FROM artist_pop;"; break;
            case "artc": sqlQuery = "SELECT * FROM artist_chart;"; break;
            case "alb":  sqlQuery = "SELECT * FROM albums;"; break;
            case "albc": sqlQuery = "SELECT * FROM album_chart;"; break;
            case "albp": sqlQuery = "SELECT * FROM album_pop;"; break;
            case "s":    sqlQuery = "SELECT * FROM songs;"; break;
            case "sc":   sqlQuery = "SELECT * FROM song_chart;"; break;
            case "sp":   sqlQuery = "SELECT * FROM song_pop;"; break;
            case "r":    sqlQuery = "SELECT * FROM releases;"; break;
            case "lc": artistsMaxWeeksOnChart(consoleScanner); return;
            case "artgen": mostPopularGenres(consoleScanner); return;
            case "topart": topArtistsByFollowers(consoleScanner); return;


            default:
                System.out.println("Unknown table command: " + tableName);
                return;
        }

        try (Statement stmt = connection.createStatement();
            ResultSet resultSet = stmt.executeQuery(sqlQuery)) {
            paging(resultSet, consoleScanner);

        } catch (SQLException e) {
            System.out.println("printTableCommand(): SQL error - " + e.getMessage());
        }
    }

    private void printResultSet(ResultSet rs) throws SQLException {
        int cols = rs.getMetaData().getColumnCount();
        int maxWidth = 20;

        for (int col = 0; col <= cols*20; col++) {
                System.out.print("-");
        }
        System.out.println();
        for (int col = 1; col <= cols; col++) {
            System.out.print(format(rs.getMetaData().getColumnName(col), maxWidth) + " ");
        }
                System.out.println();
        for (int col = 0; col <= cols*20; col++) {
            System.out.print("-");
        }
        System.out.println();
        while (rs.next()) {
            for (int i = 1; i <= cols; i++) {
                System.out.print(format(rs.getString(i), maxWidth) + " ");
                
            }
            System.out.println();
        }

    }

    public void paging(ResultSet resultSet, Scanner consoleScanner) {
        try{

            int columnCount = resultSet.getMetaData().getColumnCount();
            int rowsDisplayed = 0;
            int maxColumnWidth = 20;
            for (int col = 0; col <= columnCount*20; col++) {
                System.out.print("-");
            }
            System.out.println();
            for (int col = 1; col <= columnCount; col++) {
                System.out.print(format(resultSet.getMetaData().getColumnName(col), maxColumnWidth) + " ");
            }
            System.out.println();
            for (int col = 0; col <= columnCount*20; col++) {
                System.out.print("-");
            }
            System.out.println();

            while (resultSet.next()) {
                for (int col = 1; col <= columnCount; col++) {
                    System.out.print(format(resultSet.getString(col), maxColumnWidth) + " ");
                }
                System.out.println();

                rowsDisplayed++;

                // Pagination: after every 10 rows, ask user
                if (rowsDisplayed % 10 == 0) {
                    System.out.print("Enter 'n' for next 10 rows or 'h' for help menu > ");
                    System.out.flush();
                    String userInput = consoleScanner.nextLine().trim().toLowerCase();

                    while (!userInput.equals("n") && !userInput.equals("h")) {
                        System.out.print("Invalid input. Enter 'n' for next 10 rows or 'h' for help menu > ");
                        System.out.flush();
                        userInput = consoleScanner.nextLine().trim().toLowerCase();
                    }

                    if (userInput.equals("h")) {
                        printHelp();
                        return; // Return to main menu
                    }
                    // if 'n', continue showing next 10 rows
                }
            }
        } catch (SQLException e) {
            System.out.println("paging(): error - " + e.getMessage());
        }
    }

    private String format(String value, int width) {
        if (value == null) return String.format("%-" + width + "s", "null");

        if (value.length() > width) {
            return value.substring(0, width - 3) + "...";   // end with "..." if too long
        }

        return String.format("%-" + width + "s", value);     // pad right
    }

    public void albumsWithExplicitSongs(int minExplicit, Scanner scanner) {
        String sql = "SELECT a.album_id, a.name, COUNT(s.song_id) AS explicit_count " +
                 "FROM albums a " +
                 "JOIN tracks t ON a.album_id = t.album_id " +
                 "JOIN songs s ON t.song_id = s.song_id " +
                 "WHERE s.explicit = 'True' " + 
                 "GROUP BY a.album_id, a.name " +
                 "HAVING COUNT(s.song_id) > ? ORDER BY explicit_count DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, minExplicit);
            try (ResultSet rs = ps.executeQuery()) {
                paging(rs, scanner);
            }
            if(minExplicit >= 20){
                System.out.println("--- NO DATA MATCHING THIS INPUT ---");

            }
        } catch (SQLException e) {
            System.out.println("albumsWithExplicitSongs(): error - " + e.getMessage());
        }
    }

    public void albumsByPopularArtists(int popularityThreshold, Scanner scanner) {
        String sql = "SELECT a.album_id, a.name, a.artists, a.popularity, MAX(ap.year_end_score) AS year_end_score " +
                    "FROM albums a " +
                    "JOIN artists ar " +
                    "  ON LEFT(a.artists, CHARINDEX(':', a.artists) - 1) = ar.artist_id " +
                    "JOIN artist_pop ap " +
                    "  ON ar.artist_id = ap.artist_id " +
                    "GROUP BY a.album_id, a.name, a.artists, a.popularity " +
                    "HAVING MAX(ap.year_end_score) > ? " +
                    "ORDER BY year_end_score ASC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, popularityThreshold);
            try (ResultSet rs = ps.executeQuery()) {
                paging(rs, scanner);
            if(popularityThreshold >= 115282){
                System.out.println("--- NO DATA MATCHING THIS INPUT ---");

            }
            }
        } catch (SQLException e) {
            System.out.println("albumsByPopularArtists(): error - " + e.getMessage());
        }
    }

    public void topArtistsByFollowers(Scanner scanner) {
        String sql = "SELECT TOP 10 * FROM artists ORDER BY followers DESC";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            printResultSet(rs);
            // paging(rs, scanner);

        
        } catch (SQLException e) {
            System.out.println("topArtistsByFollowers(): error - " + e.getMessage());
        }
    }
    public void popularityIncreaseBetweenYears(int year1, int year2, Scanner scanner) {
        String sql = "SELECT ap1.artist_id, ar.name, (ap2.year_end_score - ap1.year_end_score) AS popularity_change " +
                     "FROM artist_pop ap1 " +
                     "JOIN artist_pop ap2 ON ap1.artist_id = ap2.artist_id " +
                     "JOIN artists ar ON ar.artist_id = ap1.artist_id " +
                     "WHERE ap1.year = ? AND ap2.year = ? AND ap2.year_end_score > ap1.year_end_score ORDER BY popularity_change DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, year1);
            ps.setInt(2, year2);
            try (ResultSet rs = ps.executeQuery()) {
                paging(rs, scanner);

            }
            if(year1 < 1964 || year2 > 2018){
                System.out.println("--- NO DATA MATCHING THIS INPUT ---");

            }
        } catch (SQLException e) {
            System.out.println("popularityIncreaseBetweenYears(): error - " + e.getMessage());
        }
    }

    public void artistsWithNoTopSongs(int topPosition, Scanner scanner) {
        String sql = "SELECT ar.name " +
                    "FROM artists ar " +
                    "WHERE NOT EXISTS ( " +
                    "SELECT 1 FROM releases rel " +
                    "JOIN tracks t ON rel.album_id = t.album_id " +
                    "JOIN songs s ON s.song_id = t.song_id " +
                    "JOIN song_chart sch ON sch.song_id = s.song_id " +
                    "WHERE rel.artist_id = ar.artist_id " +
                    "AND sch.peak_position <= ? )";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, topPosition);
            try (ResultSet rs = ps.executeQuery()) {
                paging(rs, scanner);

            }
        } catch (SQLException e) {
            System.out.println("artistsWithNoTopSongs(): error - " + e.getMessage());
        }
    }

    public void artistsMaxWeeksOnChart(Scanner scanner) {
        String sql = "SELECT ar.name, MAX(ach.weeks_on_chart) AS max_weeks " +
                    "FROM artist_chart ach " +
                    "JOIN artists ar ON ach.artist_id = ar.artist_id " +
                    "GROUP BY ar.name " +
                    "HAVING MAX(ach.weeks_on_chart) > 0 " +
                    "ORDER BY max_weeks DESC";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            paging(rs, scanner);

        } catch (SQLException e) {
            System.out.println("artistsMaxWeeksOnChart(): error - " + e.getMessage());
        }
    }

    public void mostPopularGenres(Scanner scanner) {
        String sql = "SELECT main_genre, COUNT(DISTINCT artist_id) AS artist_count FROM artists GROUP BY main_genre ORDER BY artist_count DESC";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            paging(rs, scanner);

        } catch (SQLException e) {
            System.out.println("mostPopularGenres(): error - " + e.getMessage());
        }
    }

    public void albumsInChartPositionForWeeks(int chartPos, int weeks, Scanner scanner) {
        if(chartPos >= 200 && weeks >= 940){
        }
        String sql = "SELECT ach.album_id, a.name, COUNT(*) AS total_weeks " +
                    "FROM album_chart ach " +
                    "JOIN albums a ON ach.album_id = a.album_id " +
                    "WHERE ach.peak_position >= ? " +
                    "GROUP BY ach.album_id, a.name " +
                    "HAVING COUNT(*) >= ? ORDER BY total_weeks";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, chartPos);
            ps.setInt(2, weeks);
            try (ResultSet rs = ps.executeQuery()) {
                paging(rs, scanner);
                
            }
            if(chartPos >= 200 && weeks >= 940){
                System.out.println("--- NO DATA MATCHING THIS INPUT ---");

            }

        } catch (SQLException e) {
            System.out.println("albumsInChartPositionForWeeks(): error - " + e.getMessage());
        }
    }


}