package shared;

/**
 * RequestType class stores constant values for all request commands
 * used in communication between the client and the server
 * in the IGFSS prototype.
 *
 * These constants help avoid typing errors and make the code
 * easier to read and maintain.
 */
public final class RequestType {

    // --- Assignment 1 commands ---

    // Command for registering an older couple
    public static final String REGISTER_OLDER = "REGISTER_OLDER";

    // Command for registering a young family
    public static final String REGISTER_YOUNG = "REGISTER_YOUNG";

    // Command for requesting the list of all FIDNs
    public static final String GET_FIDN_LIST = "GET_FIDN_LIST";

    // Command for requesting member details by FIDN
    public static final String GET_MEMBER_DETAILS = "GET_MEMBER_DETAILS";

    // --- Assignment 2 commands ---

    // Command for logging in with email and encrypted password
    public static final String LOGIN = "LOGIN";

    // Command for creating a new event
    public static final String CREATE_EVENT = "CREATE_EVENT";

    // Command for requesting all events from the server
    public static final String GET_EVENTS = "GET_EVENTS";
}
