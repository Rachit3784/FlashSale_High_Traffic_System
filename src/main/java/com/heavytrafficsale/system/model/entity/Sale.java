package com.heavytrafficsale.system.model.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


import java.time.LocalDateTime;

@Document(collection = "sale")

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor

public class Sale {
    @Id
    private ObjectId id;
    private String saleName;
    private String saleDescription;
    private LocalDateTime saleStartTime;
    private LocalDateTime saleEndTime;
    private String bannerImageUrl;
    private String showId;
    private String createdByAdminId;
    private String status;
    private int totalUserRequest;

}