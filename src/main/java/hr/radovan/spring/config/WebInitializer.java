package hr.radovan.spring.config;

import jakarta.servlet.Filter;
import org.springframework.web.filter.HiddenHttpMethodFilter;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Registracija DispatcherServleta bez web.xml-a.
 * Kontejner (Tomcat) automatski pronađe ovu klasu i pokrene Spring.
 *
 * VAŽNO: Spring MVC i Spring Security moraju dijeliti ISTI ApplicationContext.
 * Zato SVE konfiguracije (RootConfig, WebConfig, SecurityConfig) učitavamo u
 * root kontekst, a web (DispatcherServlet) kontekst ostaje prazan. Time Security
 * pronalazi bean 'mvcHandlerMappingIntrospector' (iz @EnableWebMvc) koji mu treba
 * za requestMatchers(...).
 */
public class WebInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    /** Jedan (root) kontekst: baza, servisi, controlleri, pogledi i security zajedno. */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[]{ RootConfig.class, WebConfig.class, SecurityConfig.class };
    }

    /** Bez zasebnog web konteksta — DispatcherServlet koristi root kontekst kao izvor beanova. */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return null;
    }

    /** DispatcherServlet hvata sve zahtjeve. */
    @Override
    protected String[] getServletMappings() {
        return new String[]{ "/" };
    }

    /**
     * HiddenHttpMethodFilter omogućuje da HTML forme (samo POST) "simuliraju"
     * PUT i DELETE kroz skriveno polje _method.
     */
    @Override
    protected Filter[] getServletFilters() {
        return new Filter[]{ new HiddenHttpMethodFilter() };
    }
}
