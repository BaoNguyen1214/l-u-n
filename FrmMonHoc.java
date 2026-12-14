package ui;

import DaoDat.MonHocDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.MonHoc;

public class FrmMonHoc extends JFrame {

    private final MonHocDao dao = new MonHocDao();

    private final JTextField txtMa = new JTextField();
    private final JTextField txtTen = new JTextField();
    private final JTextField txtTinChi = new JTextField();
    private final JTextField txtTim = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã môn", "Tên môn", "Số tín chỉ"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmMonHoc() {
        setTitle("Quản lý môn học");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 520);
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

        taiBang(dao.layTatCa());
    }

    // ---------- Dựng giao diện ----------
    private JPanel taoPanelTren() {
        JPanel pnl = new JPanel(new BorderLayout(6, 6));
        pnl.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder("Thông tin môn học"));
        form.add(new JLabel("Mã môn:"));
        form.add(txtMa);
        form.add(new JLabel("Tên môn:"));
        form.add(txtTen);
        form.add(new JLabel("Số tín chỉ:"));
        form.add(txtTinChi);

        JPanel tim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tim.setOpaque(false);
        tim.add(new JLabel("Tìm theo mã hoặc tên môn:"));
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
    private void taiBang(List<MonHoc> ds) {
        model.setRowCount(0);
        for (MonHoc m : ds) {
            model.addRow(new Object[]{m.getMaMon(), m.getTenMon(), m.getSoTinChi()});
        }
    }

    private void chonDong() {
        int r = table.getSelectedRow();
        if (r < 0) {
            return;
        }
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtTen.setText(String.valueOf(model.getValueAt(r, 1)));
        txtTinChi.setText(String.valueOf(model.getValueAt(r, 2)));
        txtMa.setEditable(false);
    }

    private MonHoc docForm() {
        String ma = txtMa.getText().trim();
        String ten = txtTen.getText().trim();
        if (ma.isEmpty() || ten.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã môn và tên môn không được để trống!");
            return null;
        }
        int tinChi;
        try {
            tinChi = Integer.parseInt(txtTinChi.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tín chỉ phải là số nguyên!");
            return null;
        }
        if (tinChi <= 0) {
            JOptionPane.showMessageDialog(this, "Số tín chỉ phải lớn hơn 0!");
            return null;
        }
        return new MonHoc(ma, ten, tinChi);
    }

    // ---------- Chức năng ----------
    private void them() {
        MonHoc m = docForm();
        if (m == null) {
            return;
        }
        if (dao.tonTai(m.getMaMon())) {
            JOptionPane.showMessageDialog(this, "Mã môn đã tồn tại!");
            return;
        }
        if (dao.them(m)) {
            JOptionPane.showMessageDialog(this, "Thêm thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại!");
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một môn học trong bảng để sửa!");
            return;
        }
        MonHoc m = docForm();
        if (m == null) {
            return;
        }
        if (dao.sua(m)) {
            JOptionPane.showMessageDialog(this, "Sửa thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Sửa thất bại!");
        }
    }

    private void xoa() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một môn học trong bảng để xoá!");
            return;
        }
        String ma = String.valueOf(model.getValueAt(r, 0));
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xoá môn " + ma + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        if (dao.xoa(ma)) {
            JOptionPane.showMessageDialog(this, "Xoá thành công!");
            lamMoi();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Không xoá được! Môn học này có thể đã có điểm.");
        }
    }

    private void timKiem() {
        String tuKhoa = txtTim.getText().trim();
        taiBang(tuKhoa.isEmpty() ? dao.layTatCa() : dao.timKiem(tuKhoa));
    }

    private void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        txtTinChi.setText("");
        txtTim.setText("");
        txtMa.setEditable(true);
        table.clearSelection();
        taiBang(dao.layTatCa());
    }
}
