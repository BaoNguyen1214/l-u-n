package ui;

import DaoDat.DiemDao;
import DaoDat.MonHocDao;
import DaoDat.SinhVienDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Diem;
import model.MonHoc;
import model.SinhVien;

public class FrmDiem extends JFrame {

    private final DiemDao dao = new DiemDao();
    private final SinhVienDao svDao = new SinhVienDao();
    private final MonHocDao monDao = new MonHocDao();
    private List<Diem> dsHienTai = new ArrayList<>(); // khớp từng dòng của bảng

    private final JComboBox<SinhVien> cboSV = new JComboBox<>();
    private final JComboBox<MonHoc> cboMon = new JComboBox<>();
    private final JTextField txtQT = new JTextField();
    private final JTextField txtThi = new JTextField();
    private final JTextField txtTim = new JTextField(16);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã SV", "Họ tên", "Mã môn", "Tên môn", "Tín chỉ", "Điểm QT",
                "Điểm thi", "Điểm TB", "Xếp loại", "Kết quả"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmDiem() {
        setTitle("Quản lý điểm");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1050, 620);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(UiTheme.MAU_NEN);
        root.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        root.add(taoPanelTren(), BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(taoPanelNut(), BorderLayout.SOUTH);
        setContentPane(root);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chonDong();
            }
        });

        taiDanhSachChon();
        taiBang(dao.layTatCa());
    }

    // ---------- Dựng giao diện ----------
    private JPanel taoPanelTren() {
        JPanel pnl = new JPanel(new BorderLayout(6, 6));
        pnl.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder(
                "Nhập điểm (Điểm TB = 30% quá trình + 70% thi, tự tính)"));
        form.add(new JLabel("Sinh viên:"));
        form.add(cboSV);
        form.add(new JLabel("Môn học:"));
        form.add(cboMon);
        form.add(new JLabel("Điểm quá trình (0-10):"));
        form.add(txtQT);
        form.add(new JLabel("Điểm thi (0-10):"));
        form.add(txtThi);

        JPanel tim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tim.setOpaque(false);
        tim.add(new JLabel("Tìm theo sinh viên hoặc môn:"));
        tim.add(txtTim);
        JButton btnTim = UiTheme.nut("Tìm kiếm");
        JButton btnTheoSV = UiTheme.nut("Xem bảng điểm SV đang chọn");
        JButton btnTatCa = UiTheme.nut("Hiện tất cả");
        btnTim.addActionListener(e -> timKiem());
        btnTheoSV.addActionListener(e -> xemTheoSV());
        btnTatCa.addActionListener(e -> taiBang(dao.layTatCa()));
        tim.add(btnTim);
        tim.add(btnTheoSV);
        tim.add(btnTatCa);

        pnl.add(form, BorderLayout.CENTER);
        pnl.add(tim, BorderLayout.SOUTH);
        return pnl;
    }

    private JPanel taoPanelNut() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        pnl.setOpaque(false);
        JButton btnThem = UiTheme.nut("Thêm");
        JButton btnSua = UiTheme.nut("Sửa");
        JButton btnXoa = UiTheme.nut("Xoá");
        JButton btnLamMoi = UiTheme.nut("Làm mới");
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());
        pnl.add(btnThem);
        pnl.add(btnSua);
        pnl.add(btnXoa);
        pnl.add(btnLamMoi);
        return pnl;
    }

    // ---------- Dữ liệu ----------
    private void taiDanhSachChon() {
        cboSV.removeAllItems();
        for (SinhVien sv : svDao.layTatCa()) {
            cboSV.addItem(sv);
        }
        cboMon.removeAllItems();
        for (MonHoc m : monDao.layTatCa()) {
            cboMon.addItem(m);
        }
    }

    private void taiBang(List<Diem> ds) {
        dsHienTai = ds;
        model.setRowCount(0);
        for (Diem d : ds) {
            model.addRow(new Object[]{
                d.getMaSV(), d.getHoTen(), d.getMaMon(), d.getTenMon(), d.getSoTinChi(),
                d.getDiemQT(), d.getDiemThi(), String.format("%.2f", d.getDiemTB()),
                d.getXepLoai(), d.isDat() ? "Đạt" : "Không đạt"
            });
        }
    }

    private void chonDong() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= dsHienTai.size()) {
            return;
        }
        Diem d = dsHienTai.get(r);
        for (int i = 0; i < cboSV.getItemCount(); i++) {
            if (d.getMaSV().equals(cboSV.getItemAt(i).getMaSV())) {
                cboSV.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cboMon.getItemCount(); i++) {
            if (d.getMaMon().equals(cboMon.getItemAt(i).getMaMon())) {
                cboMon.setSelectedIndex(i);
                break;
            }
        }
        txtQT.setText(String.valueOf(d.getDiemQT()));
        txtThi.setText(String.valueOf(d.getDiemThi()));
        // Khoá sinh viên và môn học khi sửa (vì cặp này là khoá chính)
        cboSV.setEnabled(false);
        cboMon.setEnabled(false);
    }

    private double parseDiem(String s) {
        return Double.parseDouble(s.trim().replace(',', '.'));
    }

    // Đọc điểm từ form, trả về false nếu không hợp lệ (đã báo lỗi)
    private double[] docDiem() {
        double qt;
        double thi;
        try {
            qt = parseDiem(txtQT.getText());
            thi = parseDiem(txtThi.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Điểm phải là số, ví dụ 7.5");
            return null;
        }
        if (qt < 0 || qt > 10 || thi < 0 || thi > 10) {
            JOptionPane.showMessageDialog(this, "Điểm phải nằm trong khoảng từ 0 đến 10!");
            return null;
        }
        return new double[]{qt, thi};
    }

    // ---------- Chức năng ----------
    private void them() {
        SinhVien sv = (SinhVien) cboSV.getSelectedItem();
        MonHoc mon = (MonHoc) cboMon.getSelectedItem();
        if (sv == null || mon == null) {
            JOptionPane.showMessageDialog(this, "Cần có sinh viên và môn học để nhập điểm!");
            return;
        }
        double[] diem = docDiem();
        if (diem == null) {
            return;
        }
        if (dao.tonTai(sv.getMaSV(), mon.getMaMon())) {
            JOptionPane.showMessageDialog(this,
                    "Sinh viên này đã có điểm môn này! Hãy chọn dòng đó trong bảng rồi bấm Sửa.");
            return;
        }
        Diem d = new Diem();
        d.setMaSV(sv.getMaSV());
        d.setMaMon(mon.getMaMon());
        d.setDiemQT(diem[0]);
        d.setDiemThi(diem[1]);
        if (dao.them(d)) {
            JOptionPane.showMessageDialog(this, "Thêm điểm thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại!");
        }
    }

    private void sua() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= dsHienTai.size()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng điểm trong bảng để sửa!");
            return;
        }
        double[] diem = docDiem();
        if (diem == null) {
            return;
        }
        Diem d = new Diem();
        d.setMaSV(dsHienTai.get(r).getMaSV());
        d.setMaMon(dsHienTai.get(r).getMaMon());
        d.setDiemQT(diem[0]);
        d.setDiemThi(diem[1]);
        if (dao.sua(d)) {
            JOptionPane.showMessageDialog(this, "Sửa điểm thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Sửa thất bại!");
        }
    }

    private void xoa() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= dsHienTai.size()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng điểm trong bảng để xoá!");
            return;
        }
        Diem d = dsHienTai.get(r);
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xoá điểm môn " + d.getMaMon() + " của " + d.getMaSV() + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.xoa(d.getMaSV(), d.getMaMon())) {
            JOptionPane.showMessageDialog(this, "Xoá thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Xoá thất bại!");
        }
    }

    private void timKiem() {
        String tuKhoa = txtTim.getText().trim();
        taiBang(tuKhoa.isEmpty() ? dao.layTatCa() : dao.timKiem(tuKhoa));
    }

    private void xemTheoSV() {
        SinhVien sv = (SinhVien) cboSV.getSelectedItem();
        if (sv == null) {
            return;
        }
        taiBang(dao.layTheoSV(sv.getMaSV()));
    }

    private void lamMoi() {
        txtQT.setText("");
        txtThi.setText("");
        txtTim.setText("");
        cboSV.setEnabled(true);
        cboMon.setEnabled(true);
        taiDanhSachChon();
        table.clearSelection();
        taiBang(dao.layTatCa());
    }
}
