package week_05;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Phần 3: Menu chính LAB 5 - Hàm băm, Chứng chỉ số, BCrypt.
 */
public class frm_Menu extends JFrame {

    private final JButton btn_md5 = SwingUiHelper.button("5.1 MD5", new Dimension(200, 32));
    private final JButton btn_sha = SwingUiHelper.button("5.2 SHA", new Dimension(200, 32));
    private final JButton btn_file = SwingUiHelper.button("5.3 File Hash", new Dimension(200, 32));
    private final JButton btn_ssl = SwingUiHelper.button("5.4 Chứng chỉ X.509", new Dimension(200, 32));
    private final JButton btn_bcrypt = SwingUiHelper.button("5.5 BCrypt", new Dimension(200, 32));
    private final JButton btn_sql = SwingUiHelper.button("Kết nối SQL Server", new Dimension(200, 32));
    private final JButton btn_history = SwingUiHelper.button("Xem lịch sử băm", new Dimension(200, 32));

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 5 - Hàm băm");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 14));
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 6));
        JLabel title = new JLabel("LAB 5 - HÀM BĂM, CHỨNG CHỈ SỐ, BCRYPT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(title);
        header.add(SwingUiHelper.bodyLabel("Chọn bài để mở form tương ứng:"));
        root.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 3, 12, 10));
        grid.add(btn_md5);
        grid.add(btn_sha);
        grid.add(btn_file);
        grid.add(btn_ssl);
        grid.add(btn_bcrypt);
        grid.add(btn_sql);
        grid.add(btn_history);
        grid.add(new JLabel());
        grid.add(new JLabel());
        root.add(grid, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(660, 250));

        btn_md5.addActionListener(e -> new frm_MD5().setVisible(true));
        btn_sha.addActionListener(e -> new frm_SHA().setVisible(true));
        btn_file.addActionListener(e -> new frm_FileHash().setVisible(true));
        btn_ssl.addActionListener(e -> new frm_SSL().setVisible(true));
        btn_bcrypt.addActionListener(e -> new frm_BCrypt().setVisible(true));
        btn_sql.addActionListener(e -> new frm_KetNoiSQL().setVisible(true));
        btn_history.addActionListener(e -> new frm_LichSu().setVisible(true));
    }

    public static void main(String[] args) {
        SwingUiHelper.launch(frm_Menu::new);
    }
}
