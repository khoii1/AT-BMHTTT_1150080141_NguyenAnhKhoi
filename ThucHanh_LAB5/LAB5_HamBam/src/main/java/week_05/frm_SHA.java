package week_05;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Bài 5.2: Họ hàm băm SHA (SHA-1, SHA-256, SHA-512).
 */
public class frm_SHA extends JFrame {

    private final JTextArea txt_plaintext = SwingUiHelper.textArea(2, true);
    private final JButton btn_sha = SwingUiHelper.button("SHA Hash", new Dimension(130, 30));
    private final JTextArea txt_sha1 = SwingUiHelper.textArea(1, false);
    private final JTextArea txt_sha256 = SwingUiHelper.textArea(2, false);
    private final JTextArea txt_sha512 = SwingUiHelper.textArea(3, false);
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Nhập văn bản rồi bấm SHA Hash.");

    public frm_SHA() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("SHA Hash");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(SwingUiHelper.titleLabel("HỌ HÀM BĂM SHA (SHA-1, SHA-256, SHA-512)"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Plaintext:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp0 = new JScrollPane(txt_plaintext);
        sp0.setPreferredSize(new Dimension(540, 56));
        center.add(sp0, g);

        g.gridx = 1; g.gridy = 1;
        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pBtn.add(btn_sha);
        center.add(pBtn, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("SHA-1:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp1 = new JScrollPane(txt_sha1);
        sp1.setPreferredSize(new Dimension(540, 38));
        center.add(sp1, g);

        g.gridx = 0; g.gridy = 3; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("SHA-256:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp2 = new JScrollPane(txt_sha256);
        sp2.setPreferredSize(new Dimension(540, 44));
        center.add(sp2, g);

        g.gridx = 0; g.gridy = 4; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("SHA-512:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp3 = new JScrollPane(txt_sha512);
        sp3.setPreferredSize(new Dimension(540, 66));
        center.add(sp3, g);

        root.add(center, BorderLayout.CENTER);
        lbl_status.setPreferredSize(new Dimension(620, 34));
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_sha.addActionListener(e -> btn_shaActionPerformed(e));
    }

    private void btn_shaActionPerformed(java.awt.event.ActionEvent evt) {
        String text = txt_plaintext.getText();
        try {
            txt_sha1.setText(SHAUtil.sha1(text));
            txt_sha256.setText(SHAUtil.sha256(text));
            txt_sha512.setText(SHAUtil.sha512(text));
            HistoryDao.tryInsertDigest("SHA-1", "TEXT", null, txt_sha1.getText());
            HistoryDao.tryInsertDigest("SHA-512", "TEXT", null, txt_sha512.getText());
            lbl_status.setText("<html>Độ dài: 40 / 64 / 128 ký tự HEX. "
                    + HistoryDao.tryInsertDigest("SHA-256", "TEXT", null, txt_sha256.getText()) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_SHA::new);
    }
}
