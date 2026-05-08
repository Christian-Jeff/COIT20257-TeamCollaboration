package igfss_client;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.io.IOException;

/**
 * Client class for the IGFSS prototype.
 * This class is responsible for connecting to the server,
 * sending requests and data objects, receiving responses,
 * and closing the connection after communication is complete.
 */
public class Client {
    // Socket used to connect the client to the server
    private Socket socket;
    
    // Output stream used to send commands and objects to the server
    private ObjectOutputStream output;
    
    // Input stream used to receive responses from the server
    private ObjectInputStream input;
    
    /**
     * Establishes a connection to the server using the given host and port.
     * It also creates the object input and output streams for communication.
     * 
     * @param host the server address
     * @param port the server port number
     * @throws IOException if a connection or stream error occurs
     */
    public void connectToServer(String host, int port) throws IOException {
        socket = new Socket(host, port);
        output = new ObjectOutputStream(socket.getOutputStream());
        input = new ObjectInputStream(socket.getInputStream());
    }
    
    /**
     * Sends a command string to the server.
     * This is usually used to tell the server what action to perform.
     * 
     * @param command the request command to send
     * @throws IOException if an output error occurs
     */
    public void sendCommand(String command) throws IOException {
        output.writeObject(command);
        output.flush();
    }
    
    /**
     * Sends an object to the server.
     * This method is used to transfer data objects such as
     * OlderCouple, YoungFamily, or FIDN search values.
     * 
     * @param data the object to send
     * @throws IOException if an output error occurs
     */
    public void sendData(Object data) throws IOException {
        output.writeObject(data);
        output.flush();
    }
    
    /**
     * Receives a response object from the server.
     * The returned object may be a success message, a list of FIDNs,
     * or a Member object depending on the request.
     * 
     * @return the response object from the server
     * @throws IOException if an input error occurs
     * @throws ClassNotFoundException if the received object type is unknown
     */
    public Object receiveResponse() throws IOException, ClassNotFoundException {
        return input.readObject();
    }
    
    public void closeConnection() {
        try {
            if (input != null) {
                input.close();
            }
            if (output != null) {
                output.close();
            }
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing client connection: " + e.getMessage());
        }
    }
}
