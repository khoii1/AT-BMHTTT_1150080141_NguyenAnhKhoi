package week_05;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Bài 5.5: Bài tập nâng cao - Băm mật khẩu bằng BCrypt & đăng ký/đăng nhập SQL Server.
 */
public class frm_BCrypt extends JFrame {

    private final JTextField txt_user = SwingUiHelper.textField("sinhvien01", 20);
    private final JPasswordField txt_password = new JPasswordField(20);
    private final JButton btn_hash = SwingUiHelper.button("Hash Password", new Dimension(140, 30));
    private final JButton btn_verify = SwingUiHelper.button("Verify Password", new Dimension(150, 30));
    private final JTextArea txt_hash = SwingUiHelper.textArea(2, true);
    private final JButton btn_register = SwingUiHelper.button("Register SQL", new Dimension(140, 30));
    private final JButton btn_login = SwingUiHelper.button("Login SQL", new Dimension(150, 30));
    private final JLabel lbl_result = new JLabel("");
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Nhập mật khẩu rồi bấm Hash Password.");

    public frm_BCrypt() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("BCrypt Password");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txt_password.setFont(SwingUiHelper.FONT_MONO);
        txt_password.setPreferredSize(new Dimension(txt_password.getPreferredSize().width, 28));
        lbl_result.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl_result.setPreferredSize(new Dimension(380, 36));

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(SwingUiHelper.titleLabel("BĂM MẬT KHẨU BẰNG BCRYPT"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("Username:"), g);
        JPanel pUser = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pUser.add(txt_user);
        g.gridx = 1; g.weightx = 1.0; center.add(pUser, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("Password:"), g);
        JPanel pPass = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pPass.add(txt_password);
        pPass.add(SwingUiHelper.bodyLabel("(ít nhất 8 ký tự)"));
        g.gridx = 1; g.weightx = 1.0; center.add(pPass, g);

        g.gridx = 1; g.gridy = 2;
        JPanel pBtns1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pBtns1.add(btn_hash);
        pBtns1.add(btn_verify);
        center.add(pBtns1, g);

        g.gridx = 0; g.gridy = 3; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("BCrypt hash:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp = new JScrollPane(txt_hash);
        sp.setPreferredSize(new Dimension(520, 50));
        center.add(sp, g);

        g.gridx = 1; g.gridy = 4;
        JPanel pBtns2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pBtns2.add(btn_register);
        pBtns2.add(btn_login);
        center.add(pBtns2, g);

        g.gridx = 0; g.gridy = 5; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("Kết quả:"), g);
        g.gridx = 1; g.weightx = 1.0; center.add(lbl_result, g);

        root.add(center, BorderLayout.CENTER);
        lbl_status.setPreferredSize(new Dimension(620, 34));
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_hash.addActionListener(e -> btn_hashActionPerformed(e));
        btn_verify.addActionListener(e -> btn_verifyActionPerformed(e));
        btn_register.addActionListener(e -> btn_registerActionPerformed(e));
        btn_login.addActionListener(e -> btn_loginActionPerformed(e));
    }

    private void btn_hashActionPerformed(java.awt.event.ActionEvent evt) {
        String password = new String(txt_password.getPassword());
        try {
            long start = System.currentTimeMillis();
            String hash = BCryptUtil.hash(password);
            txt_hash.setText(hash);
            lbl_result.setText("");
            lbl_status.setText("Băm mất " + (System.currentTimeMillis() - start)
                    + " ms. Bấm lại: chuỗi khác (salt mới).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Mật khẩu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_verifyActionPerformed(java.awt.event.ActionEvent evt) {
        String password = new String(txt_password.getPassword());
        try {
            boolean ok = BCryptUtil.verify(password, txt_hash.getText().trim());
            lbl_result.setText(ok ? "ĐÚNG mật khẩu" : "SAI mật khẩu");
            lbl_result.setForeground(ok ? new java.awt.Color(0, 128, 0) : java.awt.Color.RED);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_registerActionPerformed(java.awt.event.ActionEvent evt) {
        String password = new String(txt_password.getPassword());
        try {
            UserDao.register(txt_user.getText(), password);
            lbl_result.setText("");
            lbl_status.setText("Đăng ký thành công (SQL Server chỉ lưu chuỗi BCrypt).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(),
                    "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_loginActionPerformed(java.awt.event.ActionEvent evt) {
        String password = new String(txt_password.getPassword());
        try {
            boolean ok = UserDao.login(txt_user.getText(), password);
            lbl_result.setText(ok ? "ĐĂNG NHẬP THÀNH CÔNG" : "SAI USERNAME/MẬT KHẨU");
            lbl_result.setForeground(ok ? new java.awt.Color(0, 128, 0) : java.awt.Color.RED);
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(),
                    "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_BCrypt::new);
    }
}
