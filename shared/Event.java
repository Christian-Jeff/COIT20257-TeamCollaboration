package shared;

import java.io.Serializable;

/**
 * Event class represents a community or family event created by a member
 * in the IGFSS system. It stores event details such as type, date, time,
 * duration, venue, cost, and the FIDN of the member who created it.
 * This class implements Serializable so Event objects can be sent
 * over the network between client and server.
 */
public class Event implements Serializable {

    // Unique event ID assigned by the server/database
    private int eventId;

    // Type of event (e.g., "Social Event", "Community Meeting")
    private String type;

    // Date of the event in format YYYY-MM-DD
    private String date;

    // Time of the event in format HH:MM
    private String time;

    // Duration of the event (e.g., "2 hours")
    private String duration;

    // Venue/location of the event
    private String venue;

    // Cost to attend the event (0.0 if free)
    private double cost;

    // FIDN of the member who created this event
    private String creatorFidn;

    /**
     * Default constructor.
     * Creates an empty Event object.
     */
    public Event() {
    }

    /**
     * Parameterised constructor.
     * Creates an Event object with all event details.
     *
     * @param eventId      the unique event ID
     * @param type         the type of event
     * @param date         the date of the event (YYYY-MM-DD)
     * @param time         the time of the event (HH:MM)
     * @param duration     the duration of the event
     * @param venue        the venue of the event
     * @param cost         the cost to attend
     * @param creatorFidn  the FIDN of the event creator
     */
    public Event(int eventId, String type, String date, String time,
            String duration, String venue, double cost, String creatorFidn) {
        this.eventId = eventId;
        this.type = type;
        this.date = date;
        this.time = time;
        this.duration = duration;
        this.venue = venue;
        this.cost = cost;
        this.creatorFidn = creatorFidn;
    }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public String getCreatorFidn() { return creatorFidn; }
    public void setCreatorFidn(String creatorFidn) { this.creatorFidn = creatorFidn; }

    /**
     * Returns event details in a readable multi-line format.
     *
     * @return formatted event information
     */
    @Override
    public String toString() {
        return "Event ID: " + eventId + "\n"
                + " Type: " + type + "\n"
                + " Date: " + date + "\n"
                + " Time: " + time + "\n"
                + " Duration: " + duration + "\n"
                + " Venue: " + venue + "\n"
                + " Cost: $" + String.format("%.2f", cost) + "\n"
                + " Created by FIDN: " + creatorFidn;
    }
}
