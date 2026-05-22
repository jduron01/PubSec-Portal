package com.larst.portal.services;

import java.time.Year;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.larst.portal.dto.RequestGetDto;
import com.larst.portal.dto.RequestPostDto;
import com.larst.portal.enums.RequestCategory;
import com.larst.portal.exceptions.InvalidEnumValueException;
import com.larst.portal.exceptions.ResourceNotFoundException;
import com.larst.portal.mapper.Mapper;
import com.larst.portal.models.Request;
import com.larst.portal.models.User;
import com.larst.portal.repositories.RequestRepository;
import com.larst.portal.repositories.UserRepository;

@Service
public class RequestService {

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private UserRepository userRepository;

    public List<RequestGetDto> getRequests() {
        return requestRepository.findAll()
            .stream()
            .map(Mapper::mapToRequestGetDto)
            .toList();
    }

    public RequestGetDto getRequestById(Long id) {
        Request request = requestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Request not found with ID" + id));
        return Mapper.mapToRequestGetDto(request);
    }

    @Transactional
    public RequestGetDto createRequest(Long userId, RequestPostDto dto) {
        long count = requestRepository.count();
        String referenceNumber = String.format("REQ-%d-%05d", Year.now().getValue(), count + 1);
        User resident = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        RequestCategory category;

        try {
            category = RequestCategory.valueOf(dto.getCategory());
        } catch (IllegalArgumentException e) {
            throw new InvalidEnumValueException("Invalid category value: " + dto.getCategory());
        }

        Request request = new Request(
            referenceNumber,
            resident,
            category,
            dto.getSubject(),
            dto.getDescription()
        );

        return Mapper.mapToRequestGetDto(requestRepository.save(request));
    }

}
