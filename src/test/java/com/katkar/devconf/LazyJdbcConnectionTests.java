package com.katkar.devconf;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

/** Shows the effect of Boot 4.1's connection-fetch setting on real transactions. */
@SpringBootTest
@ActiveProfiles("performance")
@Import(TestcontainersConfiguration.class)
class LazyJdbcConnectionTests {

	@Autowired
	DataSource dataSource;

	@Autowired
	PlatformTransactionManager transactionManager;

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void aTransactionWithoutSqlDoesNotBorrowAConnection() throws SQLException {
		var pool = dataSource.unwrap(HikariDataSource.class).getHikariPoolMXBean();
		assertThat(pool.getActiveConnections()).isZero();
		new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
			assertThat(status.isNewTransaction()).isTrue();
			assertThat(pool.getActiveConnections()).isZero();
		});
		assertThat(pool.getActiveConnections()).isZero();
	}

	@Test
	void theFirstStatementBorrowsAConnectionUntilTheTransactionEnds() throws SQLException {
		var pool = dataSource.unwrap(HikariDataSource.class).getHikariPoolMXBean();

		new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
			assertThat(pool.getActiveConnections()).isZero();
			assertThat(jdbc.queryForObject("select 1", Integer.class)).isEqualTo(1);
			assertThat(pool.getActiveConnections()).isEqualTo(1);
		});
		assertThat(pool.getActiveConnections()).isZero();
	}

}
