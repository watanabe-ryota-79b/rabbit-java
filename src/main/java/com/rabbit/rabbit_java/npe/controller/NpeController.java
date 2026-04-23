package com.rabbit.rabbit_java.npe.controller;

import com.rabbit.rabbit_java.npe.dto.NpeRequest;
import com.rabbit.rabbit_java.npe.dto.NpeResponse;
import com.rabbit.rabbit_java.npe.service.NpeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/npe")
@RequiredArgsConstructor
public class NpeController {

    private final NpeService npeService;

    @GetMapping("/pattern1")
    public ResponseEntity<NpeResponse> pattern1(
            @Valid @ModelAttribute NpeRequest request,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(npeService.obviousNpe(request.getKey()));
    }

    @GetMapping("/pattern2")
    public ResponseEntity<NpeResponse> pattern2(
            @Valid @ModelAttribute NpeRequest request,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(npeService.autoboxingNpe(request.getUsername()));
    }

    @GetMapping("/pattern3")
    public ResponseEntity<NpeResponse> pattern3(
            @Valid @ModelAttribute NpeRequest request,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(npeService.chainingNpe(request));
    }

    @GetMapping("/pattern4")
    public ResponseEntity<NpeResponse> pattern4(
            @Valid @ModelAttribute NpeRequest request,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(npeService.optionalGetNpe(request.getPrefix()));
    }

    @GetMapping("/pattern5")
    public ResponseEntity<NpeResponse> pattern5(
            @Valid @ModelAttribute NpeRequest request,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(npeService.nullCollectionNpe(request.getItems()));
    }
}
