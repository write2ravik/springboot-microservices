package codingtask;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.TimeZone;

public class TimeDateTest {

  public static void main(String[] args) {

    System.out.println("Local date/time : "+ LocalDateTime.now(ZoneId.of("Europe/Sofia")));

    var zoneId = ZoneId.of("Europe/Berlin");
    Clock clock = Clock.fixed(Instant.now(), zoneId);
    System.out.println("Local date/time clock : "+ LocalDateTime.now(clock));

    System.out.println("Local date now : "+ LocalTime.now());
    System.out.println("Default timezone : "+ TimeZone.getDefault());

    var instant = Instant.now();
    System.out.println("Instant : "+ instant);
    System.out.println("Instant time : "+ instant.atZone(zoneId));
    var sofiaZone = ZoneId.of("Europe/Sofia");
    var sofiaTime = instant.atZone(sofiaZone);
    System.out.println("Instant time : "+ sofiaTime);

    var indZone = ZoneId.of("Asia/Kolkata");
    var indTime = instant.atZone(indZone);
    System.out.println("Ind instant : "+ indTime);

    var localDateTime = LocalDateTime.now();
    List<ZoneOffset> offsetList = indZone.getRules().getValidOffsets(localDateTime);
    System.out.println("offsetList : "+ offsetList);
    System.out.println("offsetList Sofia: "+ sofiaZone.getRules().getValidOffsets(localDateTime));

    var startDate = LocalDateTime.of(2026, 10, 11, 10, 10, 10);
    var endDate = LocalDateTime.of(2026, 10, 11, 11, 10, 10);
    Duration duration = Duration.between(startDate, endDate);
    System.out.println("duration : "+ duration);
  }
}
