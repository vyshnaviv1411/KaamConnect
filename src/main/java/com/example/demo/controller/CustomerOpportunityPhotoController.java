
package com.example.demo.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.OpportunityPhotoResponse;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.service.OpportunityPhotoStorageService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/customer/opportunities")
public class CustomerOpportunityPhotoController {

    private static final int MAX_PHOTOS = 5;

    private final UserService userService;
    private final CustomerProfileRepository customerRepository;
    private final OpportunityRepository opportunityRepository;
    private final OpportunityPhotoRepository photoRepository;
    private final OpportunityPhotoStorageService storageService;

    public CustomerOpportunityPhotoController(
            UserService userService,
            CustomerProfileRepository customerRepository,
            OpportunityRepository opportunityRepository,
            OpportunityPhotoRepository photoRepository,
            OpportunityPhotoStorageService storageService) {

        this.userService = userService;
        this.customerRepository = customerRepository;
        this.opportunityRepository = opportunityRepository;
        this.photoRepository = photoRepository;
        this.storageService = storageService;
    }

    // -------------------------------------------------
    // UPLOAD OPPORTUNITY PHOTOS
    // -------------------------------------------------

    @PostMapping(
            value = "/{opportunityId}/photos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<List<OpportunityPhotoResponse>> uploadPhotos(
            Authentication authentication,
            @PathVariable Long opportunityId,
            @RequestParam("files") List<MultipartFile> files) {

        Opportunity opportunity =
                getOwnedOpportunity(authentication, opportunityId);

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Photos can only be added to open opportunities"
            );
        }

        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select at least one photo"
            );
        }

        if (files.size() > MAX_PHOTOS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You can upload up to 5 photos"
            );
        }

        long existingCount =
                photoRepository.countByOpportunity_OpportunityId(
                        opportunityId
                );

        if (existingCount + files.size() > MAX_PHOTOS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "An opportunity can have a maximum of 5 photos"
            );
        }

        // Validate the complete batch before storing anything.
        for (MultipartFile file : files) {

            if (file == null || file.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "One of the selected files is empty"
                );
            }

            if (file.getSize() > 5L * 1024 * 1024) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Each photo must be 5 MB or smaller"
                );
            }

            String type = file.getContentType();

            if (type == null ||
                    !(type.equalsIgnoreCase("image/jpeg")
                    || type.equalsIgnoreCase("image/png"))) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only JPEG and PNG photos are allowed"
                );
            }
        }

        List<OpportunityPhotoResponse> result =
                new ArrayList<>();

        for (MultipartFile file : files) {

            String storedName = storageService.store(file);

            OpportunityPhoto photo = new OpportunityPhoto();

            photo.setOpportunity(opportunity);
            photo.setFileName(storedName);
            photo.setContentType(file.getContentType());
            photo.setFileSize(file.getSize());

            OpportunityPhoto saved =
                    photoRepository.save(photo);

            result.add(toPhotoResponse(saved));
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(result);
    }

    // -------------------------------------------------
    // GET PHOTO METADATA
    // -------------------------------------------------

    @GetMapping("/{opportunityId}/photos")
    public ResponseEntity<List<OpportunityPhotoResponse>>
            getOpportunityPhotos(
                    Authentication authentication,
                    @PathVariable Long opportunityId) {

        getOwnedOpportunity(authentication, opportunityId);

        List<OpportunityPhotoResponse> photos =
                photoRepository
                        .findByOpportunity_OpportunityIdOrderByUploadedAtAsc(
                                opportunityId
                        )
                        .stream()
                        .map(this::toPhotoResponse)
                        .toList();

        return ResponseEntity.ok(photos);
    }

    // -------------------------------------------------
    // GET ACTUAL PHOTO CONTENT
    // -------------------------------------------------

    @GetMapping("/{opportunityId}/photos/{photoId}")
    public ResponseEntity<byte[]> getOpportunityPhoto(
            Authentication authentication,
            @PathVariable Long opportunityId,
            @PathVariable Long photoId) {

        getOwnedOpportunity(authentication, opportunityId);

        OpportunityPhoto photo =
                photoRepository
                        .findByPhotoIdAndOpportunity_OpportunityId(
                                photoId,
                                opportunityId
                        )
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Photo not found"
                                )
                        );

        try {

            byte[] image =
                    Files.readAllBytes(
                            storageService.load(photo.getFileName())
                    );

            return ResponseEntity.ok()
                    .contentType(
                            MediaType.parseMediaType(
                                    photo.getContentType()
                            )
                    )
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" +
                                    photo.getFileName() + "\""
                    )
                    .header(
                            "X-Content-Type-Options",
                            "nosniff"
                    )
                    .body(image);

        } catch (IOException exception) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to retrieve the photo"
            );
        }
    }

    // -------------------------------------------------
    // COMMON PHOTO RESPONSE
    // -------------------------------------------------

    private OpportunityPhotoResponse toPhotoResponse(
            OpportunityPhoto photo) {

        Long opportunityId =
                photo.getOpportunity().getOpportunityId();

        String imageUrl =
                "/api/customer/opportunities/"
                + opportunityId
                + "/photos/"
                + photo.getPhotoId();

        return new OpportunityPhotoResponse(
                photo.getPhotoId(),
                opportunityId,
                photo.getContentType(),
                photo.getFileSize(),
                photo.getUploadedAt(),
                imageUrl
        );
    }

    // -------------------------------------------------
    // CUSTOMER OWNERSHIP VALIDATION
    // -------------------------------------------------

    private Opportunity getOwnedOpportunity(
            Authentication authentication,
            Long opportunityId) {

        Long userId = getCustomerUserId(authentication);

        CustomerProfile customer =
                customerRepository.findByUserUserId(userId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Customer profile not found"
                                )
                        );

        return opportunityRepository
                .findByOpportunityIdAndCustomerProfile_ProfileId(
                        opportunityId,
                        customer.getProfileId()
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Opportunity not found"
                        )
                );
    }

    private Long getCustomerUserId(
            Authentication authentication) {

        if (authentication == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        User user =
                userService.getUserByEmail(authentication.getName())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "User not found"
                                )
                        );

        if (user.getRole() != Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer access required"
            );
        }

        return user.getUserId();
    }
}
