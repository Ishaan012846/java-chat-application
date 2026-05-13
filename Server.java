import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.*;

public class Server implements ActionListener {

    JTextField tex1;
    static JPanel ta1; // FIX: Made static to be accessible from the static main thread
    static Box vertical = Box.createVerticalBox();
    static JFrame f = new JFrame();
    static DataOutputStream dout;
    static boolean isConnected = false;
    // FIX: Declare ServerSocket as a static member to ensure thread access
    static ServerSocket skt = null;

    Server() {
        try {
            // Use BorderLayout for the main JFrame to manage components more effectively on resize
            f.setLayout(new BorderLayout());

            JPanel p1 = new JPanel();
            p1.setBackground(new Color(0, 0, 0));
            // p1 will now use the North region of the BorderLayout, set preferred height
            p1.setPreferredSize(new Dimension(650, 170));
            p1.setLayout(null);
            f.add(p1, BorderLayout.NORTH);

            // TRY-CATCH #1: Image Loading
            try {
                ImageIcon i1 = new ImageIcon("C:/Users/G15/Desktop/Chat Application/icons/profilee.jpg");

                // Check if image loaded successfully
                if (i1.getIconWidth() <= 0) {
                    System.out.println("Warning: Back icon not found, using text placeholder");
                    JLabel back = new JLabel("←");
                    back.setFont(new Font("SAN_SERIF", Font.BOLD, 40));
                    back.setForeground(Color.WHITE);
                    back.setBounds(5, 45, 50, 50);
                    p1.add(back);
                    back.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            cleanup();
                            System.exit(0);
                        }
                    });
                } else {
                    Image i2 = i1.getImage().getScaledInstance(50, 50, Image.SCALE_DEFAULT);
                    ImageIcon i3 = new ImageIcon(i2);
                    JLabel back = new JLabel(i3);
                    back.setBounds(5, 45, 50, 50);
                    p1.add(back);
                    back.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            cleanup();
                            System.exit(0);
                        }
                    });
                }
            } catch (Exception e) {
                System.out.println("Error loading back icon: " + e.getMessage());
                // Create text fallback
                JLabel back = new JLabel("←");
                back.setFont(new Font("SAN_SERIF", Font.BOLD, 40));
                back.setForeground(Color.WHITE);
                back.setBounds(5, 45, 50, 50);
                p1.add(back);
                back.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        cleanup();
                        System.exit(0);
                    }
                });
            }

            // TRY-CATCH #2: Profile Image Loading
            try {
                ImageIcon i4 = new ImageIcon("C:/Users/G15/Desktop/Chat Application/icons/profile.jpg");

                if (i4.getIconWidth() > 0) {
                    Image i5 = i4.getImage().getScaledInstance(80, 80, Image.SCALE_DEFAULT);
                    ImageIcon i6 = new ImageIcon(i5);
                    JLabel profile = new JLabel(i6);
                    profile.setBounds(265, 3, 100, 100);
                    p1.add(profile);
                } else {
                    System.out.println("Warning: Profile image not found");
                    // Create colored circle as placeholder
                    JPanel placeholder = new JPanel();
                    placeholder.setBackground(Color.WHITE);
                    placeholder.setBounds(265, 3, 80, 80);
                    p1.add(placeholder);
                }
            } catch (Exception e) {
                System.out.println("Error loading profile image: " + e.getMessage());
                JPanel placeholder = new JPanel();
                placeholder.setBackground(Color.WHITE);
                placeholder.setBounds(265, 3, 80, 80);
                p1.add(placeholder);
            }

            JLabel name = new JLabel("DIT");
            name.setBounds(282, 60, 100, 110);
            name.setForeground(Color.white);
            name.setFont(new Font("SAN_SERIF", Font.BOLD, 22));
            p1.add(name);

            // --- Chat Display Area (Center) ---
            ta1 = new JPanel(new BorderLayout());
            ta1.setBackground(Color.PINK);
            // Add vertical box to a panel that is in a JScrollPane
            JPanel chatPanel = new JPanel(new BorderLayout());
            chatPanel.setBackground(Color.PINK);
            chatPanel.add(vertical, BorderLayout.PAGE_START);

            // Use JScrollPane for the main chat area to allow scrolling and resizing
            JScrollPane scrollPane = new JScrollPane(chatPanel);
            scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getVerticalScrollBar().setUnitIncrement(16); // Smoother scrolling

            ta1.add(scrollPane, BorderLayout.CENTER);
            f.add(ta1, BorderLayout.CENTER);


            JPanel inputPanel = new JPanel();
            inputPanel.setLayout(new BorderLayout(5, 0)); // 5px gap between text and button
            inputPanel.setPreferredSize(new Dimension(650, 80));

            tex1 = new JTextField();
            tex1.setFont(new Font("SAN_SERIF", Font.PLAIN, 32));
            inputPanel.add(tex1, BorderLayout.CENTER);

            JButton send = new JButton("Send");
            send.setFont(new Font("SAN_SERIF", Font.BOLD, 25));
            send.setBackground(new Color(7, 94, 84));
            send.setForeground(Color.WHITE);
            send.addActionListener(this);
            send.setPreferredSize(new Dimension(100, 80)); // Fixed width for send button
            inputPanel.add(send, BorderLayout.EAST);

            // Add padding to the input panel
            inputPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
            f.add(inputPanel, BorderLayout.SOUTH);

            // --- Frame Configuration for Resizing and Centering ---
            f.setSize(650, 700); // Set a reasonable initial size
            f.setResizable(true);
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int screen_width = screenSize.width;
            int x_position = screen_width - 650;
            f.setLocation(x_position, 50);

            f.getContentPane().setBackground(Color.white);
            f.setUndecorated(true);
            f.setVisible(true);

        } catch (Exception e) {
            // TRY-CATCH #3: GUI Initialization
            System.err.println("CRITICAL: Failed to initialize GUI");
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Failed to start server GUI: " + e.getMessage(),
                    "Initialization Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    // TRY-CATCH #4: Sending Messages
    public void actionPerformed(ActionEvent ae) {
        String sent_text = "";
        try {
            sent_text = tex1.getText().trim();

            // Validate message
            if (sent_text.isEmpty()) {
                JOptionPane.showMessageDialog(f,
                        "Please enter a message!",
                        "Empty Message",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Check connection
            if (!isConnected || dout == null) {
                JOptionPane.showMessageDialog(f,
                        "No client connected! Please wait for a client to connect.",
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Send message
                dout.writeUTF(sent_text);
                dout.flush(); // Ensure message is sent immediately

                // Display message in GUI
                JPanel p2 = formatLabel(sent_text);
                JPanel right = new JPanel(new BorderLayout());
                right.setBackground(Color.PINK);
                right.add(p2, BorderLayout.LINE_END);
                vertical.add(right);
                vertical.add(Box.createVerticalStrut(15));

                tex1.setText("");
                f.revalidate();
                f.repaint();

                // Scroll to the bottom after sending a message
                SwingUtilities.invokeLater(() -> {
                    // ta1 is static here
                    JScrollPane scrollPane = (JScrollPane) ta1.getComponent(0);
                    JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
                    verticalScrollBar.setValue(verticalScrollBar.getMaximum());
                });

            } catch (IOException e) {
                // Network error while sending
                System.err.println("Failed to send message: " + e.getMessage());
                isConnected = false;
                JOptionPane.showMessageDialog(f,
                        "Failed to send message. Client may have disconnected.\n" +
                                "Error: " + e.getMessage(),
                        "Send Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            // Catch any other unexpected errors
            System.err.println("Unexpected error in actionPerformed: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(f,
                    "An unexpected error occurred: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static JPanel formatLabel(String out) {
        try {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

            // Escape HTML special characters to prevent injection
            String safeText = out.replace("<", "&lt;").replace(">", "&gt;");

            // Reduced width to ensure proper wrapping in a resizable window
            JLabel output = new JLabel("<html><p style=\"width:250px\">" + safeText + "</p></html>");
            output.setFont(new Font("Tahoma", Font.PLAIN, 30));
            output.setBackground(Color.yellow);
            output.setOpaque(true);
            output.setBorder(new EmptyBorder(15, 15, 15, 50));
            panel.add(output);
            return panel;

        } catch (Exception e) {
            System.err.println("Error formatting label: " + e.getMessage());
            // Return simple panel as fallback
            JPanel errorPanel = new JPanel();
            JLabel errorLabel = new JLabel("Error displaying message");
            errorPanel.add(errorLabel);
            return errorPanel;
        }
    }

    // TRY-CATCH #5: Network Operations (NOW IN A NEW THREAD)
    public static void main(String[] args) {
        System.out.println("=== Server Starting ===");

        // Create GUI on the EDT
        Server serverInstance = new Server();

        // skt is now a static field, no local declaration needed.

        // TRY-CATCH #6: Server Socket Creation
        try {
            skt = new ServerSocket(6001); // Initialize static skt
            System.out.println("Server started successfully on port 6001");
            System.out.println("Waiting for client connection...");
        } catch (BindException e) {
            System.err.println("ERROR: Port 6001 is already in use!");
            System.err.println("Please close other instances or use a different port.");
            JOptionPane.showMessageDialog(null,
                    "Port 6001 is already in use!\nAnother server may be running.",
                    "Port Conflict",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("ERROR: Failed to create server socket");
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Failed to start server on port 6001: " + e.getMessage(),
                    "Server Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // START THREAD FOR CLIENT CONNECTION AND MESSAGE READING
        new Thread(() -> {
            Socket clientSocket = null;
            try {
                // Main server loop
                while (true) {
                    try {
                        // TRY-CATCH #7: Accepting Client Connection (BLOCKING)
                        System.out.println("\nWaiting for client...");
                        clientSocket = skt.accept(); // skt is static, safe to access
                        isConnected = true;

                        InetAddress clientAddress = clientSocket.getInetAddress();
                        System.out.println("✓ Client connected from: " + clientAddress.getHostAddress());

                        JOptionPane.showMessageDialog(f,
                                "Client connected from: " + clientAddress.getHostAddress(),
                                "Client Connected",
                                JOptionPane.INFORMATION_MESSAGE);

                        // TRY-CATCH #8: Stream Creation
                        DataInputStream din = null;
                        try {
                            din = new DataInputStream(clientSocket.getInputStream());
                            dout = new DataOutputStream(clientSocket.getOutputStream());
                        } catch (IOException e) {
                            System.err.println("ERROR: Failed to create data streams");
                            e.printStackTrace();
                            continue;
                        }

                        // FIX #1: Make din effectively final
                        final DataInputStream currentDin = din;

                        // TRY-CATCH #9: Message Reading Loop (BLOCKING)
                        while (isConnected) {
                            try {
                                String msg = currentDin.readUTF();
                                System.out.println("Received: " + msg);

                                // FIX #2: Make msg effectively final for the lambda
                                final String finalMsg = msg;

                                // Display received message on the Event Dispatch Thread
                                SwingUtilities.invokeLater(() -> {
                                    JPanel panel = formatLabel(finalMsg);
                                    JPanel left = new JPanel(new BorderLayout());
                                    left.setBackground(Color.PINK);
                                    left.add(panel, BorderLayout.LINE_START);
                                    vertical.add(left);
                                    vertical.add(Box.createVerticalStrut(15));
                                    f.revalidate();
                                    f.repaint();

                                    // Scroll to the bottom after receiving a message
                                    // ta1 is static here
                                    JScrollPane scrollPane = (JScrollPane) ta1.getComponent(0);
                                    JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
                                    verticalScrollBar.setValue(verticalScrollBar.getMaximum());
                                });

                            } catch (EOFException e) {
                                System.out.println("Client disconnected (EOF)");
                                isConnected = false;
                                break;
                            } catch (IOException e) {
                                System.err.println("Connection lost: " + e.getMessage());
                                isConnected = false;
                                break;
                            }
                        }

                    } catch (IOException e) {
                        System.err.println("Error accepting client connection: " + e.getMessage());
                        e.printStackTrace();

                    } finally {
                        // TRY-CATCH #10: Cleanup Resources
                        System.out.println("\nCleaning up client connection...");
                        isConnected = false;

                        try {
                            if (clientSocket != null && !clientSocket.isClosed()) {
                                clientSocket.close();
                                System.out.println("Client socket closed");
                            }
                        } catch (IOException e) {
                            System.err.println("Error closing client socket: " + e.getMessage());
                        }
                        System.out.println("Ready for new client connection...\n");
                    }
                }
            } catch (Exception e) {
                System.err.println("CRITICAL SERVER ERROR: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Critical server error: " + e.getMessage(),
                        "Server Crashed",
                        JOptionPane.ERROR_MESSAGE);
            } finally {
                // Final cleanup
                cleanup();
            }
        }).start();
    }

    // TRY-CATCH #11: Cleanup Method
    private static void cleanup() {
        System.out.println("Performing final cleanup...");
        try {
            if (dout != null) {
                dout.close();
                System.out.println("Output stream closed");
            }
        } catch (IOException e) {
            System.err.println("Error closing output stream: " + e.getMessage());
        }
    }
}