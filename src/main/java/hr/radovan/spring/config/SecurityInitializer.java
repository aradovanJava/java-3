package hr.radovan.spring.config;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

/**
 * Registrira Spring Security filter (springSecurityFilterChain) u kontejneru.
 * Bez ovoga Security se ne bi uključio (nema web.xml-a).
 */
public class SecurityInitializer extends AbstractSecurityWebApplicationInitializer {
}
