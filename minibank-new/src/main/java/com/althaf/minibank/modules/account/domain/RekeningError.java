package com.althaf.minibank.modules.account.domain;

import com.althaf.minibank.modules.common.abstractions.Error;
import com.althaf.minibank.modules.common.enums.ErrorType;
import static com.althaf.minibank.modules.common.helpers.StringHelper.toWords;

public final class RekeningError {
    private static final String DOMAIN = "Rekening";

    public static final Error NAME_REQUIRED(String field) {
        return Error.create(
            ErrorType.BAD_REQUEST, 
            "NameRequired", 
            toWords(field) + " tidak boleh kosong.", 
            DOMAIN);
    }

    public static final Error BELOW_MIN_LENGTH(String field) {
        return Error.create(
            ErrorType.BAD_REQUEST, 
            "BelowMinLength", 
            "Panjang karakter " + toWords(field) + " tidak boleh lebih pendek dari 3.", 
            DOMAIN);
    } 

    public static final Error EXCEED_MAX_LENGTH(String field) {
        return Error.create(
            ErrorType.BAD_REQUEST, 
            "ExceedMaxLength", 
            "Panjang karakter " + toWords(field) + " tidak boleh lebih pendek dari 50.", 
            DOMAIN);
    }

    public static final Error NO_REKENING_REGISTERED = 
        Error.create(
            ErrorType.NOT_FOUND, 
            "NoRekeningRegistered", 
            "Tidak ada akun terdaftar.", 
            DOMAIN);

    public static final Error NO_REKENING_NOT_FOUND = 
        Error.create(
            ErrorType.NOT_FOUND, 
            "NoRekeningNotFound", 
            "Nomor rekening tidak ditemukan.", 
            DOMAIN);

    public static final Error CANT_CHANGE_TO_CURRENT_AKUN_AKTIF = 
        Error.create(
            ErrorType.DUPLICATED, 
            "CantChangeToCurrentAkunAktif", 
            "Anda sedang menggunakan rekening ini.", 
            DOMAIN);

    public static final Error CANT_TARIK__KARENA_DIBAWAH_SALDO_MINIMAL = 
        Error.create(
            ErrorType.DUPLICATED, 
            "CantTarikKarenaDibawaSaldoMinimal", 
            "Anda tidak bisa menarik saldo karena isi saldo anda di bawah nominal.", 
            DOMAIN);

    public static final Error PIN_MUST_BE_6_DIGITS =
            Error.create(
                ErrorType.BAD_REQUEST, 
                "PinMustBeSixDigits", 
                "Pin harus terdiri dari 6 digit.", 
                DOMAIN);

    public static final Error PIN_SALAH =
            Error.create(
                ErrorType.BAD_REQUEST, 
                "PinSalah", 
                "Akses ditolak, pin yang anda masukan salah.", 
                DOMAIN);
        
    public static final Error PIN_HARUS_BERUPA_ANGKA = 
            Error.create(
                ErrorType.BAD_REQUEST, 
                "PinHarusBerupaAngka", 
                "Pin yang anda masukan harus berupa angka.", 
                DOMAIN);

    public static final Error AKUN_DIBLOKIR = 
            Error.create(
                ErrorType.FORBIDDEN, 
                "AkunRekeningDiblokir", 
                "Anda sudah memasukan pin sebanyak 3x, akun diblokir.", 
                DOMAIN);

    public static final Error PIN_TIDAK_BOLEH_SAMA = 
            Error.create(
                ErrorType.FORBIDDEN, 
                "PinTidakBolehSama", 
                "Anda tidak boleh menggunakan pin yang sama.", 
                DOMAIN);
}
