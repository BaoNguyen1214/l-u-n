package ui;

import DaoDat.KhoaDao;
import DaoDat.LopDao;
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
import model.Khoa;
import model.Lop;

public class FrmLop extends JFrame {

    private final LopDao dao = new LopDao();
    private final KhoaDao khoaDao = new KhoaDao();

    private final JTextField txtMa = new JTextField();
    private final JTextField txtTen = new JTextField();
    private final JComboBox<Khoa> cboKhoa = new JComboBox<>();
    private final JTextField txtTim = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã lớp", "Tên lớp", "Mã khoa", "Tên khoa"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmLop() {
        setTitle("Quản lý lớp");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 520);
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

        taiKhoa();
        taiBang(dao.layTatCa());
    }

    // ---------- Dựng giao diện ----------
    private JPanel taoPanelTren() {
        JPanel pnl = new JPanel(new BorderLayout(6, 6));
        pnl.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder("Thông tin lớp"));
        form.add(new JLabel("Mã lớp:"));
        form.add(txtMa);
        form.add(new JLabel("Tên lớp:"));
        form.add(txtTen);
        form.add(new JLabel("Khoa:"));
        form.add(cboKhoa);

        JPanel tim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tim.setOpaque(false);
        tim.add(new JLabel("Tìm theo mã hoặc tên lớp:"));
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
    private void taiKhoa() {
        cboKhoa.removeAllItems();
        cboKhoa.addItem(new Khoa("", "(Chưa chọn khoa)"));
        for (Khoa k : khoaDao.layTatCa()) {
            cboKhoa.addItem(k);
        }
    }

    private void chonKhoa(String maKhoa) {
        cboKhoa.setSelectedIndex(0);
        if (maKhoa == null) {
            return;
        }
        for (int i = 0; i < cboKhoa.getItemCount(); i++) {
            if (maKhoa.equals(cboKhoa.getItemAt(i).getMaKhoa())) {
                cboKhoa.setSelectedIndex(i);
                return;
            }
        }
    }

    private void taiBang(List<Lop> ds) {
        model.setRowCount(0);
        for (Lop l : ds) {
            model.addRow(new Object[]{
                l.getMaLop(), l.getTenLop(),
                l.getMaKhoa() == null ? "" : l.getMaKhoa(),
                l.getTenKhoa() == null ? "" : l.getTenKhoa()
            });
        }
    }

    private void chonDong() {
        int r = table.getSelectedRow();
        if (r < 0) {
            return;
        }
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtTen.setText(String.valueOf(model.getValueAt(r, 1)));
        chonKhoa(String.valueOf(model.getValueAt(r, 2)));
        txtMa.setEditable(false);
    }

    private Lop docForm() {
        String ma = txtMa.getText().trim();
        String ten = txtTen.getText().trim();
        if (ma.isEmpty() || ten.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã lớp và tên lớp không được để trống!");
            return null;
        }
        Khoa k = (Khoa) cboKhoa.getSelectedItem();
        String maKhoa = (k == null) ? "" : k.getMaKhoa();
        return new Lop(ma, ten, maKhoa);
    }

    // ---------- Chức năng ----------
    private void them() {
        Lop l = docForm();
        if (l == null) {
            return;
        }
        if (dao.tonTai(l.getMaLop())) {
            JOptionPane.showMessageDialog(this, "Mã lớp đã tồn tại!");
            return;
        }
        if (dao.them(l)) {
            JOptionPane.showMessageDialog(this, "Thêm thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại!");
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một lớp trong bảng để sửa!");
            return;
        }
        Lop l = docForm();
        if (l == null) {
            return;
        }
        if (dao.sua(l)) {
            JOptionPane.showMessageDialog(this, "Sửa thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Sửa thất bại!");
        }
    }

    private void xoa() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một lớp trong bảng để xoá!");
            return;
        }
        String ma = String.valueOf(model.getValueAt(r, 0));
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xoá lớp " + ma + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.xoa(ma)) {
            JOptionPane.showMessageDialog(this, "Xoá thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Không xoá được! Lớp này có thể đang có sinh viên.");
        }
    }

    private void timKiem() {
        String tuKhoa = txtTim.getText().trim();
        taiBang(tuKhoa.isEmpty() ? dao.layTatCa() : dao.timKiem(tuKhoa));
    }

    private void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        txtTim.setText("");
        txtMa.setEditable(true);
        taiKhoa();
        table.clearSelection();
        taiBang(dao.layTatCa());
    }
}
