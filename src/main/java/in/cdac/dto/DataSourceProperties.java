package in.cdac.dto;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
public class DataSourceProperties {

	private final Environment env;

    public DataSourceProperties(Environment env) {
        this.env = env;
    }

    @Bean
    @Qualifier("test_ds")
    public DataSource tenantTest() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(env.getRequiredProperty("ds.driver1"));
        dataSource.setUrl(env.getRequiredProperty("ds.url1"));
        dataSource.setUsername(env.getRequiredProperty("ds.username1"));
        dataSource.setPassword(env.getRequiredProperty("ds.password1"));
        return dataSource;
    }
}