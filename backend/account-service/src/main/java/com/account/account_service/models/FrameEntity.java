package com.account.account_service.models;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "frame")
public class FrameEntity {
    @Id
    private ObjectId id;

    private String framePath;
    private String frameName;
    private String frameDescription;
    private String frameType;
    private String frameRarity;
    private String frameEffect;
    private String frameEffectDescription;
    private String frameEffectValue;
    private String frameEffectUnit;
    private String frameEffectDuration;
    private String frameEffectDurationUnit;
    private String frameEffectDurationValue;
}
