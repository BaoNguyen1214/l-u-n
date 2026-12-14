package ui;

import DaoDat.ThongKeDao;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import model.Diem;

public class FrmThongKe extends JFrame {

    private final ThongKeDao dao = new ThongKeDao();

    private final JLabel lblSV = giaTri();
    private final JLabel lblLop = giaTri();
    private final JLabel lblKhoa = giaTri();
    private final JLabel lblMon = giaTri();
    private final JLabel lblPhaiThu = giaTri();
    private final JLabel lblDaThu = giaTri();
    private final JLabel lblConNo = giaTri();

    private final DefaultTableModel modelLop = new DefaultTableModel(
            new String[]{"Mã lớp", "Tên lớp", "Khoa", "Số sinh viên"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modelDiem = new DefaultTableModel(
            new String[]{"Hạng", "Mã SV", "Họ tên", "Lớp", "Số môn", "Điểm TB (theo tín chỉ)", "Xếp loại"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public FrmThongKe() {
        setTitle("Thống kê");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(860, 560);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Tổng quan", taoTabTongQuan());
        tabs.addTab("Sinh viên theo lớp", new JScrollPane(new JTable(modelLop)));
        tabs.addTab("Điểm trung bình", new JScrollPane(new JTable(modelDiem)));

        JPanel chan = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        chan.setBackground(UiTheme.MAU_NEN);
        JButton btnLamMoi = UiTheme.nut("Làm mới số liệu");
        btnLamMoi.addActionListener(e -> taiDuLieu());
        chan.add(btnLamMoi);

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(chan, BorderLayout.SOUTH);

        taiDuLieu();
    }

    // ---------- Giao diện ----------
    private static JLabel giaTri() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 26));
        l.setForeground(UiTheme.MAU_CHINH);
        return l;
    }

    private JPanel taoThe(String tieuDe, JLabel giaTriLabel) {
        JPanel the = new JPanel(new BorderLayout(0, 8));
        the.setBackground(Color.WHITE);
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 228)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        JLabel lblTieuDe = new JLabel(tieuDe, SwingConstants.CENTER);
        lblTieuDe.setFont(UiTheme.FONT_DAM);
        the.add(lblTieuDe, BorderLayout.NORTH);
        the.add(giaTriLabel, BorderLayout.CENTER);
        return the;
    }

    private JPanel taoTabTongQuan() {
        JPanel hangTren = new JPanel(new GridLayout(1, 4, 16, 16));
        hangTren.setOpaque(false);
        hangTren.add(taoThe("Sinh viên", lblSV));
        hangTren.add(taoThe("Lớp", lblLop));
        hangTren.add(taoThe("Khoa", lblKhoa));
        hangTren.add(taoThe("Môn học", lblMon));

        JPanel hangDuoi = new JPanel(new GridLayout(1, 3, 16, 16));
        hangDuoi.setOpaque(false);
        hangDuoi.add(taoThe("Học phí phải thu (đ)", lblPhaiThu));
        hangDuoi.add(taoThe("Học phí đã thu (đ)", lblDaThu));
        hangDuoi.add(taoThe("Học phí còn nợ (đ)", lblConNo));

        JPanel pnl = new JPanel(new GridLayout(2, 1, 16, 16));
        pnl.setBackground(UiTheme.MAU_NEN);
        pnl.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        pnl.add(hangTren);
        pnl.add(hangDuoi);
        return pnl;
    }

    // ---------- Dữ liệu ----------
    private String tien(long v) {
        return String.format("%,d", v);
    }

    private void taiDuLieu() {
        lblSV.setText(String.valueOf(dao.dem("SinhVien")));
        lblLop.setText(String.valueOf(dao.dem("Lop")));
        lblKhoa.setText(String.valueOf(dao.dem("Khoa")));
        lblMon.setText(String.valueOf(dao.dem("MonHoc")));

        long[] hp = dao.tongHocPhi();
        lblPhaiThu.setText(tien(hp[0]));
        lblDaThu.setText(tien(hp[1]));
        lblConNo.setText(tien(hp[0] - hp[1]));

        modelLop.setRowCount(0);
        for (Object[] dong : dao.soSinhVienTheoLop()) {
            modelLop.addRow(dong);
        }

        modelDiem.setRowCount(0);
        List<Object[]> ds = dao.diemTrungBinh();
        int hang = 1;
        for (Object[] d : ds) {
            double dtb = (Double) d[4];
            modelDiem.addRow(new Object[]{
                hang++, d[0], d[1], d[2], d[3],
                String.format("%.2f", dtb), Diem.xepLoai(dtb)
            });
        }
    }
}
