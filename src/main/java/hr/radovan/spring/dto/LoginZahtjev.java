package hr.radovan.spring.dto;

/** Tijelo zahtjeva za prijavu na REST API (/api/login). */
public record LoginZahtjev(String username, String password) {
}
