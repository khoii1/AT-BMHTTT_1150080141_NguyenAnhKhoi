package week_05;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.cert.X509Certificate;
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
 * Bài 5.4: Tạo chứng chỉ X.509 tự ký (RSA 2048 + SHA256withRSA).
 */
public class frm_SSL extends JFrame {

    private X509Certificate certificate;

    private final JTextField txt_cn = SwingUiHelper.textField("lab5.local", 18);
    private final JTextField txt_o = SwingUiHelper.textField("Truong Dai hoc", 20);
    private final JTextField txt_ou = SwingUiHelper.textField("Khoa CNTT", 18);
    private final JTextField txt_l = SwingUiHelper.textField("Ho Chi Minh", 20);
    private final JTextField txt_st = SwingUiHelper.textField("Ho Chi Minh", 18);
    private final JTextField txt_c = SwingUiHelper.textField("VN", 6);
    private final JButton btn_generate = SwingUiHelper.button("Generate Certificate", new Dimension(180, 30));
    private final JButton btn_save = SwingUiHelper.button("Save Certificate", new Dimension(160, 30));
    private final JTextArea txt_info = SwingUiHelper.textArea(6, false);
    private final JTextArea txt_certificate = SwingUiHelper.textArea(8, false);
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Nhập thông tin rồi bấm Generate Certificate.");

    public frm_SSL() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("X.509 Certificate");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txt_certificate.setLineWrap(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        root.add(SwingUiHelper.titleLabel("CHỨNG CHỈ X.509 TỰ KÝ (RSA 2048 + SHA256withRSA)"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 5, 4, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("CN (tên miền):"), g);
        g.gridx = 1; g.weightx = 0.5; center.add(txt_cn, g);
        g.gridx = 2; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("O (tổ chức):"), g);
        g.gridx = 3; g.weightx = 0.5; center.add(txt_o, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("OU (đơn vị):"), g);
        g.gridx = 1; g.weightx = 0.5; center.add(txt_ou, g);
        g.gridx = 2; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("L (thành phố):"), g);
        g.gridx = 3; g.weightx = 0.5; center.add(txt_l, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("ST (tỉnh):"), g);
        g.gridx = 1; g.weightx = 0.5; center.add(txt_st, g);
        g.gridx = 2; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("C (quốc gia):"), g);
        g.gridx = 3; g.weightx = 0.5; center.add(txt_c, g);

        g.gridx = 1; g.gridy = 3; g.gridwidth = 3;
        JPanel pBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        pBtns.add(btn_generate);
        pBtns.add(btn_save);
        center.add(pBtns, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 4; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("Thông tin:"), g);
        g.gridx = 1; g.gridwidth = 3; g.weightx = 1.0;
        JScrollPane sp1 = new JScrollPane(txt_info);
        sp1.setPreferredSize(new Dimension(560, 115));
        center.add(sp1, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 5; g.weightx = 0; center.add(SwingUiHelper.bodyLabel("PEM:"), g);
        g.gridx = 1; g.gridwidth = 3; g.weightx = 1.0;
        JScrollPane sp2 = new JScrollPane(txt_certificate);
        sp2.setPreferredSize(new Dimension(560, 145));
        center.add(sp2, g);

        root.add(center, BorderLayout.CENTER);
        lbl_status.setPreferredSize(new Dimension(660, 34));
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_generate.addActionListener(e -> btn_generateActionPerformed(e));
        btn_save.addActionListener(e -> btn_saveActionPerformed(e));
    }

    private void btn_generateActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            certificate = SSLUtil.generate(txt_cn.getText(), txt_o.getText(), txt_ou.getText(),
                    txt_l.getText(), txt_st.getText(), txt_c.getText());
            txt_info.setText(SSLUtil.describe(certificate));
            txt_info.setCaretPosition(0);
            txt_certificate.setText(SSLUtil.toPem(certificate));
            txt_certificate.setCaretPosition(0);
            lbl_status.setText("<html>Đã tạo chứng chỉ. " + HistoryDao.tryInsertCertificate(certificate) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không tạo được chứng chỉ: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_saveActionPerformed(java.awt.event.ActionEvent evt) {
        if (certificate == null) {
            JOptionPane.showMessageDialog(this, "Hãy Generate Certificate trước.");
            return;
        }
        String path = FileTextIO.saveString(this, txt_certificate.getText(), "lab5_certificate.pem.txt");
        if (path != null) {
            lbl_status.setText("<html>Đã lưu chứng chỉ PEM: " + path + "</html>");
        }
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_SSL::new);
    }
}
