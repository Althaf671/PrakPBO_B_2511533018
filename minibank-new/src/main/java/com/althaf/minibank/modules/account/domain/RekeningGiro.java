package com.althaf.minibank.modules.account.domain;

import static java.lang.System.currentTimeMillis;

import com.althaf.minibank.modules.common.abstractions.Result;
import com.althaf.minibank.modules.common.valueObjects.Email;
import com.althaf.minibank.modules.common.valueObjects.Money;

public class RekeningGiro extends Rekening {

    private final double batasOverdraft;

    public double getBatasOverdraft() {
        return batasOverdraft;
    }

    private RekeningGiro(
        String nomor, 
        String namaDepan, 
        String namaBelakang, 
        Money saldoAwal, 
        Email email, 
        String pinAwal, 
        double batasOverdraft) 
    {
        super(nomor, namaDepan, namaBelakang, saldoAwal, email, pinAwal);
        this.batasOverdraft = batasOverdraft;
    }

    public static Result<RekeningGiro> Create(
        String namaDepan, 
        String namaBelakang, 
        Money saldoAwal, 
        Email email, 
        String pinAwal, 
        double sukuBunga) 
    {
        var id = "REK-GIRO-" + currentTimeMillis();
        return Result.success(
            new RekeningGiro(
                id,
                namaDepan,
                namaBelakang, 
                saldoAwal,
                email, 
                pinAwal, 
                sukuBunga));
    }
}
