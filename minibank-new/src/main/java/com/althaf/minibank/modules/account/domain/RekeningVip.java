package com.althaf.minibank.modules.account.domain;

import static java.lang.System.currentTimeMillis;

import com.althaf.minibank.modules.common.abstractions.Result;
import com.althaf.minibank.modules.common.valueObjects.Email;
import com.althaf.minibank.modules.common.valueObjects.Money;

public class RekeningVip extends Rekening {
    
    private RekeningVip(
        String nomor, 
        String namaDepan, 
        String namaBelakang, 
        Money saldoAwal, 
        Email email, 
        String pinAwal) 
    {
        super(nomor, namaDepan, namaBelakang, saldoAwal, email, pinAwal);
    }

    public static Result<RekeningVip> Create(
        String namaDepan, 
        String namaBelakang, 
        Money saldoAwal, 
        Email email, 
        String pinAwal) 
    {
        var id = "REK-VIP-" + currentTimeMillis();
        return Result.success(
            new RekeningVip(
                id,
                namaDepan,
                namaBelakang, 
                saldoAwal,
                email, 
                pinAwal));
    }

}
