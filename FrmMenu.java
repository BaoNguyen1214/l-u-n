package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.TaiKhoan;

public class FrmMenu extends JFrame {

    private final TaiKhoan taiKhoan;

    public FrmMenu(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
        setTitle("Phần mềm quản lý sinh viên");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(940, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(taoTieuDe(), BorderLayout.NORTH);
        add(taoLuoiChucNang(), BorderLayout.CENTER);
        add(taoChanTrang(), BorderLayout.SOUTH);
    }

    private JPanel taoTieuDe() {
        JPanel pnl = new JPanel(new GridLayout(2, 1, 0, 4));
        pnl.setBackground(UiTheme.MAU_CHINH);
        pnl.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel lblTen = new JLabel("PHẦN MỀM QUẢN LÝ SINH VIÊN");
        lblTen.setFont(UiTheme.FONT_TIEU_DE);
        lblTen.setForeground(Color.WHITE);

        JLabel lblChao = new JLabel("Xin chào, " + taiKhoan.getHoTen()
                + " (" + taiKhoan.getVaiTro() + ")");
        lblChao.setForeground(Color.WHITE);

        pnl.add(lblTen);
        pnl.add(lblChao);
        return pnl;
    }

    private JPanel taoLuoiChucNang() {
        JPanel pnl = new JPanel(new GridLayout(2, 4, 16, 16));
        pnl.setBackground(UiTheme.MAU_NEN);
        pnl.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        pnl.add(menuNut("Sinh viên", () -> new FrmSinhVien().setVisible(true)));
        pnl.add(menuNut("Lớp", () -> new FrmLop().setVisible(true)));
        pnl.add(menuNut("Khoa", () -> new FrmKhoa().setVisible(true)));
        pnl.add(menuNut("Môn học", () -> new FrmMonHoc().setVisible(true)));
        pnl.add(menuNut("Điểm", () -> new FrmDiem().setVisible(true)));
        pnl.add(menuNut("Học phí", () -> new FrmHocPhi().setVisible(true)));
        pnl.add(menuNut("Thống kê", () -> new FrmThongKe().setVisible(true)));
        pnl.add(menuNut("Thoát", this::thoat));
        return pnl;
    }

    private JPanel taoChanTrang() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        pnl.setBackground(UiTheme.MAU_NEN);
        JButton btnDangXuat = UiTheme.nut("Đăng xuất");
        btnDangXuat.addActionListener(e -> {
            dispose();
            new FrmLogin().setVisible(true);
        });
        pnl.add(btnDangXuat);
        return pnl;
    }

    private JButton menuNut(String ten, Runnable hanhDong) {
        JButton b = UiTheme.nut(ten);
        b.setFont(new Font("Segoe UI", Font.BOLD, 18));
        b.addActionListener(e -> hanhDong.run());
        return b;
    }

    private void thoat() {
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn thoát chương trình?", "Thoát", JOptionPane.YES_NO_OPTION);
        if (chon == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
