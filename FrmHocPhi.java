package ui;

import DaoDat.HocPhiDao;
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
import model.HocPhi;
import model.SinhVien;

public class FrmHocPhi extends JFrame {

    private final HocPhiDao dao = new HocPhiDao();
    private final SinhVienDao svDao = new SinhVienDao();
    private List<HocPhi> dsHienTai = new ArrayList<>(); // khớp từng dòng của bảng

    private final JComboBox<SinhVien> cboSV = new JComboBox<>();
    private final JComboBox<String> cboHocKy =
            new JComboBox<>(new String[]{"Học kỳ 1", "Học kỳ 2", "Học kỳ hè"});
    private final JTextField txtNamHoc = new JTextField();
    private final JTextField txtPhaiNop = new JTextField();
    private final JTextField txtDaNop = new JTextField("0");
    private final JTextField txtNgayNop = new JTextField();
    private final JTextField txtGhiChu = new JTextField();
    private final JTextField txtNopThem = new JTextField();
    private final JTextField txtTim = new JTextField(16);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã HP", "Mã SV", "Họ tên", "Học kỳ", "Năm học", "Phải nộp",
                "Đã nộp", "Còn nợ", "Trạng thái", "Ngày nộp", "Ghi chú"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmHocPhi() {
        setTitle("Quản lý học phí");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1150, 660);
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

        taiSinhVien();
        taiBang(dao.layTatCa());
    }

    // ---------- Dựng giao diện ----------
    private JPanel taoPanelTren() {
        JPanel pnl = new JPanel(new BorderLayout(6, 6));
        pnl.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder("Thông tin học phí"));
        form.add(new JLabel("Sinh viên:"));
        form.add(cboSV);
        form.add(new JLabel("Học kỳ:"));
        form.add(cboHocKy);
        form.add(new JLabel("Năm học (vd 2026-2027):"));
        form.add(txtNamHoc);
        form.add(new JLabel("Số tiền phải nộp:"));
        form.add(txtPhaiNop);
        form.add(new JLabel("Số tiền đã nộp:"));
        form.add(txtDaNop);
        form.add(new JLabel("Ngày nộp (yyyy-MM-dd):"));
        form.add(txtNgayNop);
        form.add(new JLabel("Ghi chú:"));
        form.add(txtGhiChu);
        form.add(new JLabel("Nộp thêm (dùng nút Ghi nhận):"));
        form.add(txtNopThem);

        JPanel tim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tim.setOpaque(false);
        tim.add(new JLabel("Tìm theo mã SV hoặc họ tên:"));
        tim.add(txtTim);
        JButton btnTim = UiTheme.nut("Tìm kiếm");
        JButton btnConNo = UiTheme.nut("Chỉ hiện còn nợ");
        JButton btnTatCa = UiTheme.nut("Hiện tất cả");
        btnTim.addActionListener(e -> timKiem());
        btnConNo.addActionListener(e -> taiBang(dao.layConNo()));
        btnTatCa.addActionListener(e -> taiBang(dao.layTatCa()));
        tim.add(btnTim);
        tim.add(btnConNo);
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
        JButton btnNop = UiTheme.nut("Ghi nhận nộp tiền");
        JButton btnLamMoi = UiTheme.nut("Làm mới");
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnNop.addActionListener(e -> ghiNhanNop());
        btnLamMoi.addActionListener(e -> lamMoi());
        pnl.add(btnThem);
        pnl.add(btnSua);
        pnl.add(btnXoa);
        pnl.add(btnNop);
        pnl.add(btnLamMoi);
        return pnl;
    }

    // ---------- Dữ liệu ----------
    private void taiSinhVien() {
        cboSV.removeAllItems();
        for (SinhVien sv : svDao.layTatCa()) {
            cboSV.addItem(sv);
        }
    }

    private String tien(long v) {
        return String.format("%,d", v);
    }

    private void taiBang(List<HocPhi> ds) {
        dsHienTai = ds;
        model.setRowCount(0);
        for (HocPhi hp : ds) {
            model.addRow(new Object[]{
                hp.getMaHP(), hp.getMaSV(), hp.getHoTen(), hp.getHocKy(), hp.getNamHoc(),
                tien(hp.getSoTienPhaiNop()), tien(hp.getSoTienDaNop()), tien(hp.getConNo()),
                hp.getTrangThai(),
                hp.getNgayNop() == null ? "" : hp.getNgayNop().toString(),
                hp.getGhiChu() == null ? "" : hp.getGhiChu()
            });
        }
    }

    private void chonDong() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= dsHienTai.size()) {
            return;
        }
        HocPhi hp = dsHienTai.get(r);
        for (int i = 0; i < cboSV.getItemCount(); i++) {
            if (hp.getMaSV().equals(cboSV.getItemAt(i).getMaSV())) {
                cboSV.setSelectedIndex(i);
                break;
            }
        }
        cboHocKy.setSelectedItem(hp.getHocKy());
        txtNamHoc.setText(hp.getNamHoc());
        txtPhaiNop.setText(String.valueOf(hp.getSoTienPhaiNop()));
        txtDaNop.setText(String.valueOf(hp.getSoTienDaNop()));
        txtNgayNop.setText(hp.getNgayNop() == null ? "" : hp.getNgayNop().toString());
        txtGhiChu.setText(hp.getGhiChu() == null ? "" : hp.getGhiChu());
        txtNopThem.setText("");
    }

    /** Chấp nhận cả 12000000 lẫn 12.000.000 hay 12,000,000. Rỗng = 0. */
    private long parseTien(String s) {
        String sach = s.replaceAll("[\\s.,]", "");
        if (sach.isEmpty()) {
            return 0;
        }
        return Long.parseLong(sach);
    }

    private HocPhi docForm() {
        SinhVien sv = (SinhVien) cboSV.getSelectedItem();
        if (sv == null) {
            JOptionPane.showMessageDialog(this, "Chưa có sinh viên nào để chọn!");
            return null;
        }
        String namHoc = txtNamHoc.getText().trim();
        if (namHoc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Năm học không được để trống!");
            return null;
        }
        long phai;
        long da;
        try {
            phai = parseTien(txtPhaiNop.getText());
            da = parseTien(txtDaNop.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ, chỉ nhập chữ số!");
            return null;
        }
        if (phai <= 0) {
            JOptionPane.showMessageDialog(this, "Số tiền phải nộp phải lớn hơn 0!");
            return null;
        }
        if (da < 0 || da > phai) {
            JOptionPane.showMessageDialog(this, "Số tiền đã nộp phải từ 0 đến số tiền phải nộp!");
            return null;
        }
        java.sql.Date ngayNop = null;
        String s = txtNgayNop.getText().trim();
        if (!s.isEmpty()) {
            try {
                ngayNop = java.sql.Date.valueOf(s);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, "Ngày nộp phải đúng dạng yyyy-MM-dd, ví dụ 2026-09-05");
                return null;
            }
        }
        HocPhi hp = new HocPhi();
        hp.setMaSV(sv.getMaSV());
        hp.setHocKy((String) cboHocKy.getSelectedItem());
        hp.setNamHoc(namHoc);
        hp.setSoTienPhaiNop(phai);
        hp.setSoTienDaNop(da);
        hp.setNgayNop(ngayNop);
        hp.setGhiChu(txtGhiChu.getText().trim());
        return hp;
    }

    // ---------- Chức năng ----------
    private void them() {
        HocPhi hp = docForm();
        if (hp == null) {
            return;
        }
        if (dao.them(hp)) {
            JOptionPane.showMessageDialog(this, "Thêm thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Thêm thất bại! Có thể sinh viên này đã có học phí của học kỳ và năm học đó.");
        }
    }

    private void sua() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= dsHienTai.size()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng trong bảng để sửa!");
            return;
        }
        HocPhi hp = docForm();
        if (hp == null) {
            return;
        }
        hp.setMaHP(dsHienTai.get(r).getMaHP());
        if (dao.sua(hp)) {
            JOptionPane.showMessageDialog(this, "Sửa thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Sửa thất bại!");
        }
    }

    private void xoa() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= dsHienTai.size()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng trong bảng để xoá!");
            return;
        }
        HocPhi hp = dsHienTai.get(r);
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xoá học phí " + hp.getHocKy() + " " + hp.getNamHoc()
                + " của " + hp.getMaSV() + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.xoa(hp.getMaHP())) {
            JOptionPane.showMessageDialog(this, "Xoá thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Xoá thất bại!");
        }
    }

    private void ghiNhanNop() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= dsHienTai.size()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng học phí trong bảng trước!");
            return;
        }
        long soTien;
        try {
            soTien = parseTien(txtNopThem.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tiền nộp không hợp lệ, chỉ nhập chữ số!");
            return;
        }
        if (soTien <= 0) {
            JOptionPane.showMessageDialog(this, "Hãy nhập số tiền nộp thêm (lớn hơn 0) vào ô \"Nộp thêm\"!");
            return;
        }
        HocPhi hp = dsHienTai.get(r);
        if (soTien > hp.getConNo()) {
            JOptionPane.showMessageDialog(this,
                    "Số tiền nộp vượt quá số còn nợ (" + tien(hp.getConNo()) + ")!");
            return;
        }
        if (dao.ghiNhanNop(hp.getMaHP(), soTien)) {
            JOptionPane.showMessageDialog(this, "Đã ghi nhận nộp " + tien(soTien) + "!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Ghi nhận thất bại!");
        }
    }

    private void timKiem() {
        String tuKhoa = txtTim.getText().trim();
        taiBang(tuKhoa.isEmpty() ? dao.layTatCa() : dao.timKiem(tuKhoa));
    }

    private void lamMoi() {
        txtNamHoc.setText("");
        txtPhaiNop.setText("");
        txtDaNop.setText("0");
        txtNgayNop.setText("");
        txtGhiChu.setText("");
        txtNopThem.setText("");
        txtTim.setText("");
        cboHocKy.setSelectedIndex(0);
        taiSinhVien();
        table.clearSelection();
        taiBang(dao.layTatCa());
    }
}
