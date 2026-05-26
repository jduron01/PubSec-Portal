package com.larst.portal.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.larst.portal.dto.RequestGetDto;
import com.larst.portal.dto.RequestPatchDto;
import com.larst.portal.dto.RequestPostDto;
import com.larst.portal.services.RequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/requests")
public class RequestController {

    @Autowired
    private RequestService requestService;

    @GetMapping
    public ResponseEntity<List<RequestGetDto>> getAllRequests() {
        return ResponseEntity.ok(requestService.getAllRequests());
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<RequestGetDto> getRequestById(@PathVariable Long requestId) {
        return ResponseEntity.ok(requestService.getRequestById(requestId));
    }

    @PostMapping
    public ResponseEntity<RequestGetDto> postRequest(@RequestParam Long userId, @Valid @RequestBody RequestPostDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requestService.createRequest(userId, dto));
    }

    @PatchMapping("/{requestId}")
    public ResponseEntity<RequestGetDto> updateRequest(@PathVariable Long requestId, @Valid @RequestBody RequestPatchDto dto) {
        return ResponseEntity.ok(requestService.updateRequest(requestId, dto));
    }

    @DeleteMapping("/{requestId}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long requestId) {
        requestService.deleteRequest(requestId);
        return ResponseEntity.noContent().build();
    }

}
