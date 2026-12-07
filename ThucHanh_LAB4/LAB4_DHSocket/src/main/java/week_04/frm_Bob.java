package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.KeyPair;
import java.security.PublicKey;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Bài 4.1 (B): Form Bob - Trao đổi khóa Diffie-Hellman (dùng cùng p, g của Alice).
 */
public class frm_Bob extends JFrame {

    // TODO (Bước 5.2 - Dán khai báo 3 thuộc tính myKeys, peerKey, secret vào đây)

    private final JButton btn_generate = SwingUiHelper.button("Bob's Key Generate", new Dimension(200, 30));
    private final JTextArea txt_mykey = SwingUiHelper.textArea(2, false);
    private final JButton btn_display = SwingUiHelper.button("Alice's Key Display", new Dimension(200, 30));
    private final JTextArea txt_peerkey = SwingUiHelper.textArea(2, false);
    private final JButton btn_secret = SwingUiHelper.button("Make Secret Key", new Dimension(200, 30));
    private final JTextArea txt_secret = SwingUiHelper.textArea(2, false);
    private final JTextField txt_fingerprint = SwingUiHelper.textField("", 20);
    private final JButton btn_encryptkey = SwingUiHelper.button("Encrypt Secret Key", new Dimension(200, 30));
    private final JTextField txt_deskey = SwingUiHelper.textField("", 20);
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Sẵn sàng.");

    public frm_Bob() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Bob - Diffie-Hellman");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txt_fingerprint.setEditable(false);
        txt_deskey.setEditable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        root.add(SwingUiHelper.titleLabel("BOB - TRAO ĐỔI KHÓA DIFFIE-HELLMAN"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 5, 4, 5);
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        JPanel p1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p1.add(btn_generate);
        p1.add(SwingUiHelper.bodyLabel("-> lưu data_lab4\\B.pub"));
        g.gridx = 0; g.gridy = row; g.gridwidth = 2; g.weightx = 1.0;
        center.add(p1, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Bob public key:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp1 = new JScrollPane(txt_mykey);
        sp1.setPreferredSize(new Dimension(560, 48));
        center.add(sp1, g);

        JPanel p2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p2.add(btn_display);
        p2.add(SwingUiHelper.bodyLabel("<- đọc data_lab4\\A.pub"));
        g.gridx = 0; g.gridy = ++row; g.gridwidth = 2; g.weightx = 1.0;
        center.add(p2, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Alice public key:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp2 = new JScrollPane(txt_peerkey);
        sp2.setPreferredSize(new Dimension(560, 48));
        center.add(sp2, g);

        JPanel p3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p3.add(btn_secret);
        g.gridx = 0; g.gridy = ++row; g.gridwidth = 2; g.weightx = 1.0;
        center.add(p3, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Shared secret:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp3 = new JScrollPane(txt_secret);
        sp3.setPreferredSize(new Dimension(560, 48));
        center.add(sp3, g);

        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Vân tay SHA-256:"), g);
        JPanel pFp = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pFp.add(txt_fingerprint);
        pFp.add(SwingUiHelper.bodyLabel("(so sánh với form bên kia: phải giống nhau)"));
        g.gridx = 1; g.weightx = 1.0;
        center.add(pFp, g);

        JPanel p4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p4.add(btn_encryptkey);
        p4.add(SwingUiHelper.bodyLabel("-> tạo khóa DES, lưu data_lab4\\B.txt"));
        g.gridx = 0; g.gridy = ++row; g.gridwidth = 2; g.weightx = 1.0;
        center.add(p4, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = ++row; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Khóa DES (HEX):"), g);
        JPanel pDes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pDes.add(txt_deskey);
        g.gridx = 1; g.weightx = 1.0;
        center.add(pDes, g);

        root.add(center, BorderLayout.CENTER);
        lbl_status.setPreferredSize(new Dimension(660, 36));
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_generate.addActionListener(e -> btn_generateActionPerformed(e));
        btn_display.addActionListener(e -> btn_displayActionPerformed(e));
        btn_secret.addActionListener(e -> btn_secretActionPerformed(e));
        btn_encryptkey.addActionListener(e -> btn_encryptkeyActionPerformed(e));
    }

    private void btn_generateActionPerformed(java.awt.event.ActionEvent evt) {
        // TODO (Bước 5.2 - Dán code nút Bob's Key Generate vào đây)
    }

    private void btn_displayActionPerformed(java.awt.event.ActionEvent evt) {
        // TODO (Bước 5.2 - Dán code nút Alice's Key Display vào đây)
    }

    private void btn_secretActionPerformed(java.awt.event.ActionEvent evt) {
        // TODO (Bước 5.2 - Dán code nút Make Secret Key vào đây)
    }

    private void btn_encryptkeyActionPerformed(java.awt.event.ActionEvent evt) {
        // TODO (Bước 5.2 - Dán code nút Encrypt Secret Key vào đây)
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_Bob::new);
    }
}
