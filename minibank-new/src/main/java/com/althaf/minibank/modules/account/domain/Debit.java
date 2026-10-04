package com.althaf.minibank.modules.account.domain;

import static java.lang.System.currentTimeMillis;

import com.althaf.minibank.modules.common.abstractions.Error;
import com.althaf.minibank.modules.common.abstractions.Result;
import com.althaf.minibank.modules.common.enums.ErrorType;
import static com.althaf.minibank.modules.common.helpers.Formatter.formatCurrency;
import static com.althaf.minibank.modules.common.helpers.Printter.println;
import com.althaf.minibank.modules.common.valueObjects.Email;
import com.althaf.minibank.modules.common.valueObjects.Money;

public class Debit extends RekeningTabungan {

    private static final int TARIK_LIMIT = 1;
    private static int limitCount = 0;
    private static final double NOMINAL_TARIK = 500_000D;

    private Debit(
        String nomor, 
        String namaDepan, 
        String namaBelakang, 
        Money saldoAwal, 
        Email email, 
        String pinAwal,
        double sukuBunga) 
    {
        super(nomor, namaDepan, namaBelakang, saldoAwal, email, pinAwal, sukuBunga);
    }

    public static Result<Debit> Add(
        String namaDepan, 
        String namaBelakang, 
        Money saldoAwal, 
        Email email, 
        String pinAwal, 
        double sukuBunga) 
    {
        var id = "REK-DEB-" + currentTimeMillis();
        return Result.success(
            new Debit(
                id,
                namaDepan,
                namaBelakang, 
                saldoAwal,
                email, 
                pinAwal, 
                sukuBunga));
    }
    public Result<Void> tarikDebit() {
        if (limitCount > TARIK_LIMIT) {
            return Result.failure(
                Error.create(
                    ErrorType.FORBIDDEN, 
                    "BatasTarikHanyaSekali", 
                    "Anda hanya bisa melakukan penarik sebanyak satu kali.", 
                    "KartuDebit"));
        }
        else {
            Result<Void> money = tarikMoney(NOMINAL_TARIK);
            if (money.isFailure()) {
                return Result.failure(money.getError());
            }

            limitCount++;
            println("Sukses menarik sebesar: " + formatCurrency(NOMINAL_TARIK, saldo.getCurrency()));
        }

        return Result.success(null);
    }
}
