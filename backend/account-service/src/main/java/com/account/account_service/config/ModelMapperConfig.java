package com.account.account_service.config;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.account.account_service.dtos.response.AccountFullCreateResDTO;
import com.account.account_service.models.AccountEntity;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        // Configure property mapping strategy
        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PUBLIC)
                .setSkipNullEnabled(true)
                .setPropertyCondition(Conditions.isNotNull());

        // Create custom mapping for AccountEntity
        modelMapper.createTypeMap(AccountEntity.class, AccountFullCreateResDTO.class)
                .addMapping(AccountEntity::getAccountId, AccountFullCreateResDTO::setAccountId)
                .addMapping(src -> src.getBasicInfo().getAddress(), AccountFullCreateResDTO::setAddress)
                .addMapping(src -> src.getBasicInfo().getAvatarPath(), AccountFullCreateResDTO::setAvatarPath);

        return modelMapper;
    }
}
