package poryek;

import java.awt.print.PrinterException;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author azmst
 */
public class menuTransaksiJw extends javax.swing.JFrame {
    private DefaultTableModel model = null;
    private PreparedStatement stat;
    private ResultSet rs;
    koneksi k = new koneksi();
    ArrayList ar = new ArrayList();
    
    public void Bill() {
        String Makanan, Jumlah, Harga, TotalHarga;
        try {
           b.setText("                         Dapp Code FKD \n");
            b.setText(b.getText() + "                         589/ King Road, \n");
            b.setText(b.getText() + "                         Colombo, Sri lanka, \n");
            b.setText(b.getText() + "                         +9411 123456789, \n");
            b.setText(b.getText() + "-------------------------------------------------------------------------\n");
            b.setText(b.getText() + "  Item \t\tQty \tPrice" +"\n");
            b.setText(b.getText() + "-------------------------------------------------------------------------\n");
            
            DefaultTableModel df = (DefaultTableModel) tabelDaftar.getModel();
            for (int i = 0; i < tabelDaftar.getRowCount(); i++) {
                Makanan = df.getValueAt(i, 1).toString();
                Jumlah = df.getValueAt(i, 2).toString();
                Harga = df.getValueAt(i, 3).toString();
                TotalHarga = df.getValueAt(i, 4).toString();
                
                b.setText(b.getText() + "  "+ Makanan+"\t\t"+Harga +"\t"+Jumlah + "\t" + TotalHarga+"\n");
            }
            b.setText(b.getText() + "-------------------------------------------------------------------------\n");
            b.setText(b.getText() + "Sub Total : " + tTotal.getText() +"\n");
            b.setText(b.getText() + "Cash      : " + tTotalBayar.getText() +"\n");
            b.setText(b.getText() + "Balance   : " + tKembalian.getText() +"\n");
            b.setText(b.getText() + "-------------------------------------------------------------------------\n");
            b.setText(b.getText() + "                     Thanks For Your Business...!"+"\n");
            b.setText(b.getText() + "-------------------------------------------------------------------------\n");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e, "Error", JOptionPane.ERROR_MESSAGE);
        }}
    
    class ambil {
        String nama;
        int harga, i;
        String namaP = tNamaPelanggan.getText();
        String idm = cbIDMasakan.getSelectedItem().toString();
        int jumlah = Integer.parseInt(tjumlah.getText());
    }
    
    public menuTransaksiJw() {
        initComponents();
        k.connect();
        refreshTable();
    }

    void refreshTable(){
        model = new DefaultTableModel();
        model.addColumn("ID Makanan");
        model.addColumn("Nama makanan");
        model.addColumn("harga");
        model.addColumn("status");
        tabelTransaksi.setModel(model);
        try {
            this.stat = k.getCon().prepareStatement("SELECT * FROM masakan WHERE status = 'Tersedia'");
            this.rs = this.stat.executeQuery();
            while (rs.next()){
                Object[] data = {
                    rs.getString("id_Masakan"),
                    rs.getString("nama_masakan"),
                    rs.getString("harga"),
                    rs.getString("status"),
                };
                cbIDMasakan.addItem(rs.getString("id_Masakan"));
                model.addRow(data);
            }
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e.getMessage());
        }
        tNamaPelanggan.setText("");
        cbIDMasakan.setSelectedIndex(-1);
        tjumlah.setText("1");
    }
    
    void refTab2(){
        model = new DefaultTableModel();
         model.addColumn("ID Makanan");
        model.addColumn("Nama makanan");
        model.addColumn("Harga");
        model.addColumn("Jumlah");
        model.addColumn("Total");
        tabelDaftar.setModel(model);
        try {
            this.stat = k.getCon().prepareStatement("SELECT * FROM transaksi");
            this.rs = this.stat.executeQuery();
            while (rs.next()){
                Object[] data = {
                    rs.getString("id_masakan"),
                    rs.getString("nama_masakan"),
                    rs.getString("harga"),
                    rs.getString("jumlah_beli"),
                    rs.getString("total_bayar")
                };
                model.addRow(data);
            }
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e.getMessage());
        }
    }
    
    void input() {
        ambil a = new ambil();
            try {
            PreparedStatement sta = k.getCon().prepareStatement("SELECT * FROM masakan WHERE id_Masakan=?");
            sta.setString(1, a.idm);
            rs = sta.executeQuery();
            if (rs.next()) {
               a.nama = rs.getString("nama_masakan");
               a.harga = rs.getInt("harga");
            }
            this.stat = k.getCon().prepareStatement("INSERT INTO transaksi VALUES (?,?,?,?,?,?)");
            stat.setString(1, a.namaP);
            stat.setString(2, a.idm);
            stat.setString(3, a.nama);
            stat.setInt(4, a.harga);
            stat.setInt(5, a.jumlah);
            stat.setInt(6, a.harga * a.jumlah);
            stat.executeUpdate();
            refTab2();
            } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e.getMessage());
            }  
    }
    
    void update() {
        ambil a = new ambil();
        try {
            PreparedStatement sta = k.getCon().prepareStatement("SELECT * FROM masakan WHERE id_Masakan=?");
            sta.setString(1, a.idm);
            rs = sta.executeQuery();
            if (rs.next()) {
               a.nama = rs.getString("nama_masakan");
               a.harga = rs.getInt("harga");
            }
            this.stat = k.getCon().prepareStatement("UPDATE transaksi SET jumlah_beli=?, total_bayar=? WHERE id_masakan=?");
            stat.setInt(1, a.jumlah);
            stat.setInt(2, a.harga * a.jumlah);
            stat.setString(3, a.idm);
            stat.executeUpdate();
            refTab2();
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e.getMessage());
        }
    }
    
    void delete() {
        ambil a = new ambil();
        try {
            this.stat = k.getCon().prepareStatement("DELETE FROM transaksi WHERE id_masakan=?");
            stat.setString(1, a.idm);
            stat.executeUpdate();
            refTab2();
            ar.remove(a.idm);
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e.getMessage());
        }
    }
   
    void hitung () {
        ambil a = new ambil();
        try {
            PreparedStatement sta = k.getCon().prepareStatement("SELECT * FROM transaksi");
            rs = sta.executeQuery();
            while (rs.next()) {
                a.i = a.i + rs.getInt("total_bayar");
                a.i = a.i;
            }
            tTotal.setText(String.valueOf(a.i));
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e.getMessage());
        }
        refTab2();
    }
    
    void cetak() {
        ambil a = new ambil();
        try {
            PreparedStatement sta = k.getCon().prepareStatement("SELECT * FROM transaksi");
            rs = sta.executeQuery();
            HashMap<String, Integer> pesanan = new HashMap<String, Integer>();
            while (rs.next()) {
                a.i = a.i + rs.getInt("total_bayar");
                a.i = a.i;
                pesanan.put(rs.getString("nama_masakan"), rs.getInt("jumlah_beli"));
            }
            PreparedStatement ins = k.getCon().prepareStatement("INSERT INTO histori VALUES (?,?,?,CURDATE())");
            ins.setString(1, a.namaP);
            ins.setString(2, pesanan.toString());
            ins.setInt(3, a.i);
            ins.executeUpdate();
            this.stat = k.getCon().prepareStatement("DELETE FROM transaksi");
            stat.executeUpdate();
            refTab2();
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e.getMessage());
        }
        ar.clear();
        tNamaPelanggan.setText("");
        cbIDMasakan.setSelectedIndex(-1);
        tjumlah.setText("1");
        tTotal.setText("");
        tTotalBayar.setText("");
        tKembalian.setText("");
    }
        
    void kembali() {
        int total = Integer.parseInt(tTotal.getText());
        int uang = Integer.parseInt(tTotalBayar.getText());
        int kembali = uang - total;
        if (kembali < 0 ) {
            JOptionPane.showMessageDialog(null, "Uang Kurang", "info", JOptionPane.INFORMATION_MESSAGE);
        } else {
        tKembalian.setText(String.valueOf(kembali));
        }
    }
    
    void bersih() {
        ar.clear();
        tNamaPelanggan.setText("");
        cbIDMasakan.setSelectedIndex(-1);
        tjumlah.setText("1");
        tTotal.setText("");
        tTotalBayar.setText("");
        tKembalian.setText("");
        try {
            this.stat = k.getCon().prepareStatement("DELETE FROM transaksi");
            stat.executeUpdate();
            refTab2();
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e.getMessage());
        }
    }
//    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btLogout = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        tKembalian = new javax.swing.JTextField();
        tTotalBayar = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        tTotal = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btUpdate = new javax.swing.JButton();
        btDelete = new javax.swing.JButton();
        btHitung = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tabelDaftar = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        cbIDMasakan = new javax.swing.JComboBox<>();
        min = new javax.swing.JButton();
        plus = new javax.swing.JButton();
        tjumlah = new javax.swing.JTextField();
        btInput = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelTransaksi = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        tNamaPelanggan = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        btCetakLaporan = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        b = new javax.swing.JTextArea();
        bBersih = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btLogout.setText("LOGOUT");
        btLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btLogoutActionPerformed(evt);
            }
        });

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        tKembalian.setEnabled(false);

        tTotalBayar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tTotalBayarActionPerformed(evt);
            }
        });
        tTotalBayar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tTotalBayarKeyPressed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Poppins", 1, 18)); // NOI18N
        jLabel7.setText("uang Kembalian Anda:");

        jLabel8.setFont(new java.awt.Font("Poppins", 1, 18)); // NOI18N
        jLabel8.setText("Masukan Uang Anda:");

        tTotal.setEnabled(false);
        tTotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tTotalActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Poppins", 1, 18)); // NOI18N
        jLabel5.setText("Total Yang Harus di Bayar:");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(48, 48, 48)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jLabel8)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 169, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(tTotalBayar, javax.swing.GroupLayout.DEFAULT_SIZE, 354, Short.MAX_VALUE)
                        .addComponent(tTotal))
                    .addComponent(tKembalian, javax.swing.GroupLayout.PREFERRED_SIZE, 354, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(17, 17, 17))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel5)
                    .addComponent(tTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tTotalBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jLabel7))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(tKembalian, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        btUpdate.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        btUpdate.setText("UPDATE");
        btUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btUpdateActionPerformed(evt);
            }
        });

        btDelete.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        btDelete.setText("DELETE");
        btDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btDeleteActionPerformed(evt);
            }
        });

        btHitung.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        btHitung.setText("HITUNG");
        btHitung.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btHitungActionPerformed(evt);
            }
        });

        tabelDaftar.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID Makanan", "Makanan", "Jumlah", "Harga", "Total Harga"
            }
        ));
        tabelDaftar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelDaftarMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tabelDaftar);

        jLabel6.setFont(new java.awt.Font("Poppins", 1, 18)); // NOI18N
        jLabel6.setText("ID Masakan");

        cbIDMasakan.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N

        min.setText("-");
        min.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                minActionPerformed(evt);
            }
        });

        plus.setText("+");
        plus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                plusActionPerformed(evt);
            }
        });

        tjumlah.setText("1");
        tjumlah.setEnabled(false);
        tjumlah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tjumlahActionPerformed(evt);
            }
        });

        btInput.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        btInput.setText("INPUT");
        btInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btInputActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(cbIDMasakan, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(min)
                .addGap(12, 12, 12)
                .addComponent(tjumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(plus)
                .addGap(18, 18, 18)
                .addComponent(btInput, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(22, 22, 22))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 8, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 787, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(btUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 242, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btHitung, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(24, 24, 24))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cbIDMasakan, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(min)
                    .addComponent(plus)
                    .addComponent(tjumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btInput, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btHitung, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        tabelTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID Makanan", "Nama Makanan", "Harga", "Status"
            }
        ));
        jScrollPane1.setViewportView(tabelTransaksi);

        jLabel3.setFont(new java.awt.Font("Poppins", 1, 18)); // NOI18N
        jLabel3.setText("Nama Pelanggan");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 784, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(tNamaPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 561, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(tNamaPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(73, 73, 73))
        );

        jLabel1.setFont(new java.awt.Font("Poppins", 1, 24)); // NOI18N
        jLabel1.setText("MENU TRANSAKSI");

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        btCetakLaporan.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        btCetakLaporan.setText("Cetak Laporan");
        btCetakLaporan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btCetakLaporanActionPerformed(evt);
            }
        });

        b.setColumns(20);
        b.setRows(5);
        jScrollPane3.setViewportView(b);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(btCetakLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 434, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btCetakLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(171, Short.MAX_VALUE))
        );

        bBersih.setText("bersih");
        bBersih.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bBersihActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(34, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(294, 294, 294)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(bBersih, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(80, 80, 80)
                .addComponent(btLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(48, 48, 48))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(bBersih)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tTotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tTotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tTotalActionPerformed

    private void btLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btLogoutActionPerformed
       Login log = new Login();
       log.setVisible(true);
       this.setVisible(false);
    }//GEN-LAST:event_btLogoutActionPerformed

    private void btInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btInputActionPerformed
        ambil a = new ambil();
        if (!ar.contains(a.idm)) {
            ar.add(a.idm);
            input();
        } else {
            JOptionPane.showMessageDialog(null, "sudah ada", "info", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btInputActionPerformed

    private void tjumlahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tjumlahActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tjumlahActionPerformed

    private void plusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_plusActionPerformed
        int i = Integer.parseInt(tjumlah.getText())+1;
        tjumlah.setText(String.valueOf(i));
    }//GEN-LAST:event_plusActionPerformed

    private void minActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_minActionPerformed
        int i = Integer.parseInt(tjumlah.getText())-1;
        tjumlah.setText(String.valueOf(i));
    }//GEN-LAST:event_minActionPerformed

    private void btUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btUpdateActionPerformed
        update();
    }//GEN-LAST:event_btUpdateActionPerformed

    private void btDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btDeleteActionPerformed
        delete();
    }//GEN-LAST:event_btDeleteActionPerformed

    private void btCetakLaporanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btCetakLaporanActionPerformed
        if(tKembalian.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(null, "tekan ENTER untuk menampilkan kembalian", "Pemberitahuan", JOptionPane.INFORMATION_MESSAGE);
        } else {
            Bill();
            try {
                b.print(); //print
            } catch (PrinterException e) {
            System.out.println(e);
            }  
            cetak();  
        }
    }//GEN-LAST:event_btCetakLaporanActionPerformed

    private void tabelDaftarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelDaftarMouseClicked
       tjumlah.setText(model.getValueAt(tabelDaftar.getSelectedRow(),3).toString());
       cbIDMasakan.setSelectedItem(model.getValueAt(tabelDaftar.getSelectedRow(),0));
    }//GEN-LAST:event_tabelDaftarMouseClicked

    private void btHitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btHitungActionPerformed
        if (tNamaPelanggan.getText().trim().isEmpty() || tabelDaftar.getRowCount() == 0 ){
        JOptionPane.showConfirmDialog(null, "Tolong masukan data dengan benar!" , "Pesan", JOptionPane.ERROR_MESSAGE);
        } else {
        hitung();
        btCetakLaporan.setEnabled(true);
        }
    }//GEN-LAST:event_btHitungActionPerformed

    private void tTotalBayarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tTotalBayarKeyPressed
        
    }//GEN-LAST:event_tTotalBayarKeyPressed

    private void tTotalBayarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tTotalBayarActionPerformed
        kembali();
    }//GEN-LAST:event_tTotalBayarActionPerformed

    private void bBersihActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bBersihActionPerformed
        bersih();
    }//GEN-LAST:event_bBersihActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new menuTransaksiJw().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea b;
    private javax.swing.JButton bBersih;
    public javax.swing.JButton btCetakLaporan;
    private javax.swing.JButton btDelete;
    private javax.swing.JButton btHitung;
    private javax.swing.JButton btInput;
    private javax.swing.JButton btLogout;
    private javax.swing.JButton btUpdate;
    private javax.swing.JComboBox<String> cbIDMasakan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JButton min;
    private javax.swing.JButton plus;
    private javax.swing.JTextField tKembalian;
    private javax.swing.JTextField tNamaPelanggan;
    private javax.swing.JTextField tTotal;
    private javax.swing.JTextField tTotalBayar;
    private javax.swing.JTable tabelDaftar;
    private javax.swing.JTable tabelTransaksi;
    private javax.swing.JTextField tjumlah;
    // End of variables declaration//GEN-END:variables
}
