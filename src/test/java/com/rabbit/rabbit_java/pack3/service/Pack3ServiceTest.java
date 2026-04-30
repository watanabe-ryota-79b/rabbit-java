package com.rabbit.rabbit_java.pack3.service;

import com.rabbit.rabbit_java.pack3.dto.Pack3Result;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Pack3ServiceTest {

    private final Pack3Service pack3Service = new Pack3Service();

    // 1～10: 値 + 1 を返す
    @Test
    void calculate_returns_valuePlusOne_for_1() {
        Pack3Result result = pack3Service.calculate(1);
        assertThat(result.getResult()).isEqualTo(2);
    }

    @Test
    void calculate_returns_valuePlusOne_for_5() {
        Pack3Result result = pack3Service.calculate(5);
        assertThat(result.getResult()).isEqualTo(6);
    }

    @Test
    void calculate_returns_valuePlusOne_for_10() {
        Pack3Result result = pack3Service.calculate(10);
        assertThat(result.getResult()).isEqualTo(11);
    }

    // 10超～30: 値 + (値 % 3) を返す
    @Test
    void calculate_returns_valuePlusRemainder_for_11() {
        // 11 % 3 = 2 → 11 + 2 = 13
        Pack3Result result = pack3Service.calculate(11);
        assertThat(result.getResult()).isEqualTo(13);
    }

    @Test
    void calculate_returns_valuePlusRemainder_for_15() {
        // 15 % 3 = 0 → 15 + 0 = 15
        Pack3Result result = pack3Service.calculate(15);
        assertThat(result.getResult()).isEqualTo(15);
    }

    @Test
    void calculate_returns_valuePlusRemainder_for_30() {
        // 30 % 3 = 0 → 30 + 0 = 30
        Pack3Result result = pack3Service.calculate(30);
        assertThat(result.getResult()).isEqualTo(30);
    }

    // 30超～50: UUIDを発行し"3"が含まれる個数を返す
    @Test
    void calculate_returns_countOfThreeInUuid_for_31() {
        Pack3Result result = pack3Service.calculate(31);
        assertThat(result.getResult()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void calculate_returns_countOfThreeInUuid_for_50() {
        Pack3Result result = pack3Service.calculate(50);
        assertThat(result.getResult()).isGreaterThanOrEqualTo(0);
    }

    // 50超: そのままの値を返す
    @Test
    void calculate_returns_value_as_is_for_51() {
        Pack3Result result = pack3Service.calculate(51);
        assertThat(result.getResult()).isEqualTo(51);
    }

    @Test
    void calculate_returns_value_as_is_for_100() {
        Pack3Result result = pack3Service.calculate(100);
        assertThat(result.getResult()).isEqualTo(100);
    }

    // 1未満: そのままの値を返す
    @Test
    void calculate_returns_value_as_is_for_zero() {
        Pack3Result result = pack3Service.calculate(0);
        assertThat(result.getResult()).isEqualTo(0);
    }

    @Test
    void calculate_returns_value_as_is_for_negative() {
        Pack3Result result = pack3Service.calculate(-1);
        assertThat(result.getResult()).isEqualTo(-1);
    }
}
