package com.account.account_service.dtos;

import com.account.account_service.models.dependence.BasicInfoEntity;

public record BasicInfoDTO(
        String avatarPath,
        String backgroundPath,

        String phone,
        String address,
        String city,
        String country,
        String postalCode,

        String facebookLink,
        String twitterLink,
        String instagramLink,
        String threadLink) {
    public BasicInfoDTO (BasicInfoEntity basicInfoEntity) {
        this(
                basicInfoEntity.getAvatarPath(),
                basicInfoEntity.getBackgroundPath(),
                basicInfoEntity.getPhone(),
                basicInfoEntity.getAddress(),
                basicInfoEntity.getCity(),
                basicInfoEntity.getCountry(),
                basicInfoEntity.getPostalCode(),
                basicInfoEntity.getFacebookLink(),
                basicInfoEntity.getTwitterLink(),
                basicInfoEntity.getInstagramLink(),
                basicInfoEntity.getThreadLink()
        );
    }

    public BasicInfoEntity toBasicInfoEntity() {
        return BasicInfoEntity.builder()
                .avatarPath(this.avatarPath)
                .backgroundPath(this.backgroundPath)
                .phone(this.phone)
                .address(this.address)
                .city(this.city)
                .country(this.country)
                .postalCode(this.postalCode)
                .facebookLink(this.facebookLink)
                .twitterLink(this.twitterLink)
                .instagramLink(this.instagramLink)
                .threadLink(this.threadLink)
                .build();
    }


}
