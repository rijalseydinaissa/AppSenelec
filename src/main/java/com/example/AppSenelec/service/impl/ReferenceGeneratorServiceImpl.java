package com.example.AppSenelec.service.impl;

import com.example.AppSenelec.service.interfaces.ReferenceGeneratorService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ReferenceGeneratorServiceImpl implements ReferenceGeneratorService {

    private static final String PREFIX = "SEN";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    public String genererReference() {
        LocalDateTime now = LocalDateTime.now();
        String dateTime = now.format(DATE_FORMAT);
        int randomNumber = ThreadLocalRandom.current().nextInt(1000, 9999);

        return PREFIX + dateTime + randomNumber;
    }
}
