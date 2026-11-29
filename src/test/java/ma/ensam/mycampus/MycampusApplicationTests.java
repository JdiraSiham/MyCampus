package ma.ensam.mycampus;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

@SpringBootTest
class MycampusApplicationTests {

	@Autowired
	private Clock applicationClock;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextLoads() {
		Assertions.assertEquals(ZoneId.of("UTC"), ZoneId.systemDefault());
		Assertions.assertEquals(ZoneId.of("UTC"), applicationClock.getZone());
	}

	@Test
	void springEtMysqlUtilisentLaMemeHeureCourante() {
		LocalDateTime avantRequete = LocalDateTime.now(applicationClock);
		LocalDateTime heureMySql = jdbcTemplate.queryForObject("SELECT NOW()", LocalDateTime.class);
		LocalDateTime apresRequete = LocalDateTime.now(applicationClock);

		Assertions.assertNotNull(heureMySql);
		Assertions.assertFalse(heureMySql.isBefore(avantRequete.minusSeconds(1)));
		Assertions.assertFalse(heureMySql.isAfter(apresRequete.plusSeconds(1)));
		Assertions.assertEquals(0L, jdbcTemplate.queryForObject(
				"SELECT TIMESTAMPDIFF(SECOND, NOW(), UTC_TIMESTAMP())", Long.class));
	}

}
