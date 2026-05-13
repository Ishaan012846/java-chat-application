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
import java.net.Socket;
import java.net.ConnectException;
import java.net.UnknownHostException;

public class Client implements ActionListener {

    JTextField tex1;
    static JPanel ta1;
    static Box vertical = Box.createVerticalBox();
    static DataOutputStream dout;
    static JFrame f = new JFrame();
    static boolean isConnected = false;

    Client() {
        try {
            // Use BorderLayout for the main JFrame to manage components more effectively on resize
            f.setLayout(new BorderLayout());

            JPanel p1 = new JPanel();
            p1.setBackground(new Color(0, 0, 0));
            // p1 will now use the North region of the BorderLayout, set preferred height
            p1.setPreferredSize(new Dimension(650, 170));
            p1.setLayout(null);
            f.add(p1, BorderLayout.NORTH);

            // TRY-CATCH #1: Back Icon Loading
            try {
                ImageIcon i1 = new ImageIcon("C:/Users/G15/Desktop/Chat Application/icons/back.png");

                if (i1.getIconWidth() > 0) {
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
                } else {
                    System.out.println("Warning: Back icon not found, using text");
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
            } catch (Exception e) {
                System.out.println("Error loading back icon: " + e.getMessage());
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

            // TRY-CATCH #2: Profile Icon Loading
            try {
                ImageIcon i4 = new ImageIcon("C:/Users/G15/Desktop/Chat Application/icons/profilee.jpg");

                if (i4.getIconWidth() > 0) {
                    Image i5 = i4.getImage().getScaledInstance(80, 80, Image.SCALE_DEFAULT);
                    ImageIcon i6 = new ImageIcon(i5);
                    JLabel profile = new JLabel(i6);
                    profile.setBounds(265, 3, 100, 100);
                    p1.add(profile);
                } else {
                    System.out.println("Warning: Profile image not found");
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

            JLabel name = new JLabel("Vedanta");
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

            // --- Input Area (South) ---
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
            f.setResizable(true); // Make the window resizeable
            f.setLocation(0, 50);// left side screen
            f.getContentPane().setBackground(Color.white);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setUndecorated(true);
            f.setVisible(true);

        } catch (Exception e) {
            // TRY-CATCH #3: GUI Initialization
            System.err.println("CRITICAL: Failed to initialize GUI");
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Failed to start client GUI: " + e.getMessage(),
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
                        "Not connected to server! Please restart the application.",
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Send message
                dout.writeUTF(sent_text);
                dout.flush();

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
                    JScrollPane scrollPane = (JScrollPane) ta1.getComponent(0);
                    JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
                    verticalScrollBar.setValue(verticalScrollBar.getMaximum());
                });

            } catch (IOException e) {
                System.err.println("Failed to send message: " + e.getMessage());
                isConnected = false;
                JOptionPane.showMessageDialog(f,
                        "Failed to send message. Connection lost.\n" +
                                "Error: " + e.getMessage(),
                        "Send Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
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

            // Escape HTML special characters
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
            JPanel errorPanel = new JPanel();
            JLabel errorLabel = new JLabel("Error displaying message");
            errorPanel.add(errorLabel);
            return errorPanel;
        }
    }

    // TRY-CATCH #5: Main Method with Connection Handling (Reading in a new thread)
    public static void main(String[] args) {
        System.out.println("=== Client Starting ===");

        // Create GUI on the EDT
        Client clientInstance = new Client();

        Socket s = null;
        DataInputStream din = null;

        // TRY-CATCH #6: Server Connection
        try {
            System.out.println("Attempting to connect to server at 127.0.0.1:6001...");

            try {
                s = new Socket("127.0.0.1", 6001);
                isConnected = true;
                System.out.println("✓ Connected to server successfully!");

                JOptionPane.showMessageDialog(f,
                        "Connected to server!",
                        "Connection Success",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (ConnectException e) {
                System.err.println("ERROR: Could not connect to server");
                System.err.println("Make sure the server is running on port 6001");
                JOptionPane.showMessageDialog(f,
                        "Could not connect to server!\n\n" +
                                "Please make sure:\n" +
                                "1. Server is running\n" +
                                "2. Server is on port 6001\n" +
                                "3. No firewall is blocking the connection",
                        "Connection Failed",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);

            } catch (UnknownHostException e) {
                System.err.println("ERROR: Unknown host 127.0.0.1");
                JOptionPane.showMessageDialog(f,
                        "Invalid server address: 127.0.0.1",
                        "Host Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);

            } catch (IOException e) {
                System.err.println("ERROR: IO Exception while connecting");
                e.printStackTrace();
                JOptionPane.showMessageDialog(f,
                        "Connection error: " + e.getMessage(),
                        "IO Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }

            // TRY-CATCH #7: Stream Creation
            try {
                din = new DataInputStream(s.getInputStream());
                dout = new DataOutputStream(s.getOutputStream());
                System.out.println("Data streams created successfully");

            } catch (IOException e) {
                System.err.println("ERROR: Failed to create data streams");
                e.printStackTrace();
                JOptionPane.showMessageDialog(f,
                        "Failed to setup communication streams",
                        "Stream Error",
                        JOptionPane.ERROR_MESSAGE);
                cleanup();
                System.exit(1);
            }

            // START THREAD FOR MESSAGE READING
            // FIX: Make din effectively final for the reading loop thread
            final DataInputStream finalDin = din;
            new Thread(() -> {
                // TRY-CATCH #8: Message Reading Loop (BLOCKING)
                while (isConnected) {
                    try {
                        String msg = finalDin.readUTF();
                        System.out.println("Received: " + msg);

                        // FIX: Make msg effectively final for the lambda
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
                            JScrollPane scrollPane = (JScrollPane) ta1.getComponent(0);
                            JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
                            verticalScrollBar.setValue(verticalScrollBar.getMaximum());
                        });

                    } catch (EOFException e) {
                        System.out.println("Server disconnected (EOF)");
                        isConnected = false;
                        JOptionPane.showMessageDialog(f,
                                "Server has disconnected",
                                "Connection Lost",
                                JOptionPane.WARNING_MESSAGE);
                        break;

                    } catch (IOException e) {
                        System.err.println("Connection error: " + e.getMessage());
                        isConnected = false;
                        JOptionPane.showMessageDialog(f,
                                "Lost connection to server:\n" + e.getMessage(),
                                "Connection Lost",
                                JOptionPane.ERROR_MESSAGE);
                        break;
                    }
                }

                // TRY-CATCH #9: Cleanup
                cleanup();
                System.out.println("Client shutdown complete");

            }).start();

        } catch (Exception e) {
            System.err.println("CRITICAL CLIENT ERROR: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(f,
                    "Critical error: " + e.getMessage(),
                    "Client Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // TRY-CATCH #10: Cleanup Method
    private static void cleanup() {
        System.out.println("Cleaning up resources...");
        isConnected = false;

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