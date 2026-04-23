package com.rabbit.rabbit_java.npe.service;

import com.rabbit.rabbit_java.npe.dto.NpeRequest;
import com.rabbit.rabbit_java.npe.dto.NpeResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NpeServiceTest {

    private final NpeService npeService = new NpeService();

    // ------------------------------------------------------------------ pattern1

    @Test
    void obviousNpe_returnsUpperCaseLabelForKnownKey() {
        NpeResponse response = npeService.obviousNpe("a");
        assertThat(response.getResult()).isEqualTo("ALPHA");
    }

    @Test
    void obviousNpe_throwsNpeForUnknownKey() {
        assertThrows(NullPointerException.class,
                () -> npeService.obviousNpe("unknown"));
    }

    // ------------------------------------------------------------------ pattern2

    @Test
    void autoboxingNpe_returnsScoreForKnownUsername() {
        NpeResponse response = npeService.autoboxingNpe("alice");
        assertThat(response.getResult()).isEqualTo("95");
    }

    @Test
    void autoboxingNpe_throwsNpeForUnknownUsername() {
        assertThrows(NullPointerException.class,
                () -> npeService.autoboxingNpe("unknown"));
    }

    // ------------------------------------------------------------------ pattern3

    @Test
    void chainingNpe_returnsInnerValueWhenInnerIsPresent() {
        NpeRequest request = new NpeRequest();
        NpeRequest.Inner inner = new NpeRequest.Inner();
        inner.setValue("hello");
        request.setInner(inner);

        NpeResponse response = npeService.chainingNpe(request);
        assertThat(response.getResult()).isEqualTo("hello");
    }

    @Test
    void chainingNpe_throwsNpeWhenInnerIsNull() {
        NpeRequest request = new NpeRequest();
        assertThrows(NullPointerException.class,
                () -> npeService.chainingNpe(request));
    }

    @Test
    void chainingNpe_returnsNoRequestWhenRequestIsNull() {
        NpeResponse response = npeService.chainingNpe(null);
        assertThat(response.getResult()).isEqualTo("no-request");
    }

    // ------------------------------------------------------------------ pattern4

    @Test
    void optionalGetNpe_returnsWordForMatchingPrefix() {
        NpeResponse response = npeService.optionalGetNpe("app");
        assertThat(response.getResult()).isEqualTo("apple");
    }

    @Test
    void optionalGetNpe_throwsNoSuchElementForNonMatchingPrefix() {
        assertThrows(NoSuchElementException.class,
                () -> npeService.optionalGetNpe("xyz"));
    }

    // ------------------------------------------------------------------ pattern5

    @Test
    void nullCollectionNpe_returnsJoinedStringForValidList() {
        NpeResponse response = npeService.nullCollectionNpe(List.of("x", "y"));
        assertThat(response.getResult()).isEqualTo("x,y,");
    }

    @Test
    void nullCollectionNpe_throwsNpeForNullList() {
        assertThrows(NullPointerException.class,
                () -> npeService.nullCollectionNpe(null));
    }
}
