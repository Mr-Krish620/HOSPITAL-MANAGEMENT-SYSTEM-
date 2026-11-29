package Dashboard;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.hospital.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import com.hospital.gui.PatientManagement;
import com.hospital.gui.DoctorManagement;
import com.hospital.gui.AppointmentManagement;
import com.hospital.gui.BillingManagement;



/**
 *
 * @author ASUS
 */
public class Dashboard extends javax.swing.JFrame {
    
   private static final java.util.logging.Logger logger =
        java.util.logging.Logger.getLogger(Dashboard.class.getName());
    /**
     * Creates new form java
     */
public Dashboard() {
    initComponents();
    buildDashboard();
       testDashboardDatabase();
}
 private void testDashboardDatabase() {

    try {
        Connection con = DBConnection.getConnection();

        if (con != null) {
            System.out.println("Dashboard connected to MySQL!");

            con.close();
        }

    } catch (Exception e) {
        System.out.println("Dashboard database error!");
        e.printStackTrace();
    }
}   
private void buildDashboard() {

    setTitle("Hospital Management System");
    setSize(1100, 700);
    setMinimumSize(new Dimension(900, 600));
    setLocationRelativeTo(null);
    setLayout(new BorderLayout());

    // Main colors
    Color navy = new Color(23, 43, 77);
    Color background = new Color(242, 245, 250);
    Color blue = new Color(52, 120, 246);

    // Sidebar
    JPanel sidebar = new JPanel();
    sidebar.setBackground(navy);
    sidebar.setPreferredSize(new Dimension(230, 700));
    sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
    sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

    JLabel logo = new JLabel("  HOSPITAL");
    logo.setForeground(Color.WHITE);
    logo.setFont(new Font("Arial", Font.BOLD, 24));
    logo.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel subtitle = new JLabel("  MANAGEMENT SYSTEM");
    subtitle.setForeground(new Color(190, 205, 225));
    subtitle.setFont(new Font("Arial", Font.PLAIN, 11));
    subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

    sidebar.add(logo);
    sidebar.add(subtitle);
    sidebar.add(Box.createVerticalStrut(45));

    addMenuButton(sidebar, "Dashboard", true);
    addMenuButton(sidebar, "Patients", false);
    addMenuButton(sidebar, "Doctors", false);
    addMenuButton(sidebar, "Appointments", false);
    addMenuButton(sidebar, "Billing", false);

    sidebar.add(Box.createVerticalGlue());
    addMenuButton(sidebar, "Exit", false);

    // Main content
    JPanel content = new JPanel(new BorderLayout(20, 20));
    content.setBackground(background);
    content.setBorder(new EmptyBorder(30, 30, 30, 30));

    // Header
    JPanel header = new JPanel(new BorderLayout());
    header.setOpaque(false);

    JLabel heading = new JLabel("Dashboard");
    heading.setFont(new Font("Arial", Font.BOLD, 30));
    heading.setForeground(navy);

    JLabel welcome = new JLabel("Welcome to Hospital Management System");
    welcome.setFont(new Font("Arial", Font.PLAIN, 15));
    welcome.setForeground(Color.GRAY);

    JPanel headingPanel = new JPanel();
    headingPanel.setOpaque(false);
    headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
    headingPanel.add(heading);
    headingPanel.add(Box.createVerticalStrut(8));
    headingPanel.add(welcome);

    header.add(headingPanel, BorderLayout.WEST);
    content.add(header, BorderLayout.NORTH);

    // Statistics cards
    JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
    cards.setOpaque(false);

    cards.add(createCard("TOTAL PATIENTS", "Patients", new Color(52, 120, 246)));
    cards.add(createCard("TOTAL DOCTORS", "Doctors", new Color(30, 160, 110)));
    cards.add(createCard("APPOINTMENTS", "Appointments", new Color(145, 90, 210)));
    cards.add(createCard("BILLING", "Billing", new Color(230, 150, 40)));

    content.add(cards, BorderLayout.CENTER);

    JLabel footer = new JLabel(
        "Hospital Management System | Java Swing + MySQL"
    );
    footer.setForeground(Color.GRAY);
    footer.setHorizontalAlignment(SwingConstants.CENTER);
    content.add(footer, BorderLayout.SOUTH);

    add(sidebar, BorderLayout.WEST);
    add(content, BorderLayout.CENTER);
}

// Sidebar menu buttons
private void addMenuButton(JPanel sidebar, String name, boolean selected) {

    JButton button = new JButton(name);
    button.setMaximumSize(new Dimension(200, 45));
    button.setPreferredSize(new Dimension(200, 45));
    button.setAlignmentX(Component.LEFT_ALIGNMENT);
    button.setFont(new Font("Arial", Font.BOLD, 14));
    button.setForeground(Color.WHITE);
    button.setBackground(selected ? new Color(52, 120, 246) :
                         new Color(23, 43, 77));
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setHorizontalAlignment(SwingConstants.LEFT);
    button.setBorder(new EmptyBorder(10, 15, 10, 10));
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));

    button.addActionListener(e -> {
        if (name.equals("Exit")) {
            int answer = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to exit?",
                "Exit", JOptionPane.YES_NO_OPTION
            );
            if (answer == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
                } else if (name.equals("Patients")) {
            new PatientManagement().setVisible(true);

        } else if (name.equals("Doctors")) {
            new DoctorManagement().setVisible(true);

        } else if (name.equals("Appointments")) {
            new AppointmentManagement().setVisible(true);

        } else if (name.equals("Billing")) {
            new BillingManagement().setVisible(true);
        }
    });

    sidebar.add(button);
    sidebar.add(Box.createVerticalStrut(12));
}

// Dashboard statistic card

private JPanel createCard(String title, String description, Color accent) {

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(225, 230, 238)),
        new EmptyBorder(25, 25, 25, 25)
    ));

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
    titleLabel.setForeground(Color.GRAY);

    JLabel number = new JLabel("Loading...");
    number.setFont(new Font("Arial", Font.BOLD, 38));
    number.setForeground(accent);

    JLabel detail = new JLabel(description);
    detail.setFont(new Font("Arial", Font.PLAIN, 14));
    detail.setForeground(Color.DARK_GRAY);

    // Fetch actual count from MySQL
    String tableName = "";

    switch (description) {
        case "Patients":
            tableName = "patients";
            break;
        case "Doctors":
            tableName = "doctors";
            break;
        case "Appointments":
            tableName = "appointments";
            break;
        case "Billing":
            tableName = "bills";
            break;
    }

    try (Connection con = DBConnection.getConnection();
         Statement stmt = con.createStatement();
         ResultSet rs = stmt.executeQuery(
             "SELECT COUNT(*) FROM " + tableName
         )) {

        if (rs.next()) {
            number.setText(String.valueOf(rs.getInt(1)));
        }

    } catch (Exception e) {
        number.setText("Error");
        e.printStackTrace();
    }

    card.add(titleLabel);
    card.add(Box.createVerticalStrut(20));
    card.add(number);
    card.add(Box.createVerticalStrut(10));
    card.add(detail);

    return card;
}
/**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
  java.awt.EventQueue.invokeLater(() -> new Dashboard().setVisible(true));
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
