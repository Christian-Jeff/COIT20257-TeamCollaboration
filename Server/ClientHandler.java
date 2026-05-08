package igfss_server;

import Security.SecurityUtil;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.security.PrivateKey;
import java.security.PublicKey;
import shared.Event;
import shared.Member;
import shared.OlderCouple;
import shared.RequestType;
import shared.YoungFamily;

/**
 * ClientHandler processes all requests from one connected client.
 * Each client connection runs in its own thread (thread-per-connection model).
 *
 * Handles the following commands:
 *   REGISTER_OLDER  – register an Older Couple with RSA-encrypted password
 *   REGISTER_YOUNG  – register a Young Family with RSA-encrypted password
 *   LOGIN           – authenticate a member using RSA-encrypted password
 *   GET_FIDN_LIST   – return a list of all registered FIDNs
 *   GET_MEMBER_DETAILS – return full member details for a given FIDN
 *   CREATE_EVENT    – save a new event to the database
 *   GET_EVENTS      – return all stored events
 *
 * RSA Protocol (for REGISTER and LOGIN):
 *   1. Server sends PublicKey to client
 *   2. Client encrypts the password using the PublicKey
 *   3. Client sends the encrypted password back
 *   4. Server decrypts the password using the PrivateKey
 */
public class ClientHandler implements Runnable {

    // Socket for this connected client
    private Socket clientSocket;

    // Streams for object communication
    private ObjectInputStream input;
    private ObjectOutputStream output;

    // RSA key pair shared across all client handlers (generated once at server start)
    private PublicKey publicKey;
    private PrivateKey privateKey;

    /**
     * Constructor. Creates a handler for one connected client.
     *
     * @param clientSocket the socket of the connected client
     * @param publicKey    the server's RSA public key (sent to clients for encryption)
     * @param privateKey   the server's RSA private key (used to decrypt passwords)
     */
    public ClientHandler(Socket clientSocket, PublicKey publicKey, PrivateKey privateKey) {
        this.clientSocket = clientSocket;
        this.publicKey    = publicKey;
        this.privateKey   = privateKey;
    }

    /**
     * Runs the client handler thread.
     * Continuously reads commands from the client, processes each one,
     * and sends back a response until the client disconnects.
     */
    @Override
    public void run() {
        try {
            // Create object streams (output must be created before input)
            output = new ObjectOutputStream(clientSocket.getOutputStream());
            input  = new ObjectInputStream(clientSocket.getInputStream());

            while (true) {
                Object commandObject = input.readObject();

                if (commandObject instanceof String) {
                    String command = (String) commandObject;
                    Object response = processRequest(command);

                    // Send the final response back to the client
                    output.writeObject(response);
                    output.flush();
                }
            }

        } catch (EOFException e) {
            // Client closed the connection normally — no action needed
            System.out.println("Client disconnected: " + clientSocket.getInetAddress());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Client error: " + e.getMessage());
        } finally {
            closeResources();
        }
    }

    /**
     * Processes a client command and returns the response to be sent back.
     *
     * For REGISTER and LOGIN, intermediate objects (PublicKey, status message)
     * are written directly to the output stream before returning the final response.
     *
     * @param command the command string received from the client
     * @return the final response object to send back to the client
     * @throws IOException            if a stream error occurs
     * @throws ClassNotFoundException if an object type cannot be recognised
     */
    private Object processRequest(String command)
            throws IOException, ClassNotFoundException {

        switch (command) {

            // ── Register Older Couple ─────────────────────────────────────────
            case RequestType.REGISTER_OLDER: {
                // Step 1: Send public key so client can encrypt the password
                output.writeObject(publicKey);
                output.flush();

                // Step 2: Receive encrypted password from client
                String encryptedPassword = (String) input.readObject();

                // Step 3: Receive the OlderCouple object
                OlderCouple olderCouple = (OlderCouple) input.readObject();

                // Step 4: Decrypt the password and set it on the member
                String decryptedPassword = SecurityUtil.asyDecrypt(encryptedPassword, privateKey);
                olderCouple.setPassword(decryptedPassword);

                // Step 5: Save to database and return the assigned FIDN
                try {
                    String fidn = DatabaseUtility.saveMember(olderCouple);
                    return "Older Couple registered successfully. Your FIDN: " + fidn + ". Please use your email address to log in.";
                } catch (Exception e) {
                    return "Registration failed: " + e.getMessage();
                }
            }

            // ── Register Young Family ─────────────────────────────────────────
            case RequestType.REGISTER_YOUNG: {
                // Step 1: Send public key
                output.writeObject(publicKey);
                output.flush();

                // Step 2: Receive encrypted password
                String encryptedPassword = (String) input.readObject();

                // Step 3: Receive YoungFamily object
                YoungFamily youngFamily = (YoungFamily) input.readObject();

                // Step 4: Decrypt and set password
                String decryptedPassword = SecurityUtil.asyDecrypt(encryptedPassword, privateKey);
                youngFamily.setPassword(decryptedPassword);

                // Step 5: Save to database
                try {
                    String fidn = DatabaseUtility.saveMember(youngFamily);
                    return "Young Family registered successfully. Your FIDN: " + fidn + ". Please use your email address to log in.";
                } catch (Exception e) {
                    return "Registration failed: " + e.getMessage();
                }
            }

            // ── Login ─────────────────────────────────────────────────────────
            case RequestType.LOGIN: {
                // Step 1: Send public key
                output.writeObject(publicKey);
                output.flush();

                // Step 2: Receive email (plain text)
                String email = (String) input.readObject();

                // Step 3: Receive encrypted password
                String encryptedPassword = (String) input.readObject();

                // Step 4: Decrypt password
                String decryptedPassword = SecurityUtil.asyDecrypt(encryptedPassword, privateKey);

                // Step 5: Validate against database
                try {
                    String fidn = DatabaseUtility.validateLogin(email, decryptedPassword);
                    if (fidn != null) {
                        // Send LOGIN_SUCCESS first, then return FIDN as final response
                        output.writeObject("LOGIN_SUCCESS");
                        output.flush();
                        return fidn;
                    } else {
                        return "LOGIN_FAILED";
                    }
                } catch (Exception e) {
                    return "LOGIN_FAILED";
                }
            }

            // Get FIDN List 
            case RequestType.GET_FIDN_LIST: {
                try {
                    return DatabaseUtility.getAllFidns();
                } catch (Exception e) {
                    return new java.util.ArrayList<String>();
                }
            }

            // Get Member Details 
            case RequestType.GET_MEMBER_DETAILS: {
                String fidn = (String) input.readObject();
                try {
                    Member member = DatabaseUtility.getMemberByFidn(fidn);
                    return (member != null) ? member : "Member not found.";
                } catch (Exception e) {
                    return "Error retrieving member: " + e.getMessage();
                }
            }

            // Create Event 
            case RequestType.CREATE_EVENT: {
                Event event = (Event) input.readObject();
                try {
                    DatabaseUtility.saveEvent(event);
                    return "Event created successfully. Event ID: " + event.getEventId();
                } catch (Exception e) {
                    return "Failed to save event: " + e.getMessage();
                }
            }

            // Get All Events 
            case RequestType.GET_EVENTS: {
                try {
                    return DatabaseUtility.getAllEvents();
                } catch (Exception e) {
                    return new java.util.ArrayList<Event>();
                }
            }

            // Unknown Command 
            default:
                return "Unknown command: " + command;
        }
    }

    /**
     * Closes the input stream, output stream, and client socket.
     */
    private void closeResources() {
        try {
            if (input != null)        input.close();
            if (output != null)       output.close();
            if (clientSocket != null) clientSocket.close();
        } catch (IOException e) {
            System.out.println("Error closing resources: " + e.getMessage());
        }
    }
}
