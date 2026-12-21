
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import javax.crypto.*;
import javax.crypto.spec.*;

public class CryptographicChat {

    private static final int PORT = 5000;
    private static final int ITERATIONS = 150000;
    private static final byte[] SALT =
            "SecureCryptDemoSalt2026".getBytes(StandardCharsets.UTF_8);

    private static final SecureRandom RANDOM = new SecureRandom();

    // Generate AES encryption key from password
    static SecretKey generateKey(String password) throws Exception {

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                SALT,
                ITERATIONS,
                256
        );

        byte[] keyBytes = factory.generateSecret(spec).getEncoded();

        return new SecretKeySpec(keyBytes, "AES");
    }

    // Encrypt chat message using AES-GCM
    static String encrypt(String message, SecretKey key)
            throws Exception {

        byte[] nonce = new byte[12];
        RANDOM.nextBytes(nonce);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(128, nonce);

        cipher.init(Cipher.ENCRYPT_MODE, key, parameterSpec);

        byte[] encrypted =
                cipher.doFinal(message.getBytes(StandardCharsets.UTF_8));

        byte[] result = new byte[nonce.length + encrypted.length];

        System.arraycopy(nonce, 0, result, 0, nonce.length);

        System.arraycopy(
                encrypted, 0,
                result, nonce.length,
                encrypted.length
        );

        return Base64.getEncoder().encodeToString(result);
    }

    // Decrypt received message
    static String decrypt(String encryptedText, SecretKey key)
            throws Exception {

        byte[] data =
                Base64.getDecoder().decode(encryptedText);

        if (data.length < 28) {
            throw new IllegalArgumentException("Invalid encrypted message");
        }

        byte[] nonce = Arrays.copyOfRange(data, 0, 12);

        byte[] encrypted =
                Arrays.copyOfRange(data, 12, data.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(128, nonce);

        cipher.init(Cipher.DECRYPT_MODE, key, parameterSpec);

        byte[] original = cipher.doFinal(encrypted);

        return new String(original, StandardCharsets.UTF_8);
    }

    // Server manages connected clients
    static class ChatServer {

        private final Set<ClientHandler> clients =
                ConcurrentHashMap.newKeySet();

        void start() {

            System.out.println("\n================================");
            System.out.println("   SECURE CHAT SERVER");
            System.out.println("================================");

            try (ServerSocket serverSocket =
                         new ServerSocket(PORT)) {

                System.out.println("Server started on port " + PORT);
                System.out.println("Waiting for clients...\n");

                while (true) {

                    Socket socket = serverSocket.accept();

                    ClientHandler client =
                            new ClientHandler(socket, this);

                    clients.add(client);

                    new Thread(client).start();
                }

            } catch (IOException e) {
                System.out.println("Server error: " + e.getMessage());
            }
        }

        void broadcast(String encryptedMessage,
                       ClientHandler sender) {

            for (ClientHandler client : clients) {

                if (client != sender) {
                    client.send(encryptedMessage);
                }
            }
        }

        void removeClient(ClientHandler client) {
            clients.remove(client);
        }
    }

    // Individual client connection
    static class ClientHandler implements Runnable {

        private final Socket socket;
        private final ChatServer server;

        private PrintWriter output;
        private BufferedReader input;

        ClientHandler(Socket socket, ChatServer server) {

            this.socket = socket;
            this.server = server;
        }

        @Override
        public void run() {

            try {

                input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                output = new PrintWriter(
                        socket.getOutputStream(), true
                );

                String message;

                while ((message = input.readLine()) != null) {

                    System.out.println(
                            "Encrypted packet received: " + message
                    );

                    server.broadcast(message, this);
                }

            } catch (IOException e) {

                System.out.println("Client disconnected.");

            } finally {

                server.removeClient(this);

                try {
                    socket.close();
                } catch (IOException ignored) {}
            }
        }

        void send(String message) {
            if (output != null) {
                output.println(message);
            }
        }
    }

    // Chat client
    static class ChatClient {

        private Socket socket;
        private PrintWriter output;
        private BufferedReader input;

        private SecretKey secretKey;

        private volatile boolean running = true;

        void start() {

            Scanner scanner = new Scanner(System.in);

            try {

                System.out.println("\n================================");
                System.out.println("   SECURECRYPT CHAT CLIENT");
                System.out.println("================================");

                System.out.print("Enter username: ");
                String username = scanner.nextLine();

                System.out.print("Enter shared chat password: ");
                String password = scanner.nextLine();

                secretKey = generateKey(password);

                socket = new Socket("localhost", PORT);

                output = new PrintWriter(
                        socket.getOutputStream(), true
                );

                input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                System.out.println("\nConnected successfully!");
                System.out.println("AES-256 encryption enabled.");
                System.out.println("--------------------------------");

                Thread receiver = new Thread(() -> receiveMessages());

                receiver.setDaemon(true);
                receiver.start();

                while (running) {

                    System.out.print(username + ": ");

                    String message = scanner.nextLine();

                    if (message.equalsIgnoreCase("/exit")) {

                        running = false;
                        break;
                    }

                    String timestamp =
                            LocalDateTime.now().format(
                                    DateTimeFormatter.ofPattern(
                                            "HH:mm:ss"
                                    )
                            );

                    String fullMessage =
                            username + " [" + timestamp + "]: " + message;

                    String encrypted =
                            encrypt(fullMessage, secretKey);

                    output.println(encrypted);

                    System.out.println("[Encrypted message sent]");
                }

                closeConnection();

            } catch (ConnectException e) {

                System.out.println(
                        "Server unavailable. Start the server first."
                );

            } catch (Exception e) {

                System.out.println("Client error: " + e.getMessage());
            }
        }

        // Receive and decrypt incoming messages
        private void receiveMessages() {

            try {

                String encryptedMessage;

                while (running &&
                       (encryptedMessage = input.readLine()) != null) {

                    try {

                        String original =
                                decrypt(encryptedMessage, secretKey);

                        System.out.println(
                                "\n\n[NEW MESSAGE]\n" + original
                        );

                        System.out.print("Message: ");

                    } catch (Exception e) {

                        System.out.println(
                                "\nMessage authentication failed."
                        );
                    }
                }

            } catch (IOException e) {

                if (running) {
                    System.out.println("\nConnection closed.");
                }
            }
        }

        private void closeConnection() {

            running = false;

            try {

                if (socket != null) {
                    socket.close();
                }

                System.out.println("\nDisconnected securely.");

            } catch (IOException e) {

                System.out.println("Closing connection failed.");
            }
        }
    }

    // Main application
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("\n");
        System.out.println("====================================");
        System.out.println("  CRYPTOGRAPHIC CHAT APPLICATION");
        System.out.println("====================================");

        System.out.println("1. Start Chat Server");
        System.out.println("2. Start Chat Client");
        System.out.println("3. Exit");

        System.out.print("\nSelect option: ");

        String choice = scanner.nextLine();

        CryptographicChat application =
                new CryptographicChat();

        switch (choice) {

            case "1":

                ChatServer server = new ChatServer();
                server.start();

                break;

            case "2":

                ChatClient client = new ChatClient();
                client.start();

                break;

            case "3":

                System.out.println("Application closed.");
                break;

            default:

                System.out.println("Invalid option.");
        }
    }
}
