package igfss_server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;

/**
 * Server class for the IGFSS application.
 * Listens for client connections on port 6000.
 * For each connected client, a new ClientHandler thread is created
 * (thread-per-connection model).
 *
 * RSA key pair is generated once at server startup and shared across
 * all ClientHandler threads. The public key is sent to each client
 * before receiving a password, and the private key is used server-side
 * to decrypt it.
 */
public class Server {

    // Port the server listens on
    private int port;

    // RSA key pair generated once at startup
    private PublicKey publicKey;
    private PrivateKey privateKey;

    /**
     * Constructor. Sets the port and generates the RSA key pair.
     *
     * @param port the port number to listen on
     */
    public Server(int port) {
        this.port = port;
        generateKeyPair();
    }

    /**
     * Generates a 2048-bit RSA key pair for password encryption.
     * Called once when the server starts.
     */
    private void generateKeyPair() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            KeyPair keyPair = keyGen.generateKeyPair();
            publicKey  = keyPair.getPublic();
            privateKey = keyPair.getPrivate();
            System.out.println("RSA key pair generated successfully.");
        } catch (Exception e) {
            System.out.println("Error generating RSA key pair: " + e.getMessage());
        }
    }

    /**
     * Starts the server and continuously listens for client connections.
     * Each connection spawns a new ClientHandler thread.
     */
    public void startServer() {
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("IGFSS Server running on port " + port);
            System.out.println("Waiting for clients...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());

                // Create a new handler with the shared RSA key pair
                ClientHandler handler = new ClientHandler(clientSocket, publicKey, privateKey);

                // Run the handler in a new thread
                Thread thread = new Thread(handler);
                thread.start();
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    /**
     * Main method. Starts the IGFSS server on port 6000.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        Server server = new Server(6000);
        server.startServer();
    }
}
