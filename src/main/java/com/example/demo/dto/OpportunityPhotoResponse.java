
package com.example.demo.dto;

import java.time.LocalDateTime;

public record OpportunityPhotoResponse(

        Long photoId,

        Long opportunityId,

        String contentType,

        long fileSize,

        LocalDateTime uploadedAt,

        String imageUrl

) {}
