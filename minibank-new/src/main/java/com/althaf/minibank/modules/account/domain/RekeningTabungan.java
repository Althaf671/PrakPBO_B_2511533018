package com.althaf.minibank.modules.account.domain;

import static java.lang.System.currentTimeMillis;

import com.althaf.minibank.modules.common.abstractions.Result;
import com.althaf.minibank.modules.common.valueObjects.Email;
import com.althaf.minibank.modules.common.valueObjects.Money;

public class RekeningTabungan extends Rekening {
    
    private final double sukuBunga;
    
    protected RekeningTabungan(
        String nomor, 
        String namaDepan, 
        String namaBelakang, 
        Money saldoAwal, 
        Email email, 
        String pinAwal, 
        double sukuBunga) 
    {
        super(nomor, namaDepan, namaBelakang, saldoAwal, email, pinAwal);
        this.sukuBunga = sukuBunga;
    }

    public static Result<RekeningTabungan> Create(
        String namaDepan, 
        String namaBelakang, 
        Money saldoAwal, 
        Email email, 
        String pinAwal, 
        double sukuBunga) 
    {
        var id = "REK-TAB-" + currentTimeMillis();
        return Result.success(
            new RekeningTabungan(
                id,
                namaDepan,
                namaBelakang, 
                saldoAwal,
                email, 
                pinAwal, 
                sukuBunga));
    }

    public Result<Debit> CreateDebit() {
        Result<Debit> res = Debit.Add(firstName, lastName, saldo, email, pin, sukuBunga);
        if (res.isFailure()) {
            return Result.failure(res.getError());
        }

        return Result.success(res.getValue());
    }

    public Result<Void> tambahBungaAkhirBulan() {
        double nominalBunga = saldo.getNominal() * (sukuBunga / 100);
        
        Result<Money> added = saldo.add(nominalBunga);
        if (added.isFailure()) {
            return Result.failure(added.getError());
        }

        saldo = added.getValue();

        Result<Money> trxMoney = Money.create(added.getValue().getNominal(), saldo.getCurrency());
        if (trxMoney.isFailure()) {
            return Result.failure(trxMoney.getError());
        }

        String fullName = firstName + lastName;
        Result<Transaksi> trx = Transaksi.create(fullName, trxMoney.getValue(), JenisRekening.DEBIT, "B");
        if (trx.isFailure()) {
            return Result.failure(trx.getError());
        }

        riwayatTransaksi.add(trx.getValue());

        return Result.success(null);
    }
}
