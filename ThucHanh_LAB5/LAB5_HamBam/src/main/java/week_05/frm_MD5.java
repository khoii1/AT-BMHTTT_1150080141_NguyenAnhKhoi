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
import javax.swing.JTextField;

/**
 * Bài 5.1: Hàm băm MD5 (128 bit = 32 ký tự HEX).
 */
public class frm_MD5 extends JFrame {

    private final JTextArea txt_plaintext = SwingUiHelper.textArea(3, true);
    private final JButton btn_md5 = SwingUiHelper.button("MD5 Hash", new Dimension(130, 30));
    private final JTextField txt_hash = SwingUiHelper.textField("", 46);
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Nhập văn bản rồi bấm MD5 Hash.");

    public frm_MD5() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("MD5 Hash");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txt_hash.setEditable(false);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(SwingUiHelper.titleLabel("HÀM BĂM MD5"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Plaintext:"), g);
        g.gridx = 1; g.weightx = 1.0;
        JScrollPane sp = new JScrollPane(txt_plaintext);
        sp.setPreferredSize(new Dimension(520, 72));
        center.add(sp, g);

        g.gridx = 1; g.gridy = 1;
        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pBtn.add(btn_md5);
        pBtn.add(SwingUiHelper.bodyLabel("(kết quả: 128 bit = 32 ký tự HEX)"));
        center.add(pBtn, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("MD5:"), g);
        g.gridx = 1; g.weightx = 1.0;
        center.add(txt_hash, g);

        root.add(center, BorderLayout.CENTER);
        lbl_status.setPreferredSize(new Dimension(600, 34));
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_md5.addActionListener(e -> btn_md5ActionPerformed(e));
    }

    private void btn_md5ActionPerformed(java.awt.event.ActionEvent evt) {
        String text = txt_plaintext.getText();
        try {
            String hash = MD5Util.md5(text);
            txt_hash.setText(hash);
            lbl_status.setText("<html>Độ dài " + hash.length() + " ký tự HEX. "
                    + HistoryDao.tryInsertDigest("MD5", "TEXT", null, hash) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_MD5::new);
    }
}
