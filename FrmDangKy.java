package ui;

import DaoDat.TaiKhoanDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import model.TaiKhoan;

public class FrmDangKy extends JDialog {

    private final TaiKhoanDao dao = new TaiKhoanDao();
    private final JTextField txtHoTen = new JTextField(18);
    private final JTextField txtUser = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);
    private final JPasswordField txtPass2 = new JPasswordField(18);

    public FrmDangKy(JFrame owner) {
        super(owner, "Đăng ký tài khoản", true);
        setSize(440, 470);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 16));
        root.setBackground(UiTheme.MAU_NEN);
        root.setBorder(BorderFactory.createEmptyBorder(20, 36, 20, 36));

        root.add(UiTheme.tieuDe("ĐĂNG KÝ"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(8, 1, 0, 4));
        form.setOpaque(false);
        form.add(new JLabel("Họ tên:"));
        form.add(txtHoTen);
        form.add(new JLabel("Tên đăng nhập:"));
        form.add(txtUser);
        form.add(new JLabel("Mật khẩu (ít nhất 6 ký tự):"));
        form.add(txtPass);
        form.add(new JLabel("Nhập lại mật khẩu:"));
        form.add(txtPass2);
        JPanel gom = new JPanel(new BorderLayout());
        gom.setOpaque(false);
        gom.add(form, BorderLayout.NORTH);
        root.add(gom, BorderLayout.CENTER);

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        nut.setOpaque(false);
        JButton btnDangKy = UiTheme.nut("Đăng ký");
        JButton btnHuy = UiTheme.nut("Huỷ");
        btnDangKy.addActionListener(e -> dangKy());
        btnHuy.addActionListener(e -> dispose());
        nut.add(btnDangKy);
        nut.add(btnHuy);
        root.add(nut, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnDangKy);
    }

    private void dangKy() {
        String hoTen = txtHoTen.getText().trim();
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        String pass2 = new String(txtPass2.getPassword());

        if (hoTen.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }
        if (pass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu phải có ít nhất 6 ký tự!");
            return;
        }
        if (!pass.equals(pass2)) {
            JOptionPane.showMessageDialog(this, "Hai mật khẩu không khớp!");
            return;
        }
        if (dao.tonTai(user)) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!");
            return;
        }
        if (dao.them(new TaiKhoan(user, pass, hoTen, "Nhân viên"))) {
            JOptionPane.showMessageDialog(this, "Đăng ký thành công! Bạn có thể đăng nhập ngay.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Đăng ký thất bại!");
        }
    }
}
