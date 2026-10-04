package com.althaf.minibank.modules.account.implementations;

import java.util.ArrayList;

import com.althaf.minibank.modules.account.domain.Product;
import com.althaf.minibank.modules.account.domain.Rekening;
import com.althaf.minibank.modules.account.domain.RekeningError;
import com.althaf.minibank.modules.account.domain.RekeningGiro;
import com.althaf.minibank.modules.account.domain.RekeningTabungan;
import com.althaf.minibank.modules.account.domain.RekeningVip;
import com.althaf.minibank.modules.account.interfaces.IBankCommandService;
import com.althaf.minibank.modules.common.abstractions.Result;
import com.althaf.minibank.modules.common.enums.MoneyCurrency;
import static com.althaf.minibank.modules.common.helpers.Formatter.formatCurrency;
import static com.althaf.minibank.modules.common.helpers.Printter.printEmptyLine;
import static com.althaf.minibank.modules.common.helpers.Printter.println;
import static com.althaf.minibank.modules.common.helpers.Printter.writeInput;
import static com.althaf.minibank.modules.common.helpers.ScannerHelper.readDouble;
import static com.althaf.minibank.modules.common.helpers.ScannerHelper.readInt;
import static com.althaf.minibank.modules.common.helpers.ScannerHelper.readString;
import com.althaf.minibank.modules.common.valueObjects.Email;
import com.althaf.minibank.modules.common.valueObjects.Money;

public class BankCommandService implements IBankCommandService {

    private static final String EMAIL = "althaf@gmail.com";

    // attributes
    private static Rekening akunAktif = null;
    private static ArrayList<Rekening> listAkun;

    // getter
    public Rekening getAkunAktif() { return akunAktif; }

    // constructor
    public BankCommandService() { 
        listAkun = new ArrayList<>();
    }

    // methods
    @Override
    public void bukaRekening() {
        printEmptyLine();
        
        writeInput("Masukan nama depan: ");
        String fr = readString();

        writeInput("Masukan nama belakang: ");
        String ls = readString();

        String em = EMAIL;

        writeInput("Masukan nominal awal: ");
        double noAwal = readDouble();

        writeInput("Pilih mata uang, IDR = 1, USD = 2: ");
        int curr = readInt();

        writeInput("Masukan pin awal anda: ");
        String pi = readString();

        writeInput("Pilih produk: 1. Tabungan Umum | 2. Giro Bisnis | 3. Tabungan VIP");
        int product = readInt();

        Result<Email> email = Email.create(em);
        if (email.isFailure()) {
            println(email.getError());
            return;
        }

        MoneyCurrency selectedCurr;
        switch (curr) {
            case 1 -> selectedCurr = MoneyCurrency.IDR;
            case 2 -> selectedCurr = MoneyCurrency.USD;
            default -> {
                println("Pilihan mata uang tidak valid.");
                return;
            }
        }

        Result<Money> money = Money.create(noAwal, selectedCurr);
        if (money.isFailure()) {
            println(money.getError());
            return;
        }

        Product selectedProduct;
        switch (product) {
            case 1 -> selectedProduct = Product.TABUNGAN_UMUM;
            case 2 -> selectedProduct = Product.GIRO_BISNIS;
            case 3 -> selectedProduct = Product.VIP;
            case 4 -> selectedProduct = Product.DEBIT;
            default -> {
                println("Pilihan produk tidak valid.");
                return;
            }
        }

        Result<Rekening> rekening = Rekening.register(fr, ls, money.getValue(), email.getValue(), pi, selectedProduct);
        if (rekening.isFailure()) {
            println(rekening.getError());
            return;
        }

        switch (selectedProduct) {
            case Product.TABUNGAN_UMUM -> {
                writeInput("Masukan suku bunga dalam persen: ");
                double sukuBunga = readDouble();

                Result<RekeningTabungan> rekTab = rekening.getValue().daftarkanRekeningTabungan(sukuBunga);
                if (rekTab.isFailure()) {
                    println(rekening.getError());
                    return;
                }   
                
                RekeningTabungan rek = rekTab.getValue();
                akunAktif = rek;
                listAkun.add(rek);

                String fullName = rek.getFirstName() + " " + rek.getLastName();
                printEmptyLine();
                println("Sukses membuka rekening tabungan atas nama: " + fullName + " dan Id: " + rek.getId() + ".");
            }
            case Product.GIRO_BISNIS -> {
                writeInput("Masukan suku bunga dalam persen: ");
                double batasOverdraft = readDouble();

                Result<RekeningGiro> rekG = rekening.getValue().daftarkanRekeningGiro(batasOverdraft);
                if (rekG.isFailure()) {
                    println(rekening.getError());
                    return;
                }  

                RekeningGiro rek = rekG.getValue();
                akunAktif = rek;
                listAkun.add(rek);

                String fullName = rek.getFirstName() + " " + rek.getLastName();
                printEmptyLine();
                println("Sukses membuka rekening giro atas nama: " + fullName + " dan Id: " + rek.getId() + ".");
            }
            case Product.VIP -> {
                Result<RekeningVip> rekV = rekening.getValue().daftarkanRekeningVip();
                if (rekV.isFailure()) {
                    println(rekening.getError());
                    return;
                }  

                RekeningVip rek = rekV.getValue();
                akunAktif = rek;
                listAkun.add(rek);

                String fullName = rek.getFirstName() + " " + rek.getLastName();
                printEmptyLine();
                println("Sukses membuka rekening VIP atas nama: " + fullName + " dan Id: " + rek.getId() + ".");
            }
            // case Product.DEBIT -> {
            //     Result<Debit> resD = rekening.getValue().daftarkanKartuDebit(100);
            //     if (resD.isFailure()) {
            //         println(resD.getError());
            //         return;
            //     }

            //     Debit rek = rekD.getValue();
            //     akunAktif = rek;
            //     listAkun.add(rek);

            //     String fullName = rek.getFirstName() + " " + rek.getLastName();
            //     printEmptyLine();
            //     println("Sukses membuka rekening VIP atas nama: " + fullName + " dan Id: " + rek.getId() + ".");
            // }
            default -> println("Produk yang anda pilih tidak tersedia.");
        }
    }

    @Override
    public void setorTunai() {
        if (akunAktif == null) {
            println(RekeningError.NO_REKENING_NOT_FOUND);
            return;
        }

        printEmptyLine();
        writeInput("Masukan nominal setor: ");
        double noSetor = readDouble();

        Result<Void> money = akunAktif.setorMoney(noSetor);
        if (money.isFailure()) {
            println(money.getError());
            return;
        }

        printEmptyLine();
        println("Sukses menyetor nominal sebesar " + formatCurrency(noSetor, akunAktif.getSaldo().getCurrency()) + ".");
        println("Total saldo anda adalah " + akunAktif.getSaldo() + ".");
    }

    @Override
    public void tarikTunai() {
        if (akunAktif == null) {
            println(RekeningError.NO_REKENING_NOT_FOUND);
            return;
        }

        writeInput("Masukan pin anda: ");
        String pa = readString();

        Result<Void> isAuthenticated = akunAktif.otentikasi(pa);
        if (isAuthenticated.isFailure()) {
            println(isAuthenticated.getError());
            return;
        }

        printEmptyLine();
        writeInput("Masukan nominal tarik: ");
        double noTarik = readDouble();

        Result<Void> money = akunAktif.tarikMoney(noTarik);
        if (money.isFailure()) {
            println(money.getError());
            return;
        }

        printEmptyLine();
        println("Sukses menarik nominal sebesar " + formatCurrency(noTarik, akunAktif.getSaldo().getCurrency()) + ".");
        println("Sisa saldo anda adalah " + akunAktif.getSaldo() + ".");
    }

    @Override
    public void gantiRekening() {
        if (listAkun.size() <= 0 || listAkun == null) {
            println(RekeningError.NO_REKENING_REGISTERED);
            return;
        }

        printEmptyLine();
        writeInput("Masukan nomor rekening: ");
        String noRek = readString();

        if (noRek.equals(akunAktif.getId())) {
            println(RekeningError.CANT_CHANGE_TO_CURRENT_AKUN_AKTIF);
            return;
        }

        String prevNoRek = akunAktif.getId();
        for (Rekening rek : listAkun) {
            if (rek.getId().equals(noRek)) {
                akunAktif = rek;

                println("Sukses mengganti akun dari " + prevNoRek + " menjadi " + akunAktif.getId() + ".");
                return;
            } else {
                println(RekeningError.NO_REKENING_NOT_FOUND);
                return;
            }
        }
    }

    public void recoveryPin() {
        if (akunAktif == null) {
            println(RekeningError.NO_REKENING_REGISTERED);
            return;
        }

        writeInput("Masukan pin baru: ");
        String pa = readString();

        Result<Boolean> res = akunAktif.gantiPin(pa);
        if (res.isFailure()) {
            println(res.getError());
            return;
        }

        println("Sukses mengganti pin.");
    }

    @Override
    public boolean keluar() {
        printEmptyLine();
        println("Selamat Tinggal!");
        printEmptyLine();
        return false;
    }

    @Override
    public void simulasiAkhirBUlan() {
        if (akunAktif instanceof RekeningTabungan rekeningTabungan) {
            Result<Void> rek = rekeningTabungan.tambahBungaAkhirBulan();
            if (rek.isFailure()) {
                println(rek.getError());
                return;
            }

            println("Sukses melakukan simulasi akhir bulan.");
        } else {
            println("Gagal: fitur bunga akhir bulan hanya berlaku untuk rekening tabungan.");
        }
    }

    //@Override
    // public void tarikKartuDebit() {
    //     if (akunAktif == null) {
    //         println(RekeningError.NO_REKENING_NOT_FOUND);
    //         return;
    //     }

    //     writeInput("Masukan pin anda: ");
    //     String pa = readString();

    //     Result<Void> isAuthenticated = akunAktif.otentikasi(pa);
    //     if (isAuthenticated.isFailure()) {
    //         println(isAuthenticated.getError());
    //         return;
    //     }

    //     Result<Void> res = akunAktif.daftarkanKartuDebit(akunAktif);
    //     if (res.isFailure()) {
    //         println(res.getError());
    //         return;
    //     }

    //     printEmptyLine();
    //     println("Sukses menarik nominal sebesar " + formatCurrency(noTarik, akunAktif.getSaldo().getCurrency()) + ".");
    //     println("Sisa saldo anda adalah " + akunAktif.getSaldo() + ".");
    // }
}
