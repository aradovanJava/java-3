package hr.radovan.spring.dto;

/** Odgovor s izdanim tokenima. */
public record TokenOdgovor(String accessToken, String refreshToken, String tipTokena) {
    public TokenOdgovor(String accessToken, String refreshToken) {
        this(accessToken, refreshToken, "Bearer");
    }
}
