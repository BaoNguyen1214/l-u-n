package ui;

import DaoDat.TaiKhoanDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import model.TaiKhoan;

public class FrmLogin extends JFrame {

    private final TaiKhoanDao dao = new TaiKhoanDao();
    private final JTextField txtUser = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);

    public FrmLogin() {
        setTitle("Đăng nhập - Phần mềm quản lý sinh viên");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 360);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 16));
        root.setBackground(UiTheme.MAU_NEN);
        root.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));

        root.add(UiTheme.tieuDe("ĐĂNG NHẬP"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 1, 0, 6));
        form.setOpaque(false);
        form.add(new JLabel("Tên đăng nhập:"));
        form.add(txtUser);
        form.add(new JLabel("Mật khẩu:"));
        form.add(txtPass);
        JPanel gom = new JPanel(new BorderLayout());
        gom.setOpaque(false);
        gom.add(form, BorderLayout.NORTH);
        root.add(gom, BorderLayout.CENTER);

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        nut.setOpaque(false);
        JButton btnLogin = UiTheme.nut("Đăng nhập");
        JButton btnDangKy = UiTheme.nut("Đăng ký");
        btnLogin.addActionListener(e -> dangNhap());
        btnDangKy.addActionListener(e -> new FrmDangKy(this).setVisible(true));
        nut.add(btnLogin);
        nut.add(btnDangKy);
        root.add(nut, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin); // nhấn Enter = Đăng nhập
    }

    private void dangNhap() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên đăng nhập và mật khẩu!");
            return;
        }
        TaiKhoan tk = dao.dangNhap(user, pass);
        if (tk == null) {
            JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu!");
            txtPass.setText("");
            return;
        }
        dispose();
        new FrmMenu(tk).setVisible(true);
    }
}
