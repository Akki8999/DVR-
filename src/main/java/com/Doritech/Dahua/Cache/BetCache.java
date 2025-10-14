package com.Doritech.Dahua.Cache;

import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
@Component
@Log4j2
public class BetCache {

    HashMap<LocalDate,String > betIdCache= new HashMap<>();


    public void putBetId(LocalDate time, String betId) {
       log.info(" BetCache::putBetId Bet ID: {} for time: {}", betId, time);

        betIdCache.put(time, betId);
    }
    public String getBetId(LocalDate localDate) {
        return betIdCache.get(localDate);
    }


    public boolean contains(LocalDateTime time) {
        return betIdCache.containsKey(time);
    }


    public void removeAllBetId() {
        betIdCache.clear();
    }


    public void incrementBetId(LocalDate time) {
        String betId = betIdCache.get(time);
        if (betId != null) {
            int newBetId = Integer.parseInt(betId) + 1;
            betIdCache.put(time, String.valueOf(newBetId));
        }
    }





    @PostConstruct
    public void init() {

        log.info("BetCache initialized");
         putBetId(LocalDate.now(), "01");
    }



}

