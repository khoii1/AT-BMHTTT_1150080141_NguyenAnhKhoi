package week_05;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Bài 5.3: Kiểm tra tính toàn vẹn tệp tin bằng SHA-256.
 */
public class frm_FileHash extends JFrame {

    private final JTextField txt_path = SwingUiHelper.textField("", 36);
    private final JButton btn_choose = SwingUiHelper.button("Choose File", new Dimension(115, 30));
    private final JButton btn_hash = SwingUiHelper.button("File Hash", new Dimension(110, 30));
    private final JButton btn_save = SwingUiHelper.button("Save Hash", new Dimension(110, 30));
    private final JButton btn_verify = SwingUiHelper.button("Verify Hash", new Dimension(120, 30));
    private final JTextField txt_hash = SwingUiHelper.textField("", 48);
    private final JLabel lbl_result = new JLabel("");
    private final JLabel lbl_status = SwingUiHelper.bodyLabel("Bấm Choose File để chọn tệp.");

    public frm_FileHash() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private Path selectedFile() {
        if (txt_path.getText().isBlank()) {
            throw new IllegalStateException("Hãy bấm Choose File để chọn tệp.");
        }
        return Path.of(txt_path.getText().trim());
    }

    private void initComponents() {
        setTitle("File Hash - SHA-256");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txt_hash.setEditable(false);
        lbl_result.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lbl_result.setPreferredSize(new Dimension(300, 38));

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        root.add(SwingUiHelper.titleLabel("KIỂM TRA TÍNH TOÀN VẸN TỆP (SHA-256)"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Tệp:"), g);
        JPanel pFile = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pFile.add(txt_path);
        pFile.add(btn_choose);
        g.gridx = 1; g.weightx = 1.0;
        center.add(pFile, g);

        g.gridx = 1; g.gridy = 1;
        JPanel pBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pBtns.add(btn_hash);
        pBtns.add(btn_save);
        pBtns.add(btn_verify);
        center.add(pBtns, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("SHA-256:"), g);
        g.gridx = 1; g.weightx = 1.0;
        center.add(txt_hash, g);

        g.gridx = 0; g.gridy = 3; g.weightx = 0;
        center.add(SwingUiHelper.bodyLabel("Kết quả:"), g);
        g.gridx = 1; g.weightx = 1.0;
        center.add(lbl_result, g);

        root.add(center, BorderLayout.CENTER);
        lbl_status.setPreferredSize(new Dimension(620, 34));
        root.add(lbl_status, BorderLayout.SOUTH);

        setContentPane(root);
        pack();

        btn_choose.addActionListener(e -> btn_chooseActionPerformed(e));
        btn_hash.addActionListener(e -> btn_hashActionPerformed(e));
        btn_save.addActionListener(e -> btn_saveActionPerformed(e));
        btn_verify.addActionListener(e -> btn_verifyActionPerformed(e));
    }

    private void btn_chooseActionPerformed(java.awt.event.ActionEvent evt) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txt_path.setText(chooser.getSelectedFile().getAbsolutePath());
            txt_hash.setText("");
            lbl_result.setText("");
        }
    }

    private void btn_hashActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            Path file = selectedFile();
            String hash = FileHashUtil.sha256(file);
            txt_hash.setText(hash);
            lbl_status.setText("<html>Đã băm tệp " + file.getFileName() + ". "
                    + HistoryDao.tryInsertDigest("SHA-256", "FILE", file.getFileName().toString(), hash) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_saveActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            Path side = FileHashUtil.saveHash(selectedFile());
            lbl_status.setText("<html>Đã lưu " + side + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_verifyActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            boolean ok = FileHashUtil.verify(selectedFile());
            lbl_result.setText(ok ? "MATCH" : "MISMATCH");
            lbl_result.setForeground(ok ? new java.awt.Color(0, 128, 0) : java.awt.Color.RED);
            lbl_status.setText(ok
                    ? "Tệp KHÔNG bị thay đổi so với lúc Save Hash."
                    : "Tệp ĐÃ BỊ THAY ĐỔI so với lúc Save Hash!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_FileHash::new);
    }
}
