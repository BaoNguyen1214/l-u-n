package ui;

import DaoDat.LopDao;
import DaoDat.SinhVienDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
import model.SinhVien;

public class FrmSinhVien extends JFrame {

    private final SinhVienDao dao = new SinhVienDao();
    private final LopDao lopDao = new LopDao();

    private final JTextField txtMa = new JTextField();
    private final JTextField txtHoTen = new JTextField();
    private final JTextField txtNgaySinh = new JTextField();
    private final JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
    private final JTextField txtDiaChi = new JTextField();
    private final JTextField txtSDT = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JComboBox<String> cboLop = new JComboBox<>(); // chọn sẵn hoặc gõ tự do
    private final JTextField txtTim = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã SV", "Họ tên", "Ngày sinh", "Giới tính", "Địa chỉ", "SĐT", "Email", "Lớp"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmSinhVien() {
        setTitle("Quản lý sinh viên");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 580);
        setLocationRelativeTo(null);

        cboLop.setEditable(true);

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

        taiLop();
        taiBang(dao.layTatCa());
    }

    // ---------- Dựng giao diện ----------
    private JPanel taoPanelTren() {
        JPanel pnl = new JPanel(new BorderLayout(6, 6));
        pnl.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));
        form.add(new JLabel("Mã SV:"));
        form.add(txtMa);
        form.add(new JLabel("Họ tên:"));
        form.add(txtHoTen);
        form.add(new JLabel("Ngày sinh (yyyy-MM-dd):"));
        form.add(txtNgaySinh);
        form.add(new JLabel("Giới tính:"));
        form.add(cboGioiTinh);
        form.add(new JLabel("Địa chỉ:"));
        form.add(txtDiaChi);
        form.add(new JLabel("SĐT:"));
        form.add(txtSDT);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
        form.add(new JLabel("Lớp (chọn hoặc gõ):"));
        form.add(cboLop);

        JPanel tim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tim.setOpaque(false);
        tim.add(new JLabel("Tìm theo mã hoặc họ tên:"));
        tim.add(txtTim);
        JButton btnTim = UiTheme.nut("Tìm kiếm");
        btnTim.addActionListener(e -> timKiem());
        tim.add(btnTim);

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
    private void taiLop() {
        cboLop.removeAllItems();
        for (String ml : lopDao.layMaLop()) {
            cboLop.addItem(ml);
        }
        cboLop.setSelectedItem("");
    }

    private String layLop() {
        Object o = cboLop.getEditor().getItem();
        return o == null ? "" : o.toString().trim();
    }

    private void taiBang(List<SinhVien> ds) {
        model.setRowCount(0);
        for (SinhVien sv : ds) {
            model.addRow(new Object[]{
                sv.getMaSV(), sv.getHoTen(), sv.getNgaySinh(), sv.getGioiTinh(),
                sv.getDiaChi(), sv.getSoDT(), sv.getEmail(), sv.getMaLop()
            });
        }
    }

    private String nullThanhRong(Object o) {
        return o == null ? "" : o.toString();
    }

    private void chonDong() {
        int r = table.getSelectedRow();
        if (r < 0) {
            return;
        }
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtHoTen.setText(String.valueOf(model.getValueAt(r, 1)));
        txtNgaySinh.setText(nullThanhRong(model.getValueAt(r, 2)));
        cboGioiTinh.setSelectedItem(String.valueOf(model.getValueAt(r, 3)));
        txtDiaChi.setText(nullThanhRong(model.getValueAt(r, 4)));
        txtSDT.setText(nullThanhRong(model.getValueAt(r, 5)));
        txtEmail.setText(nullThanhRong(model.getValueAt(r, 6)));
        cboLop.setSelectedItem(nullThanhRong(model.getValueAt(r, 7)));
        txtMa.setEditable(false);
    }

    private SinhVien docForm() {
        String ma = txtMa.getText().trim();
        String ten = txtHoTen.getText().trim();
        if (ma.isEmpty() || ten.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã SV và họ tên không được để trống!");
            return null;
        }
        java.sql.Date ngaySinh;
        try {
            ngaySinh = java.sql.Date.valueOf(txtNgaySinh.getText().trim());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Ngày sinh phải đúng dạng yyyy-MM-dd, ví dụ 2004-03-15");
            return null;
        }
        String maLop = layLop();
        if (maLop.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lớp không được để trống!");
            return null;
        }
        lopDao.themNeuChuaCo(maLop); // lớp gõ mới sẽ tự được thêm vào bảng Lop
        return new SinhVien(ma, ten, ngaySinh,
                (String) cboGioiTinh.getSelectedItem(),
                txtDiaChi.getText().trim(),
                txtSDT.getText().trim(),
                txtEmail.getText().trim(),
                maLop);
    }

    // ---------- Chức năng ----------
    private void them() {
        SinhVien sv = docForm();
        if (sv == null) {
            return;
        }
        if (dao.tonTai(sv.getMaSV())) {
            JOptionPane.showMessageDialog(this, "Mã sinh viên đã tồn tại!");
            return;
        }
        if (dao.them(sv)) {
            JOptionPane.showMessageDialog(this, "Thêm thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại!");
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một sinh viên trong bảng để sửa!");
            return;
        }
        SinhVien sv = docForm();
        if (sv == null) {
            return;
        }
        if (dao.sua(sv)) {
            JOptionPane.showMessageDialog(this, "Sửa thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Sửa thất bại!");
        }
    }

    private void xoa() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một sinh viên trong bảng để xoá!");
            return;
        }
        String ma = String.valueOf(model.getValueAt(r, 0));
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xoá sinh viên " + ma + "?\n"
                + "Điểm và học phí của sinh viên này cũng sẽ bị xoá.",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.xoa(ma)) {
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

    private void lamMoi() {
        txtMa.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        txtDiaChi.setText("");
        txtSDT.setText("");
        txtEmail.setText("");
        txtTim.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtMa.setEditable(true);
        taiLop();
        table.clearSelection();
        taiBang(dao.layTatCa());
    }
}
