package hr.radovan.spring.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Root konfiguracija (root kontekst): baza, JPA, transakcije, servisi/repozitoriji.
 *
 * Bez Spring Boota sve definiramo ručno:
 *  - DataSource: H2 in-memory + schema.sql / data.sql
 *  - EntityManagerFactory: Hibernate kao JPA provider
 *  - TransactionManager: JPA transakcije
 */
@Configuration
@EnableTransactionManagement
@ComponentScan(basePackages = {
        "hr.radovan.spring.servis",
        "hr.radovan.spring.security"
})
@EnableJpaRepositories(basePackages = "hr.radovan.spring.repo")
public class RootConfig {

    /** H2 in-memory baza; init skripte stvore shemu i ubace demo podatke. */
    @Bean
    public DataSource dataSource() {
        return new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .setName("testdb;DB_CLOSE_DELAY=-1;MODE=LEGACY")
                .addScript("classpath:schema.sql")
                .addScript("classpath:data.sql")
                .build();
    }

    /** JPA EntityManagerFactory s Hibernateom kao providerom. */
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource);
        emf.setPackagesToScan("hr.radovan.spring.model");

        HibernateJpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
        adapter.setShowSql(true);
        emf.setJpaVendorAdapter(adapter);

        Properties props = new Properties();
        props.put("hibernate.hbm2ddl.auto", "none"); // shemu radi schema.sql
        props.put("hibernate.format_sql", "true");
        emf.setJpaProperties(props);
        return emf;
    }

    /** Transakcijski upravitelj za JPA. */
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
