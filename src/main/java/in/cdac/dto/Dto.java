package in.cdac.dto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

@Repository
public class Dto {

    @Autowired
    @Qualifier("test_ds")
    private DataSource testDataSource;


    private JdbcTemplate jdbcTemplate(String tenantName) {
        if (tenantName.equalsIgnoreCase("test")) {
            return new JdbcTemplate(testDataSource);
        }
        // else if (tenantName.equalsIgnoreCase("preproduction")) {
        //     return new JdbcTemplate(preprodDataSource);
        // } else if (tenantName.equalsIgnoreCase("production")) {
        //     return new JdbcTemplate(prodDataSource);
        // }
        throw new IllegalArgumentException("Unknown tenant: " + tenantName);
    }

    public List<String> getSaAndLicenseKey(String auaCode) {
        JdbcTemplate select = jdbcTemplate("test"); // hardcoded for now

        String query = "SELECT sa_code, sa_license_key " +
                       "FROM sa_lk_details " +
                       "WHERE aua_code = ?";

        return select.query(query, new Object[]{auaCode}, new ResultSetExtractor<List<String>>() {
            @Override
            public List<String> extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<String> ret = new ArrayList<>();
                while (rs.next()) {
                    ret.add(rs.getString("sa_code"));
                    ret.add(rs.getString("sa_license_key"));
                }
                System.out.println(ret.toString());
                return ret;
            }
        });
    }
}
