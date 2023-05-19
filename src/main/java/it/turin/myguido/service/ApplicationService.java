package it.turin.myguido.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import org.springframework.stereotype.Service;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Service
public class ApplicationService {

	public Date get9999Date() {
		
		LocalDate localDate = LocalDate.of(9999, Month.DECEMBER, 30);
		
		ZoneId zone = ZoneId.from(ZonedDateTime.now()); 
		Date x = Date.from(localDate.atStartOfDay()
			      .atZone(ZoneOffset.UTC)
			      .toInstant());
		
		log.info(" ZoneId ----------------> " + zone );
		log.info(" Date ------------------> " + x );
		
		return x;
		
	}
	
	public Date adjustDate(Date date) {
		LocalDateTime localDateTime = date.toInstant()
				.atZone(ZoneId.systemDefault())
				.toLocalDateTime();

		Date correctDate = Date.from(localDateTime
				.atZone(ZoneOffset.UTC)
				.toInstant());

		return correctDate;
	}
}
