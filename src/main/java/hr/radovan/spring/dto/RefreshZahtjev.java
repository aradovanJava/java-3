package hr.radovan.spring.dto;

/** Tijelo zahtjeva za obnovu access tokena (/api/refresh). */
public record RefreshZahtjev(String refreshToken) {
}
