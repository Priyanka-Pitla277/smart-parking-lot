package com.airtribe.smartparking;

import static org.assertj.core.api.Assertions.assertThat;

import com.airtribe.smartparking.controller.ParkingController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ParkingSystemApplicationTest {

    @Autowired
    private ParkingController parkingController;

    @Test
    void contextLoads() {
        assertThat(parkingController).isNotNull();
    }
}