package util;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Format {
    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Format() {
    }

    public static String rupiah(long nilai) {
        return "Rp " + NumberFormat.getIntegerInstance(ID).format(nilai);
    }

    public static String waktu(LocalDateTime nilai) {
        return nilai.format(WAKTU);
    }
}
