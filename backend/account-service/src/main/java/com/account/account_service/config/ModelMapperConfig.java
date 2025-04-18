package com.account.account_service.config;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.core.convert.support.GenericConversionService;
import org.springframework.data.util.Pair;

import com.account.account_service.dtos.request.AccountFullCreateReqDTO;
import com.account.account_service.dtos.request.AccountFullUpdateReqDTO;
import com.account.account_service.dtos.response.AccountFullCreateResDTO;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.models.dependence.BasicInfoEntity;

@Configuration
public class ModelMapperConfig {

        // @Bean
        // public ConversionService conversionService() {
        //         GenericConversionService service = new DefaultConversionService();
        //         service.addConverter(Long.class, Pair.class, source -> {
        //                 // Implement your conversion logic here
        //                 // For example, if you need to convert a Long to a Pair<String, Integer>:
        //                 return Pair.of(source.toString(), source.intValue());
        //         });
        //         return service;
        // }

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
                // each typemap contain a propertymap with list of mappings
                modelMapper.createTypeMap(AccountEntity.class, AccountFullCreateResDTO.class)
                                .addMapping(AccountEntity::getAccountId, AccountFullCreateResDTO::setAccountId)
                                .addMapping(src -> src.getBasicInfo().getAddress(), AccountFullCreateResDTO::setAddress)
                                .addMapping(src -> src.getBasicInfo().getAvatarPath(),
                                                AccountFullCreateResDTO::setAvatarPath)
                                .addMapping(src -> src.getBasicInfo().getBackgroundPath(),
                                                AccountFullCreateResDTO::setBackgroundPath)
                                .addMapping(src -> src.getBasicInfo().getCity(), AccountFullCreateResDTO::setCity)
                                .addMapping(src -> src.getBasicInfo().getCountry(), AccountFullCreateResDTO::setCountry)
                                .addMapping(src -> src.getBasicInfo().getFacebookLink(),
                                                AccountFullCreateResDTO::setFacebookLink)
                                .addMapping(src -> src.getBasicInfo().getInstagramLink(),
                                                AccountFullCreateResDTO::setInstagramLink)
                                .addMapping(src -> src.getBasicInfo().getPhone(), AccountFullCreateResDTO::setPhone)
                                .addMapping(src -> src.getBasicInfo().getPostalCode(),
                                                AccountFullCreateResDTO::setPostalCode)
                                .addMapping(src -> src.getBasicInfo().getThreadLink(),
                                                AccountFullCreateResDTO::setThreadLink)
                                .addMapping(src -> src.getBasicInfo().getTwitterLink(),
                                                AccountFullCreateResDTO::setTwitterLink);

                // Map fields from AccountFullCreateReqDTO to nested fields in AccountEntity
                modelMapper.createTypeMap(AccountFullCreateReqDTO.class, AccountEntity.class)
                                .setPreConverter(context -> {
                                        AccountFullCreateReqDTO source = context.getSource();
                                        AccountEntity destination = context.getDestination();

                                        // Initialize nested objects if needed
                                        if (destination.getBasicInfo() == null) {
                                                destination.setBasicInfo(new BasicInfoEntity());
                                        }

                                        // Map all the basicInfo fields
                                        BasicInfoEntity basicInfo = destination.getBasicInfo();
                                        basicInfo.setAddress(source.getAddress());
                                        basicInfo.setCity(source.getCity());
                                        basicInfo.setCountry(source.getCountry());
                                        basicInfo.setPhone(source.getPhone());
                                        basicInfo.setPostalCode(source.getPostalCode());
                                        basicInfo.setAvatarPath(source.getAvatarPath());
                                        basicInfo.setBackgroundPath(source.getBackgroundPath());
                                        basicInfo.setFacebookLink(source.getFacebookLink());
                                        basicInfo.setInstagramLink(source.getInstagramLink());
                                        basicInfo.setTwitterLink(source.getTwitterLink());
                                        basicInfo.setThreadLink(source.getThreadLink());

                                        return context.getDestination();
                                });

                modelMapper.createTypeMap(AccountFullUpdateReqDTO.class, AccountEntity.class)
                                .setPreConverter(context -> {
                                        AccountFullUpdateReqDTO source = context.getSource();
                                        AccountEntity destination = context.getDestination();

                                        // Initialize nested objects if needed
                                        if (destination.getBasicInfo() == null) {
                                                destination.setBasicInfo(new BasicInfoEntity());
                                        }

                                        // Map all the basicInfo fields
                                        BasicInfoEntity basicInfo = destination.getBasicInfo();
                                        basicInfo.setAddress(source.getAddress());
                                        basicInfo.setCity(source.getCity());
                                        basicInfo.setCountry(source.getCountry());
                                        basicInfo.setPhone(source.getPhone());
                                        basicInfo.setPostalCode(source.getPostalCode());
                                        basicInfo.setAvatarPath(source.getUploadAvatarPath());
                                        basicInfo.setBackgroundPath(source.getUploadBackgroundPath());
                                        basicInfo.setFacebookLink(source.getFacebookLink());
                                        basicInfo.setInstagramLink(source.getInstagramLink());
                                        basicInfo.setTwitterLink(source.getTwitterLink());
                                        basicInfo.setThreadLink(source.getThreadLink());

                                        return context.getDestination();
                                });

                return modelMapper;
        }
}
