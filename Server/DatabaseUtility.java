package igfss_server;

import java.sql.*;
import java.util.ArrayList;
import shared.Child;
import shared.Event;
import shared.Member;
import shared.OlderCouple;
import shared.YoungFamily;

/**
 * DatabaseUtility provides all database operations for the IGFSS server.
 * It handles saving and retrieving Members, Events, and Children records
 * from the MySQL igfss database.
 *
 * All write operations (saveMember, saveEvent) are synchronized to ensure
 * thread safety when multiple clients connect at the same time.
 *
 * Database: igfss
 * Tables: Members, Children, Events
 *
 * SQL to create tables (run once in MySQL before starting server):
 *
 *   CREATE TABLE Members (
 *       fidn         VARCHAR(10)  PRIMARY KEY,
 *       member_type  VARCHAR(20)  NOT NULL,
 *       spouse1_name VARCHAR(100),
 *       spouse2_name VARCHAR(100),
 *       phone1       VARCHAR(20),
 *       phone2       VARCHAR(20),
 *       email1       VARCHAR(100),
 *       email2       VARCHAR(100),
 *       address      VARCHAR(200),
 *       password     VARCHAR(500),
 *       years_married INT DEFAULT 0
 *   );
 *
 *   CREATE TABLE Children (
 *       id     INT AUTO_INCREMENT PRIMARY KEY,
 *       fidn   VARCHAR(10),
 *       gender VARCHAR(10),
 *       age    INT,
 *       FOREIGN KEY (fidn) REFERENCES Members(fidn)
 *   );
 *
 *   CREATE TABLE Events (
 *       event_id     INT AUTO_INCREMENT PRIMARY KEY,
 *       event_type   VARCHAR(50),
 *       event_date   VARCHAR(20),
 *       event_time   VARCHAR(10),
 *       duration     VARCHAR(50),
 *       venue        VARCHAR(200),
 *       cost         DOUBLE,
 *       creator_fidn VARCHAR(10)
 *   );
 */
public class DatabaseUtility {

    // Change these to match your MySQL setup 
    private static final String DB_URL      = "jdbc:mysql://localhost:3306/igfss";
    private static final String DB_USER     = "IGFSS";
    private static final String DB_PASSWORD = "1234";   

    /**
     * Opens and returns a new connection to the igfss database.
     *
     * @return a new Connection
     * @throws SQLException if connection fails
     */
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // FIDN Generation

    /**
     * Generates the next FIDN for the given member type.
     * Format: OC001, OC002 ... for OlderCouple
     *         YF001, YF002 ... for YoungFamily
     *
     * @param memberType "OlderCouple" or "YoungFamily"
     * @return the generated FIDN string
     * @throws SQLException if a database error occurs
     */
    private static synchronized String generateFidn(String memberType) throws SQLException {
        String prefix = memberType.equals("OlderCouple") ? "OC" : "YF";
        String sql = "SELECT COUNT(*) FROM Members WHERE member_type = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberType);
            ResultSet rs = ps.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            return String.format("%s%03d", prefix, count + 1);
        }
    }

    // Member Operations

    /**
     * Saves a Member (OlderCouple or YoungFamily) to the Members table.
     * Generates and assigns a FIDN before saving.
     * For YoungFamily, also saves children to the Children table.
     * This method is synchronized to prevent duplicate FIDNs under
     * concurrent client access.
     *
     * @param member the Member object to save (password must already be set)
     * @return the generated FIDN
     * @throws Exception if a database error occurs
     */
    public static synchronized String saveMember(Member member) throws Exception {
        String memberType = (member instanceof OlderCouple) ? "OlderCouple" : "YoungFamily";
        String fidn = generateFidn(memberType);
        member.setFidn(fidn);

        String sql = "INSERT INTO Members "
                + "(fidn, member_type, spouse1_name, spouse2_name, "
                + "phone1, phone2, email1, email2, address, password, years_married) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fidn);
            ps.setString(2, memberType);
            ps.setString(3, member.getSpouse1Name());
            ps.setString(4, member.getSpouse2Name());
            ps.setString(5, member.getPhone1());
            ps.setString(6, member.getPhone2());
            ps.setString(7, member.getEmail1());
            ps.setString(8, member.getEmail2());
            ps.setString(9, member.getAddress());
            ps.setString(10, member.getPassword());
            ps.setInt(11, (member instanceof OlderCouple)
                    ? ((OlderCouple) member).getYearsMarried() : 0);
            ps.executeUpdate();
        }

        // Save children if this is a YoungFamily
        if (member instanceof YoungFamily) {
            saveChildren(fidn, (YoungFamily) member);
        }

        return fidn;
    }

    /**
     * Saves all children of a YoungFamily to the Children table.
     *
     * @param fidn the FIDN of the parent YoungFamily
     * @param yf   the YoungFamily containing children
     * @throws SQLException if a database error occurs
     */
    private static void saveChildren(String fidn, YoungFamily yf) throws SQLException {
        if (yf.getChildCount() == 0) return;

        String sql = "INSERT INTO Children (fidn, gender, age) VALUES (?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < yf.getChildCount(); i++) {
                Child child = yf.getChildren()[i];
                ps.setString(1, fidn);
                ps.setString(2, child.getGender());
                ps.setInt(3, child.getAge());
                ps.executeUpdate();
            }
        }
    }

    /**
     * Validates a login attempt by matching email and password against the database.
     * Checks both email1 and email2 fields so either spouse can log in.
     *
     * @param email    the email entered by the user
     * @param password the decrypted password entered by the user
     * @return the FIDN if credentials match, or null if not found
     * @throws SQLException if a database error occurs
     */
    public static String validateLogin(String email, String password) throws SQLException {
        String sql = "SELECT fidn FROM Members "
                + "WHERE (email1 = ? OR email2 = ?) AND password = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, email);
            ps.setString(3, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("fidn");
            }
        }
        return null;
    }

    /**
     * Returns a list of all FIDNs stored in the Members table.
     *
     * @return ArrayList of FIDN strings, ordered alphabetically
     * @throws SQLException if a database error occurs
     */
    public static ArrayList<String> getAllFidns() throws SQLException {
        ArrayList<String> fidns = new ArrayList<>();
        String sql = "SELECT fidn FROM Members ORDER BY fidn";
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                fidns.add(rs.getString("fidn"));
            }
        }
        return fidns;
    }

    /**
     * Retrieves a Member (OlderCouple or YoungFamily) by their FIDN.
     * For YoungFamily, also loads their children from the Children table.
     *
     * @param fidn the FIDN to search for
     * @return the matching Member object, or null if not found
     * @throws SQLException if a database error occurs
     */
    public static Member getMemberByFidn(String fidn) throws SQLException {
        String sql = "SELECT * FROM Members WHERE fidn = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fidn);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String memberType = rs.getString("member_type");

                if (memberType.equals("OlderCouple")) {
                    return new OlderCouple(
                            rs.getString("fidn"),
                            rs.getString("spouse1_name"),
                            rs.getString("spouse2_name"),
                            rs.getString("phone1"),
                            rs.getString("phone2"),
                            rs.getString("email1"),
                            rs.getString("email2"),
                            rs.getString("address"),
                            rs.getInt("years_married")
                    );

                } else {
                    YoungFamily yf = new YoungFamily(
                            rs.getString("fidn"),
                            rs.getString("spouse1_name"),
                            rs.getString("spouse2_name"),
                            rs.getString("phone1"),
                            rs.getString("phone2"),
                            rs.getString("email1"),
                            rs.getString("email2"),
                            rs.getString("address")
                    );

                    // Load this family's children from Children table
                    String childSql = "SELECT gender, age FROM Children "
                            + "WHERE fidn = ? ORDER BY id";
                    try (PreparedStatement cps = con.prepareStatement(childSql)) {
                        cps.setString(1, fidn);
                        ResultSet crs = cps.executeQuery();
                        while (crs.next()) {
                            yf.addChild(new Child(
                                    crs.getString("gender"),
                                    crs.getInt("age")
                            ));
                        }
                    }
                    return yf;
                }
            }
        }
        return null;
    }

    // Event Operations

    /**
     * Saves a new Event to the Events table.
     * The auto-generated event_id is set back on the Event object.
     * This method is synchronized to prevent race conditions under
     * concurrent client access.
     *
     * @param event the Event object to save
     * @throws SQLException if a database error occurs
     */
    public static synchronized void saveEvent(Event event) throws SQLException {
        String sql = "INSERT INTO Events "
                + "(event_type, event_date, event_time, duration, venue, cost, creator_fidn) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, event.getType());
            ps.setString(2, event.getDate());
            ps.setString(3, event.getTime());
            ps.setString(4, event.getDuration());
            ps.setString(5, event.getVenue());
            ps.setDouble(6, event.getCost());
            ps.setString(7, event.getCreatorFidn());
            ps.executeUpdate();

            // Retrieve and store the auto-generated event ID
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                event.setEventId(keys.getInt(1));
            }
        }
    }

    /**
     * Returns a list of all Events stored in the Events table.
     *
     * @return ArrayList of Event objects, ordered by event_id
     * @throws SQLException if a database error occurs
     */
    public static ArrayList<Event> getAllEvents() throws SQLException {
        ArrayList<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM Events ORDER BY event_id";
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                events.add(new Event(
                        rs.getInt("event_id"),
                        rs.getString("event_type"),
                        rs.getString("event_date"),
                        rs.getString("event_time"),
                        rs.getString("duration"),
                        rs.getString("venue"),
                        rs.getDouble("cost"),
                        rs.getString("creator_fidn")
                ));
            }
        }
        return events;
    }
}
